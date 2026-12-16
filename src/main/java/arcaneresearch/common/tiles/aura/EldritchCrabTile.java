package arcaneresearch.common.tiles.aura;
import arcaneresearch.common.lib.utils.WholeTagCodec;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import arcaneresearch.common.entities.monster.EntityEldritchCrab;
import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.init.ModEntities;
import arcaneresearch.init.ModSounds;
import net.neoforged.api.distmarker.Dist;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class EldritchCrabTile extends TileArcaneresearch {
    private static final double SPAWN_BOX_RADIUS = 32.0D;
    private static final double ACTIVATION_RADIUS = 16.0D;
    private static final double ACTIVATION_RADIUS_SQ = ACTIVATION_RADIUS * ACTIVATION_RADIUS;

    public int count = 150;

    private int ticks = 0;
    private byte facing = 0;
    private int venting = 0;

    private AABB spawnBox;
    private AABB activationBox;
    private AABB renderBox;

    public EldritchCrabTile(BlockEntityType<?> tileType, BlockPos pos, BlockState state) {
        super(tileType, pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, EldritchCrabTile tile) {
        tile.serverTick();
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, EldritchCrabTile tile) {
        tile.clientTick();
    }

    public void onVentEvent() {
        this.venting = 20;
    }

    protected void serverTick() {
        Level level = getLevel();
        if (level == null || level.isClientSide()) return;
        if (level.getDifficulty() == Difficulty.PEACEFUL) return;

        if (this.ticks == 0) {
            this.ticks = level.getRandom().nextInt(500);
        }

        this.ticks++;
        this.count--;

        if (this.count < 0) {
            this.count = 50 + level.getRandom().nextInt(50);
            return;
        }

        if (this.count == 15 && isActivated() && !maxEntitiesReached()) {
            level.blockEvent(this.worldPosition, getBlockState().getBlock(), 1, 0);
            level.playSound(null,
                    this.worldPosition.getX() + 0.5D,
                    this.worldPosition.getY() + 0.5D,
                    this.worldPosition.getZ() + 0.5D,
                    net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH,
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.5F, 1.0F);
        }

        if (this.count <= 0 && isActivated() && !maxEntitiesReached()) {
            this.count = 150 + level.getRandom().nextInt(100);
            spawnCrab();
            level.playSound(null,
                    this.worldPosition.getX() + 0.5D,
                    this.worldPosition.getY() + 0.5D,
                    this.worldPosition.getZ() + 0.5D,
                    ModSounds.GORE.get(),
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.5F, 1.0F);
        }
    }

    private boolean maxEntitiesReached() {
        Level level = getLevel();
        if (level == null) return true;

        List<EntityEldritchCrab> crabs = level.getEntitiesOfClass(EntityEldritchCrab.class, spawnBox());
        return crabs.size() > 5;
    }

    public boolean isActivated() {
        Level level = getLevel();
        if (level == null) return false;

        double cx = this.worldPosition.getX() + 0.5D;
        double cy = this.worldPosition.getY() + 0.5D;
        double cz = this.worldPosition.getZ() + 0.5D;

        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, activationBox())) {
            if (player.distanceToSqr(cx, cy, cz) < ACTIVATION_RADIUS_SQ) {
                return true;
            }
        }

        return false;
    }

    private void spawnCrab() {
        Level level = getLevel();
        if (!(level instanceof ServerLevel server)) return;

        Direction dir = getDirection();
        EntityEldritchCrab crab = new EntityEldritchCrab(ModEntities.ELDRITCH_CRAB.get(), server);

        int x = this.worldPosition.getX() + dir.getStepX();
        int y = this.worldPosition.getY() + dir.getStepY();
        int z = this.worldPosition.getZ() + dir.getStepZ();

        crab.snapTo(x + 0.5D, y + 0.5D, z + 0.5D, 0.0F, 0.0F);

        try {
            crab.setHelm(false);
        } catch (Exception ignored) {
        }

        crab.setDeltaMovement(dir.getStepX() * 0.2F, dir.getStepY() * 0.2F, dir.getStepZ() * 0.2F);
        crab.finalizeSpawn(server, server.getCurrentDifficultyAt(new BlockPos(x, y, z)),
                EntitySpawnReason.EVENT, null);
        server.addFreshEntity(crab);
    }

    protected void clientTick() {
        Level level = getLevel();
        if (level == null || !level.isClientSide()) return;

        if (this.venting > 0) {
            this.venting--;
            for (int a = 0; a < 3; a++) {
                drawVent();
            }
        } else if (level.getRandom().nextInt(20) == 0) {
            drawVent();
        }
    }

    protected void drawVent() {
        Level level = getLevel();
        if (level == null) return;

        Direction dir = getDirection();

        float fx = 0.15F - level.getRandom().nextFloat() * 0.3F;
        float fz = 0.15F - level.getRandom().nextFloat() * 0.3F;
        float fy = 0.15F - level.getRandom().nextFloat() * 0.3F;
        float fx2 = 0.1F - level.getRandom().nextFloat() * 0.2F;
        float fz2 = 0.1F - level.getRandom().nextFloat() * 0.2F;
        float fy2 = 0.1F - level.getRandom().nextFloat() * 0.2F;

        arcaneresearch.client.fx.FXDispatcher.INSTANCE.drawVentParticles(
                this.worldPosition.getX() + 0.5F + fx + dir.getStepX() / 2.1F,
                this.worldPosition.getY() + 0.5F + fy + dir.getStepY() / 2.1F,
                this.worldPosition.getZ() + 0.5F + fz + dir.getStepZ() / 2.1F,
                dir.getStepX() / 3.0F + fx2,
                dir.getStepY() / 3.0F + fy2,
                dir.getStepZ() / 3.0F + fz2,
                10061994, 2.0F);
    }

    private Direction getDirection() {

        int f = this.facing & 7;
        if (f >= 0 && f < Direction.values().length) {
            return Direction.values()[f];
        }
        return Direction.DOWN;
    }

    private AABB spawnBox() {
        if (spawnBox == null) {
            spawnBox = new AABB(this.worldPosition).inflate(SPAWN_BOX_RADIUS);
        }

        return spawnBox;
    }

    private AABB activationBox() {
        if (activationBox == null) {
            activationBox = new AABB(this.worldPosition).inflate(ACTIVATION_RADIUS);
        }

        return activationBox;
    }

    public byte getFacing() {
        return this.facing;
    }

    public void setFacing(byte facing) {
        this.facing = facing;
        setChanged();
    }

    public void setFacing(Direction facing) {
        if (facing == null) facing = Direction.DOWN;
        this.facing = (byte) facing.ordinal();
        setChanged();
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
        tag.putByte("facing", this.facing);
        tag.putInt("crabCount", this.count);
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        this.facing = (byte) (tag.getByteOr("facing", (byte)0) & 7);
        this.count = tag.getIntOr("crabCount", 0);
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        CompoundTag tag = new CompoundTag();
        portSaveExtra(tag);
        output.store(WholeTagCodec.MAP_CODEC, tag);
    }

    private void portSaveExtra(CompoundTag tag) {
        tag.putByte("facing", this.facing);
        tag.putInt("crabCount", this.count);
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        input.read(WholeTagCodec.MAP_CODEC).ifPresent(this::portLoadExtra);
    }

    private void portLoadExtra(CompoundTag tag) {
        this.facing = tag.contains("facing") ? (byte) (tag.getByteOr("facing", (byte)0) & 7) : 0;
        this.count = tag.contains("crabCount") ? tag.getIntOr("crabCount", 0) : 150;
    }

        public AABB getRenderBoundingBox() {
        if (renderBox == null) {
            renderBox = AABB.encapsulatingFullBlocks(
                    this.worldPosition.offset(-1, -1, -1),
                    this.worldPosition.offset(2, 2, 2)
            );
        }

        return renderBox;
    }
}