package arcaneresearch.common.tiles.essentia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.capabilities.IRiftJar;
import arcaneresearch.api.capabilities.RiftJar;
import arcaneresearch.api.event.RiftJarVoidItemEvent;
import arcaneresearch.api.util.FluxRiftReconstructor;
import arcaneresearch.client.fx.FXDispatcher;
import arcaneresearch.common.blocks.essentia.BlockRiftJarItem;
import arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.common.lib.network.PacketHandler;
import arcaneresearch.common.lib.network.tiles.PacketTileToClient;
import arcaneresearch.init.ModBlockEntities;
import net.minecraftforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import javax.annotation.Nullable;

/**
 * Block entity of the Rift in a Jar.
 *
 * <p>The rift itself is stored as a {@link FluxRiftReconstructor} (seed and
 * size), not as an entity. The jar exposes it through the {@code IRiftJar}
 * capability, and exposes a void item handler while it contains a rift:
 * inserted items are destroyed and destabilise the rift.</p>
 */
public class TileRiftJar extends arcaneresearch.common.tiles.TileArcaneresearch {
    protected final RiftJar rift = new RiftJar(0, 0) {
        @Override
        public void setRift(FluxRiftReconstructor newRift) {
            super.setRift(newRift);
            onRiftChanged();
        }
    };
    protected final IItemHandler voidInventory = new VoidInventory();
    protected int stability;
    protected long lastStabilityUpdate;
    @Nullable
    protected LazyOptional<IItemHandler> voidHandler;
    protected LazyOptional<IRiftJar> riftHandler = LazyOptional.of(() -> rift);

    public TileRiftJar(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileRiftJar(BlockPos pos, BlockState state) {
        this(ModBlockEntities.RIFT_JAR.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TileRiftJar tile) {
        if (level.getGameTime() - tile.lastStabilityUpdate >= 100L) {
            // Faithful port of the original recovery rule. Note that it adds
            // lastStabilityUpdate / 100 (an absolute world time), so any
            // negative stability snaps back to 0 after the first interval.
            tile.setRiftStability(Math.min(0,
                    (int) ((long) tile.stability + tile.lastStabilityUpdate / 100L)));
        }
    }

    public void setRiftStability(int newStability) {
        if (this.stability == newStability) {
            return;
        }
        this.stability = newStability;
        this.lastStabilityUpdate = level != null ? level.getGameTime() : 0L;
        if (level == null) {
            return;
        }
        if (!level.isClientSide) {
            CompoundTag tag = new CompoundTag();
            tag.putInt("stability", stability);
            PacketHandler.sendToNear(new PacketTileToClient(worldPosition, tag),
                    new PacketDistributor.TargetPoint(
                            worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                            worldPosition.getZ() + 0.5, 64.0, level.dimension()));
        } else {
            int color = Aspect.ELDRITCH.getColor();
            float r = ((color >> 16) & 0xFF) / 255.0f;
            float g = ((color >> 8) & 0xFF) / 255.0f;
            float b = (color & 0xFF) / 255.0f;
            net.minecraft.util.RandomSource rand = level.getRandom();
            FXDispatcher.INSTANCE.spark(
                    worldPosition.getX() + 0.1865 + rand.nextDouble() * 0.626,
                    worldPosition.getY() + rand.nextDouble() * 0.75,
                    worldPosition.getZ() + 0.1865 + rand.nextDouble() * 0.626,
                    1.5f, r, g, b, 1.0f);
        }
    }

    public int getStability() {
        return stability;
    }

    public boolean hasRift() {
        return rift.hasRift();
    }

    public FluxRiftReconstructor getRift() {
        return rift.getRift();
    }

    public void readRiftFromItem(ItemStack stack) {
        if (stack.hasTag() && stack.getTag().contains("seed", Tag.TAG_INT)) {
            rift.setRift(new FluxRiftReconstructor(
                    BlockRiftJarItem.getRiftSeed(stack), BlockRiftJarItem.getRiftSize(stack)));
        }
    }

    public void writeRiftToItem(ItemStack stack) {
        if (rift.getRift() != null) {
            BlockRiftJarItem.setRift(stack, rift.getRift().getRiftSeed(), rift.getRift().getRiftSize());
        }
    }

    protected void onRiftChanged() {
        if (voidHandler != null) {
            voidHandler.invalidate();
            voidHandler = null;
        }
        if (level != null && !level.isClientSide) {
            syncTile(true);
        }
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
        tag.put("rift", rift.serializeNBT());
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        if (tag.contains("rift", Tag.TAG_COMPOUND)) {
            rift.deserializeNBT(tag.getCompound("rift"));
        }
    }

    @Override
    public void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("stability", stability);
        tag.putLong("lastStabUpdate", lastStabilityUpdate);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        if (tag.contains("stability", Tag.TAG_INT)) {
            stability = tag.getInt("stability");
        }
        if (tag.contains("lastStabUpdate", Tag.TAG_LONG)) {
            lastStabilityUpdate = tag.getLong("lastStabUpdate");
        }
    }

    @Override
    public void messageFromServer(CompoundTag nbt) {
        if (nbt.contains("stability", Tag.TAG_INT)) {
            setRiftStability(nbt.getInt("stability"));
        }
    }

    @NotNull
    @Override
    @SuppressWarnings("unchecked")
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER) {
            if (!rift.hasRift()) {
                return LazyOptional.empty();
            }
            if (voidHandler == null || !voidHandler.isPresent()) {
                voidHandler = LazyOptional.of(() -> voidInventory);
            }
            return (LazyOptional<T>) voidHandler;
        }
        if (cap == ArcaneresearchCapabilities.RIFT_JAR) {
            return (LazyOptional<T>) riftHandler;
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        riftHandler.invalidate();
        if (voidHandler != null) {
            voidHandler.invalidate();
            voidHandler = null;
        }
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        riftHandler = LazyOptional.of(() -> rift);
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(0.5);
    }

    protected class VoidInventory implements IItemHandler {
        @NotNull
        @Override
        public ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            RiftJarVoidItemEvent event = new RiftJarVoidItemEvent(
                    stack, rift, level, worldPosition, simulate);
            MinecraftForge.EVENT_BUS.post(event);
            if (!event.isCanceled()) {
                if (!simulate) {
                    setRiftStability(Math.max(stability - stack.getCount() * 3, -200));
                }
                return ItemStack.EMPTY;
            }
            return stack;
        }

        @NotNull
        @Override
        public ItemStack getStackInSlot(int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public int getSlotLimit(int slot) {
            return Integer.MAX_VALUE;
        }

        @NotNull
        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return true;
        }
    }
}
