package arcaneresearch.common.blocks.devices;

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
import net.minecraft.world.level.block.SoundType;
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

/**
 * The redstone relay: a configurable, directional redstone diode.
 *
 * <p>It is the modern counterpart of Thaumcraft's {@code BlockRedstoneRelay} and
 * behaves like a vanilla repeater with two adjustable values:</p>
 * <ul>
 *   <li>the <em>input threshold</em> - the minimum input signal (1..15) that turns
 *       the relay on;</li>
 *   <li>the <em>output strength</em> - the signal (1..15) emitted on the output
 *       side while the relay is on.</li>
 * </ul>
 *
 * <p>Right-clicking the input or output dial with an empty hand (or any item) cycles
 * the corresponding value. Both values live in {@link TileRedstoneRelay} and are
 * persisted with the block entity.</p>
 *
 * <h2>Signal contract</h2>
 * <p>This block extends {@link DiodeBlock}, so it follows the vanilla diode rules:</p>
 * <ul>
 *   <li>{@code FACING} points towards the <em>input</em>; the output is on the
 *       opposite side. This is the same convention as vanilla repeaters and
 *       comparators.</li>
 *   <li>The {@code POWERED} state property (serialized as {@code powered}) is set
 *       two game ticks after the input crosses the threshold.</li>
 *   <li>While powered, the relay emits both a weak and a strong signal of
 *       {@link TileRedstoneRelay#getOutputStrength()} on the output side only.</li>
 * </ul>
 *
 * <p>The block has a flat two pixel plate as its collision-independent outline,
 * plus the two protruding dials; see {@link RelayDialGeometry}. Its collision shape
 * remains a full cube, matching the original Thaumcraft block.</p>
 */
public class BlockRedstoneRelay extends DiodeBlock implements EntityBlock {

    /** Delay in game ticks between an input change and the output change. */
    public static final int TICK_DELAY = 2;

    /** Full-cube collision, matching the original block's default collision box. */
    private static final VoxelShape COLLISION_SHAPE = Shapes.block();

    /**
     * Creates a redstone relay with the original Thaumcraft material properties:
     * instant to break, wooden sound and no occlusion.
     */
    public BlockRedstoneRelay() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.NONE)
                .strength(0.0F)
                .sound(SoundType.WOOD)
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    /**
     * Computes the placement facing and rejects unsupported positions.
     *
     * <p>By default the input faces the player (the output points away); sneaking
     * reverses that, exactly like the original block. The relay can only be placed
     * on a block with a sturdy top face.</p>
     */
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

    /**
     * The relay only needs a sturdy block below it, like a repeater on a slab.
     *
     * @param state  the relay state
     * @param level  the level being queried
     * @param pos    the relay position
     * @return {@code true} if the block below has a sturdy top face
     */
    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return canSupportRigidBlock(level, pos.below());
    }

    /**
     * Turns the relay on when the input signal reaches the configured threshold.
     *
     * <p>The threshold is read from the block entity; if the block entity is not
     * available yet (for example while a chunk is being loaded) the default
     * threshold of one is used.</p>
     */
    @Override
    protected boolean shouldTurnOn(Level level, BlockPos pos, BlockState state) {
        int threshold = level.getBlockEntity(pos) instanceof TileRedstoneRelay relay
                ? relay.getInputThreshold()
                : TileRedstoneRelay.DEFAULT_INPUT_THRESHOLD;
        return this.getInputSignal(level, pos, state) >= threshold;
    }

    /**
     * Returns the strength emitted while the relay is powered.
     *
     * <p>The value comes from the block entity's output dial. A missing block
     * entity yields zero, which is safe during chunk loading.</p>
     */
    @Override
    protected int getOutputSignal(BlockGetter level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(pos) instanceof TileRedstoneRelay relay
                ? relay.getOutputStrength()
                : 0;
    }

    /** {@inheritDoc} The relay uses the same two tick delay as a repeater. */
    @Override
    protected int getDelay(BlockState state) {
        return TICK_DELAY;
    }

    /**
     * Returns the clickable shape: the plate plus both dials.
     *
     * <p>Adding the dials to the selection shape is what makes them directly
     * clickable in the modern ray-tracing pipeline; the original implementation
     * achieved the same with a custom ray tracer.</p>
     */
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return RelayDialGeometry.selectionShape(state.getValue(FACING));
    }

    /** Keeps the original full-cube collision box. */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISION_SHAPE;
    }

    /**
     * Handles dial clicks.
     *
     * <p>A click on the output dial increases the output strength; a click on the
     * input dial increases the input threshold. Both wrap from 15 back to 1 and
     * immediately re-evaluate the relay's redstone state. The sound is only played
     * on the server, which then sends it to nearby clients.</p>
     */
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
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

        if (!level.isClientSide) {
            if (dial == RelayDialGeometry.Dial.OUTPUT) {
                relay.increaseOutput();
            } else {
                relay.increaseInput();
            }
            level.playSound(null, pos, ModSounds.KEY.get(), SoundSource.BLOCKS, 0.5F, 1.0F);
            this.checkTickOnNeighbor(level, pos, state);
            this.updateNeighborsInFront(level, pos, state);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileRedstoneRelay(ModBlockEntities.REDSTONE_RELAY.get(), pos, state);
    }
}
