package arcaneresearch.common.world.features;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import arcaneresearch.init.ModBlocks;

public class GrassAmbientFeature implements Feature {

    private static final int ATTEMPTS        = 3;
    private static final int CHUNK_OFFSET    = 4;
    private static final int CHUNK_RANGE     = 8;
    private static final int MIN_SEARCH_Y    = 30;
    private static final int SET_BLOCK_FLAGS = 2;

    public static final MapCodec<GrassAmbientFeature> CODEC = MapCodec.unit(GrassAmbientFeature::new);

    @Override
    public MapCodec<GrassAmbientFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        int cornerX = origin.getX() & ~15;
        int cornerZ = origin.getZ() & ~15;

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int a = 0; a < ATTEMPTS; a++) {
            int x = cornerX + CHUNK_OFFSET + random.nextInt(CHUNK_RANGE);
            int z = cornerZ + CHUNK_OFFSET + random.nextInt(CHUNK_RANGE);

            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            cursor.set(x, y, z);

            BlockState state = level.getBlockState(cursor);
            while (cursor.getY() > MIN_SEARCH_Y && !state.is(Blocks.GRASS_BLOCK)) {
                cursor.setY(cursor.getY() - 1);
                state = level.getBlockState(cursor);
            }

            if (state.is(Blocks.GRASS_BLOCK)) {
                level.setBlock(cursor,
                        ModBlocks.GRASS_AMBIENT.get().defaultBlockState(),
                        SET_BLOCK_FLAGS);
                return true;
            }
        }
        return false;
    }
}
