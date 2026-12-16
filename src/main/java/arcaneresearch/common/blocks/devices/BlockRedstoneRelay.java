package arcaneresearch.common.blocks.devices;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import arcaneresearch.common.tiles.devices.TileRedstoneRelay;
import arcaneresearch.init.ModBlockEntities;
import arcaneresearch.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

































public class BlockRedstoneRelay extends DiodeBlock implements EntityBlock {

     
    public static final int TICK_DELAY = 2;

     
    private static final VoxelShape COLLISION_SHAPE = Shapes.block();





    public BlockRedstoneRelay() {
        super(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.NONE)
                .strength(0.0F)
                .sound(BlockSoundSets.WOOD)
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }








    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction look = context.getHorizontalDirection();
        Direction facing = context.getPlayer() != null && context.getPlayer().isShiftKeyDown()
                ? look
                : look.getOpposite();
        BlockState state = this.defaultBlockState().setValue(FACING, facing);
        return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
    }









    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return canSupportRigidBlock(level, pos.below());
    }








    @Override
    protected boolean shouldTurnOn(Level level, BlockPos pos, BlockState state) {
        int threshold = level.getBlockEntity(pos) instanceof TileRedstoneRelay relay
                ? relay.getInputThreshold()
                : TileRedstoneRelay.DEFAULT_INPUT_THRESHOLD;
        return this.getInputSignal(level, pos, state) >= threshold;
    }







    @Override
    protected int getOutputSignal(BlockGetter level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(pos) instanceof TileRedstoneRelay relay
                ? relay.getOutputStrength()
                : 0;
    }

     
    @Override
    protected int getDelay(BlockState state) {
        return TICK_DELAY;
    }








    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return RelayDialGeometry.selectionShape(state.getValue(FACING));
    }

     
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISION_SHAPE;
    }









    @Override
    public InteractionResult useItemOn(net.minecraft.world.item.ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!player.getAbilities().mayBuild) {
            return InteractionResult.PASS;
        }
        if (!(level.getBlockEntity(pos) instanceof TileRedstoneRelay relay)) {
            return InteractionResult.PASS;
        }

        Vec3 localHit = hit.getLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        RelayDialGeometry.Dial dial = RelayDialGeometry.hit(localHit, state.getValue(FACING));
        if (dial == null) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {
            if (dial == RelayDialGeometry.Dial.OUTPUT) {
                relay.increaseOutput();
            } else {
                relay.increaseInput();
            }
            level.playSound(null, pos, ModSounds.KEY.get(), SoundSource.BLOCKS, 0.5F, 1.0F);
            this.checkTickOnNeighbor(level, pos, state);
            this.updateNeighborsInFront(level, pos, state);
        }
        return InteractionResult.SUCCESS;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileRedstoneRelay(ModBlockEntities.REDSTONE_RELAY.get(), pos, state);
    }
}
