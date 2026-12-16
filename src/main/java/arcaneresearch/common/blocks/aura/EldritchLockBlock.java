package arcaneresearch.common.blocks.aura;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import arcaneresearch.common.lib.utils.CreativeHelper;

import arcaneresearch.common.tiles.aura.EldritchLockTile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import arcaneresearch.init.ModSounds;
import javax.annotation.Nullable;

public class EldritchLockBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    public EldritchLockBlock() {
        super(RegistrationId.block(BlockBehaviour.Properties.of())
                .strength(-1.0F, 3600000.0F)
                .sound(BlockSoundSets.STONE)
                .noLootTable()
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction dir = ctx.getHorizontalDirection().getOpposite();
        return this.defaultBlockState().setValue(FACING, dir);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return net.minecraft.world.phys.shapes.Shapes.block();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        Direction dir = state.getValue(FACING);

        return net.minecraft.world.phys.shapes.Shapes.or(
                net.minecraft.world.phys.shapes.Shapes.block(),
                portalFieldShape(dir));
    }

    private static VoxelShape portalFieldShape(Direction dir) {

        final double minA = -2.0D;
        final double maxA = 3.0D;
        final double minY = -2.0D;
        final double maxY = 3.0D;
        final double depth = 0.25D;
        return switch (dir) {
            case NORTH -> net.minecraft.world.phys.shapes.Shapes.box(minA, minY, -depth, maxA, maxY, 0.0D);
            case SOUTH -> net.minecraft.world.phys.shapes.Shapes.box(minA, minY, 1.0D, maxA, maxY, 1.0D + depth);
            case WEST  -> net.minecraft.world.phys.shapes.Shapes.box(-depth, minY, minA, 0.0D, maxY, maxA);
            case EAST  -> net.minecraft.world.phys.shapes.Shapes.box(1.0D, minY, minA, 1.0D + depth, maxY, maxA);
            default -> net.minecraft.world.phys.shapes.Shapes.empty();
        };
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EldritchLockTile(AuraBlockEntities.ELDRITCH_LOCK.get(), pos, state);
    }

    @Override
    public InteractionResult useItemOn(net.minecraft.world.item.ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) return InteractionResult.PASS;
        boolean isRunedTablet = held.is(arcaneresearch.init.ModItems.RUNED_TABLET.get());
        if (!isRunedTablet) return InteractionResult.PASS;

        BlockEntity te = level.getBlockEntity(pos);
        if (te instanceof EldritchLockTile lock && lock.count < 0) {
            lock.count = 0;
            lock.setChanged();
            BlockState s = level.getBlockState(pos);
            level.sendBlockUpdated(pos, s, s, 3);
            CreativeHelper.consumeOne(player, held);
            level.playSound(null, pos, ModSounds.RUNIC_SHIELD_CHARGE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return createTickerHelper(type, AuraBlockEntities.ELDRITCH_LOCK.get(), EldritchLockTile::serverTick);
    }
}
