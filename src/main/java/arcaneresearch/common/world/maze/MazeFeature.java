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

    public static synchronized void ensureMaze(ServerLevel level) {
        ConcurrentHashMap<CellLoc, Short> labyrinth = MazeHandler.labyrinth;
        int start = SIZE / 2 + 1;
        if (labyrinth != null && !labyrinth.isEmpty()) {
            if (MazeHandler.get(new CellLoc(start, start)) != null) {
                return;
            }
            // Maze saved by an older, smaller world: its arrival cell no longer matches.
            MazeHandler.clear();
        }
        if (level == null) {
            return;
        }
        MazeThread.generate(level, start, start, SIZE, SIZE);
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