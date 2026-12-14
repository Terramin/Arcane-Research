package arcaneresearch.common.blocks.aura;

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
import net.minecraft.world.level.block.SoundType;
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

/**
 * Faithful port of TC 1.7.10 {@code BlockEldritchNothing}.
 *
 * <p>Invisible, indestructible void filler used by Outer Lands maze walls. When exposed to a
 * non-opaque neighbor, it becomes ACTIVE (meta 1 in TC) and gets a block entity so the
 * end-portal-like void renderer is drawn. Enclosed blocks have no TE.</p>
 */
public class EldritchNothingBlock extends BaseEntityBlock {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public EldritchNothingBlock() {
        super(BlockBehaviour.Properties.of()
                .strength(-1.0F, 6000000.0F)
                .sound(SoundType.STONE)
                .noLootTable()
                .noOcclusion()
                .isViewBlocking((s, l, p) -> false));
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
    public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        // TC setLightOpacity(0.2F) => 3
        return 3;
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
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
    public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
        return false;
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return ItemStack.EMPTY;
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (level.isClientSide) return;
        updateActive(level, pos, state);
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (level.isClientSide || oldState.is(this)) return;
        updateActive(level, pos, state);
    }

    /**
     * Recomputes the render state. Called from {@link #onPlace}, {@link #neighborChanged}
     * and directly from maze generation (which suppresses neighbour updates on live worlds).
     * Going through {@code setBlock} is important: it is what creates/removes the block
     * entity on both sides and sends the client the state it needs to render the faces.
     */
    public static void updateActive(LevelAccessor level, BlockPos pos, BlockState state) {
        boolean exposed = isExposed(level, pos);
        if (exposed != state.getValue(ACTIVE)) {
            // Flag 16 avoids neighbour shape updates; flag 1 would make vanilla read
            // neighbouring blocks and could force-load chunks during maze generation.
            // Flag 2 syncs the new state (and therefore the block entity) to the client.
            level.setBlock(pos, state.setValue(ACTIVE, exposed), 2 | 16);
            if (!exposed) {
                // The block is still an EntityBlock, so vanilla keeps the old tile when
                // the state changes; drop it explicitly to avoid orphaned block entities.
                level.getChunk(pos.getX() >> 4, pos.getZ() >> 4).removeBlockEntity(pos);
            }
        }
    }

    public static boolean isExposed(LevelReader level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos p = pos.relative(dir);
            // Never force-load neighbouring chunks just to decide the render state.
            // Assume "exposed" while a neighbour is unknown: a block entity created now
            // is harmless (the client still checks the real neighbour before drawing a
            // face), while assuming "enclosed" leaves a face permanently missing when
            // that neighbour chunk is generated later without a neighbour update.
            if (!level.hasChunkAt(p)) {
                return true;
            }
            BlockState ns = level.getBlockState(p);
            if (ns.isAir() || !ns.isSolidRender(level, p)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        // TC 1.7.10: damage non-creative entities that linger in void
        if (entity.tickCount > 20 && (!(entity instanceof Player p) || !CreativeHelper.isCreative(p))) {
            entity.hurt(level.damageSources().fellOutOfWorld(), 8.0F);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(ACTIVE) ? new EldritchNothingTile(
                arcaneresearch.common.blocks.aura.AuraBlockEntities.ELDRITCH_NOTHING.get(), pos, state) : null;
    }
}
