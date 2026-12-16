package arcaneresearch.common.blocks.devices;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import arcaneresearch.common.lib.utils.PlayerItemHelper;
import arcaneresearch.common.tiles.devices.TileRechargePedestal;
import arcaneresearch.init.ModBlockEntities;
import javax.annotation.Nullable;
public class BlockRechargePedestal extends Block implements EntityBlock {
    private static final VoxelShape SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0);
    public BlockRechargePedestal() {
        super(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.STONE)
                .strength(2.0f)
                .sound(BlockSoundSets.STONE)
                .noOcclusion());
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
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof TileRechargePedestal pedestal) {
            ItemStack heldItem = player.getItemInHand(hand);
            ItemStack pedestalItem = pedestal.getItem(0);
            if (pedestalItem.isEmpty() && TileRechargePedestal.canCharge(heldItem)) {
                ItemStack toPlace = heldItem.copy();
                toPlace.setCount(1);
                pedestal.setItem(0, toPlace);
                heldItem.shrink(1);
                player.getInventory().setChanged();
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS,
                        0.2f, ((level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.7f + 1.0f) * 1.6f);
                return InteractionResult.SUCCESS;
            }
            if (!pedestalItem.isEmpty()) {
                PlayerItemHelper.give(player, pedestalItem);
                pedestal.setItem(0, ItemStack.EMPTY);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS,
                        0.2f, ((level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.7f + 1.0f) * 1.5f);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean isMoving) {
        if (!state.is(level.getBlockState(pos).getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof TileRechargePedestal pedestal) {
                ItemStack stack = pedestal.getItem(0);
                if (!stack.isEmpty()) {
                    Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
                }
            }
        }
        super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
    }
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileRechargePedestal(pos, state);
    }
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (type == ModBlockEntities.RECHARGE_PEDESTAL.get()) {
            if (level.isClientSide()) {
                return (lvl, pos, st, be) -> TileRechargePedestal.clientTick(lvl, pos, st, (TileRechargePedestal) be);
            } else {
                return (lvl, pos, st, be) -> TileRechargePedestal.serverTick(lvl, pos, st, (TileRechargePedestal) be);
            }
        }
        return null;
    }
}
