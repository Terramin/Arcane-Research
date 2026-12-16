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
import arcaneresearch.common.blocks.BlockTCDevice;
import arcaneresearch.common.tiles.crafting.TileFocalManipulator;
import arcaneresearch.init.ModBlockEntities;
import javax.annotation.Nullable;
public class BlockFocalManipulator extends BlockTCDevice {
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 16, 16);
    public BlockFocalManipulator() {
        super(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.STONE)
                .strength(2.0f, 10.0f)
                .sound(BlockSoundSets.STONE)
                .noOcclusion());
    }
    @Override
    protected boolean hasFacing() {
        return false;
    }
    @Override
    protected boolean hasEnabled() {
        return false;
    }
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileFocalManipulator(pos, state);
    }
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type == ModBlockEntities.FOCAL_MANIPULATOR.get()) {
            return (lvl, pos, st, be) -> {
                if (lvl.isClientSide()) {
                    TileFocalManipulator.clientTick(lvl, pos, st, (TileFocalManipulator) be);
                } else {
                    TileFocalManipulator.serverTick(lvl, pos, st, (TileFocalManipulator) be);
                }
            };
        }
        return null;
    }
    @Override
    public InteractionResult useItemOn(net.minecraft.world.item.ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof TileFocalManipulator manipulator && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(new arcaneresearch.common.tiles.MenuDataProvider(new net.minecraft.world.MenuProvider() {
                @Override
                public net.minecraft.network.chat.Component getDisplayName() {
                    return net.minecraft.network.chat.Component.translatable("block.arcaneresearch.focal_manipulator");
                }
                @Override
                public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int containerId,
                                                                                      net.minecraft.world.entity.player.Inventory playerInventory,
                                                                                      net.minecraft.world.entity.player.Player player) {
                    return new arcaneresearch.common.menu.FocalManipulatorMenu(containerId, playerInventory, manipulator);
                }
            }, buf -> buf.writeBlockPos(pos)));
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean isMoving) {
        if (!state.is(level.getBlockState(pos).getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof TileFocalManipulator tile) {
                tile.dropContents();
            }
        }
        super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
    }
}
