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






















public final class LiquidAspectState {

     
    public static final int MAX_ASPECT_ID = 127;

     
    public static final IntegerProperty LEVEL =
            IntegerProperty.create("level", 0, LiquidAspectRules.BLOCK_CAPACITY - 1);

     
    public static final IntegerProperty ASPECT_ID =
            IntegerProperty.create("aspect", 0, MAX_ASPECT_ID);






    public static final BooleanProperty FLOWING = BooleanProperty.create("flowing");

    private static List<Aspect> aspectCache = List.of();

    private LiquidAspectState() {
    }





    public static List<Aspect> aspects() {
        Collection<Aspect> all = AspectRegistry.all();
        if (all.size() != aspectCache.size()) {
            aspectCache = List.copyOf(all);
        }
        return aspectCache;
    }





    public static int aspectIndex(@Nullable Aspect aspect) {
        if (aspect == null) {
            return 0;
        }
        int index = aspects().indexOf(aspect);
        return index < 0 ? 0 : Math.min(index, MAX_ASPECT_ID);
    }





    @Nullable
    public static Aspect aspectByIndex(int index) {
        List<Aspect> all = aspects();
        if (all.isEmpty()) {
            return null;
        }
        return all.get(Math.max(0, Math.min(index, Math.min(all.size() - 1, MAX_ASPECT_ID))));
    }

     
    @Nullable
    public static Aspect getAspect(BlockState state) {
        return state.getBlock() instanceof BlockLiquidAspect && state.hasProperty(ASPECT_ID)
                ? aspectByIndex(state.getValue(ASPECT_ID))
                : null;
    }

     
    public static int getAmount(BlockState state) {
        return state.getBlock() instanceof BlockLiquidAspect && state.hasProperty(LEVEL)
                ? state.getValue(LEVEL) + 1
                : 0;
    }

     
    public static boolean isFlowing(BlockState state) {
        return state.getBlock() instanceof BlockLiquidAspect
                && state.hasProperty(FLOWING)
                && state.getValue(FLOWING);
    }

     
    public static BlockState withFlowing(BlockState state, boolean flowing) {
        return state.getBlock() instanceof BlockLiquidAspect && state.hasProperty(FLOWING)
                ? state.setValue(FLOWING, flowing)
                : state;
    }

     
    public static BlockState withAmount(BlockState state, int amount) {
        int clamped = Math.max(1, Math.min(amount, LiquidAspectRules.BLOCK_CAPACITY));
        return state.getBlock() instanceof BlockLiquidAspect && state.hasProperty(LEVEL)
                ? state.setValue(LEVEL, clamped - 1)
                : state;
    }

     
    public static BlockState withAspect(BlockState state, @Nullable Aspect aspect) {
        if (aspect == null) {
            return state;
        }
        return state.getBlock() instanceof BlockLiquidAspect && state.hasProperty(ASPECT_ID)
                ? state.setValue(ASPECT_ID, aspectIndex(aspect))
                : state;
    }
}
