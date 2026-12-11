package arcaneresearch.common.tiles.devices;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
import arcaneresearch.common.blocks.essentia.BlockRiftJar;
import arcaneresearch.common.config.ModConfig;
import arcaneresearch.common.entities.EntityFluxRift;
import arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.common.lib.network.PacketHandler;
import arcaneresearch.common.lib.network.fx.PacketFXVisDrain;
import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.init.ModBlockEntities;
import arcaneresearch.init.ModSounds;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Metaspatial Extruder: takes the rift stored in the Rift in a Jar below and
 * projects it back into the world above, growing it to its stored size while
 * draining vis.
 */
public class TileRiftMoverOutput extends TileArcaneresearch implements IInteractWithCaster {
    protected boolean operating;
    @Nullable
    protected EntityFluxRift rift;
    protected int targetSize;
    protected int lastSize;
    @Nullable
    protected UUID loadedRiftUUID;
    protected int ticks = ThreadLocalRandom.current().nextInt(20);
    protected boolean loopPlaying;

    public TileRiftMoverOutput(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileRiftMoverOutput(BlockPos pos, BlockState state) {
        this(ModBlockEntities.RIFT_MOVER_OUTPUT.get(), pos, state);
    }

    public boolean isOperating() {
        return operating;
    }

    @Nullable
    public EntityFluxRift getRift() {
        return rift;
    }

    @Nullable
    public Vec3 findRiftPos() {
        if (level == null) {
            return null;
        }
        Vec3 from = Vec3.atLowerCornerOf(worldPosition.above());
        for (int offset = 5; offset > 0; offset--) {
            Vec3 test = Vec3.atLowerCornerOf(worldPosition.above(offset));
            BlockHitResult hit = level.clip(new ClipContext(from, test,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null));
            if (hit.getType() == HitResult.Type.MISS) {
                return test.add(0.5, 0.5, 0.5);
            }
        }
        return null;
    }

    @Nullable
    public Vec3 findLocalRiftPos() {
        Vec3 pos = findRiftPos();
        return pos != null ? pos.subtract(Vec3.atLowerCornerOf(worldPosition)) : null;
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
        rifts.sort(java.util.Comparator.comparingDouble(
                e -> e.blockPosition().distSqr(worldPosition)));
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
        if (!level.isClientSide && !operating && !ModConfig.wussMode) {
            BlockEntity below = level.getBlockEntity(worldPosition.below());
            IRiftJar jar = below == null ? null
                    : below.getCapability(ArcaneresearchCapabilities.RIFT_JAR).orElse(null);
            if (jar != null && jar.hasRift()) {
                Vec3 riftPos = findRiftPos();
                if (riftPos != null) {
                    List<EntityFluxRift> rifts = level.getEntitiesOfClass(EntityFluxRift.class,
                            new AABB(riftPos, riftPos).inflate(32.0));
                    if (rifts.isEmpty()) {
                        rift = new EntityFluxRift(level);
                        Direction facing = below.getBlockState().hasProperty(BlockRiftJar.FACING)
                                ? below.getBlockState().getValue(BlockRiftJar.FACING) : Direction.SOUTH;
                        rift.moveTo(riftPos.x, riftPos.y, riftPos.z, facing.toYRot(), 0.0f);
                        if (level.addFreshEntity(rift)) {
                            rift.setRiftSize(1);
                            rift.setRiftSeed(jar.getRift().getRiftSeed());
                            operating = true;
                            targetSize = jar.getRift().getRiftSize();
                            lastSize = 1;
                            setChanged();
                            level.playSound(null, worldPosition, ModSounds.CRAFT_START.get(),
                                    SoundSource.BLOCKS, 0.5f, 1.0f);
                            syncTile(true);
                        } else {
                            rift = null;
                            AuraHelper.polluteAura(level, worldPosition,
                                    jar.getRift().getRiftSize(), true);
                            level.playSound(null, worldPosition, ModSounds.CRAFT_FAIL.get(),
                                    SoundSource.BLOCKS, 0.5f, 1.0f);
                        }
                        // Faithful to the original: the jar is emptied even when
                        // a nearby rift prevented the projection.
                        jar.setRift(new FluxRiftReconstructor(0, 0));
                    } else {
                        player.displayClientMessage(Component
                                .translatable("message.arcaneresearch.rift_too_close")
                                .withStyle(ChatFormatting.DARK_PURPLE), true);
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

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileRiftMoverOutput tile) {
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
                || tile.rift.isCollapsing() || tile.rift.getRiftSize() < tile.lastSize || jar == null) {
            if (tile.rift != null) {
                if (tile.rift.isCollapsing()) {
                    tile.rift.setCollapsing(false);
                }
                tile.rift.setRiftSize(0);
            }
            AuraHelper.polluteAura(level, pos, tile.targetSize, true);
            tile.operating = false;
            tile.setChanged();
            level.playSound(null, pos, ModSounds.CRAFT_FAIL.get(), SoundSource.BLOCKS, 0.5f, 1.0f);
            tile.syncTile(true);
            return;
        }
        if (AuraHelper.drainVis(level, pos, 0.25f, false) >= 0.2499f) {
            tile.sendVisFx(true);
            tile.rift.setRiftSize(tile.rift.getRiftSize() + 1);
            tile.lastSize = tile.rift.getRiftSize();
            if (tile.rift.getRiftSize() >= tile.targetSize) {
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

    public static void clientTick(Level level, BlockPos pos, BlockState state, TileRiftMoverOutput tile) {
        if (!tile.operating || tile.rift == null) {
            tile.loopPlaying = false;
        } else if (!tile.loopPlaying) {
            tile.loopPlaying = true;
            arcaneresearch.client.sounds.RiftMoverSounds.play(
                    ModSounds.RIFT_MOVER_OUTPUT_LOOP.get(), pos,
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
                && tile.ticks % (tile.rift.getRiftSize() < tile.targetSize / 3 ? 5
                : tile.rift.getRiftSize() < tile.targetSize / 1.5 ? 10 : 20) == 0) {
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
            if (rift != null) {
                if (rift.isCollapsing()) {
                    rift.setCollapsing(false);
                }
                rift.setRiftSize(0);
            }
            AuraHelper.polluteAura(level, worldPosition, targetSize, true);
            operating = false;
            level.playSound(null, worldPosition, ModSounds.CRAFT_FAIL.get(),
                    SoundSource.BLOCKS, 0.5f, 1.0f);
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
        tag.putInt("size", targetSize);
        tag.putInt("lastSize", lastSize);
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        operating = tag.getBoolean("operating");
        if (operating && tag.hasUUID("rift")) {
            loadedRiftUUID = tag.getUUID("rift");
        }
        targetSize = tag.getInt("size");
        lastSize = tag.getInt("lastSize");
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition.offset(-1, -1, -1), worldPosition.offset(2, 7, 2));
    }
}
