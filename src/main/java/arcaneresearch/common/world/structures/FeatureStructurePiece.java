package arcaneresearch.common.world.structures;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.init.ModStructures;
import org.jetbrains.annotations.NotNull;

public class FeatureStructurePiece extends StructurePiece {
    private static final ThreadLocal<BoundingBox> CURRENT_CHUNK_BOX = new ThreadLocal<>();
    private static final ThreadLocal<BlockPos> CURRENT_ORIGIN = new ThreadLocal<>();

    /**
     * The chunk-intersection bounding box for the currently running {@link #postProcess} call.
     * Features that place blocks across multiple chunks should clip to this box so they only
     * write blocks the current WorldGenRegion allows.
     */
    public static BoundingBox currentChunkBox() {
        return CURRENT_CHUNK_BOX.get();
    }

    /**
     * True when the current postProcess call is for the chunk that contains the structure origin.
     * Use this to run one-time side effects (biome painting, loot/spawner setup) once per structure.
     */
    public static boolean isOriginChunk() {
        BoundingBox box = CURRENT_CHUNK_BOX.get();
        BlockPos origin = CURRENT_ORIGIN.get();
        return box == null || origin == null || box.isInside(origin);
    }

    private final ResourceKey<PlacedFeature> featureKey;
    private final BlockPos genPos;

    public FeatureStructurePiece(ResourceKey<PlacedFeature> featureKey, BoundingBox box, BlockPos genPos) {
        super(ModStructures.FEATURE_PIECE.get(), 0, box);
        this.featureKey = featureKey;
        this.genPos = genPos == null ? BlockPos.ZERO : genPos;
    }

    public FeatureStructurePiece(CompoundTag tag) {
        super(ModStructures.FEATURE_PIECE.get(), tag);
        ResourceKey<PlacedFeature> key = null;
        try {
            String raw = tag.getStringOr("Feature", "");
            if (!raw.isEmpty()) {
                Identifier loc = Identifier.tryParse(raw);
                if (loc != null) {
                    key = ResourceKey.create(Registries.PLACED_FEATURE, loc);
                }
            }
        } catch (Exception ignored) {
        }
        this.featureKey = key;
        this.genPos = BlockPos.of(tag.getLongOr("Pos", 0L));
    }

    @Override
    protected void addAdditionalSaveData(@NotNull StructurePieceSerializationContext context, @NotNull CompoundTag tag) {
        if (this.featureKey != null) {
            tag.putString("Feature", this.featureKey.identifier().toString());
        }
        if (this.genPos != null) {
            tag.putLong("Pos", this.genPos.asLong());
        }
    }

    @Override
    public void postProcess(@NotNull WorldGenLevel level, @NotNull StructureManager structureManager, @NotNull ChunkGenerator generator,
                            @NotNull RandomSource random, @NotNull BoundingBox box, @NotNull ChunkPos chunkPos, @NotNull BlockPos pos) {
        if (this.featureKey == null || this.genPos == null) {
            return;
        }
        try {
            PlacedFeature placed = level.registryAccess()
                    .lookupOrThrow(Registries.PLACED_FEATURE)
                    .get(this.featureKey).map(net.minecraft.core.Holder::value).orElse(null);
            if (placed == null) {
                Arcaneresearch.LOGGER.warn("FeatureStructurePiece: missing placed feature {}",
                        this.featureKey.identifier());
                return;
            }
            BoundingBox previousBox = CURRENT_CHUNK_BOX.get();
            BlockPos previousOrigin = CURRENT_ORIGIN.get();
            CURRENT_CHUNK_BOX.set(box);
            CURRENT_ORIGIN.set(this.genPos);
            try {
                placed.place(level, generator, random, this.genPos);
            } finally {
                if (previousBox == null) {
                    CURRENT_CHUNK_BOX.remove();
                } else {
                    CURRENT_CHUNK_BOX.set(previousBox);
                }
                if (previousOrigin == null) {
                    CURRENT_ORIGIN.remove();
                } else {
                    CURRENT_ORIGIN.set(previousOrigin);
                }
            }
        } catch (Exception e) {
            Arcaneresearch.LOGGER.warn("FeatureStructurePiece: failed to place {}", this.featureKey, e);
        }
    }

    @Override
    public @NotNull StructurePieceType getType() {
        return ModStructures.FEATURE_PIECE.get();
    }
}