package arcaneresearch.common.tiles.misc;
import arcaneresearch.common.lib.utils.WholeTagCodec;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;

import arcaneresearch.client.fx.FXDispatcher;
import arcaneresearch.common.lib.utils.BlockUtils;
import arcaneresearch.init.ModBlockEntities;
import arcaneresearch.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import org.jetbrains.annotations.NotNull;

public class TileHole extends TileMemory {

    public short countdown = 0;
    public short countdownMax = 120;
    public byte depth = 0;
    public Direction direction = null;

    public TileHole(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HOLE.get(), pos, state);
    }

    public TileHole(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileHole tile) {
        if (tile.countdown == 0 && tile.depth > 1 && tile.direction != null) {
            tile.propagateHole(level);
        }
        tile.countdown++;
        if (tile.countdown % 20 == 0) {
            tile.setChanged();
        }
        if (tile.countdown >= tile.countdownMax) {
            tile.restoreBlock(level);
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, TileHole tile) {
        for (int a = 0; a < 2; ++a) {
            tile.spawnParticles(level);
        }
    }

    public void configure(BlockState originalBlock, short maxTicks, byte depth, Direction direction) {
        setOldBlock(originalBlock);
        this.countdownMax = maxTicks;
        this.depth = depth;
        this.direction = direction;
        this.countdown = 0;
    }

    private void propagateHole(Level level) {
        Direction dir = this.direction;
        if (dir == null) {
            return;
        }
        Direction.Axis axis = dir.getAxis();
        for (int a = 0; a < 9; a++) {
            if (a / 3 == 1 && a % 3 == 1) {
                continue;
            }
            BlockPos offsetPos;
            switch (axis) {
                case Y -> offsetPos = worldPosition.offset(-1 + a / 3, 0, -1 + a % 3);
                case Z -> offsetPos = worldPosition.offset(-1 + a / 3, -1 + a % 3, 0);
                case X -> offsetPos = worldPosition.offset(0, -1 + a / 3, -1 + a % 3);
                default -> offsetPos = worldPosition;
            }
            createHoleAt(level, offsetPos, (byte) 1, countdownMax, null);
        }
        BlockPos nextPos = worldPosition.relative(dir.getOpposite());
        if (!createHoleAt(level, nextPos, (byte) (depth - 1), countdownMax, dir)) {
            depth = 0;
        }
    }

    private boolean createHoleAt(Level level, BlockPos pos, byte depth, short maxTicks, Direction dir) {
        if (level.getBlockEntity(pos) != null) {
            return false;
        }
        BlockState targetState = level.getBlockState(pos);
        Block holeBlock = ModBlocks.HOLE.get();
        if (BlockUtils.isPortableHoleBlackListed(targetState)
                || targetState.is(Blocks.BEDROCK)
                || targetState.is(holeBlock)) {
            return false;
        }
        if (!(targetState.isAir() || !targetState.canBeReplaced())) {
            return false;
        }
        if (!targetState.getFluidState().isEmpty()) {
            return false;
        }
        if (targetState.getDestroySpeed(level, pos) == -1.0f) {
            return false;
        }
        level.setBlock(pos, holeBlock.defaultBlockState(), 3);
        if (level.getBlockEntity(pos) instanceof TileHole holeTile) {
            holeTile.configure(targetState, maxTicks, depth, dir);
            return true;
        }
        level.setBlock(pos, targetState, 3);
        return false;
    }

    private void restoreBlock(Level level) {
        level.setBlock(worldPosition, oldBlock, 3);
        if (tileEntityCompound != null) {
            BlockEntity be = level.getBlockEntity(worldPosition);
            if (be != null) {
                be.loadWithComponents(net.minecraft.world.level.storage.TagValueInput.create(
                        net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), tileEntityCompound));
                be.setChanged();
            }
        }
    }

    private void spawnParticles(Level level) {
        Block holeBlock = ModBlocks.HOLE.get();
        for (Direction d1 : Direction.values()) {
            BlockPos posD1 = worldPosition.relative(d1);
            BlockState b1 = level.getBlockState(posD1);
            if (b1.is(holeBlock) || b1.isSolidRender()) {
                continue;
            }
            for (Direction d2 : Direction.values()) {
                if (d1.getAxis() == d2.getAxis()) {
                    continue;
                }
                BlockPos posD2 = worldPosition.relative(d2);
                BlockState bD2 = level.getBlockState(posD2);
                boolean solid = bD2.isSolidRender();
                if (!solid) {
                    BlockPos posD1D2 = posD1.relative(d2);
                    solid = level.getBlockState(posD1D2).isSolidRender();
                }
                if (!solid) {
                    continue;
                }
                float sx = 0.5f * d1.getStepX();
                float sy = 0.5f * d1.getStepY();
                float sz = 0.5f * d1.getStepZ();
                if (sx == 0.0f) sx = 0.5f * d2.getStepX();
                if (sy == 0.0f) sy = 0.5f * d2.getStepY();
                if (sz == 0.0f) sz = 0.5f * d2.getStepZ();
                if (sx == 0.0f) sx = level.getRandom().nextFloat(); else sx += 0.5f;
                if (sy == 0.0f) sy = level.getRandom().nextFloat(); else sy += 0.5f;
                if (sz == 0.0f) sz = level.getRandom().nextFloat(); else sz += 0.5f;
                FXDispatcher.INSTANCE.sparkle(
                        worldPosition.getX() + sx,
                        worldPosition.getY() + sy,
                        worldPosition.getZ() + sz,
                        0.25f, 0.25f, 1.0f);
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
        tag.putShort("countdown", countdown);
        tag.putShort("countdownMax", countdownMax);
        tag.putByte("depth", depth);
        tag.putByte("direction", direction == null ? (byte) -1 : (byte) direction.ordinal());
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        input.read(WholeTagCodec.MAP_CODEC).ifPresent(this::portLoadExtra);
    }

    private void portLoadExtra(CompoundTag tag) {
        countdown = tag.getShortOr("countdown", (short)0);
        countdownMax = tag.getShortOr("countdownMax", (short)0);
        depth = tag.getByteOr("depth", (byte)0);
        byte dirByte = tag.getByteOr("direction", (byte)0);
        Direction[] dirs = Direction.values();
        direction = dirByte >= 0 && dirByte < dirs.length ? dirs[dirByte] : null;
    }
}