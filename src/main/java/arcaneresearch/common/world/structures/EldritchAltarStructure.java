package arcaneresearch.common.world.structures;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.tiles.aura.EldritchAltarTile;
import arcaneresearch.common.tiles.misc.TileBanner;
import arcaneresearch.init.ModBlocks;
import org.jetbrains.annotations.NotNull;

import java.io.InputStream;

public final class EldritchAltarStructure {
    public static final String PAVEMENT = "arcaneresearch:ancient_stone";
    public static final String ALTAR_SEAT = "arcaneresearch:eldritch_stone_tile";
    public static final String OBELISK = "arcaneresearch:eldritch_pillar";
    public static final String OBELISK_CAP = "arcaneresearch:eldritch_stone_tile";

    private static final int[][] BANNER_SIDES = {
            {-3, 0, 12},
            {3, 0, 4},
            {0, -3, 0},
            {0, 3, 8}
    };

    private EldritchAltarStructure() {
    }

    public static boolean isValidGround(LevelAccessor level, BlockPos pos) {
        if (level == null || pos == null) {
            return false;
        }
        BlockState above = level.getBlockState(pos.above());
        if (!above.isAir() && !above.canBeReplaced()) {
            return false;
        }
        BlockState ground = level.getBlockState(pos);
        return ground.is(Blocks.SNOW) || ground.is(Blocks.SNOW_BLOCK)
                || StructureHelper.isSurfaceGround(ground);
    }

    public static boolean canGenerate(LevelAccessor level, int x, int y, int z) {
        if (level == null) {
            return false;
        }

        int groundY = y - 1;
        return isValidGround(level, new BlockPos(x - 3, groundY, z - 3))
                && isValidGround(level, new BlockPos(x, groundY, z))
                && isValidGround(level, new BlockPos(x + 3, groundY, z))
                && isValidGround(level, new BlockPos(x + 3, groundY, z + 3))
                && isValidGround(level, new BlockPos(x, groundY, z + 3));
    }

    public static boolean generate(LevelAccessor level, BlockPos center, RandomSource random) {
        if (level == null || center == null || random == null) {
            return false;
        }
        // Procedural fallback is not chunk-clipped; only run it once from the origin chunk.
        if (!FeatureStructurePiece.isOriginChunk()) {
            return true;
        }
        int i = center.getX();
        int j = center.getY();
        int k = center.getZ();
        if (!canGenerate(level, i, j, k)) {
            return false;
        }

        BlockState pavement = StructureHelper.state(PAVEMENT);
        BlockState altarSeat = StructureHelper.state(ALTAR_SEAT);
        BlockState obelisk = StructureHelper.state(OBELISK);
        BlockState cap = StructureHelper.state(OBELISK_CAP);
        BlockState altar = StructureHelper.state("arcaneresearch:eldritch_altar");
        BlockState netherrack = Blocks.NETHERRACK.defaultBlockState();

        for (int x = i - 3; x <= i + 3; x++) {
            for (int z = k - 3; z <= k + 3; z++) {
                if ((x != i - 3 && x != i + 3) || (z != k - 3 && z != k + 3)) {
                    for (int q = -4; q < 5; q++) {
                        BlockPos current = new BlockPos(x, j + q, z);
                        if (q <= 0 && StructureHelper.replaceable(level, current)) {
                            if (random.nextInt(4) == 0) {
                                StructureHelper.set(level, current, netherrack);
                            } else {
                                StructureHelper.set(level, current, pavement);
                            }
                        }
                        if (q > 0) {
                            StructureHelper.clearAbove(level, current);
                        }
                    }
                    if (x == i && z == k) {
                        BlockPos altarPos = new BlockPos(x, j + 1, z);
                        StructureHelper.set(level, altarPos, altar);
                        StructureHelper.set(level, new BlockPos(x, j, z), pavement);

                        int r = random.nextInt(10);
                        if (r >= 1 && r <= 4) {
                            placeBanners(level, altarPos);
                            configureAltar(level, altarPos, (byte) 0);
                        } else if (r == 6 || r == 7) {
                            configureAltar(level, altarPos, (byte) 1);
                        }
                        StructureHelper.set(level, new BlockPos(x, j + 3, z), obelisk);
                        StructureHelper.set(level, new BlockPos(x, j + 4, z), obelisk);
                        StructureHelper.set(level, new BlockPos(x, j + 5, z), obelisk);
                        StructureHelper.set(level, new BlockPos(x, j + 6, z), obelisk);
                        StructureHelper.set(level, new BlockPos(x, j + 7, z), obelisk);
                    } else if (isEdgeObelisk(x - i, z - k)) {
                        StructureHelper.set(level, new BlockPos(x, j, z), pavement);
                        StructureHelper.set(level, new BlockPos(x, j + 1, z), cap);
                    }
                }
            }
        }
        fillFoundation(level, new BlockPos(i - 3, j - 4, k - 3), 7, 7, random);
        return true;
    }

    static boolean isEdgeObelisk(int dx, int dz) {
        return ((Math.abs(dx) == 3 && Math.abs(dz) % 2 == 1)
                || (Math.abs(dz) == 3 && Math.abs(dx) % 2 == 1))
                && Math.abs(dx) != Math.abs(dz);
    }

    static void placeBanners(LevelAccessor level, BlockPos altar) {
        if (level == null || altar == null) {
            return;
        }
        net.minecraft.world.level.levelgen.structure.BoundingBox clip = FeatureStructurePiece.currentChunkBox();
        for (int[] side : BANNER_SIDES) {
            BlockPos pos = altar.offset(side[0], 0, side[1]);
            if (clip != null && !clip.isInside(pos)) {
                continue;
            }
            if (level.getBlockState(pos).isAir()) {
                BlockState bannerState = ModBlocks.BANNER_CRIMSON_CULT.get().defaultBlockState()
                        .setValue(BlockStateProperties.ROTATION_16, side[2]);
                StructureHelper.set(level, pos, bannerState);
                if (level.getBlockEntity(pos) instanceof TileBanner banner) {
                    banner.setBannerFacing((byte) side[2]);
                }
            }
        }
    }

    private static void configureAltar(LevelAccessor level, BlockPos altarPos, byte spawnType) {
        if (level == null || altarPos == null) return;
        if (level.getBlockEntity(altarPos) instanceof EldritchAltarTile altar) {
            altar.setSpawner(true);
            altar.setSpawnType(spawnType);
        }
    }

    private static void configureGeneratedAltars(LevelAccessor level, BlockPos origin, Vec3i size, RandomSource random) {
        if (level == null || origin == null || size == null || random == null) return;
        net.minecraft.world.level.levelgen.structure.BoundingBox clip = FeatureStructurePiece.currentChunkBox();
        for (int x = 0; x < size.getX(); x++) {
            for (int y = 0; y < size.getY(); y++) {
                for (int z = 0; z < size.getZ(); z++) {
                    BlockPos pos = origin.offset(x, y, z);
                    if (clip != null && !clip.isInside(pos)) {
                        continue;
                    }
                    if (level.getBlockEntity(pos) instanceof EldritchAltarTile altar && !altar.isSpawner()) {
                        int r = random.nextInt(10);
                        if (r >= 1 && r <= 4) {
                            placeBanners(level, pos);
                            altar.setSpawner(true);
                            altar.setSpawnType((byte) 0);
                        } else if (r == 6 || r == 7) {
                            altar.setSpawner(true);
                            altar.setSpawnType((byte) 1);
                        }
                    }
                }
            }
        }
    }

    private static void applyEerieBiome(WorldGenLevel level, BlockPos center, int radius) {
        if (level == null || center == null) return;
        try {
            ResourceKey<Biome> key = ResourceKey.create(Registries.BIOME,
                    Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "eerie"));
            Holder<Biome> eerie = level.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(key);
            int rSq = radius * radius;
            int minX = center.getX() - radius;
            int maxX = center.getX() + radius;
            int minZ = center.getZ() - radius;
            int maxZ = center.getZ() + radius;
            int minChunkX = minX >> 4;
            int maxChunkX = maxX >> 4;
            int minChunkZ = minZ >> 4;
            int maxChunkZ = maxZ >> 4;

            for (int cx = minChunkX; cx <= maxChunkX; cx++) {
                for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                    final ChunkAccess chunk;
                    try {
                        // Only touch chunks already available in this generation context.
                        if (!level.hasChunk(cx, cz)) {
                            continue;
                        }
                        chunk = level.getChunk(cx, cz);
                    } catch (Exception ignored) {
                        // WorldGenRegion may deny chunks outside its accessible range.
                        continue;
                    }

                    boolean changed = false;
                    int chunkMinX = chunk.getPos().getMinBlockX();
                    int chunkMinZ = chunk.getPos().getMinBlockZ();
                    int minSectionY = chunk.getMinSectionY();
                    int maxSectionY = chunk.getMaxSectionY();
                    for (int sy = minSectionY; sy <= maxSectionY; sy++) {
                        int secMinX = chunkMinX;
                        int secMinY = net.minecraft.core.SectionPos.sectionToBlockCoord(sy);
                        int secMinZ = chunkMinZ;
                        if (!intersectsCircle(secMinX, secMinZ, 16, 16, center.getX(), center.getZ(), rSq)) {
                            continue;
                        }
                        var section = chunk.getSection(chunk.getSectionIndexFromSectionY(sy));
                        net.minecraft.world.level.chunk.PalettedContainerRO<Holder<Biome>> oldBiomes = section.getBiomes();
                        final int fSecMinX = secMinX;
                        final int fSecMinY = secMinY;
                        final int fSecMinZ = secMinZ;
                        // 26.4 biome storage is 16x16x16 block-indexed (Strategy.createForBiomes).
                        // fillBiome is the public mutation API; direct PalettedContainerRO casts are unsafe.
                        section.fillBiome((bx, by, bz) -> {
                            int dx = bx - center.getX();
                            int dz = bz - center.getZ();
                            if ((dx * dx + dz * dz) <= rSq) {
                                return eerie;
                            }
                            return oldBiomes.get(bx - fSecMinX, by - fSecMinY, bz - fSecMinZ);
                        }, secMinX, secMinY, secMinZ);
                        changed = true;
                    }
                    if (changed) {
                        chunk.markUnsaved();
                    }
                }
            }
        } catch (Exception e) {
            Arcaneresearch.LOGGER.warn("Failed to apply eerie biome around eldritch altar at {}", center, e);
        }
    }

    private static boolean intersectsCircle(int minX, int minZ, int sizeX, int sizeZ, int centerX, int centerZ, int rSq) {
        int closestX = clamp(centerX, minX, minX + sizeX - 1);
        int closestZ = clamp(centerZ, minZ, minZ + sizeZ - 1);
        int dx = closestX - centerX;
        int dz = closestZ - centerZ;
        return (dx * dx + dz * dz) <= rSq;
    }

    private static int clamp(int v, int min, int max) {
        return v < min ? min : Math.min(v, max);
    }

    private static volatile StructureTemplate templateCache;

    public static class Feature implements net.minecraft.world.level.levelgen.feature.Feature {
        public static final MapCodec<Feature> CODEC = MapCodec.unit(Feature::new);

        public Feature() {
        }

        @Override
        public MapCodec<Feature> codec() {
            return CODEC;
        }

        @Override
        public boolean place(@NotNull WorldGenLevel level, @NotNull ChunkGenerator chunkGenerator,
                             @NotNull RandomSource random, @NotNull BlockPos origin) {
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG,
                    origin.getX(), origin.getZ());
            BlockPos base = new BlockPos(origin.getX(), y, origin.getZ());
            boolean placed = placeFromTemplate(level, base, random);
            if (!placed) {
                // Template missing/broken: last-resort procedural stub so the structure is not absent.
                placed = generate(level, base, random);
            }
            if (placed && FeatureStructurePiece.isOriginChunk()) {
                applyEerieBiome(level, base, 15);
            }
            return placed;
        }
    }

    private static boolean placeFromTemplate(WorldGenLevel level, BlockPos base, RandomSource random) {
        StructureTemplate template = loadTemplate(level);
        if (template == null) {
            return false;
        }
        try {
            Vec3i size = template.getSize();
            if (size.equals(Vec3i.ZERO)) {
                return false;
            }

            BlockPos origin = base.offset(-size.getX() / 2, 0, -size.getZ() / 2);
            clearPlace(level, origin, size);
            StructurePlaceSettings settings = new StructurePlaceSettings()
                    .setMirror(Mirror.NONE)
                    .setIgnoreEntities(true);
            net.minecraft.world.level.levelgen.structure.BoundingBox clip = FeatureStructurePiece.currentChunkBox();
            if (clip != null) {
                settings.setBoundingBox(clip);
            }
            boolean placed = template.placeInWorld(level, origin, BlockPos.ZERO, settings, random,
                    Block.UPDATE_CLIENTS);
            if (placed) {
                configureGeneratedAltars(level, origin, size, random);
                fillFoundation(level, origin, size.getX(), size.getZ(), random);
            } else {
                Arcaneresearch.LOGGER.warn("Eldritch altar template placeInWorld returned false at {}", base);
            }
            return placed;
        } catch (Exception e) {
            Arcaneresearch.LOGGER.warn("Failed to place eldritch altar structure template", e);
            return false;
        }
    }

    private static void fillFoundation(LevelAccessor level, BlockPos origin, int sizeX, int sizeZ, RandomSource random) {
        BlockState support = StructureHelper.state("arcaneresearch:eldritch_stone_tile");
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        net.minecraft.world.level.levelgen.structure.BoundingBox clip = FeatureStructurePiece.currentChunkBox();
        for (int x = 0; x < sizeX; x++) {
            for (int z = 0; z < sizeZ; z++) {
                int wx = origin.getX() + x;
                int wz = origin.getZ() + z;
                if (clip != null && (wx < clip.minX() || wx > clip.maxX() || wz < clip.minZ() || wz > clip.maxZ())) {
                    continue;
                }
                int y = origin.getY() - 1;
                int depth = 0;
                while (y > level.getMinY() + 2 && depth < 64) {
                    p.set(wx, y, wz);
                    BlockState st = level.getBlockState(p);
                    if (st.isAir() || st.canBeReplaced() || !st.getFluidState().isEmpty()) {
                        level.setBlock(p, support, 2);
                        y--;
                        depth++;
                    } else {
                        break;
                    }
                }
            }
        }
    }

    private static void clearPlace(WorldGenLevel level, BlockPos origin, Vec3i size) {
        final int headroom = 3;
        int maxY = origin.getY() + size.getY() + headroom;
        net.minecraft.world.level.levelgen.structure.BoundingBox clip = FeatureStructurePiece.currentChunkBox();
        for (int x = 0; x < size.getX(); x++) {
            for (int z = 0; z < size.getZ(); z++) {
                int wx = origin.getX() + x;
                int wz = origin.getZ() + z;
                if (clip != null && (wx < clip.minX() || wx > clip.maxX() || wz < clip.minZ() || wz > clip.maxZ())) {
                    continue;
                }
                for (int y = origin.getY(); y < maxY; y++) {
                    if (clip != null && (y < clip.minY() || y > clip.maxY())) {
                        continue;
                    }
                    BlockPos pos = new BlockPos(wx, y, wz);
                    if (!level.getBlockState(pos).isAir()) {
                        level.removeBlock(pos, false);
                    }
                }
            }
        }
    }

    private static StructureTemplate loadTemplate(WorldGenLevel level) {
        StructureTemplate cached = templateCache;
        if (cached != null) {
            return cached;
        }
        synchronized (EldritchAltarStructure.class) {
            if (templateCache != null) {
                return templateCache;
            }
            StructureTemplate loaded = readTemplate(level);
            if (loaded != null) {
                templateCache = loaded;
            }
            return loaded;
        }
    }

    /**
     * Minecraft 26.x parses structure-template palettes through
     * {@link net.minecraft.nbt.NbtUtils#readBlockState}, which expects the modern
     * {@code id}/{@code properties} keys. Templates saved on 1.20.x use
     * {@code Name}/{@code Properties} (DataVersion 3465) and would silently turn into AIR,
     * because this class loads the template directly instead of going through the
     * StructureTemplateManager's data fixers. Convert the legacy keys in place.
     */
    private static void upgradeLegacyPaletteKeys(CompoundTag root) {
        convertLegacyPaletteList(root.getListOrEmpty("palette"));
        for (Tag sub : root.getListOrEmpty("palettes")) {
            if (sub instanceof ListTag subList) {
                convertLegacyPaletteList(subList);
            }
        }
    }

    private static void convertLegacyPaletteList(ListTag palette) {
        for (int i = 0; i < palette.size(); i++) {
            CompoundTag entry = palette.getCompoundOrEmpty(i);
            String name = entry.getStringOr("Name", "");
            if (name.isEmpty() || entry.contains("id")) {
                continue;
            }
            entry.putString("id", name);
            entry.remove("Name");
            if (entry.contains("Properties")) {
                entry.put("properties", entry.getCompoundOrEmpty("Properties"));
                entry.remove("Properties");
            }
        }
    }

    private static StructureTemplate readTemplate(WorldGenLevel level) {
        // Direct classpath load is primary: we must convert legacy 1.20.x palette keys
        // (Name/Properties -> id/properties) before parsing, otherwise blocks resolve to AIR.
        StructureTemplate direct = readTemplateFromClasspath(level);
        if (direct != null && !direct.getSize().equals(Vec3i.ZERO)) {
            return direct;
        }

        // Fallback to StructureTemplateManager (in case resource packaging differs).
        try {
            var server = level.getLevel().getServer();
            if (server != null) {
                var opt = server.getStructureTemplateManager()
                        .get(Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "eldritch_altar_structure"));
                if (opt.isPresent() && !opt.get().getSize().equals(Vec3i.ZERO)) {
                    return opt.get();
                }
            }
        } catch (Exception e) {
            Arcaneresearch.LOGGER.debug("StructureTemplateManager lookup failed for eldritch altar template", e);
        }
        return null;
    }

    private static StructureTemplate readTemplateFromClasspath(WorldGenLevel level) {
        String path = "data/" + Arcaneresearch.MODID + "/structure/eldritch_altar_structure.nbt";
        try (InputStream in = EldritchAltarStructure.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                Arcaneresearch.LOGGER.warn("Eldritch altar structure template not found: {}", path);
                return null;
            }
            CompoundTag tag = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
            upgradeLegacyPaletteKeys(tag);
            HolderGetter<Block> blockLookup = level.registryAccess()
                    .lookupOrThrow(Registries.BLOCK);
            return StructureTemplate.load(blockLookup, tag);
        } catch (Exception e) {
            Arcaneresearch.LOGGER.warn("Failed to read eldritch altar structure template {}", path, e);
            return null;
        }
    }
}