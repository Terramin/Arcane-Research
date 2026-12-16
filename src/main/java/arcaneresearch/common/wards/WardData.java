package arcaneresearch.common.wards;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

 
public final class WardData {
    public static final String TAG_WARDS = "wards";
    public static final String TAG_POS = "pos";
    public static final String TAG_OWNER = "owner";
    public static final String TAG_NAME = "name";

    private WardData() {
    }

    public static CompoundTag serialize(Map<BlockPos, WardEntry> wards) {
        CompoundTag root = new CompoundTag();
        ListTag list = new ListTag();
        for (Map.Entry<BlockPos, WardEntry> entry : wards.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null) {
                continue;
            }
            CompoundTag tag = entry.getValue().toNbt();
            tag.putLong(TAG_POS, entry.getKey().asLong());
            list.add(tag);
        }
        root.put(TAG_WARDS, list);
        return root;
    }

    public static Map<BlockPos, WardEntry> deserialize(CompoundTag tag) {
        Map<BlockPos, WardEntry> out = new HashMap<>();
        if (tag == null) {
            return out;
        }
        ListTag list = tag.getListOrEmpty(TAG_WARDS);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompoundOrEmpty(i);
            if (!entry.contains(TAG_POS)) {
                continue;
            }
            out.put(BlockPos.of(entry.getLongOr(TAG_POS, 0L)), WardEntry.fromNbt(entry));
        }
        return out;
    }

     
    public static boolean canAdd(Map<BlockPos, WardEntry> wards, BlockPos pos, UUID player) {
        WardEntry current = wards.get(pos);
        return current == null || (player != null && current.isOwnedBy(player));
    }

     
    public static boolean canRemove(Map<BlockPos, WardEntry> wards, BlockPos pos, UUID player) {
        WardEntry current = wards.get(pos);
        return current != null && (player != null && current.isOwnedBy(player));
    }






    public static List<BlockPos> connectedGroup(Map<BlockPos, WardEntry> wards, BlockPos origin,
                                                UUID player, int limit) {
        List<BlockPos> out = new ArrayList<>();
        if (origin == null || player == null || !canRemove(wards, origin, player)) {
            return out;
        }
        Set<BlockPos> visited = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        visited.add(origin);
        queue.add(origin);
        while (!queue.isEmpty() && out.size() < limit) {
            BlockPos current = queue.removeFirst();
            WardEntry entry = wards.get(current);
            if (entry == null || !entry.isOwnedBy(player)) {
                continue;
            }
            out.add(current);
            for (Direction dir : Direction.values()) {
                BlockPos next = current.relative(dir);
                WardEntry neighbour = wards.get(next);
                if (visited.add(next) && neighbour != null && neighbour.isOwnedBy(player)) {
                    queue.add(next);
                }
            }
        }
        return out;
    }

     
    public static List<BlockPos> filterProtected(Collection<BlockPos> affected,
                                                 Collection<BlockPos> protectedPositions) {
        return affected.stream().filter(pos -> !protectedPositions.contains(pos)).toList();
    }
}
