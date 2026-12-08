package arcaneresearch.common.world.maze;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.util.RandomSource;
import arcaneresearch.common.blocks.aura.AuraBlockEntities;
import arcaneresearch.common.blocks.aura.EldritchNothingBlock;
import arcaneresearch.common.tiles.aura.EldritchNothingTile;
import arcaneresearch.common.world.structures.StructureHelper;
import arcaneresearch.init.ModBlocks;

/**
 * Faithful port of the original Thaumcraft 1.7.10
 * {@code thaumcraft.common.lib.world.dim.GenCommon}.
 *
 * <p>Contains the Outer Lands block code tables, block placement logic, decoration queues,
 * corridor/pattern connections and the obelisk placement used by every maze room generator.</p>
 */
public final class GenCommon {
    public static final int BEDROCK = 1;
    public static final int BEDROCK_REPL = 99;
    public static final int STONE = 2;
    public static final int VOID = 8;
    public static final int AIR_REPL = 9;
    public static final int STAIR_DIRECTIONAL = 10;
    public static final int STAIR_DIRECTIONAL_INV = 11;
    public static final int SLAB = 12;
    public static final int DOOR_BLOCK = 15;
    public static final int DOOR_LOCK = 16;
    public static final int VOID_DOOR = 17;
    public static final int ROCK = 18;
    public static final int STONE_NOSPAWN = 19;
    public static final int STONE_TRAPPED = 20;
    public static final int CRUST = 21;

    public static final int[][] PAT_CONNECT = {
            {0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0},
            {1, 8, 8, 8, 8, 8, 8, 8, 8, 8, 1},
            {1, 8, 8, 2, 2, 2, 2, 2, 8, 8, 1},
            {1, 8, 2, 5, 9, 9, 9, 6, 2, 8, 1},
            {1, 8, 2, 9, 9, 9, 9, 9, 2, 8, 1},
            {1, 8, 2, 9, 9, 9, 9, 9, 2, 8, 1},
            {1, 8, 2, 9, 9, 9, 9, 9, 2, 8, 1},
            {1, 8, 2, 3, 9, 9, 9, 4, 2, 8, 1},
            {1, 8, 8, 2, 2, 2, 2, 2, 8, 8, 1},
            {1, 8, 8, 8, 8, 8, 8, 8, 8, 8, 1},
            {0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0}};

    // Chunk generation runs on several worker threads at once. The original mod had a
    // single world thread, so these queues were plain static lists; per-thread storage
    // keeps concurrent maze rooms from corrupting each other.
    private static final ThreadLocal<List<BlockPos>> decoCommon = ThreadLocal.withInitial(ArrayList::new);
    private static final ThreadLocal<List<BlockPos>> crabSpawner = ThreadLocal.withInitial(ArrayList::new);
    private static final ThreadLocal<List<BlockPos>> decoUrn = ThreadLocal.withInitial(ArrayList::new);

    private GenCommon() {
    }

    public static void placeBlock(LevelAccessor world, RandomSource random, int x, int y, int z, int b, Cell cell) {
        placeBlock(world, random, x, y, z, b, Direction.NORTH, cell);
    }

    public static void placeBlock(LevelAccessor world, RandomSource random, int x, int y, int z, int b, Direction dir,
                                 Cell cell) {
        Block block = null;
        int meta = 0;
        BlockState state = null;
        int flags = 3;
        switch (b) {
            case BEDROCK:
                if (world.isEmptyBlock(new BlockPos(x, y, z))) {
                    block = Blocks.BEDROCK;
                    state = Blocks.BEDROCK.defaultBlockState();
                    flags = 0;
                }
                break;
            case BEDROCK_REPL:
                block = Blocks.BEDROCK;
                state = Blocks.BEDROCK.defaultBlockState();
                flags = 0;
                break;
            case VOID:
                block = ModBlocks.ELDRITCH_NOTHING.get();
                state = block.defaultBlockState();
                flags = 0;
                break;
            case STONE:
                // TC 1.7.10: blockCosmeticSolid meta 11 (Ancient Stone)
                block = ModBlocks.ANCIENT_STONE.get();
                meta = 11;
                if (cell.feature != 7 || random.nextInt(3) != 0) {
                    if (world.getBlockState(new BlockPos(x, y, z)).getBlock() != ModBlocks.ELDRITCH_NOTHING.get()) {
                        if (random.nextInt(25) == 0) {
                            boolean crab = (cell.feature == 7) || (random.nextInt(50) == 0);
                            if ((crab && cell.feature == 0) || (crab && cell.feature == 7)) {
                                crabSpawner.get().add(new BlockPos(x, y, z));
                            } else {
                                decoCommon.get().add(new BlockPos(x, y, z));
                            }
                        }
                        state = block.defaultBlockState();
                    }
                }
                break;
            case CRUST:
                if (world.getBlockState(new BlockPos(x, y, z)).getBlock() != ModBlocks.ELDRITCH_NOTHING.get()) {
                    // TC 1.7.10: cosmeticSolid meta 14 (Crusted Stone)
                    block = ModBlocks.CRUSTED_STONE.get();
                    meta = 14;
                    state = block.defaultBlockState();
                    if (random.nextInt(25) == 0) {
                        // TC 1.7.10: blockEldritch meta 4 (Glowing Crusted Stone)
                        block = ModBlocks.GLOWING_CRUSTED_STONE.get();
                        meta = 4;
                        state = block.defaultBlockState();
                        break;
                    }
                    if (random.nextInt(25) == 0) {
                        boolean crab = (cell.feature == 7)
                                || (cell.feature == 12 && random.nextBoolean())
                                || (random.nextInt(25) == 0);
                        if ((crab && cell.feature == 0) || (crab && cell.feature == 7) || (crab && cell.feature == 12)) {
                            crabSpawner.get().add(new BlockPos(x, y, z));
                        }
                    }
                }
                break;
            case ROCK:
                // TC 1.7.10: blockCosmeticSolid meta 12 (Ancient Rock)
                block = ModBlocks.ANCIENT_STONE_ROCK.get();
                meta = 12;
                if (world.getBlockState(new BlockPos(x, y, z)).getBlock() != ModBlocks.ELDRITCH_NOTHING.get()) {
                    state = block.defaultBlockState();
                }
                break;
            case STONE_NOSPAWN:
                // TC 1.7.10: blockCosmeticSolid meta 13 (Ancient Stone, no mob spawn)
                block = ModBlocks.ANCIENT_STONE.get();
                meta = 13;
                if (world.getBlockState(new BlockPos(x, y, z)).getBlock() != ModBlocks.ELDRITCH_NOTHING.get()) {
                    state = block.defaultBlockState();
                }
                break;
            case STONE_TRAPPED:
                // TC 1.7.10: blockEldritch meta 10 (trap)
                block = arcaneresearch.common.blocks.aura.AuraBlocks.ELDRITCH_TRAP.get();
                meta = 10;
                if (world.getBlockState(new BlockPos(x, y, z)).getBlock() != ModBlocks.ELDRITCH_NOTHING.get()) {
                    state = block.defaultBlockState();
                }
                break;
            case SLAB:
                block = arcaneresearch.init.ModBlocks.ELDRITCH_STONE_SLAB.get();
                meta = 0;
                if (world.getBlockState(new BlockPos(x, y, z)).getBlock() != ModBlocks.ELDRITCH_NOTHING.get()) {
                    state = block.defaultBlockState();
                }
                break;
            case DOOR_BLOCK:
                block = ModBlocks.ELDRITCH_STONE.get();
                meta = 7;
                decoCommon.get().remove(new BlockPos(x, y, z));
                crabSpawner.get().remove(new BlockPos(x, y, z));
                decoUrn.get().remove(new BlockPos(x, y, z));
                state = block.defaultBlockState();
                break;
            case DOOR_LOCK:
                block = arcaneresearch.common.blocks.aura.AuraBlocks.ELDRITCH_LOCK.get();
                meta = 8;
                decoCommon.get().remove(new BlockPos(x, y, z));
                crabSpawner.get().remove(new BlockPos(x, y, z));
                decoUrn.get().remove(new BlockPos(x, y, z));
                state = block.defaultBlockState();
                if (state.hasProperty(arcaneresearch.common.blocks.aura.EldritchLockBlock.FACING)) {
                    Direction face = (dir.getAxis().isHorizontal()) ? dir : Direction.NORTH;
                    state = state.setValue(arcaneresearch.common.blocks.aura.EldritchLockBlock.FACING, face);
                }
                break;
            case VOID_DOOR:
                block = arcaneresearch.common.blocks.aura.AuraBlocks.AIRY.get();
                meta = 12;
                state = block.defaultBlockState();
                flags = 0;
                break;
            case AIR_REPL:
                block = Blocks.AIR;
                meta = 0;
                state = Blocks.AIR.defaultBlockState();
                flags = 0;
                decoCommon.get().remove(new BlockPos(x, y, z));
                crabSpawner.get().remove(new BlockPos(x, y, z));
                decoUrn.get().remove(new BlockPos(x, y, z));
                break;
            case 7:
                // TC 1.7.10: blockEldritch meta 4 (Glowing Crusted Stone)
                block = ModBlocks.GLOWING_CRUSTED_STONE.get();
                meta = 4;
                state = block.defaultBlockState();
                break;
            case STAIR_DIRECTIONAL: {
                // Original: meta by dir NORTH->3, SOUTH->2, EAST->0, WEST->1 (bottom stairs)
                Direction facing = switch (dir) {
                    case NORTH -> Direction.NORTH;
                    case SOUTH -> Direction.SOUTH;
                    case EAST -> Direction.EAST;
                    case WEST -> Direction.WEST;
                    default -> dir;
                };
                state = stairsState(facing, false);
                break;
            }
            case STAIR_DIRECTIONAL_INV: {
                Direction facing = switch (dir) {
                    case NORTH -> Direction.NORTH;
                    case SOUTH -> Direction.SOUTH;
                    case EAST -> Direction.EAST;
                    case WEST -> Direction.WEST;
                    default -> dir;
                };
                state = stairsState(facing, true);
                break;
            }
            case 3:
            case 4:
            case 5:
            case 6: {
                // Faithful to TC 1.7.10: uses dir.ordinal() (ForgeDirection 2=N,3=S,4=W,5=E)
                boolean top = (b == 5 || b == 6);
                Direction facing = stairFacingForConnectionCase(b, dir);
                BlockState stairState = stairsState(facing, top);
                if (stairState != null) {
                    if (b == 3 || b == 4) {
                        if (random.nextFloat() < 0.005F) {
                            decoUrn.get().add(new BlockPos(x, y, z));
                        }
                    }
                    state = stairState;
                }
                break;
            }
        }
        if (state != null) {
            BlockPos pos = new BlockPos(x, y, z);
            if (state.getBlock() instanceof StairBlock) {
                state = resolveStairShape(state, world, pos);
            }
            set(world, x, y, z, state, flags);
            if (state.getBlock() instanceof StairBlock) {
                updateNeighborStairs(world, pos);
            }
            if (b == DOOR_LOCK) {
                var tile = world.getBlockEntity(pos);
                if (tile instanceof arcaneresearch.common.tiles.aura.EldritchLockTile lock) {
                    lock.setFacing((byte) dir.ordinal());
                }
            }
        }
    }

    private static Direction stairFacingForConnectionCase(int b, Direction dir) {
        boolean ns = (dir == Direction.NORTH || dir == Direction.SOUTH);
        return switch (b) {
            case 3, 5 -> ns ? Direction.WEST : Direction.NORTH;
            case 4, 6 -> ns ? Direction.EAST : Direction.SOUTH;
            default -> dir;
        };
    }

    private static BlockState stairsState(Direction facing, boolean top) {
        BlockState base = StructureHelper.state("arcaneresearch:ancient_stone_stairs");
        BlockState s = base;
        if (s.hasProperty(StairBlock.FACING)) {
            s = s.setValue(StairBlock.FACING, facing);
        }
        if (s.hasProperty(StairBlock.HALF)) {
            s = s.setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM);
        }
        // Shape is resolved from neighbors after placement/update.
        return s;
    }

    private static BlockState resolveStairShape(BlockState state, LevelAccessor world, BlockPos pos) {
        BlockState s = state;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            s = s.updateShape(d, world.getBlockState(pos.relative(d)), world, pos, pos.relative(d));
        }
        return s;
    }

    private static void updateNeighborStairs(LevelAccessor world, BlockPos pos) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos np = pos.relative(d);
            BlockState ns = world.getBlockState(np);
            if (ns.getBlock() instanceof StairBlock) {
                BlockState updated = resolveStairShape(ns, world, np);
                if (updated != ns) {
                    world.setBlock(np, updated, 3);
                }
            }
        }
    }

    private static void set(LevelAccessor world, int x, int y, int z, BlockState state, int flags) {
        if (world == null || state == null) {
            return;
        }
        BlockPos pos = new BlockPos(x, y, z);
        if (!state.hasBlockEntity()) {
            // World generation can leave a pending block entity behind when a block with a
            // block entity is overwritten later (e.g. a trapped/door block replaced by a
            // wall). Remove it so chunks do not save orphaned block entity data.
            world.getChunk(x >> 4, z >> 4).removeBlockEntity(pos);
        }
        int effectiveFlags = flags;
        if (world instanceof net.minecraft.server.level.ServerLevel) {
            // On a live server, flag 1 makes vanilla read neighbouring blocks, which
            // force-loads chunks and can cascade through the whole maze while a room is
            // being (re)built. Shape updates are suppressed as well; the maze resolves
            // stairs and connections manually.
            effectiveFlags = (flags & ~1) | 16;
        }
        world.setBlock(pos, state, effectiveFlags);
    }

    public static void genObelisk(LevelAccessor world, int x, int y, int z) {
        Block top = arcaneresearch.common.blocks.aura.AuraBlocks.ELDRITCH_OBELISK.get();
        Block body = arcaneresearch.common.blocks.aura.AuraBlocks.ELDRITCH_OBELISK_BODY.get();
        set(world, x, y, z, top.defaultBlockState(), 3);
        for (int i = 1; i <= 4; i++) {
            if (world.getBlockState(new BlockPos(x, y + i, z)).isAir()) {
                set(world, x, y + i, z, body.defaultBlockState(), 3);
            }
        }
    }

    /** Removes a position from the pending decoration queues (original GenCommon did this inline). */
    static void removeDecoration(BlockPos pos) {
        decoCommon.get().remove(pos);
        crabSpawner.get().remove(pos);
        decoUrn.get().remove(pos);
    }

    /** Drops leftovers from a previous room generation on this thread. */
    public static void clearPendingDecorations() {
        decoCommon.get().clear();
        crabSpawner.get().clear();
        decoUrn.get().clear();
    }

    /**
     * After a room is written to a live level, make sure every exposed eldritch nothing
     * block has its ACTIVE state and block entity so the void faces render. Neighbour
     * updates are suppressed while the room is built, so those states can be stale.
     */
    public static void settleEldritchNothing(LevelAccessor world, int cx, int cz) {
        if (!(world instanceof net.minecraft.server.level.ServerLevel)) {
            return;
        }
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = MazeFeature.FLOOR_Y - 1; y <= MazeFeature.FLOOR_Y + 14; y++) {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    pos.set(cx * 16 + x, y, cz * 16 + z);
                    BlockState state = world.getBlockState(pos);
                    if (!(state.getBlock() instanceof EldritchNothingBlock)) {
                        continue;
                    }
                    boolean exposed = EldritchNothingBlock.isExposed(world, pos);
                    BlockState updated = state;
                    if (exposed != state.getValue(EldritchNothingBlock.ACTIVE)) {
                        updated = state.setValue(EldritchNothingBlock.ACTIVE, exposed);
                        world.setBlock(pos, updated, 2 | 16);
                    }
                    if (exposed) {
                        if (world.getBlockEntity(pos) == null) {
                            world.getChunk(cx, cz).setBlockEntity(
                                    new EldritchNothingTile(AuraBlockEntities.ELDRITCH_NOTHING.get(),
                                            pos.immutable(), updated));
                        }
                    } else if (world.getBlockEntity(pos) != null) {
                        world.getChunk(cx, cz).removeBlockEntity(pos);
                    }
                }
            }
        }
    }

    public static void processDecorations(LevelAccessor world, RandomSource random) {
        for (BlockPos cc : decoUrn.get()) {
            if (world.isEmptyBlock(new BlockPos(cc.getX(), cc.getY() + 1, cc.getZ()))) {
                // TC 1.7.10: blockCosmeticSolid meta 15 (Ancient Stone Pedestal/Tile base)
                set(world, cc.getX(), cc.getY(), cc.getZ(),
                        arcaneresearch.init.ModBlocks.ANCIENT_STONE_TILE.get().defaultBlockState(), 3);
                float rr = random.nextFloat();
                int meta = (rr < 0.025F) ? 2 : ((rr < 0.1F) ? 1 : 0);
                set(world, cc.getX(), cc.getY() + 1, cc.getZ(), urnState(meta), 3);
            }
        }
        decoUrn.get().clear();

        for (BlockPos cc : decoCommon.get()) {
            int exp = countExposedSides(world, cc);
            if (exp > 0 && (exp == 1 || !isBedrockShowing(world, cc.getX(), cc.getY(), cc.getZ()))
                    && !isBlockAdjacentToAtleast(world, cc.getX(), cc.getY(), cc.getZ(),
                            arcaneresearch.init.ModBlocks.ELDRITCH_STONE.get(), 32767, 1)) {
                int meta = (random.nextInt(3) != 0) ? 4 : ((random.nextInt(8) != 0) ? 5 : 10);
                BlockState decoState = switch (meta) {
                    case 4 -> arcaneresearch.init.ModBlocks.GLOWING_CRUSTED_STONE.get().defaultBlockState();
                    case 10 -> arcaneresearch.common.blocks.aura.AuraBlocks.ELDRITCH_TRAP.get().defaultBlockState();
                    default -> arcaneresearch.init.ModBlocks.ANCIENT_STONE_GLYPHED.get().defaultBlockState(); // meta 5 glyphed
                };
                set(world, cc.getX(), cc.getY(), cc.getZ(), decoState, 3);
                if (meta == 4 && random.nextInt(12) == 0) {
                    for (Direction dir : Direction.values()) {
                        BlockPos crystalPos = cc.relative(dir);
                        if (world.isEmptyBlock(crystalPos)) {
                            set(world, crystalPos.getX(), crystalPos.getY(), crystalPos.getZ(), crystalState(7), 3);
                            break;
                        }
                    }
                }
            }
        }
        decoCommon.get().clear();

        for (BlockPos cc : crabSpawner.get()) {
            int exp = countExposedSides(world, cc);
            if (exp != 1 || isBlockAdjacentToAtleast(world, cc.getX(), cc.getY(), cc.getZ(),
                    arcaneresearch.init.ModBlocks.ELDRITCH_STONE.get(), 32767, 1)) {
                continue;
            }
            // TC allows the vent on any single exposed side (including floor/ceiling).
            Direction exposed = null;
            for (Direction dir : Direction.values()) {
                if (world.isEmptyBlock(cc.relative(dir))) {
                    exposed = dir;
                    break;
                }
            }
            if (exposed == null) {
                continue;
            }
            BlockState crab = arcaneresearch.common.blocks.aura.AuraBlocks.ELDRITCH_CRAB.get()
                    .defaultBlockState().setValue(arcaneresearch.common.blocks.aura.EldritchCrabBlock.FACING, exposed);
            set(world, cc.getX(), cc.getY(), cc.getZ(), crab, 3);
            var tile = world.getBlockEntity(cc);
            if (tile instanceof arcaneresearch.common.tiles.aura.EldritchCrabTile crabTile) {
                crabTile.setFacing(exposed);
            }
        }
        crabSpawner.get().clear();
    }

    public static void urn(LevelAccessor world, BlockPos pos, RandomSource random) {
        if (world == null || pos == null || random == null) {
            return;
        }
        float roll = random.nextFloat();
        BlockState urn = roll < 0.1F ? urnState(2) : (roll < 0.3F ? urnState(1) : urnState(0));
        world.setBlock(pos, urn, 3);
    }

    private static BlockState urnState(int meta) {
        return switch (meta) {
            case 0 -> StructureHelper.state("arcaneresearch:loot_urn_common");
            case 1 -> StructureHelper.state("arcaneresearch:loot_urn_uncommon");
            default -> StructureHelper.state("arcaneresearch:loot_urn_rare");
        };
    }

    private static BlockState crystalState(int meta) {
        return switch (meta) {
            case 0 -> StructureHelper.state("arcaneresearch:crystal_air");
            case 1 -> StructureHelper.state("arcaneresearch:crystal_fire");
            case 2 -> StructureHelper.state("arcaneresearch:crystal_water");
            case 3 -> StructureHelper.state("arcaneresearch:crystal_earth");
            case 4 -> StructureHelper.state("arcaneresearch:crystal_order");
            default -> StructureHelper.state("arcaneresearch:crystal_entropy");
        };
    }

    public static void generateConnections(LevelAccessor world, RandomSource random, int cx, int cz, int y,
                                         Cell cell, int depth, boolean justthetip) {
        int x = cx * 16;
        int z = cz * 16;
        if (cell.north) {
            for (int d = 0; d <= depth; d++) {
                int w = (d == depth && justthetip) ? 2 : ((d == depth - 1 && justthetip) ? 1 : 0);
                int wMax = (d == depth && justthetip) ? 9 : ((d == depth - 1 && justthetip) ? 10 : 11);
                for (; w < wMax; w++) {
                    int h = (d == depth && justthetip) ? 2 : ((d == depth - 1 && justthetip) ? 1 : 0);
                    int hMax = (d == depth && justthetip) ? 9 : ((d == depth - 1 && justthetip) ? 10 : 11);
                    for (; h < hMax; h++) {
                        if (d != depth || !justthetip || PAT_CONNECT[h][w] != 8) {
                            placeBlock(world, random, x + 3 + w, y + 10 - h, z + d, PAT_CONNECT[h][w],
                                    Direction.NORTH, cell);
                        }
                    }
                }
            }
        }
        if (cell.south) {
            for (int d = 0; d <= depth; d++) {
                int w = (d == depth && justthetip) ? 2 : ((d == depth - 1 && justthetip) ? 1 : 0);
                int wMax = (d == depth && justthetip) ? 9 : ((d == depth - 1 && justthetip) ? 10 : 11);
                for (; w < wMax; w++) {
                    int h = (d == depth && justthetip) ? 2 : ((d == depth - 1 && justthetip) ? 1 : 0);
                    int hMax = (d == depth && justthetip) ? 9 : ((d == depth - 1 && justthetip) ? 10 : 11);
                    for (; h < hMax; h++) {
                        if (d != depth || !justthetip || PAT_CONNECT[h][w] != 8) {
                            placeBlock(world, random, x + 3 + w, y + 10 - h, z + 16 - d, PAT_CONNECT[h][w],
                                    Direction.SOUTH, cell);
                        }
                    }
                }
            }
        }
        if (cell.east) {
            for (int d = 0; d <= depth; d++) {
                int w = (d == depth && justthetip) ? 2 : ((d == depth - 1 && justthetip) ? 1 : 0);
                int wMax = (d == depth && justthetip) ? 9 : ((d == depth - 1 && justthetip) ? 10 : 11);
                for (; w < wMax; w++) {
                    int h = (d == depth && justthetip) ? 2 : ((d == depth - 1 && justthetip) ? 1 : 0);
                    int hMax = (d == depth && justthetip) ? 9 : ((d == depth - 1 && justthetip) ? 10 : 11);
                    for (; h < hMax; h++) {
                        if (d != depth || !justthetip || PAT_CONNECT[h][w] != 8) {
                            placeBlock(world, random, x + 16 - d, y + 10 - h, z + 3 + w, PAT_CONNECT[h][w],
                                    Direction.EAST, cell);
                        }
                    }
                }
            }
        }
        if (cell.west) {
            for (int d = 0; d <= depth; d++) {
                int w = (d == depth && justthetip) ? 2 : ((d == depth - 1 && justthetip) ? 1 : 0);
                int wMax = (d == depth && justthetip) ? 9 : ((d == depth - 1 && justthetip) ? 10 : 11);
                for (; w < wMax; w++) {
                    int h = (d == depth && justthetip) ? 2 : ((d == depth - 1 && justthetip) ? 1 : 0);
                    int hMax = (d == depth && justthetip) ? 9 : ((d == depth - 1 && justthetip) ? 10 : 11);
                    for (; h < hMax; h++) {
                        if (d != depth || !justthetip || PAT_CONNECT[h][w] != 8) {
                            placeBlock(world, random, x + d, y + 10 - h, z + 3 + w, PAT_CONNECT[h][w],
                                    Direction.WEST, cell);
                        }
                    }
                }
            }
        }
    }

    public static boolean isBedrockShowing(LevelAccessor world, int x, int y, int z) {
        if (world == null) {
            return false;
        }
        for (Direction dir : Direction.values()) {
            BlockPos pos1 = new BlockPos(x, y, z);
            BlockPos posPlus = pos1.relative(dir);
            BlockPos posMinus = pos1.relative(dir.getOpposite());
            BlockState plusState = world.getBlockState(posPlus);
            if (!plusState.canOcclude()
                    && (world.getBlockState(posMinus).getBlock() == Blocks.BEDROCK
                    || world.getBlockState(posMinus).getBlock() == ModBlocks.ELDRITCH_NOTHING.get())) {
                return true;
            }
        }
        return false;
    }

    private static int countExposedSides(LevelAccessor world, BlockPos pos) {
        if (world == null || pos == null) {
            return 0;
        }
        int count = 0;
        for (Direction dir : Direction.values()) {
            if (world.isEmptyBlock(pos.relative(dir))) {
                count++;
            }
        }
        return count;
    }

    private static boolean isBlockAdjacentToAtleast(LevelAccessor world, int x, int y, int z, Block block, int range,
                                                    int hardness) {
        if (world == null || block == null) {
            return false;
        }
        BlockPos pos = new BlockPos(x, y, z);
        for (Direction dir : Direction.values()) {
            if (world.getBlockState(pos.relative(dir)).getBlock() == block) {
                return true;
            }
        }
        return false;
    }
}
