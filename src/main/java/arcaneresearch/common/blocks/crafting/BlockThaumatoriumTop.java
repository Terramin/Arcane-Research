package arcaneresearch.common.blocks.crafting;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import arcaneresearch.common.tiles.crafting.ThaumatoriumRules;
import arcaneresearch.common.tiles.crafting.TileThaumatorium;
import arcaneresearch.common.tiles.crafting.TileThaumatoriumTop;
import arcaneresearch.init.ModBlockEntities;
import arcaneresearch.init.ModBlocks;
import javax.annotation.Nullable;




public class BlockThaumatoriumTop extends Block implements EntityBlock {
    private static final VoxelShape SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 10.0, 12.0);
    public BlockThaumatoriumTop() {
        super(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.METAL)
                .strength(3.0f)
                .sound(BlockSoundSets.METAL)
                .noOcclusion()
                .noLootTable()
                .requiresCorrectToolForDrops());
    }
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }
    @Override
    public InteractionResult useItemOn(net.minecraft.world.item.ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return openThaumatorium(level, pos, player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        // Empty-hand interaction is a separate hook in 26.4; 1.20.1 opened
        // the furnace from use() regardless of the held item.
        return openThaumatorium(level, pos, player);
    }

    private static InteractionResult openThaumatorium(Level level, BlockPos pos, Player player) {
        if (player.isCrouching()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity below = level.getBlockEntity(pos.below());
        if (below instanceof TileThaumatorium thaumatorium && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(thaumatorium);
        }
        return InteractionResult.CONSUME;
    }
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean isMoving) {
        if (ThaumatoriumRules.shouldDropContents(isMoving, state.is(level.getBlockState(pos).getBlock()))) {
            boolean brassConversion = level.getBlockState(pos).is(ModBlocks.ALCHEMICAL_BRASS_BLOCK.get());


            BlockEntity belowEntity = level.getBlockEntity(pos.below());
            if (belowEntity instanceof TileThaumatorium thaumatorium) {
                for (int i = 0; i < thaumatorium.getContainerSize(); i++) {
                    net.minecraft.world.item.ItemStack stack = thaumatorium.getItem(i);
                    if (!stack.isEmpty()) {
                        net.minecraft.world.Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
                        thaumatorium.setItem(i, net.minecraft.world.item.ItemStack.EMPTY);
                    }
                }
            }



            if (ThaumatoriumRules.shouldDropBlockItem(brassConversion)) {
                BlockState below = level.getBlockState(pos.below());
                if (below.is(ModBlocks.THAUMATORIUM.get())) {
                    level.setBlock(pos.below(), ModBlocks.ALCHEMICAL_BRASS_BLOCK.get().defaultBlockState(), Block.UPDATE_ALL);
                }
                net.minecraft.world.Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(),
                        new net.minecraft.world.item.ItemStack(ModBlocks.ALCHEMICAL_BRASS_BLOCK.get()));
            }
        }
        super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
    }
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileThaumatoriumTop(pos, state);
    }
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type == ModBlockEntities.THAUMATORIUM_TOP.get()) {
            if (!level.isClientSide()) {
                return (lvl, pos, st, be) -> TileThaumatoriumTop.serverTick(lvl, pos, st, (TileThaumatoriumTop) be);
            }
        }
        return null;
    }
}
