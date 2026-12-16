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











public final class LeafDistanceHelper {

     
    private static final int DECAY_DISTANCE = 7;

    private LeafDistanceHelper() {
    }












    public static void update(LevelAccessor level, int minX, int minY, int minZ,
                              int maxX, int maxY, int maxZ) {
        Map<BlockPos, Integer> distances = new HashMap<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();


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
