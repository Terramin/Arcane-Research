package arcaneresearch.common.world.features;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

/**
 * Recomputes {@link LeavesBlock#DISTANCE} for a freshly generated tree.
 *
 * <p>A single ordered pass over the canopy is not enough: the distance has to
 * spread outward from the logs, and a leaf visited before its neighbour was
 * updated keeps a too-high value. Leaves with distance 7 then decay on random
 * ticks even though they belong to a tree. This helper runs a breadth-first
 * search from every log in the given region instead, and only ever lowers a
 * distance, so leaves of neighbouring trees are never made to decay.</p>
 */
public final class LeafDistanceHelper {

    /** Distance at which vanilla decays a leaf. */
    private static final int DECAY_DISTANCE = 7;

    private LeafDistanceHelper() {
    }

    /**
     * Recomputes the leaf distance inside a box.
     *
     * @param level level being generated
     * @param minX  box minimum x (inclusive)
     * @param minY  box minimum y (inclusive)
     * @param minZ  box minimum z (inclusive)
     * @param maxX  box maximum x (inclusive)
     * @param maxY  box maximum y (inclusive)
     * @param maxZ  box maximum z (inclusive)
     */
    public static void update(LevelAccessor level, int minX, int minY, int minZ,
                              int maxX, int maxY, int maxZ) {
        Map<BlockPos, Integer> distances = new HashMap<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();

        // Seed the search with leaves that touch a log.
        for (BlockPos pos : BlockPos.betweenClosed(minX, minY, minZ, maxX, maxY, maxZ)) {
            if (!level.getBlockState(pos).is(BlockTags.LOGS)) {
                continue;
            }
            for (Direction direction : Direction.values()) {
                BlockPos leafPos = pos.relative(direction);
                if (isLeaf(level.getBlockState(leafPos)) && !distances.containsKey(leafPos)) {
                    distances.put(leafPos, 1);
                    queue.add(leafPos);
                }
            }
        }

        // Spread through the canopy; distance 7 is the vanilla decay threshold.
        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            int distance = distances.get(pos);
            if (distance >= DECAY_DISTANCE) {
                continue;
            }
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (next.getX() < minX || next.getX() > maxX
                        || next.getY() < minY || next.getY() > maxY
                        || next.getZ() < minZ || next.getZ() > maxZ
                        || !isLeaf(level.getBlockState(next))) {
                    continue;
                }
                int nextDistance = distance + 1;
                if (nextDistance < distances.getOrDefault(next, DECAY_DISTANCE)) {
                    distances.put(next, nextDistance);
                    queue.add(next);
                }
            }
        }

        for (Map.Entry<BlockPos, Integer> entry : distances.entrySet()) {
            BlockPos pos = entry.getKey();
            BlockState state = level.getBlockState(pos);
            if (isLeaf(state) && state.getValue(LeavesBlock.DISTANCE) > entry.getValue()) {
                level.setBlock(pos, state.setValue(LeavesBlock.DISTANCE, entry.getValue()), 2);
            }
        }
    }

    private static boolean isLeaf(BlockState state) {
        return state.getBlock() instanceof LeavesBlock;
    }
}
