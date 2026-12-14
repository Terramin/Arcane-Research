package arcaneresearch.common.blocks.world.taint;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import arcaneresearch.api.aura.AuraHelper;
import arcaneresearch.client.fx.FXDispatcher;
import arcaneresearch.common.entities.monster.EntityThaumicSlime;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModEffects;
import arcaneresearch.init.ModEntities;
import arcaneresearch.init.ModFluids;
import arcaneresearch.init.ModSounds;
public class BlockFluxGoo extends Block implements ITaintBlock {
    /** Number of quanta in a full goo block, matching the original finite fluid. */
    public static final int QUANTA = 8;
    private static final int TICK_RATE = 20;
    /**
     * Set while goo is moved into a container. The container owns those quanta
     * afterwards, so {@link #onRemove} must not release them into the aura.
     */
    private static final ThreadLocal<Boolean> COLLECTED_INTO_CONTAINER =
            ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static final Direction[] HORIZONTALS = {
            Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH
    };
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 7);
    /**
     * Selection height of each goo level. The goo itself is rendered by the
     * fluid renderer at {@code quanta / 9} of a block (8/9 for a source), so
     * the outline uses the same height instead of a separate one.
     */
    protected static final VoxelShape[] SHAPES = new VoxelShape[8];
    static {
        for (int level = 0; level < SHAPES.length; level++) {
            SHAPES[level] = Block.box(0, 0, 0, 16, (level + 1) * 16.0 / 9.0, 16);
        }
    }
    public BlockFluxGoo() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_PURPLE)
                // The original BlockFluidFinite kept the default hardness (0),
                // so flux goo could be broken. Only the explosion resistance is
                // kept high here.
                .strength(0.0f, 100.0f)
                .noOcclusion()
                .pushReaction(PushReaction.DESTROY)
                .randomTicks()
                .noCollission()
                .sound(ModSounds.GORE_TYPE));
        registerDefaultState(stateDefinition.any().setValue(LEVEL, 7));
    }
    public static BlockState withLevel(Block block, int level) {
        return block.defaultBlockState().setValue(LEVEL, Math.min(7, Math.max(0, level)));
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
    }
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(LEVEL)];
    }
    @Override
    public FluidState getFluidState(BlockState state) {
        // LEVEL uses the finite-fluid convention: level + 1 = quanta, so
        // level 7 is a full block and level 0 is a single quantum.
        int amount = state.getValue(LEVEL) + 1;
        FlowingFluid fluid = ModFluids.FLUX_GOO.get();
        return amount >= QUANTA ? fluid.getSource(false) : fluid.getFlowing(amount, false);
    }
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }
    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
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
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        int gooLevel = state.getValue(LEVEL);
        if (entity instanceof EntityThaumicSlime slime) {
            if (slime.getSize() < gooLevel && level.random.nextBoolean()) {
                slime.setSize(slime.getSize() + 1, true);
                if (gooLevel > 1) {
                    level.setBlock(pos, state.setValue(LEVEL, gooLevel - 1), 2);
                } else {
                    level.removeBlock(pos, false);
                }
            }
            return;
        }
        float slowFactor = 1.0f - (gooLevel + 1) / (float) QUANTA;
        Vec3 motion = entity.getDeltaMovement();
        entity.setDeltaMovement(motion.x * slowFactor, motion.y, motion.z * slowFactor);
        if (entity instanceof LivingEntity living) {
            MobEffectInstance effect = new MobEffectInstance(
                    ModEffects.VIS_EXHAUST.get(),
                    600,
                    gooLevel / 3,
                    true,
                    true
            );
            effect.getCurativeItems().clear();
            living.addEffect(effect);
        }
    }
    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!oldState.is(this)) {
            level.scheduleTick(pos, this, TICK_RATE);
        }
    }
    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos,
                                boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, fromPos, movedByPiston);
        level.scheduleTick(pos, this, TICK_RATE);
    }
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        // Every lost quantum evaporates into the aura, whether the level just
        // dropped or the block was destroyed completely (then all remaining
        // quanta are released). Goo drained into a container is not lost, so
        // it is skipped while that transfer runs.
        if (!level.isClientSide && !COLLECTED_INTO_CONTAINER.get()) {
            int oldQuanta = state.getValue(LEVEL) + 1;
            int newQuanta = newState.getBlock() == this ? newState.getValue(LEVEL) + 1 : 0;
            int lost = oldQuanta - newQuanta;
            if (lost > 0) {
                AuraHelper.polluteAura(level, pos, lost, true);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /**
     * Removes up to {@code amount} quanta from a goo block without releasing
     * them into the aura: the caller stores them in a container.
     *
     * @return the quanta actually removed
     */
    public static int drain(Level level, BlockPos pos, BlockState state, int amount) {
        int quanta = state.getValue(LEVEL) + 1;
        int taken = Math.min(quanta, Math.max(0, amount));
        if (taken <= 0) {
            return 0;
        }
        int left = quanta - taken;
        boolean previous = COLLECTED_INTO_CONTAINER.get();
        COLLECTED_INTO_CONTAINER.set(Boolean.TRUE);
        try {
            if (left <= 0) {
                level.removeBlock(pos, false);
            } else {
                level.setBlock(pos, state.setValue(LEVEL, left - 1), 2);
            }
        } finally {
            COLLECTED_INTO_CONTAINER.set(previous);
        }
        return taken;
    }
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int gooLevel = state.getValue(LEVEL);
        if (gooLevel >= 2 && gooLevel < 6 && level.isEmptyBlock(pos.above()) && random.nextInt(50) == 0) {
            level.removeBlock(pos, false);
            EntityThaumicSlime slime = new EntityThaumicSlime(ModEntities.THAUMIC_SLIME.get(), level);
            slime.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0f, 0.0f);
            slime.setSize(1, true);
            level.addFreshEntity(slime);
            level.playSound(null, pos, ModSounds.GORE.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
            return;
        }
        if (gooLevel >= 6 && level.isEmptyBlock(pos.above()) && random.nextInt(50) == 0) {
            level.removeBlock(pos, false);
            EntityThaumicSlime slime = new EntityThaumicSlime(ModEntities.THAUMIC_SLIME.get(), level);
            slime.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0f, 0.0f);
            slime.setSize(2, true);
            level.addFreshEntity(slime);
            level.playSound(null, pos, ModSounds.GORE.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
            return;
        }
        if (random.nextInt(4) == 0) {
            if (gooLevel == 0) {
                if (random.nextBoolean()) {
                    // onRemove releases the flux into the aura.
                    level.removeBlock(pos, false);
                } else {
                    level.setBlock(pos, ModBlocks.TAINT_FIBRE.get().defaultBlockState(), 3);
                }
            } else {
                // onRemove releases the lost quantum into the aura.
                level.setBlock(pos, state.setValue(LEVEL, gooLevel - 1), 2);
            }
            return;
        }
        flowTick(state, level, pos, random);
    }
    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        flowTick(state, level, pos, random);
    }
    /** Port of {@code BlockFluidFinite#updateTick}: a finite cellular-automata fluid. */
    private void flowTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean changed = false;
        int quantaRemaining = state.getValue(LEVEL) + 1;
        int prevRemaining = quantaRemaining;
        quantaRemaining = tryToFlowVerticallyInto(level, pos, state, quantaRemaining);
        if (quantaRemaining < 1) {
            return;
        }
        if (quantaRemaining != prevRemaining) {
            changed = true;
            if (quantaRemaining == 1) {
                level.setBlock(pos, state.setValue(LEVEL, 0), 2);
                return;
            }
        } else if (quantaRemaining == 1) {
            return;
        }
        int lowerThan = quantaRemaining - 1;
        int total = quantaRemaining;
        int count = 1;
        for (Direction side : HORIZONTALS) {
            BlockPos off = pos.relative(side);
            if (canDisplace(level, off) && !level.getBlockState(off).isAir()) {
                level.destroyBlock(off, true);
            }
            int quanta = getQuantaValueBelow(level, off, lowerThan);
            if (quanta >= 0) {
                count++;
                total += quanta;
            }
        }
        if (count == 1) {
            if (changed) {
                level.setBlock(pos, state.setValue(LEVEL, quantaRemaining - 1), 2);
            }
            return;
        }
        int each = total / count;
        int rem = total % count;
        for (Direction side : HORIZONTALS) {
            BlockPos off = pos.relative(side);
            int quanta = getQuantaValueBelow(level, off, lowerThan);
            if (quanta >= 0) {
                int newQuanta = each;
                if (rem == count || (rem > 1 && random.nextInt(count - rem) != 0)) {
                    ++newQuanta;
                    --rem;
                }
                if (newQuanta != quanta) {
                    if (newQuanta == 0) {
                        level.removeBlock(off, false);
                    } else {
                        level.setBlock(off, defaultBlockState().setValue(LEVEL, newQuanta - 1), 2);
                    }
                    level.scheduleTick(off, this, TICK_RATE);
                }
                --count;
            }
        }
        if (rem > 0) {
            ++each;
        }
        level.setBlock(pos, state.setValue(LEVEL, each - 1), 2);
    }
    private int tryToFlowVerticallyInto(ServerLevel level, BlockPos pos, BlockState state, int amtToInput) {
        BlockPos other = pos.below();
        if (other.getY() < level.getMinBuildHeight()) {
            level.removeBlock(pos, false);
            return 0;
        }
        int amt = getQuantaValueBelow(level, other, QUANTA);
        if (amt >= 0) {
            amt += amtToInput;
            if (amt > QUANTA) {
                level.setBlock(other, state.setValue(LEVEL, QUANTA - 1), 2);
                level.scheduleTick(other, this, TICK_RATE);
                return amt - QUANTA;
            } else if (amt > 0) {
                level.setBlock(other, state.setValue(LEVEL, amt - 1), 2);
                level.scheduleTick(other, this, TICK_RATE);
                level.removeBlock(pos, false);
                return 0;
            }
            return amtToInput;
        }
        if (canDisplace(level, other)) {
            if (!level.getBlockState(other).isAir()) {
                level.destroyBlock(other, true);
            }
            level.setBlock(other, state.setValue(LEVEL, amtToInput - 1), 2);
            level.scheduleTick(other, this, TICK_RATE);
            level.removeBlock(pos, false);
            return 0;
        }
        return amtToInput;
    }
    private int getQuantaValue(BlockGetter level, BlockPos pos) {
        BlockState neighbor = level.getBlockState(pos);
        if (neighbor.isAir()) {
            return 0;
        }
        if (neighbor.getBlock() != this) {
            return -1;
        }
        return neighbor.getValue(LEVEL) + 1;
    }
    private int getQuantaValueBelow(BlockGetter level, BlockPos pos, int belowThis) {
        int quantaRemaining = getQuantaValue(level, pos);
        return quantaRemaining >= belowThis ? -1 : quantaRemaining;
    }
    private boolean canDisplace(BlockGetter level, BlockPos pos) {
        BlockState target = level.getBlockState(pos);
        if (target.isAir()) {
            return true;
        }
        if (target.is(this)) {
            return false;
        }
        if (target.is(ModBlocks.TAINT_FIBRE.get())) {
            return true;
        }
        return target.canBeReplaced();
    }
    @Override
    public boolean canBeReplaced(BlockState state, net.minecraft.world.item.context.BlockPlaceContext context) {
        return state.getValue(LEVEL) < 4;
    }
    @Override
    public void die(Level level, BlockPos pos, BlockState state) {
        level.removeBlock(pos, false);
    }
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int meta = state.getValue(LEVEL);
        if (random.nextInt(44) <= meta) {
            FXDispatcher.INSTANCE.fluxGooFX(
                    pos.getX() + random.nextFloat(),
                    pos.getY() + (meta + 1) / 9.0,
                    pos.getZ() + random.nextFloat());
        }
    }
}
