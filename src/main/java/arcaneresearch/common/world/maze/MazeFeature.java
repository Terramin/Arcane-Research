package arcaneresearch.common.world.maze;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ConcurrentHashMap;

public class MazeFeature implements Feature {
    public static final ResourceKey<Level> DIMENSION = ResourceKey.create(
            Registries.DIMENSION,
            Identifier.fromNamespaceAndPath("arcaneresearch", "outer_lands"));

    public static final int SIZE = 22;
    public static final int FLOOR_Y = 50;

    public static final MapCodec<MazeFeature> CODEC = MapCodec.unit(MazeFeature::new);

    public MazeFeature() {
    }

    @Override
    public MapCodec<MazeFeature> codec() {
        return CODEC;
    }

    public static void ensureMaze(ServerLevel level) {
        int start = SIZE / 2 + 1;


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

                    MazeHandler.markGenerated();
                    return;
                }

                MazeHandler.clear();
            }
            MazeThread.generate(level, start, start, SIZE, SIZE);
            MazeHandler.markGenerated();
        }
    }

    @Override
    public boolean place(@NotNull WorldGenLevel worldGen, @NotNull ChunkGenerator chunkGenerator,
                         @NotNull RandomSource random, @NotNull BlockPos origin) {
        ServerLevel level = worldGen.getLevel();
        if (DIMENSION == null || !DIMENSION.equals(level.dimension())) {
            return false;
        }
        ensureMaze(level);

        MazeHandler.generateEldritch(worldGen, random,
                origin.getX() >> 4, origin.getZ() >> 4);
        return true;
    }
}