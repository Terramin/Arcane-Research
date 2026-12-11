package arcaneresearch.common.tiles.devices;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aura.AuraHelper;
import arcaneresearch.api.casters.IInteractWithCaster;
import arcaneresearch.api.capabilities.IRiftJar;
import arcaneresearch.api.util.FluxRiftReconstructor;
import arcaneresearch.common.entities.EntityFluxRift;
import arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.common.lib.network.PacketHandler;
import arcaneresearch.common.lib.network.fx.PacketFXBlockBamf;
import arcaneresearch.common.lib.network.fx.PacketFXVisDrain;
import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.init.ModBlockEntities;
import arcaneresearch.init.ModSounds;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Metaspatial Accumulator: slowly siphons a flux rift above it into the Rift in
 * a Jar below, draining vis and destabilising the rift in the process.
 */
public class TileRiftMoverInput extends TileArcaneresearch implements IInteractWithCaster {
    protected boolean operating;
    protected int oldSize;
    protected int oldSeed;
    protected float oldStability;
    @Nullable
    protected EntityFluxRift rift;
    @Nullable
    protected UUID loadedRiftUUID;
    protected int ticks = ThreadLocalRandom.current().nextInt(20);
    protected boolean loopPlaying;

    public TileRiftMoverInput(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileRiftMoverInput(BlockPos pos, BlockState state) {
        this(ModBlockEntities.RIFT_MOVER_INPUT.get(), pos, state);
    }

    public boolean isOperating() {
        return operating;
    }

    @Nullable
    public EntityFluxRift getRift() {
        return rift;
    }

    @Nullable
    public EntityFluxRift findRift() {
        if (level == null) {
            return null;
        }
        BlockPos min = worldPosition.offset(-1, 1, -1);
        BlockPos max = worldPosition.offset(1, 6, 1);
        List<EntityFluxRift> rifts = level.getEntitiesOfClass(EntityFluxRift.class,
                new AABB(min.getX(), min.getY(), min.getZ(),
                        max.getX() + 1.0, max.getY() + 1.0, max.getZ() + 1.0));
        if (rifts.isEmpty()) {
            return null;
        }
        rifts.sort(Comparator.comparingDouble(e -> e.blockPosition().distSqr(worldPosition)));
        Vec3 from = Vec3.atLowerCornerOf(worldPosition.above());
        for (EntityFluxRift maybe : rifts) {
            BlockHitResult hit = level.clip(new ClipContext(from, maybe.position(),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null));
            if (hit.getType() == HitResult.Type.MISS) {
                return maybe;
            }
        }
        return null;
    }

    @Override
    public boolean onCasterRightClick(Level level, ItemStack casterStack, Player player,
                                      BlockPos pos, Direction side, InteractionHand hand) {
        if (!level.isClientSide && !operating) {
            BlockEntity below = level.getBlockEntity(worldPosition.below());
            if (below != null) {
                IRiftJar jar = below.getCapability(ArcaneresearchCapabilities.RIFT_JAR).orElse(null);
                if (jar != null) {
                    rift = findRift();
                    if (rift != null && !rift.isRemoved() && rift.getRiftSize() > 0
                            && !rift.isCollapsing()) {
                        operating = true;
                        oldSize = rift.getRiftSize();
                        oldSeed = rift.getRiftSeed();
                        oldStability = rift.getRiftStability();
                        setChanged();
                        level.playSound(null, worldPosition, ModSounds.CRAFT_START.get(),
                                SoundSource.BLOCKS, 0.5f, 1.0f);
                        syncTile(true);
                    } else {
                        rift = null;
                    }
                }
            }
            return true;
        }
        return level.isClientSide && !operating;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide && operating && loadedRiftUUID != null) {
            EntityFluxRift check = findRift();
            if (check != null && check.getUUID().equals(loadedRiftUUID)) {
                rift = check;
            }
            loadedRiftUUID = null;
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileRiftMoverInput tile) {
        if (!tile.operating) {
            return;
        }
        if (tile.ticks++ % 10 != 0) {
            return;
        }
        BlockEntity below = level.getBlockEntity(pos.below());
        IRiftJar jar = below == null ? null
                : below.getCapability(ArcaneresearchCapabilities.RIFT_JAR).orElse(null);
        if (tile.rift == null || tile.rift.isRemoved() || tile.rift.getRiftSize() < 1
                || tile.rift.isCollapsing() || jar == null || jar.hasRift()) {
            tile.failOperation();
            return;
        }
        if (AuraHelper.drainVis(level, pos, 0.25f, false) >= 0.2499f) {
            tile.sendVisFx(true);
            tile.rift.setRiftSize(tile.rift.getRiftSize() - 1);
            tile.rift.setRiftStability(tile.rift.getRiftStability() - 0.5f);
            if (tile.rift.getRiftSize() == 0) {
                jar.setRift(new FluxRiftReconstructor(tile.oldSeed, tile.oldSize));
                tile.rift = null;
                tile.operating = false;
                tile.setChanged();
                level.playSound(null, pos, ModSounds.WAND.get(), SoundSource.BLOCKS, 0.5f, 1.0f);
                tile.syncTile(true);
            }
        } else {
            tile.sendVisFx(false);
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, TileRiftMoverInput tile) {
        if (!tile.operating || tile.rift == null) {
            tile.loopPlaying = false;
        } else if (!tile.loopPlaying) {
            tile.loopPlaying = true;
            arcaneresearch.client.sounds.RiftMoverSounds.play(
                    ModSounds.RIFT_MOVER_INPUT_LOOP.get(), pos,
                    () -> tile.operating && tile.rift != null && !tile.isRemoved());
        }
        if (tile.loadedRiftUUID != null) {
            EntityFluxRift found = tile.findRift();
            tile.rift = found != null && found.getUUID().equals(tile.loadedRiftUUID) ? found : null;
            if (tile.rift != null) {
                tile.loadedRiftUUID = null;
            }
        }
        if (tile.rift != null && !tile.rift.getPoints().isEmpty()
                && tile.ticks % (tile.rift.getRiftSize() < 11 ? 20
                : tile.rift.getRiftSize() < 30 ? 10 : 5) == 0) {
            List<Vec3> points = tile.rift.getPoints();
            Vec3 point = points.get(level.random.nextInt(points.size()));
            int color = Aspect.ELDRITCH.getColor();
            arcaneresearch.client.fx.FXDispatcher.INSTANCE.spark(point.x, point.y, point.z,
                    5.0f + level.random.nextFloat() * 7.5f,
                    ((color >> 16) & 0xFF) / 255.0f, ((color >> 8) & 0xFF) / 255.0f,
                    (color & 0xFF) / 255.0f, 1.0f);
        }
        tile.ticks++;
    }

    protected void failOperation() {
        if (level == null || level.isClientSide) {
            return;
        }
        if (rift == null || rift.isRemoved()) {
            AuraHelper.polluteAura(level, worldPosition, oldSize, true);
        } else {
            if (rift.isCollapsing()) {
                rift.setCollapsing(false);
            }
            rift.setRiftStability(-150.0f);
            level.playSound(null, rift.blockPosition(), ModSounds.WISP_DEAD.get(),
                    SoundSource.HOSTILE, 1.0f, 0.75f);
            if (level instanceof ServerLevel server) {
                PacketHandler.sendToAllTrackingChunk(
                        new PacketFXBlockBamf(rift.getX(), rift.getY(), rift.getZ(),
                                0x8844FF, false, true, null),
                        server, rift.blockPosition());
            }
            rift = null;
        }
        operating = false;
        setChanged();
        level.playSound(null, worldPosition, ModSounds.CRAFT_FAIL.get(),
                SoundSource.BLOCKS, 0.5f, 1.0f);
        syncTile(true);
    }

    protected void sendVisFx(boolean success) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        Vec3 target = rift != null ? rift.position() : Vec3.atCenterOf(worldPosition);
        PacketHandler.sendToAllTrackingChunk(new PacketFXVisDrain(
                worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                (int) target.x, (int) target.y, (int) target.z,
                success ? Aspect.ELDRITCH.getColor() : 0x404080), server, worldPosition);
    }

    @Override
    public void setRemoved() {
        if (level != null && !level.isClientSide && operating) {
            failOperation();
        }
        super.setRemoved();
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
        tag.putBoolean("operating", operating);
        UUID riftId = rift != null ? rift.getUUID() : loadedRiftUUID;
        if (operating && riftId != null) {
            tag.putUUID("rift", riftId);
        }
        tag.putInt("size", oldSize);
        tag.putInt("seed", oldSeed);
        tag.putFloat("stab", oldStability);
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        operating = tag.getBoolean("operating");
        if (operating && tag.hasUUID("rift")) {
            loadedRiftUUID = tag.getUUID("rift");
        }
        oldSize = tag.getInt("size");
        oldSeed = tag.getInt("seed");
        oldStability = tag.getFloat("stab");
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition.offset(-1, -1, -1), worldPosition.offset(2, 7, 2));
    }
}
