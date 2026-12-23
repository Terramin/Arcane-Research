package arcaneresearch.common.tiles.devices;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import arcaneresearch.api.capabilities.IRiftJar;
import arcaneresearch.api.capabilities.IRiftState;
import arcaneresearch.common.entities.EntityFluxRift;
import arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.common.lib.utils.EntityUtils;
import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.init.ModBlockEntities;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Logic for the Extradimensional Monitor. The server keeps the watched rift as
 * a UUID so it survives reloads, while clients resolve the current entity id
 * that is sent with the block entity update tag.
 */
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

    /**
     * Picks the nearest rift, or the next nearest if the current target is gone.
     */
    // TODO: also accept IDimensionalFracture targets once the project has a
    //  dimensional fracture entity; the original monitor can watch both.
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
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState state = getBlockState();
        level.sendBlockUpdated(worldPosition, state, state, 3);
        setChanged();
    }

    public int getComparatorOutput() {
        IRiftState state = getRiftState();
        if (state != null) {
            double ratio;
            if (mode) {
                ratio = ((double) state.getRiftStability() + 100.0) / 200.0;
            } else {
                ratio = Math.min((double) state.getRiftSize() / 200.0, 200.0);
            }
            return (int) (Math.floor(ratio * 14.0) + Math.signum(ratio));
        }
        return 0;
    }

    /**
     * The monitored state: the watched rift entity, or the rift stored in the
     * jar directly below. Both are read through {@link IRiftState}.
     */
    @Nullable
    public IRiftState getRiftState() {
        Entity entity = target.get();
        if (entity instanceof IRiftState state) {
            return state;
        }
        if (level != null) {
            net.minecraft.world.level.block.entity.BlockEntity below =
                    level.getBlockEntity(worldPosition.below());
            IRiftJar jar = below == null ? null
                    : below.getCapability(ArcaneresearchCapabilities.RIFT_JAR).orElse(null);
            if (jar != null && jar.hasRift()) {
                return jar;
            }
        }
        return null;
    }

    protected void loadTargetFromID() {
        if (level == null) {
            return;
        }
        if (!level.isClientSide) {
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
        mode = tag.getBoolean("mode");
        clientTargetID = tag.getInt("targetID");
        if (level != null && level.isClientSide) {
            if (clientTargetID != -1) {
                loadTargetFromID();
            } else {
                target.clear();
            }
        }
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (serverTargetID != null) {
            tag.putUUID("target", serverTargetID);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        serverTargetID = tag.hasUUID("target") ? tag.getUUID("target") : null;
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(
                worldPosition.getX() - 1, worldPosition.getY() - 1, worldPosition.getZ() - 1,
                worldPosition.getX() + 2, worldPosition.getY() + 3, worldPosition.getZ() + 2);
    }
}
