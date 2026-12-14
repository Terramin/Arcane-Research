package arcaneresearch.api.aspects;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.ProfileCategory;

import java.lang.reflect.Method;

public class AspectSourceHelper {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.AURA);
    // TODO: replace reflection with an SPI interface.
    private static volatile Method drainEssentiaMethod;
    private static volatile Method findEssentiaMethod;

    public static boolean drainEssentia(BlockEntity blockEntity, Aspect aspect, Direction direction, int range) {
        try {
            Method method = drainEssentiaMethod;
            if (method == null) {
                Class<?> handlerClass = Class.forName("arcaneresearch.common.lib.events.EssentiaHandler");
                method = handlerClass.getMethod("drainEssentia",
                        BlockEntity.class, Aspect.class, Direction.class, int.class, int.class);
                drainEssentiaMethod = method;
            }
            return (Boolean) method.invoke(null, blockEntity, aspect, direction, range, 0);
        } catch (Exception ex) {
            LOGGER.warn("[Arcaneresearch API] Could not invoke arcaneresearch.common.lib.events.EssentiaHandler method drainEssentia: " + ex);
        }
        return false;
    }

    public static boolean findEssentia(BlockEntity blockEntity, Aspect aspect, Direction direction, int range) {
        try {
            Method method = findEssentiaMethod;
            if (method == null) {
                Class<?> handlerClass = Class.forName("arcaneresearch.common.lib.events.EssentiaHandler");
                method = handlerClass.getMethod("findEssentia",
                        BlockEntity.class, Aspect.class, Direction.class, int.class, boolean.class);
                findEssentiaMethod = method;
            }
            return (Boolean) method.invoke(null, blockEntity, aspect, direction, range, false);
        } catch (Exception ex) {
            LOGGER.warn("[Arcaneresearch API] Could not invoke arcaneresearch.common.lib.events.EssentiaHandler method findEssentia: " + ex);
        }
        return false;
    }
}
