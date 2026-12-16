package arcaneresearch.common.blocks.world.ore;
import net.minecraft.core.registries.Registries;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;




public abstract class BlockCrystalBase extends Block {
    public static final IntegerProperty SIZE = IntegerProperty.create("size", 0, 3);
    public static final TagKey<Block> NO_CRYSTAL_SUPPORT = TagKey.create(
            net.minecraft.core.registries.Registries.BLOCK,
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "no_crystal_support"));

    private static final VoxelShape SHAPE_FULL = Shapes.block();
    private static final VoxelShape SHAPE_UP = Block.box(0.0, 8.0, 0.0, 16.0, 16.0, 16.0);
    private static final VoxelShape SHAPE_DOWN = Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
    private static final VoxelShape SHAPE_NORTH = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 8.0);
    private static final VoxelShape SHAPE_SOUTH = Block.box(0.0, 0.0, 8.0, 16.0, 16.0, 16.0);
    private static final VoxelShape SHAPE_EAST = Block.box(8.0, 0.0, 0.0, 16.0, 16.0, 16.0);
    private static final VoxelShape SHAPE_WEST = Block.box(0.0, 0.0, 0.0, 8.0, 16.0, 16.0);

    protected BlockCrystalBase(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public static boolean isTouchingRock(LevelReader level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos neighborPos = pos.relative(dir);
            BlockState neighborState = level.getBlockState(neighborPos);
            if (isValidSupport(neighborState, level, neighborPos, dir.getOpposite())) {
                return true;
            }
        }
        return false;
    }

    public static boolean isValidSupport(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        if (!state.isFaceSturdy(level, pos, face)) {
            return false;
        }
        return !state.is(NO_CRYSTAL_SUPPORT);
    }

     
    public boolean mayAttachTo(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        return isValidSupport(state, level, pos, face);
    }

    public boolean isTouchingSupport(LevelReader level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos neighborPos = pos.relative(dir);
            BlockState neighborState = level.getBlockState(neighborPos);
            if (mayAttachTo(neighborState, level, neighborPos, dir.getOpposite())) {
                return true;
            }
        }
        return false;
    }

     
    public abstract int getColor();

    @Override
    protected java.util.Optional<net.minecraft.resources.ResourceKey<BlockSoundSet>> getSounds(BlockState state) {
        return java.util.Optional.of(ModSounds.CRYSTAL_TYPE.getKey());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SIZE);
    }

    public int getGrowth(BlockState state) {
        return state.getValue(SIZE);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int attachedCount = 0;
        Direction attachedDir = null;
        for (Direction dir : Direction.values()) {
            BlockPos neighborPos = pos.relative(dir);
            BlockState neighborState = level.getBlockState(neighborPos);
            if (mayAttachTo(neighborState, level, neighborPos, dir.getOpposite())) {
                attachedCount++;
                attachedDir = dir;
            }
        }
        if (attachedCount > 1 || attachedDir == null) {
            return SHAPE_FULL;
        }
        return switch (attachedDir) {
            case UP -> SHAPE_UP;
            case DOWN -> SHAPE_DOWN;
            case NORTH -> SHAPE_NORTH;
            case SOUTH -> SHAPE_SOUTH;
            case EAST -> SHAPE_EAST;
            case WEST -> SHAPE_WEST;
        };
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return isTouchingSupport(level, pos);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (!isTouchingSupport(level, pos)) {
            return null;
        }
        return super.getStateForPlacement(context);
    }

    @Override
    public BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                  Direction direction, BlockPos neighborPos, BlockState neighborState,
                                  RandomSource random) {
        if (!canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos,
                                   Block neighborBlock, @Nullable Orientation orientation, boolean moving) {
        super.neighborChanged(state, level, pos, neighborBlock, orientation, moving);
        if (!level.isClientSide() && !isTouchingSupport(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }
}
