package arcaneresearch.common.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.BitSet;
import java.util.Collections;

public abstract class TileArcaneresearchInventory extends TileArcaneresearch implements Container {

    protected final NonNullList<ItemStack> items;
    protected int[] syncedSlots = new int[0];
    protected String customName;

    @Nullable
    private BitSet syncedSlotBits;

    @Nullable
    private ResourceHandler<?>[] itemHandlers;

    public TileArcaneresearchInventory(BlockEntityType<?> type, BlockPos pos, BlockState state, int inventorySize) {
        super(type, pos, state);
        this.items = NonNullList.withSize(inventorySize, ItemStack.EMPTY);
    }

    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    public ItemStack getSyncedStackInSlot(int index) {
        if (index < 0 || index >= items.size()) {
            return ItemStack.EMPTY;
        }
        return isSyncedSlot(index) ? items.get(index) : ItemStack.EMPTY;
    }

    protected void invalidateSyncedSlotCache() {
        this.syncedSlotBits = null;
    }

    protected boolean isSyncedSlot(int slot) {
        if (slot < 0) {
            return false;
        }
        int[] slots = syncedSlots;
        if (slots == null || slots.length == 0) {
            return false;
        }
        BitSet bits = syncedSlotBits;
        if (bits == null) {
            bits = new BitSet();
            for (int s : slots) {
                if (s >= 0) {
                    bits.set(s);
                }
            }
            syncedSlotBits = bits;
        }
        return bits.get(slot);
    }

    public String getName() {
        return hasCustomName() ? customName : "container.arcaneresearch";
    }

    public boolean hasCustomName() {
        return customName != null && !customName.isEmpty();
    }

    public void setCustomName(String name) {
        this.customName = name;
        markDirtyAndSync();
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(items, slot, amount);
        if (!result.isEmpty()) {
            if (isSyncedSlot(slot)) {
                syncTile(false);
            } else {
                setChanged();
            }
        }
        return result;
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        ItemStack result = ContainerHelper.takeItem(items, slot);
        if (!result.isEmpty()) {
            if (isSyncedSlot(slot)) {
                syncTile(false);
            } else {
                setChanged();
            }
        }
        return result;
    }

    @Override
    public void setItem(int slot, @NotNull ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) {
            stack.setCount(getMaxStackSize());
        }
        if (isSyncedSlot(slot)) {
            syncTile(false);
        } else {
            setChanged();
        }
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        if (level == null || level.getBlockEntity(worldPosition) != this) {
            return false;
        }
        return player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64.0;
    }

    @Override
    public void clearContent() {
        Collections.fill(items, ItemStack.EMPTY);
        setChanged();
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public <T> T getCapability(BlockCapability<T, Direction> cap, @Nullable Direction side) {
        if (cap == net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK) {
            int index = side == null ? 6 : side.ordinal();
            if (itemHandlers == null) {
                itemHandlers = new ResourceHandler[7];
            }
            if (itemHandlers[index] == null) {
                if (side != null && this instanceof WorldlyContainer worldlyContainer) {
                    itemHandlers[index] = new WorldlyContainerWrapper(worldlyContainer, side);
                } else {
                    itemHandlers[index] = VanillaContainerWrapper.of(this);
                }
            }
            return (T) itemHandlers[index];
        }
        return null;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        Collections.fill(items, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, items);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
        if (hasCustomName()) {
            tag.putString("CustomName", customName);
        }
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        customName = tag.contains("CustomName") ? tag.getStringOr("CustomName", "") : null;
    }

    public void dropContents() {
        if (level != null && !level.isClientSide()) {
            Containers.dropContents(level, worldPosition, this);
            clearContent();
        }
    }
}