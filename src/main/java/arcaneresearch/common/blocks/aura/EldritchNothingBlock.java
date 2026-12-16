package arcaneresearch.common.blocks.aura;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import arcaneresearch.common.lib.utils.CreativeHelper;

import arcaneresearch.common.tiles.aura.EldritchNothingTile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;








public class EldritchNothingBlock extends BaseEntityBlock {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public EldritchNothingBlock() {
        super(RegistrationId.block(BlockBehaviour.Properties.of())
                .strength(-1.0F, 6000000.0F)
                .sound(BlockSoundSets.STONE)
                .noLootTable()
                .noOcclusion()
                .isViewBlocking((s, l, p, aabb) -> false));
        this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public int getLightDampening(BlockState state) {

        return 3;
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state) {
        return true;
    }

    @Override
    public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Shapes.block();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Shapes.block();
    }

    @Override
    public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.block();
    }

    @Override
    public boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return ItemStack.EMPTY;
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, net.minecraft.world.level.redstone.@org.jspecify.annotations.Nullable Orientation orientation, boolean isMoving) {
        if (level.isClientSide()) return;
        updateActive(level, pos, state);
        super.neighborChanged(state, level, pos, block, orientation, isMoving);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (level.isClientSide() || oldState.is(this)) return;
        updateActive(level, pos, state);
    }







    public static void updateActive(LevelAccessor level, BlockPos pos, BlockState state) {
        boolean exposed = isExposed(level, pos);
        if (exposed != state.getValue(ACTIVE)) {



            level.setBlock(pos, state.setValue(ACTIVE, exposed), 2 | 16);
            if (!exposed) {


                level.getChunk(pos.getX() >> 4, pos.getZ() >> 4).removeBlockEntity(pos);
            }
        }
    }

    public static boolean isExposed(LevelReader level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos p = pos.relative(dir);





            if (!level.hasChunkAt(p)) {
                return true;
            }
            BlockState ns = level.getBlockState(p);
            if (ns.isAir() || !ns.isSolidRender()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, net.minecraft.world.entity.InsideBlockEffectApplier effectApplier, boolean isPrecise) {

        if (entity.tickCount > 20 && (!(entity instanceof Player p) || !CreativeHelper.isCreative(p))) {
            entity.hurtOrSimulate(level.damageSources().fellOutOfWorld(), 8.0F);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(ACTIVE) ? new EldritchNothingTile(
                arcaneresearch.common.blocks.aura.AuraBlockEntities.ELDRITCH_NOTHING.get(), pos, state) : null;
    }
}
