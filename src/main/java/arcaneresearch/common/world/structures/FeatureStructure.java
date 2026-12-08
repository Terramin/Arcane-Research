package arcaneresearch.common.world.structures;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import arcaneresearch.init.ModStructures;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class FeatureStructure extends Structure {
    public static final Codec<FeatureStructure> CODEC = RecordCodecBuilder.<FeatureStructure>create(instance ->
            instance.group(
                    settingsCodec(instance),
                    ResourceKey.codec(Registries.PLACED_FEATURE).fieldOf("feature")
                            .forGetter((FeatureStructure s) -> s.featureKey),
                    Codec.INT.fieldOf("box_half_width").forGetter((FeatureStructure s) -> s.boxHalfWidth),
                    Codec.INT.fieldOf("box_height_up").forGetter((FeatureStructure s) -> s.boxHeightUp),
                    Codec.INT.fieldOf("box_height_down").forGetter((FeatureStructure s) -> s.boxHeightDown)
            ).apply(instance, FeatureStructure::new));

    private final ResourceKey<PlacedFeature> featureKey;
    private final int boxHalfWidth;
    private final int boxHeightUp;
    private final int boxHeightDown;

    public FeatureStructure(StructureSettings settings, ResourceKey<PlacedFeature> featureKey,
                            int boxHalfWidth, int boxHeightUp, int boxHeightDown) {
        super(settings);
        this.featureKey = featureKey;
        this.boxHalfWidth = boxHalfWidth;
        this.boxHeightUp = boxHeightUp;
        this.boxHeightDown = boxHeightDown;
    }

    @Override
    public @NotNull Optional<GenerationStub> findGenerationPoint(@NotNull GenerationContext context) {
        ChunkPos chunkPos = context.chunkPos();
        LevelHeightAccessor heightAccessor = context.heightAccessor();
        ChunkGenerator chunkGenerator = context.chunkGenerator();
        RandomState randomState = context.randomState();

        int x = chunkPos.getMiddleBlockX();
        int z = chunkPos.getMiddleBlockZ();
        int min = heightAccessor.getMinBuildHeight();
        int max = heightAccessor.getMaxBuildHeight();

        int y = chunkGenerator.getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG,
                heightAccessor, randomState);

        int halfWidth = this.boxHalfWidth;
        ResourceKey<PlacedFeature> key = this.featureKey;

        if (y < min + 2 || y > max - 20) {
            // Void / empty dimension (e.g. the Outer Lands flat world): there is no terrain
            // surface to validate against, so fall back to a fixed Y like the original code did.
            int flat = min + 2;
            if (flat > max - 20) {
                return Optional.empty();
            }
            BlockPos flatPos = new BlockPos(x, flat, z);
            BoundingBox flatBox = new BoundingBox(x - halfWidth, flat - this.boxHeightDown, z - halfWidth,
                    x + halfWidth, flat + this.boxHeightUp, z + halfWidth);
            return Optional.of(new GenerationStub(flatPos,
                    builder -> builder.addPiece(new FeatureStructurePiece(key, flatBox, flatPos))));
        }

        // Validate center and corners of the footprint (matches original
        // WorldGenMound 5-point validity check) to avoid placing on slopes
        // where parts of the structure would hang in the air.
        int hw = Math.max(2, this.boxHalfWidth);
        int[][] sampleOffsets = {
                {0, 0},
                {hw / 2, hw / 2},
                {hw, 0},
                {hw, hw},
                {0, hw}
        };
        for (int[] off : sampleOffsets) {
            int sx = x + off[0];
            int sz = z + off[1];
            int sy = chunkGenerator.getBaseHeight(sx, sz, Heightmap.Types.WORLD_SURFACE_WG,
                    heightAccessor, randomState);
            if (Math.abs(sy - y) > 3) {
                return Optional.empty();
            }
            if (sy < min + 2 || sy > max - 20) {
                return Optional.empty();
            }
            NoiseColumn column = chunkGenerator.getBaseColumn(sx, sz, heightAccessor, randomState);
            int blockY = sy - 1;
            if (blockY < min) {
                return Optional.empty();
            }
            BlockState topState;
            try {
                topState = column.getBlock(blockY);
            } catch (Exception ignored) {
                return Optional.empty();
            }
            if (!topState.getFluidState().isEmpty() || topState.isAir()) {
                return Optional.empty();
            }
        }

        BlockPos pos = new BlockPos(x, y, z);
        BoundingBox box = new BoundingBox(x - halfWidth, y - this.boxHeightDown, z - halfWidth,
                x + halfWidth, y + this.boxHeightUp, z + halfWidth);
        return Optional.of(new GenerationStub(pos,
                builder -> builder.addPiece(new FeatureStructurePiece(key, box, pos))));
    }

    @Override
    public @NotNull StructureType<?> type() {
        return ModStructures.FEATURE.get();
    }
}
