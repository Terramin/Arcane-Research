package arcaneresearch.common.tiles.essentia;
import arcaneresearch.common.lib.utils.WholeTagCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.capabilities.IRiftJar;
import arcaneresearch.api.capabilities.RiftJar;
import arcaneresearch.api.event.RiftJarVoidItemEvent;
import arcaneresearch.api.util.FluxRiftReconstructor;
import arcaneresearch.common.lib.client.ClientFx;
import arcaneresearch.common.blocks.essentia.BlockRiftJarItem;
import arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.common.lib.network.PacketHandler;
import arcaneresearch.common.lib.network.tiles.PacketTileToClient;
import arcaneresearch.init.ModBlockEntities;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import javax.annotation.Nullable;

/**
 * Block entity of the Rift in a Jar.
 *
 * <p>The complete rift state (seed, size, instability, collapse flag and age)
 * lives in the {@link RiftJar} capability; the block entity only persists and
 * syncs it. While the jar contains a rift it exposes a void item handler:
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
    protected final ResourceHandler<ItemResource> voidInventory = new VoidInventory();
    protected final StabilityJournal stabilityJournal = new StabilityJournal();

    /**
     * Extra state lives in its own child so loading does not have to copy the
     * whole block-entity tag; legacy flat saves are still accepted. Every key
     * written by {@link #portSaveExtra} must be listed here or the filtered
     * decoder silently drops it.
     */
    private static final MapCodec<CompoundTag> EXTRA_CODEC =
            WholeTagCodec.child("RiftJar", "stability", "lastStabUpdate", "collapse", "age");

    public TileRiftJar(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileRiftJar(BlockPos pos, BlockState state) {
        this(ModBlockEntities.RIFT_JAR.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TileRiftJar tile) {
        if (level.isClientSide()) {
            return;
        }
        // Recovery is elapsed-time based and owned by the rift state itself.
        if (tile.rift.tick(level.getGameTime())) {
            tile.onStabilityChanged();
        }
    }

    public void setRiftStability(float newStability) {
        float before = rift.getRiftStability();
        rift.setRiftStability(newStability);
        if (rift.getRiftStability() == before) {
            return;
        }
        if (level != null) {
            // Any external change restarts the recovery timer, as in the original.
            rift.setLastUpdate(level.getGameTime());
        }
        onStabilityChanged();
    }

    public float getStability() {
        return rift.getRiftStability();
    }

    public boolean hasRift() {
        return rift.hasRift();
    }

    public FluxRiftReconstructor getRift() {
        return rift.getRift();
    }

    public IRiftJar getRiftJar() {
        return rift;
    }

    public void readRiftFromItem(ItemStack stack) {
        if (!BlockRiftJarItem.hasRiftTag(stack)) {
            return;
        }
        RiftJar stored = BlockRiftJarItem.readState(stack);
        rift.setRift(stored.getRift());
        rift.setRiftStability(stored.getRiftStability());
        rift.setCollapsing(stored.isCollapsing());
        rift.setRiftAge(stored.getRiftAge());
        // The item may have been in a chest for a long time: re-anchor recovery.
        rift.setLastUpdate(level != null ? level.getGameTime() : 0L);
        // setRift synced before the rest of the state was applied; sync again.
        onRiftChanged();
    }

    public void writeRiftToItem(ItemStack stack) {
        BlockRiftJarItem.writeState(stack, rift);
    }

    protected void onRiftChanged() {
        if (level != null && !level.isClientSide()) {
            syncTile(true);
        }
    }

    /**
     * Sends the instability to nearby clients (and plays the local spark on the
     * client that receives it), matching the original packet behaviour.
     */
    protected void onStabilityChanged() {
        if (level == null) {
            return;
        }
        if (!level.isClientSide()) {
            setChanged();
            CompoundTag tag = new CompoundTag();
            tag.putFloat("stability", rift.getRiftStability());
            PacketHandler.sendToNear(new PacketTileToClient(worldPosition, tag),
                    new arcaneresearch.common.lib.network.PacketHandler.TargetPoint(
                            worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                            worldPosition.getZ() + 0.5, 64.0, level.dimension()));
        } else {
            int color = Aspect.ELDRITCH.getColor();
            float r = ((color >> 16) & 0xFF) / 255.0f;
            float g = ((color >> 8) & 0xFF) / 255.0f;
            float b = (color & 0xFF) / 255.0f;
            net.minecraft.util.RandomSource rand = level.getRandom();
            ClientFx.get().spark(
                    worldPosition.getX() + 0.1865 + rand.nextDouble() * 0.626,
                    worldPosition.getY() + rand.nextDouble() * 0.75,
                    worldPosition.getZ() + 0.1865 + rand.nextDouble() * 0.626,
                    1.5f, r, g, b, 1.0f);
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
        if (tag.contains("rift")) {
            rift.deserializeNBT(tag.getCompoundOrEmpty("rift"));
        }
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        CompoundTag tag = new CompoundTag();
        portSaveExtra(tag);
        output.store(EXTRA_CODEC, tag);
    }

    private void portSaveExtra(CompoundTag tag) {
        tag.putFloat("stability", rift.getRiftStability());
        tag.putLong("lastStabUpdate", rift.getLastUpdate());
        tag.putBoolean("collapse", rift.isCollapsing());
        tag.putInt("age", rift.getRiftAge());
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        input.read(EXTRA_CODEC).ifPresent(this::portLoadExtra);
    }

    private void portLoadExtra(CompoundTag tag) {
        if (tag.contains("stability")) {
            // Legacy saves used an int for stability; accept both layouts.
            float stored = tag.getFloat("stability")
                    .orElseGet(() -> (float) tag.getIntOr("stability", 0));
            rift.setRiftStability(stored);
        }
        if (tag.contains("lastStabUpdate")) {
            rift.setLastUpdate(tag.getLongOr("lastStabUpdate", 0L));
        }
        if (tag.contains("collapse")) {
            rift.setCollapsing(tag.getBooleanOr("collapse", false));
        }
        if (tag.contains("age")) {
            rift.setRiftAge(tag.getIntOr("age", 0));
        }
    }

    @Override
    public void messageFromServer(CompoundTag nbt) {
        float stored = nbt.getFloat("stability")
                .orElseGet(() -> (float) nbt.getIntOr("stability", 0));
        if (nbt.contains("stability")) {
            setRiftStability(stored);
        }
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public <T> T getCapability(@NotNull BlockCapability<T, Direction> cap, @Nullable Direction side) {
        if (cap == Capabilities.Item.BLOCK) {
            return rift.hasRift() ? (T) voidInventory : null;
        }
        if (cap == ArcaneresearchCapabilities.RIFT_JAR) {
            return (T) getRiftJar();
        }
        return null;
    }

    protected class VoidInventory implements ResourceHandler<ItemResource> {
        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            ItemStack stack = resource.toStack(amount);

            // The transfer API has no per-call simulate flag: a simulation is a
            // transaction that is never committed. A transactional insert is
            // therefore provisional until commit (and a null transaction runs
            // immediately), which is the closest faithful mapping of the old flag.
            boolean simulate = transaction != null;
            RiftJarVoidItemEvent event = new RiftJarVoidItemEvent(
                    stack, rift, level, worldPosition, simulate, transaction);
            RiftJarVoidItemEvent.BUS.post(event);
            if (!event.isCanceled()) {
                if (transaction != null) {
                    stabilityJournal.updateSnapshots(transaction);
                }
                setRiftStability(rift.getRiftStability() - amount * RiftJar.STABILITY_PER_ITEM);
                return amount;
            }
            return 0;
        }

        @Override
        public int size() {
            return 1;
        }

        @Override
        public ItemResource getResource(int index) {
            return ItemResource.EMPTY;
        }

        @Override
        public long getAmountAsLong(int index) {
            return 0;
        }

        @Override
        public long getCapacityAsLong(int index, ItemResource resource) {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            return true;
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
        }
    }

    /**
     * Makes the stability drained by voided items transactional: when the
     * insertion is aborted (a simulated probe), the stability is restored.
     */
    protected class StabilityJournal extends SnapshotJournal<Float> {
        @Override
        protected Float createSnapshot() {
            return rift.getRiftStability();
        }

        @Override
        protected void revertToSnapshot(Float snapshot) {
            long previousUpdate = rift.getLastUpdate();
            setRiftStability(snapshot);
            rift.setLastUpdate(previousUpdate);
        }
    }
}
