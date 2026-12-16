package arcaneresearch.common.tiles.devices;
import arcaneresearch.common.lib.utils.WholeTagCodec;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import net.minecraft.world.phys.AABB;
import arcaneresearch.common.entities.EntityFluxRift;
import arcaneresearch.common.lib.utils.EntityUtils;
import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.init.ModBlockEntities;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;






public class TileRiftMonitor extends TileArcaneresearch {
    protected int lastResult = -1;
    protected WeakReference<Entity> target = new WeakReference<>(null);
    protected int clientTargetID = -1;
    protected int ticks = ThreadLocalRandom.current().nextInt(20);
    protected boolean mode;
    @Nullable
    protected UUID serverTargetID;

    public TileRiftMonitor(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileRiftMonitor(BlockPos pos, BlockState state) {
        this(ModBlockEntities.RIFT_MONITOR.get(), pos, state);
    }

    @Nullable
    public Entity getTarget() {
        return target.get();
    }

    public boolean getMode() {
        return mode;
    }

    public void cycleMode() {
        if (level == null) {
            return;
        }
        mode = !mode;
        syncMonitor();
    }

    public void setMode(boolean newMode) {
        if (level == null) {
            return;
        }
        mode = newMode;
        syncMonitor();
    }






    public void cycleTarget() {
        if (level == null) {
            return;
        }
        List<EntityFluxRift> entities = EntityUtils.getEntitiesInRange(
                level, worldPosition, 12.0, EntityFluxRift.class);
        if (entities.isEmpty()) {
            return;
        }
        entities.sort(Comparator.comparingDouble(e -> e.distanceToSqr(
                worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5)));
        Entity first = entities.get(0);
        Entity current = target.get();
        if (current == null || current.isRemoved()) {
            setTarget(first);
            return;
        }
        boolean found = false;
        for (Entity entity : entities) {
            if (entity.equals(current)) {
                found = true;
                break;
            }
        }
        if (!found) {
            setTarget(first);
        }
    }

    protected void setTarget(Entity entity) {
        target = new WeakReference<>(entity);
        serverTargetID = entity.getUUID();
        syncMonitor();
    }

    protected void syncMonitor() {
        if (level == null || level.isClientSide()) {
            return;
        }
        BlockState state = getBlockState();
        level.sendBlockUpdated(worldPosition, state, state, 3);
        setChanged();
    }

    public int getComparatorOutput() {
        Entity entity = target.get();
        if (entity instanceof EntityFluxRift rift) {
            double ratio;
            if (mode) {
                ratio = ((double) rift.getRiftStability() + 100.0) / 200.0;
            } else {
                ratio = Math.min((double) rift.getRiftSize() / 200.0, 200.0);
            }
            return (int) (Math.floor(ratio * 14.0) + Math.signum(ratio));
        }
        return 0;
    }

    protected void loadTargetFromID() {
        if (level == null) {
            return;
        }
        if (!level.isClientSide()) {
            if (serverTargetID == null || !(level instanceof ServerLevel serverLevel)) {
                return;
            }
            Entity entity = serverLevel.getEntity(serverTargetID);
            if (entity != null) {
                target = new WeakReference<>(entity);
                syncMonitor();
            }
        } else if (clientTargetID != -1) {
            Entity entity = level.getEntity(clientTargetID);
            if (entity != null) {
                target = new WeakReference<>(entity);
                clientTargetID = -1;
            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileRiftMonitor tile) {
        tile.ticks++;
        if (tile.ticks % 20 == 0
                && (tile.target.get() == null || tile.target.get().isRemoved())) {
            if (tile.serverTargetID != null) {
                tile.loadTargetFromID();
            }
            if (tile.target.get() == null || tile.target.get().isRemoved()) {
                tile.cycleTarget();
            }
        }
        Entity entity = tile.target.get();
        if (entity != null) {
            if (entity.isRemoved()) {
                tile.target.clear();
                tile.syncMonitor();
            }
            int result = tile.getComparatorOutput();
            if (result != tile.lastResult) {
                level.updateNeighbourForOutputSignal(pos, state.getBlock());
                tile.lastResult = result;
            }
        } else if (tile.lastResult != 0) {
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
            tile.lastResult = 0;
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, TileRiftMonitor tile) {
        if (tile.clientTargetID != -1) {
            tile.loadTargetFromID();
        }
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
        tag.putBoolean("mode", mode);
        Entity entity = target.get();
        tag.putInt("targetID", entity != null ? entity.getId() : -1);
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        mode = tag.getBooleanOr("mode", false);
        clientTargetID = tag.getIntOr("targetID", 0);
        if (level != null && level.isClientSide()) {
            if (clientTargetID != -1) {
                loadTargetFromID();
            } else {
                target.clear();
            }
        }
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        CompoundTag tag = new CompoundTag();
        portSaveExtra(tag);
        output.store(WholeTagCodec.MAP_CODEC, tag);
    }

    private void portSaveExtra(CompoundTag tag) {
        if (serverTargetID != null) {
            tag.putString("target", serverTargetID.toString());
        }
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        input.read(WholeTagCodec.MAP_CODEC).ifPresent(this::portLoadExtra);
    }

    private void portLoadExtra(CompoundTag tag) {
        serverTargetID = tag.getString("target").map(UUID::fromString).orElse(null);
    }

        public AABB getRenderBoundingBox() {
        return new AABB(
                worldPosition.getX() - 1, worldPosition.getY() - 1, worldPosition.getZ() - 1,
                worldPosition.getX() + 2, worldPosition.getY() + 3, worldPosition.getZ() + 2);
    }
}
