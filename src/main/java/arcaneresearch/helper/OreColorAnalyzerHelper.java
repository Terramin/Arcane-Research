package arcaneresearch.helper;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.HashMap;
import java.util.Map;










public final class OreColorAnalyzerHelper {

    private static final Map<BlockState, Integer> CACHE = new HashMap<>();

    private static MethodHandle clientAnalyzer;
    private static boolean resolved;

    private OreColorAnalyzerHelper() {
    }

    public static int getGeneratedOreColor(BlockState state, Level level, BlockPos pos) {
        if (state == null) {
            return 0xFFFFFF;
        }
        Integer cached = CACHE.get(state);
        if (cached != null) {
            return cached;
        }
        int color = computeColor(state, level, pos);
        CACHE.put(state, color);
        return color;
    }

    public static void invalidateCache() {
        CACHE.clear();
    }

    private static int computeColor(BlockState state, Level level, BlockPos pos) {
        MethodHandle analyzer = clientAnalyzer();
        if (analyzer != null) {
            try {
                return (int) analyzer.invokeExact(state, level, pos);
            } catch (Throwable ignored) {

            }
        }
        return fallbackColor(state);
    }

    private static MethodHandle clientAnalyzer() {
        if (!resolved) {
            resolved = true;
            if (FMLEnvironment.getDist() == Dist.CLIENT) {
                try {
                    Class<?> client = Class.forName(
                            "arcaneresearch.helper.client.OreColorAnalyzerClient",
                            false, OreColorAnalyzerHelper.class.getClassLoader());
                    clientAnalyzer = MethodHandles.publicLookup().findStatic(client,
                            "getGeneratedOreColor",
                            MethodType.methodType(int.class, BlockState.class, Level.class, BlockPos.class));
                } catch (Throwable ignored) {
                }
            }
        }
        return clientAnalyzer;
    }

    private static int fallbackColor(BlockState state) {
        int hash = state.getBlock().getDescriptionId().hashCode();
        int r = (hash) & 0xFF;
        int g = (hash >>> 8) & 0xFF;
        int b = (hash >>> 16) & 0xFF;
        r = (r + 128) / 2;
        g = (g + 128) / 2;
        b = (b + 128) / 2;
        return (r << 16) | (g << 8) | b;
    }
}
