package arcaneresearch.common.blocks.misc;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.common.fluids.LiquidAspectFluid;
import arcaneresearch.common.items.ItemLiquidAspectBucket;
import arcaneresearch.common.lib.liquid.LiquidAspectHelper;
import arcaneresearch.common.lib.liquid.LiquidAspectRules;
import arcaneresearch.common.lib.liquid.LiquidAspectState;
import arcaneresearch.common.tiles.misc.TileLiquidAspect;
import arcaneresearch.init.ModBlockEntities;
import arcaneresearch.init.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import javax.annotation.Nullable;
import java.util.Optional;

/**
 * Finite liquid aspect block.
 *
 * <p>One block stores up to {@link LiquidAspectRules#BLOCK_CAPACITY} aspects of
 * a single type. Aspect and amount are encoded in the block state by
 * {@link LiquidAspectState}, which lets the fluid renderer resolve the tint
 * without waiting for a block entity packet. World-side moves (drain, fill,
 * placement) live in {@link LiquidAspectHelper}.</p>
 *
 * <p>The block owns its cellular-automata flow (falling first, then sideways
 * equalisation); the accompanying {@link LiquidAspectFluid} is inert and only
 * supplies the render state and height. Two touching blocks of different
 * aspects are mixed into their compound aspect when a combination exists.</p>
 */
public class BlockLiquidAspect extends BaseEntityBlock implements BucketPickup {

    /** Delay between two flow updates, in ticks. */
    public static final int TICK_RATE = 10;

    private static final Direction[] HORIZONTALS = {
            Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH
    };

    public BlockLiquidAspect() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WATER)
                // Like a normal liquid it cannot be mined by hand; the bucket
                // is the intended way to remove it.
                .strength(-1.0f, 3600000.0f)
                .noOcclusion()
                .noCollission()
                .pushReaction(PushReaction.DESTROY)
                .noLootTable()
                .randomTicks()
                .sound(SoundType.EMPTY));
        registerDefaultState(stateDefinition.any()
                .setValue(LiquidAspectState.LEVEL, LiquidAspectRules.BLOCK_CAPACITY - 1)
                .setValue(LiquidAspectState.ASPECT_ID, 0)
                .setValue(LiquidAspectState.FLOWING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LiquidAspectState.LEVEL, LiquidAspectState.ASPECT_ID, LiquidAspectState.FLOWING);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        // Like water, the liquid has no selection outline.
        return Shapes.empty();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                       CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.empty();
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacentState, Direction side) {
        return adjacentState.is(this) || super.skipRendering(state, adjacentState, side);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        // Always report a source state: the block owns the finite flow and
        // this lets water-like interactions (bucket ray tracing, rendering)
        // treat every height level as the same liquid.
        int amount = LiquidAspectState.getAmount(state);
        FluidState fluidState = LiquidAspectState.isFlowing(state)
                ? ModFluids.LIQUID_ASPECT_FLOWING.get().defaultFluidState()
                : ModFluids.LIQUID_ASPECT.get().defaultFluidState();
        return fluidState.setValue(LiquidAspectFluid.AMOUNT, amount);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        // Entering the liquid cancels accumulated fall damage, like water.
        entity.resetFallDistance();
        Vec3 motion = entity.getDeltaMovement();
        if (entity instanceof Projectile) {
            // A projectile inside the liquid loses its momentum, so it cannot
            // carry block damage through the liquid.
            entity.setDeltaMovement(motion.x * 0.1, motion.y * 0.5, motion.z * 0.1);
        } else {
            entity.setDeltaMovement(motion.x * 0.5, motion.y, motion.z * 0.5);
        }
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return true;
    }

    /**
     * Lets a vanilla empty bucket scoop the liquid, like water. The custom
     * bucket handles its own clicks in {@link ItemLiquidAspectBucket}.
     */
    @Override
    public ItemStack pickupBlock(LevelAccessor level, BlockPos pos, BlockState state) {
        if (!(level instanceof Level realLevel)) {
            return ItemStack.EMPTY;
        }
        Aspect aspect = LiquidAspectHelper.getAspect(realLevel, pos);
        if (aspect == null) {
            return ItemStack.EMPTY;
        }
        int blockAmount = LiquidAspectState.getAmount(state);
        int taken = LiquidAspectHelper.drain(realLevel, pos, state,
                Math.min(blockAmount, LiquidAspectRules.BUCKET_CAPACITY));
        if (taken <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack filled = new ItemStack(ModFluids.LIQUID_ASPECT_BUCKET.get());
        ItemLiquidAspectBucket.setContent(filled, aspect, taken);
        return filled;
    }

    @Override
    public Optional<SoundEvent> getPickupSound() {
        return Optional.of(SoundEvents.BUCKET_FILL);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!oldState.is(this)) {
            level.scheduleTick(pos, this, LiquidAspectHelper.touchesForeignFluid(level, pos) ? 1 : TICK_RATE);
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, net.minecraft.world.level.block.Block block,
                                BlockPos fromPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, fromPos, movedByPiston);
        level.scheduleTick(pos, this, LiquidAspectHelper.touchesForeignFluid(level, pos) ? 1 : TICK_RATE);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (LiquidAspectHelper.touchesForeignFluid(level, pos)) {
            LiquidAspectHelper.evaporateIntoAura(level, pos, state);
            return;
        }
        if (LiquidAspectHelper.tryMix(level, pos, state)) {
            return;
        }
        flowTick(state, level, pos, random);
        LiquidAspectHelper.updateFlowing(level, pos);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (LiquidAspectHelper.touchesForeignFluid(level, pos)) {
            LiquidAspectHelper.evaporateIntoAura(level, pos, state);
            return;
        }
        // Safety net in case a scheduled tick was lost (e.g. after loading a chunk).
        LiquidAspectHelper.tryMix(level, pos, state);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileLiquidAspect(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide || type != ModBlockEntities.LIQUID_ASPECT.get()) {
            return null;
        }
        return (lvl, pos, st, be) -> {
            if (be instanceof TileLiquidAspect tile) {
                TileLiquidAspect.serverTick(lvl, pos, st, tile);
            }
        };
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return ItemStack.EMPTY;
    }

    /** Port of the finite-fluid update: fall first, then equalise sideways. */
    private void flowTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Aspect aspect = LiquidAspectState.getAspect(state);
        if (aspect == null) {
            level.removeBlock(pos, false);
            return;
        }
        int amount = LiquidAspectState.getAmount(state);
        int previous = amount;
        amount = flowVertically(level, pos, state, aspect, amount);
        if (amount <= 0) {
            return;
        }
        if (amount != previous) {
            state = LiquidAspectState.withAmount(state, amount);
            level.setBlock(pos, state, 3);
        }
        if (amount == 1) {
            return;
        }

        int lowerThan = amount - 1;
        int start = random.nextInt(HORIZONTALS.length);

        BlockPos[] targets = new BlockPos[HORIZONTALS.length];
        int[] before = new int[HORIZONTALS.length];
        int[] after = new int[HORIZONTALS.length];
        int neighbors = 0;
        int total = amount;
        for (int i = 0; i < HORIZONTALS.length; i++) {
            BlockPos offset = pos.relative(HORIZONTALS[(start + i) % HORIZONTALS.length]);
            int quanta = getQuantaValueBelow(level, offset, aspect, lowerThan);
            if (quanta >= 0) {
                targets[neighbors] = offset;
                before[neighbors] = quanta;
                after[neighbors] = quanta;
                total += quanta;
                neighbors++;
            }
        }
        if (neighbors == 0) {
            return;
        }

        // Neighbours may only rise. Aim for the shared average, but never let
        // the current block drop below one aspect: if the average would do
        // that, take the excess back from the most-raised neighbour.
        int average = total / (neighbors + 1);
        if (average <= 0) {
            // Two aspects and several empty neighbours: still move one so a
            // puddle can spread instead of staying as a single tall block.
            for (int i = 0; i < neighbors; i++) {
                if (after[i] == 0) {
                    after[i] = 1;
                    break;
                }
            }
        } else {
            for (int i = 0; i < neighbors; i++) {
                after[i] = Math.max(before[i], average);
            }
        }
        int assigned = 0;
        for (int i = 0; i < neighbors; i++) {
            assigned += after[i];
        }
        int self = total - assigned;
        int deficit = 1 - self;
        while (deficit > 0) {
            int best = -1;
            for (int i = 0; i < neighbors; i++) {
                if (after[i] > before[i] && (best < 0 || after[i] > after[best])) {
                    best = i;
                }
            }
            if (best < 0) {
                break;
            }
            int reduce = Math.min(deficit, after[best] - before[best]);
            after[best] -= reduce;
            deficit -= reduce;
        }

        assigned = 0;
        for (int i = 0; i < neighbors; i++) {
            assigned += after[i];
            if (after[i] != before[i]) {
                setAmount(level, targets[i], aspect, after[i]);
                level.scheduleTick(targets[i], this, TICK_RATE);
            }
        }
        self = total - assigned;
        if (self != amount) {
            level.setBlock(pos, LiquidAspectState.withAmount(state, self), 3);
            level.scheduleTick(pos, this, TICK_RATE);
        }
    }

    /** Moves aspects down; returns what is left in the current block. */
    private int flowVertically(ServerLevel level, BlockPos pos, BlockState state, Aspect aspect, int amount) {
        BlockPos belowPos = pos.below();
        if (belowPos.getY() < level.getMinBuildHeight()) {
            level.removeBlock(pos, false);
            return 0;
        }
        BlockState below = level.getBlockState(belowPos);
        if (below.getBlock() == this) {
            Aspect belowAspect = LiquidAspectState.getAspect(below);
            if (belowAspect == null || !aspect.equals(belowAspect)) {
                return amount;
            }
            int belowAmount = LiquidAspectState.getAmount(below);
            int room = LiquidAspectRules.BLOCK_CAPACITY - belowAmount;
            if (room > 0) {
                int moved = Math.min(amount, room);
                level.setBlock(belowPos, LiquidAspectState.withAmount(below, belowAmount + moved), 3);
                level.scheduleTick(belowPos, this, TICK_RATE);
                amount -= moved;
                if (amount <= 0) {
                    level.removeBlock(pos, false);
                } else {
                    level.setBlock(pos, LiquidAspectState.withAmount(state, amount), 3);
                    level.scheduleTick(pos, this, TICK_RATE);
                }
            }
            return amount;
        }
        if (below.isAir() || canDisplace(level, belowPos)) {
            if (!below.isAir()) {
                level.destroyBlock(belowPos, true);
            }
            setAmount(level, belowPos, aspect, amount);
            level.scheduleTick(belowPos, this, TICK_RATE);
            level.removeBlock(pos, false);
            return 0;
        }
        return amount;
    }

    /** Quanta in a neighbour: 0 for empty/replaceable, -1 when it cannot receive this aspect. */
    private int getQuantaValue(BlockGetter level, BlockPos pos, Aspect aspect) {
        BlockState target = level.getBlockState(pos);
        if (target.getBlock() == this) {
            Aspect targetAspect = LiquidAspectState.getAspect(target);
            if (targetAspect == null || !aspect.equals(targetAspect)) {
                return -1;
            }
            return LiquidAspectState.getAmount(target);
        }
        if (target.isAir() || target.canBeReplaced()) {
            return 0;
        }
        return -1;
    }

    private int getQuantaValueBelow(BlockGetter level, BlockPos pos, Aspect aspect, int belowThis) {
        int quanta = getQuantaValue(level, pos, aspect);
        return quanta >= belowThis ? -1 : quanta;
    }

    private boolean canDisplace(BlockGetter level, BlockPos pos) {
        BlockState target = level.getBlockState(pos);
        return target.getBlock() != this && target.canBeReplaced();
    }

    private void setAmount(ServerLevel level, BlockPos pos, Aspect aspect, int amount) {
        BlockState target = level.getBlockState(pos);
        if (target.getBlock() == this) {
            Aspect targetAspect = LiquidAspectState.getAspect(target);
            if (targetAspect == null || !aspect.equals(targetAspect)) {
                return;
            }
            level.setBlock(pos, LiquidAspectState.withAmount(target, amount), 3);
        } else {
            BlockState state = LiquidAspectState.withAmount(defaultBlockState(), amount);
            level.setBlock(pos, LiquidAspectState.withAspect(state, aspect), 3);
        }
    }
}
