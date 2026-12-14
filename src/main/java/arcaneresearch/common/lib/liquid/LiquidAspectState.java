package arcaneresearch.common.lib.liquid;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectRegistry;
import arcaneresearch.common.blocks.misc.BlockLiquidAspect;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.List;

/**
 * Block-state encoding shared by every liquid aspect block.
 *
 * <p>A block state stores two independent values:</p>
 * <ul>
 *     <li>{@link #LEVEL} - the amount, 0-based; level + 1 is the number of
 *     aspects (1..{@link LiquidAspectRules#BLOCK_CAPACITY});</li>
 *     <li>{@link #ASPECT_ID} - the index of the aspect in
 *     {@link AspectRegistry} registration order;</li>
 *     <li>{@link #FLOWING} - whether the liquid is still moving, used to
 *     select the flowing or still fluid texture.</li>
 * </ul>
 *
 * <p>Keeping the aspect in the block state instead of a block entity makes
 * the client tint independent of block entity synchronisation: the fluid
 * renderer can resolve the colour from the state it is already rendering.</p>
 *
 * <p>The registry is append-only after mod initialisation, so an index stays
 * valid for the lifetime of a world. {@link #MAX_ASPECT_ID} bounds the property
 * range; aspects beyond it share the last id.</p>
 */
public final class LiquidAspectState {

    /** Highest aspect index representable in a block state. */
    public static final int MAX_ASPECT_ID = 127;

    /** Amount of the liquid, 0-based (level + 1 aspects). */
    public static final IntegerProperty LEVEL =
            IntegerProperty.create("level", 0, LiquidAspectRules.BLOCK_CAPACITY - 1);

    /** Index of the aspect in {@link AspectRegistry} registration order. */
    public static final IntegerProperty ASPECT_ID =
            IntegerProperty.create("aspect", 0, MAX_ASPECT_ID);

    /**
     * Whether the block is still moving. The fluid state uses it to select
     * the flowing or still texture, so the sprite and its UV rotation always
     * match.
     */
    public static final BooleanProperty FLOWING = BooleanProperty.create("flowing");

    private static List<Aspect> aspectCache = List.of();

    private LiquidAspectState() {
    }

    /**
     * @return all aspects in registration order, refreshed when the registry
     *         grows. The registry is append-only, so existing ids stay valid.
     */
    public static List<Aspect> aspects() {
        Collection<Aspect> all = AspectRegistry.all();
        if (all.size() != aspectCache.size()) {
            aspectCache = List.copyOf(all);
        }
        return aspectCache;
    }

    /**
     * @param aspect aspect to encode, may be null
     * @return stable block-state id for the aspect
     */
    public static int aspectIndex(@Nullable Aspect aspect) {
        if (aspect == null) {
            return 0;
        }
        int index = aspects().indexOf(aspect);
        return index < 0 ? 0 : Math.min(index, MAX_ASPECT_ID);
    }

    /**
     * @param index block-state id
     * @return the aspect, or null when the registry is empty
     */
    @Nullable
    public static Aspect aspectByIndex(int index) {
        List<Aspect> all = aspects();
        if (all.isEmpty()) {
            return null;
        }
        return all.get(Mth.clamp(index, 0, Math.min(all.size() - 1, MAX_ASPECT_ID)));
    }

    /** @return the aspect encoded in a liquid aspect block state, or null */
    @Nullable
    public static Aspect getAspect(BlockState state) {
        return state.getBlock() instanceof BlockLiquidAspect && state.hasProperty(ASPECT_ID)
                ? aspectByIndex(state.getValue(ASPECT_ID))
                : null;
    }

    /** @return the aspect amount encoded in a liquid aspect block state, 0 otherwise */
    public static int getAmount(BlockState state) {
        return state.getBlock() instanceof BlockLiquidAspect && state.hasProperty(LEVEL)
                ? state.getValue(LEVEL) + 1
                : 0;
    }

    /** @return whether the block is marked as still moving */
    public static boolean isFlowing(BlockState state) {
        return state.getBlock() instanceof BlockLiquidAspect
                && state.hasProperty(FLOWING)
                && state.getValue(FLOWING);
    }

    /** @return the state with the flowing flag applied */
    public static BlockState withFlowing(BlockState state, boolean flowing) {
        return state.getBlock() instanceof BlockLiquidAspect && state.hasProperty(FLOWING)
                ? state.setValue(FLOWING, flowing)
                : state;
    }

    /** @return the state with a clamped amount */
    public static BlockState withAmount(BlockState state, int amount) {
        int clamped = Mth.clamp(amount, 1, LiquidAspectRules.BLOCK_CAPACITY);
        return state.getBlock() instanceof BlockLiquidAspect && state.hasProperty(LEVEL)
                ? state.setValue(LEVEL, clamped - 1)
                : state;
    }

    /** @return the state with the aspect id applied, or the state itself for a null aspect */
    public static BlockState withAspect(BlockState state, @Nullable Aspect aspect) {
        if (aspect == null) {
            return state;
        }
        return state.getBlock() instanceof BlockLiquidAspect && state.hasProperty(ASPECT_ID)
                ? state.setValue(ASPECT_ID, aspectIndex(aspect))
                : state;
    }
}
