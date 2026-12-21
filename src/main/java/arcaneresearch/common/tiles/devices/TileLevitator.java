package arcaneresearch.common.tiles.devices;

import arcaneresearch.api.aura.AuraHelper;
import arcaneresearch.client.fx.FXDispatcher;
import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;

public class TileLevitator extends TileArcaneresearch {

    private static final int[] RANGES = {4, 8, 16, 32};

    private int rangeIndex = 1;
    private int rangeActual = 0;
    private int counter = 0;
    private int vis = 0;

    public TileLevitator(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileLevitator(BlockPos pos, BlockState state) {
        this(ModBlockEntities.LEVITATOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileLevitator tile) {
        tile.tick();
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, TileLevitator tile) {
        tile.tick();
    }

    private void tick() {
        Direction facing = getFacing();
        int maxRange = RANGES[rangeIndex];
        if (rangeActual > maxRange) {
            rangeActual = 0;
        }
        int p = counter % maxRange;
        BlockPos checkPos = worldPosition.relative(facing, 1 + p);
        assert level != null;
        if (level.getBlockState(checkPos).isSolidRender(level, checkPos)) {
            if (1 + p < rangeActual) {
                rangeActual = 1 + p;
            }
            counter = -1;
        } else if (1 + p > rangeActual) {
            rangeActual = 1 + p;
        }
        counter++;

        boolean client = level.isClientSide;

        if (!client && vis < 10) {
            float drained = AuraHelper.drainVis(level, worldPosition, 1.0f, false);
            vis += (int) (drained * 1200.0f);
            markDirtyAndSync();
        }

        if (rangeActual <= 0 || vis <= 0 || !isEnabled()) {
            return;
        }

        AABB box = createSelectionBox(facing);
        List<Entity> targets = level.getEntitiesOfClass(Entity.class, box,
                e -> e instanceof ItemEntity || e instanceof AbstractHorse || e instanceof LivingEntity || e.isPushable());
        int cost = getCost();
        boolean lifted = false;

        for (int i = 0, n = targets.size(); i < n; i++) {
            Entity entity = targets.get(i);
            lifted = true;
            if (client) {
                drawFXAt(entity);
                drawFX(facing, 0.6);
            }
            if (entity.isShiftKeyDown() && facing == Direction.UP) {
                if (entity.getDeltaMovement().y < 0) {
                    entity.setDeltaMovement(
                            entity.getDeltaMovement().x,
                            entity.getDeltaMovement().y * 0.9,
                            entity.getDeltaMovement().z);
                    entity.hurtMarked = true;
                }
            } else {
                double mx = entity.getDeltaMovement().x + 0.1 * facing.getStepX();
                double my = entity.getDeltaMovement().y + 0.1 * facing.getStepY();
                double mz = entity.getDeltaMovement().z + 0.1 * facing.getStepZ();
                if (facing.getAxis() != Direction.Axis.Y && !entity.onGround()) {
                    if (entity.getDeltaMovement().y < 0) {
                        my = entity.getDeltaMovement().y * 0.9;
                    }
                    my += 0.08;
                }
                mx = clamp(mx);
                my = clamp(my);
                mz = clamp(mz);
                entity.setDeltaMovement(mx, my, mz);
                entity.hurtMarked = true;
            }
            entity.fallDistance = 0;
            vis -= cost;
            if (vis <= 0) {
                break;
            }
        }

        if (client) {
            drawFX(facing, 0.1);
        }
        if (lifted && !client && counter % 20 == 0) {
            setChanged();
        }
    }

    private AABB createSelectionBox(Direction facing) {
        int ox = facing.getStepX();
        int oy = facing.getStepY();
        int oz = facing.getStepZ();
        return new AABB(
                worldPosition.getX() - (ox < 0 ? rangeActual : 0),
                worldPosition.getY() - (oy < 0 ? rangeActual : 0),
                worldPosition.getZ() - (oz < 0 ? rangeActual : 0),
                worldPosition.getX() + 1 + (ox > 0 ? rangeActual : 0),
                worldPosition.getY() + 1 + (oy > 0 ? rangeActual : 0),
                worldPosition.getZ() + 1 + (oz > 0 ? rangeActual : 0));
    }

    @OnlyIn(Dist.CLIENT)
    private void drawFX(Direction facing, double chance) {
        assert level != null;
        if (level.isClientSide && level.random.nextFloat() < chance) {
            float x = worldPosition.getX() + 0.25f + level.random.nextFloat() * 0.5f;
            float y = worldPosition.getY() + 0.25f + level.random.nextFloat() * 0.5f;
            float z = worldPosition.getZ() + 0.25f + level.random.nextFloat() * 0.5f;
            FXDispatcher.INSTANCE.drawLevitatorParticles(x, y, z,
                    facing.getStepX() / 50.0,
                    facing.getStepY() / 50.0,
                    facing.getStepZ() / 50.0);
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void drawFXAt(Entity entity) {
        assert level != null;
        if (level.isClientSide && level.random.nextFloat() < 0.1f) {
            float x = (float) (entity.getX() + (level.random.nextFloat() - level.random.nextFloat()) * entity.getBbWidth());
            float y = (float) (entity.getY() + level.random.nextFloat() * entity.getBbHeight());
            float z = (float) (entity.getZ() + (level.random.nextFloat() - level.random.nextFloat()) * entity.getBbWidth());
            FXDispatcher.INSTANCE.drawLevitatorParticles(x, y, z,
                    (level.random.nextFloat() - level.random.nextFloat()) * 0.01,
                    (level.random.nextFloat() - level.random.nextFloat()) * 0.01,
                    (level.random.nextFloat() - level.random.nextFloat()) * 0.01);
        }
    }

    private double clamp(double value) {
        return Math.max(-0.35, Math.min(0.35, value));
    }

    public int getCost() {
        return RANGES[rangeIndex] * 2;
    }

    public int getRange() {
        return RANGES[rangeIndex];
    }

    public void increaseRange(Player player) {
        rangeActual = 0;
        if (level == null || level.isClientSide) return;
        rangeIndex++;
        if (rangeIndex >= RANGES.length) {
            rangeIndex = 0;
        }
        markDirtyAndSync();
        if (player != null) {
            player.displayClientMessage(
                    Component.translatable("arcaneresearch.levitator", RANGES[rangeIndex], getCost()),
                    true);
        }
    }

    private Direction getFacing() {
        BlockState state = getBlockState();
        if (state.hasProperty(BlockStateProperties.FACING)) {
            return state.getValue(BlockStateProperties.FACING);
        }
        return Direction.UP;
    }

    private boolean isEnabled() {
        if (level == null) return true;
        BlockState state = getBlockState();
        if (state.hasProperty(arcaneresearch.common.blocks.devices.BlockLevitator.ENABLED)) {
            return state.getValue(arcaneresearch.common.blocks.devices.BlockLevitator.ENABLED);
        }
        return level.hasNeighborSignal(worldPosition);
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
        tag.putByte("range", (byte) rangeIndex);
        tag.putInt("vis", vis);
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        rangeIndex = tag.getByte("range");
        if (rangeIndex < 0 || rangeIndex >= RANGES.length) {
            rangeIndex = 1;
        }
        vis = tag.getInt("vis");
    }
}