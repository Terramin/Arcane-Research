package arcaneresearch.common.tiles.essentia;
import arcaneresearch.common.lib.utils.WholeTagCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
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
    protected int stability;
    protected long lastStabilityUpdate;

    /**
     * Extra state lives in its own child so loading does not have to copy the
     * whole block-entity tag; legacy flat saves are still accepted.
     */
    private static final MapCodec<CompoundTag> EXTRA_CODEC =
            WholeTagCodec.child("RiftJar", "stability", "lastStabUpdate");

    public TileRiftJar(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileRiftJar(BlockPos pos, BlockState state) {
        this(ModBlockEntities.RIFT_JAR.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TileRiftJar tile) {
        if (level.getGameTime() - tile.lastStabilityUpdate >= 100L) {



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
        if (!level.isClientSide()) {
            CompoundTag tag = new CompoundTag();
            tag.putInt("stability", stability);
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

    public int getStability() {
        return stability;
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
        CompoundTag stackTag = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        if (stackTag.getInt("seed").isPresent()) {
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
        if (level != null && !level.isClientSide()) {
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
        tag.putInt("stability", stability);
        tag.putLong("lastStabUpdate", lastStabilityUpdate);
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        input.read(EXTRA_CODEC).ifPresent(this::portLoadExtra);
    }

    private void portLoadExtra(CompoundTag tag) {
        if (tag.contains("stability")) {
            stability = tag.getIntOr("stability", 0);
        }
        if (tag.contains("lastStabUpdate")) {
            lastStabilityUpdate = tag.getLongOr("lastStabUpdate", 0L);
        }
    }

    @Override
    public void messageFromServer(CompoundTag nbt) {
        if (nbt.contains("stability")) {
            setRiftStability(nbt.getIntOr("stability", 0));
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
                setRiftStability(Math.max(stability - amount * 3, -200));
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
    protected class StabilityJournal extends SnapshotJournal<Integer> {
        @Override
        protected Integer createSnapshot() {
            return stability;
        }

        @Override
        protected void revertToSnapshot(Integer snapshot) {
            long previousUpdate = lastStabilityUpdate;
            setRiftStability(snapshot);
            lastStabilityUpdate = previousUpdate;
        }
    }
}
