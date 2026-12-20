package arcaneresearch.common.blocks.crafting;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import arcaneresearch.common.tiles.crafting.ThaumatoriumRules;
import arcaneresearch.common.tiles.crafting.TileThaumatorium;
import arcaneresearch.init.ModBlockEntities;
import arcaneresearch.init.ModBlocks;
import javax.annotation.Nullable;





public class BlockThaumatorium extends Block implements EntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 14.0, 15.0);
    public BlockThaumatorium() {
        super(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.METAL)
                .strength(3.0f)
                .sound(BlockSoundSets.METAL)
                .noOcclusion()
                .requiresCorrectToolForDrops());
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH));
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite());
    }
    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.isClientSide() && !isMoving
                && !level.getBlockState(pos.below()).is(ModBlocks.CRUCIBLE.get())) {
            level.setBlock(pos, ModBlocks.ALCHEMICAL_BRASS_BLOCK.get().defaultBlockState(), Block.UPDATE_ALL);
        }
    }
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        BlockPos above = pos.above();


        if (level.getBlockState(pos).is(ModBlocks.THAUMATORIUM.get())
                && level.getBlockState(above).isAir()) {
            level.setBlock(above, ModBlocks.THAUMATORIUM_TOP.get().defaultBlockState(), Block.UPDATE_ALL);
        }
    }
    @Override
    public BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level, net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos currentPos, Direction facing, BlockPos facingPos, BlockState facingState, net.minecraft.util.RandomSource random) {


        if (facing == Direction.DOWN && !facingState.is(ModBlocks.CRUCIBLE.get())) {
            return ModBlocks.ALCHEMICAL_BRASS_BLOCK.get().defaultBlockState();
        }
        return super.updateShape(state, level, ticks, currentPos, facing, facingPos, facingState, random);
    }
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
    @Override
    public InteractionResult useItemOn(net.minecraft.world.item.ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return openThaumatorium(level, pos, player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        // 1.20.1 had a single use() method, so an empty hand opened the furnace
        // too. 26.4 splits that into useItemOn/useWithoutItem.
        return openThaumatorium(level, pos, player);
    }

    private static InteractionResult openThaumatorium(Level level, BlockPos pos, Player player) {
        if (player.isCrouching()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof TileThaumatorium thaumatorium && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(thaumatorium);
        }
        return InteractionResult.CONSUME;
    }
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean isMoving) {
        Block brass = ModBlocks.ALCHEMICAL_BRASS_BLOCK.get();


        if (!ThaumatoriumRules.shouldDropContents(isMoving, state.is(level.getBlockState(pos).getBlock()))) {
            super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
            return;
        }
        boolean brassConversion = level.getBlockState(pos).is(brass);


        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof TileThaumatorium thaumatorium) {
            for (int i = 0; i < thaumatorium.getContainerSize(); i++) {
                ItemStack stack = thaumatorium.getItem(i);
                if (!stack.isEmpty()) {
                    Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
                    thaumatorium.setItem(i, ItemStack.EMPTY);
                }
            }
        }



        if (ThaumatoriumRules.shouldDropBlockItem(brassConversion)) {
            BlockPos above = pos.above();
            if (level.getBlockState(above).is(ModBlocks.THAUMATORIUM_TOP.get())) {
                level.setBlock(above, brass.defaultBlockState(), Block.UPDATE_ALL);
            }
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(),
                    new ItemStack(brass));
        }
        super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
    }
    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }
    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof TileThaumatorium thaumatorium) {
            int slots = thaumatorium.getContainerSize();
            if (slots <= 0) {
                return 0;
            }
            int filled = 0;
            float fill = 0.0f;
            for (int i = 0; i < slots; i++) {
                ItemStack stack = thaumatorium.getItem(i);
                if (!stack.isEmpty()) {
                    fill += (float) stack.getCount() / stack.getMaxStackSize();
                    filled++;
                }
            }
            return filled > 0 ? net.minecraft.util.Mth.floor(fill / slots * 14.0f) + 1 : 0;
        }
        return 0;
    }
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileThaumatorium(pos, state);
    }
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type == ModBlockEntities.THAUMATORIUM.get()) {
            if (level.isClientSide()) {
                return (lvl, pos, st, be) -> TileThaumatorium.clientTick(lvl, pos, st, (TileThaumatorium) be);
            } else {
                return (lvl, pos, st, be) -> TileThaumatorium.serverTick(lvl, pos, st, (TileThaumatorium) be);
            }
        }
        return null;
    }
}
