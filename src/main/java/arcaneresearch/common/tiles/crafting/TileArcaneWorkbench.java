package arcaneresearch.common.tiles.crafting;
import arcaneresearch.common.lib.utils.WholeTagCodec;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import arcaneresearch.api.aura.AuraHelper;
import arcaneresearch.common.menu.ArcaneWorkbenchMenu;
import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.init.ModBlockEntities;
import arcaneresearch.init.ModBlocks;
import org.jetbrains.annotations.NotNull;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.LogLevel;
import arcaneresearch.debug.ProfileCategory;

import javax.annotation.Nullable;

public class TileArcaneWorkbench extends TileArcaneresearch implements MenuProvider {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.BLOCKS);
    public static final int GRID_SIZE = 9;
    public static final int CRYSTAL_SLOTS = 6;
    public static final int TOTAL_SLOTS = GRID_SIZE + CRYSTAL_SLOTS;

    public int auraVisServer = 0;
    public int auraVisClient = 0;

    private NonNullList<ItemStack> craftMatrix = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);

    private final BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

    public TileArcaneWorkbench(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileArcaneWorkbench(BlockPos pos, BlockState state) {
        this(ModBlockEntities.ARCANE_WORKBENCH.get(), pos, state);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        dropContents();
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, craftMatrix);
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        craftMatrix = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, craftMatrix);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
    }

    public ItemStack getStackInSlot(int slot) {
        if (slot >= 0 && slot < TOTAL_SLOTS) {
            return craftMatrix.get(slot);
        }
        return ItemStack.EMPTY;
    }

    public void setStackInSlot(int slot, ItemStack stack) {
        if (slot < 0 || slot >= TOTAL_SLOTS || stack == null) return;

        craftMatrix.set(slot, stack);
        setChanged();
    }

    public ItemStack removeStackFromSlot(int slot) {
        if (slot < 0 || slot >= TOTAL_SLOTS) return ItemStack.EMPTY;

        ItemStack stack = craftMatrix.get(slot);
        craftMatrix.set(slot, ItemStack.EMPTY);
        setChanged();
        return stack;
    }

    public void clearCraftMatrix() {
        for (int i = 0; i < TOTAL_SLOTS; i++) {
            craftMatrix.set(i, ItemStack.EMPTY);
        }
        setChanged();
    }

    public void updateAura() {
        if (level == null || level.isClientSide()) return;

        int totalVis = 0;
        BlockState above = level.getBlockState(worldPosition.above());

        if (above.is(ModBlocks.ARCANE_WORKBENCH_CHARGER.get())) {
            int chunkX = worldPosition.getX() >> 4;
            int chunkZ = worldPosition.getZ() >> 4;
            int y = worldPosition.getY();

            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    mutablePos.set((chunkX + dx) << 4, y, (chunkZ + dz) << 4);
                    totalVis += (int) AuraHelper.getVis(level, mutablePos);
                }
            }
        } else {
            totalVis = (int) AuraHelper.getVis(level, worldPosition);
        }

        if (totalVis != auraVisServer) {
            LOGGER.once("workbench.aura", LogLevel.DEBUG,
                    "Workbench {} aura vis={} (charger={})", worldPosition, totalVis,
                    level.getBlockState(worldPosition.above()).is(ModBlocks.ARCANE_WORKBENCH_CHARGER.get()));
        }
        auraVisServer = totalVis;
    }

    public void spendAura(int visCost) {
        if (level == null || level.isClientSide() || visCost <= 0) return;

        BlockState above = level.getBlockState(worldPosition.above());
        boolean hasCharger = above.is(ModBlocks.ARCANE_WORKBENCH_CHARGER.get());

        if (!hasCharger) {
            AuraHelper.drainVis(level, worldPosition, visCost, false);
            LOGGER.debug("Workbench {} drained {} vis from own chunk", worldPosition, visCost);
            return;
        }

        int remaining = visCost;
        int perChunk = Math.max(1, visCost / 9);

        while (remaining > 0) {
            int before = remaining;

            for (int dx = -1; dx <= 1 && remaining > 0; dx++) {
                for (int dz = -1; dz <= 1 && remaining > 0; dz++) {
                    int toDrain = Math.min(perChunk, remaining);
                    mutablePos.set(
                            worldPosition.getX() + dx * 16,
                            worldPosition.getY(),
                            worldPosition.getZ() + dz * 16
                    );

                    int drained = (int) AuraHelper.drainVis(level, mutablePos, toDrain, false);
                    remaining -= drained;
                }
            }

            if (remaining == before) break;
        }
        LOGGER.debug("Workbench {} spent {} vis across 9 chunks (remaining={})",
                worldPosition, visCost - remaining, remaining);
    }

    public void dropContents() {
        if (level == null || level.isClientSide()) return;

        for (int i = 0; i < TOTAL_SLOTS; i++) {
            ItemStack stack = craftMatrix.get(i);

            if (!stack.isEmpty()) {
                net.minecraft.world.Containers.dropItemStack(level,
                        worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
                craftMatrix.set(i, ItemStack.EMPTY);
            }
        }

        LOGGER.once("workbench.drop", LogLevel.DEBUG, "Workbench {} dropped its contents", worldPosition);
        setChanged();
    }

    public boolean stillValid(Player player) {
        if (level == null || level.getBlockEntity(worldPosition) != this) {
            return false;
        }

        return player.distanceToSqr(
                worldPosition.getX() + 0.5,
                worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5
        ) <= 64.0;
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("block.arcaneresearch.arcane_workbench");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, @NotNull Inventory playerInventory, @NotNull Player player) {
        return new ArcaneWorkbenchMenu(containerId, playerInventory, this);
    }
}