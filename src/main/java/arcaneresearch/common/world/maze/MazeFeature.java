package arcaneresearch.common.world.maze;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ConcurrentHashMap;

public class MazeFeature extends Feature<NoneFeatureConfiguration> {
    public static final ResourceKey<Level> DIMENSION = ResourceKey.create(
            Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath("arcaneresearch", "outer_lands"));

    public static final int SIZE = 22;
    public static final int FLOOR_Y = 50;

    public MazeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public static void ensureMaze(ServerLevel level) {
        int start = SIZE / 2 + 1;
        // Fast path for the common case: every maze chunk used to enter a synchronized
        // method and serialize all worldgen workers on this single monitor.
        if (MazeHandler.isGenerated()) {
            return;
        }
        if (level == null) {
            return;
        }
        synchronized (MazeFeature.class) {
            if (MazeHandler.isGenerated()) {
                return;
            }
            ConcurrentHashMap<CellLoc, Short> labyrinth = MazeHandler.labyrinth;
            if (labyrinth != null && !labyrinth.isEmpty()) {
                if (MazeHandler.get(new CellLoc(start, start)) != null) {
                    // Maze was loaded from disk; nothing to generate.
                    MazeHandler.markGenerated();
                    return;
                }
                // Maze saved by an older, smaller world: its arrival cell no longer matches.
                MazeHandler.clear();
            }
            MazeThread.generate(level, start, start, SIZE, SIZE);
            MazeHandler.markGenerated();
        }
    }

    @Override
    public boolean place(@NotNull FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel worldGen = context.level();
        ServerLevel level = worldGen.getLevel();
        if (DIMENSION == null || !DIMENSION.equals(level.dimension())) {
            return false;
        }
        ensureMaze(level);

        BlockPos origin = context.origin();
        RandomSource random = context.random();
        MazeHandler.generateEldritch(worldGen, random,
                origin.getX() >> 4, origin.getZ() >> 4);
        return true;
    }
}