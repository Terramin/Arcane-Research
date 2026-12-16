package arcaneresearch.common.items.tools;

import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.lib.utils.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.HashMap;
import java.util.Map;

 
@EventBusSubscriber(modid = Arcaneresearch.MODID)
public final class ToolHandler {
    public static final int MODES = 3;
    public static final String MODE_TAG = "ToolMode";

    private static final int RANGE_HORIZONTAL = 24;
    private static final int RANGE_VERTICAL = 48;
    private static final int MAX_TREE_BREAKS = 2048;

    private static final Map<Integer, Direction> LAST_FACE = new HashMap<>();
    private static boolean breakingExtra;

    private ToolHandler() {
    }

    @SubscribeEvent
    public static void onLeftClick(PlayerInteractEvent.LeftClickBlock event) {
        LAST_FACE.put(event.getEntity().getId(), event.getFace());
    }

    public static int getMode(ItemStack stack) {
        net.minecraft.nbt.CompoundTag tag =
                stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (!stack.has(DataComponents.CUSTOM_DATA) || !tag.contains(MODE_TAG)) {
            return 0;
        }
        return Math.floorMod(tag.getIntOr(MODE_TAG, 0), MODES);
    }

    public static void changeMode(ItemStack stack) {
        int mode = (getMode(stack) + 1) % MODES;
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(MODE_TAG, mode));


        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("CustomModelData", mode));
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new net.minecraft.world.item.component.CustomModelData(
                java.util.List.of((float) mode), java.util.List.of(), java.util.List.of(), java.util.List.of()));
    }

    public static void mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos,
                                 Player player) {
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer
                && !breakingExtra) {
            breakExtra(getKind(stack), stack, serverLevel, serverPlayer, pos, state);
        }
    }

    private static String getKind(ItemStack stack) {
        net.minecraft.resources.Identifier key =
                BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (key == null) {
            return "";
        }
        String path = key.getPath();
        if (path.contains("pickaxe")) {
            return "pick";
        }
        if (path.contains("shovel")) {
            return "shovel";
        }
        if (path.contains("axe")) {
            return "axe";
        }
        return "";
    }

    private static boolean matches(String kind, BlockState state) {
        return switch (kind) {
            case "pick" -> state.is(BlockTags.MINEABLE_WITH_PICKAXE);
            case "shovel" -> state.is(BlockTags.MINEABLE_WITH_SHOVEL);
            case "axe" -> state.is(BlockTags.MINEABLE_WITH_AXE) || state.is(BlockTags.LEAVES);
            default -> false;
        };
    }

    private static void breakExtra(String kind, ItemStack stack, ServerLevel level, ServerPlayer player,
                                   BlockPos origin, BlockState state) {
        int mode = getMode(stack);
        if (mode == 0 || !matches(kind, state) || breakingExtra) {
            return;
        }
        breakingExtra = true;
        try {
            Direction face = LAST_FACE.getOrDefault(player.getId(), Direction.UP);
            switch (kind) {
                case "pick" -> {
                    if (mode == 1) {
                        square(kind, level, player, origin, face);
                    } else {
                        line(kind, level, player, origin, face);
                    }
                }
                case "shovel" -> {
                    if (mode == 1) {
                        square(kind, level, player, origin, face);
                    } else {
                        iterate(kind, level, player, origin, 0, -8, 0, 1, 8, 1);
                    }
                }
                case "axe" -> {
                    if (mode == 1) {
                        square(kind, level, player, origin, face);
                    } else {
                        tree(level, player, origin, state);
                    }
                }
                default -> {
                }
            }
        } finally {
            breakingExtra = false;
        }
    }

    private static void square(String kind, ServerLevel level, ServerPlayer player, BlockPos origin, Direction face) {
        boolean doX = face.getStepX() == 0;
        boolean doY = face.getStepY() == 0;
        boolean doZ = face.getStepZ() == 0;
        iterate(kind, level, player, origin,
                doX ? -2 : 0, doY ? -1 : 0, doZ ? -2 : 0,
                doX ? 3 : 1, doY ? 4 : 1, doZ ? 3 : 1);
    }

    private static void line(String kind, ServerLevel level, ServerPlayer player, BlockPos origin, Direction face) {
        int ox = -face.getStepX();
        int oy = -face.getStepY();
        int oz = -face.getStepZ();
        iterate(kind, level, player, origin,
                ox >= 0 ? 0 : -10, oy >= 0 ? 0 : -10, oz >= 0 ? 0 : -10,
                ox > 0 ? 10 : 1, oy > 0 ? 10 : 1, oz > 0 ? 10 : 1);
    }

    private static void iterate(String kind, ServerLevel level, ServerPlayer player, BlockPos origin,
                                int sx, int sy, int sz, int ex, int ey, int ez) {
        for (int x = sx; x < ex; x++) {
            for (int y = sy; y < ey; y++) {
                for (int z = sz; z < ez; z++) {
                    if (x == 0 && y == 0 && z == 0) {
                        continue;
                    }
                    breakExtraBlock(kind, level, player, origin.offset(x, y, z));
                }
            }
        }
        AABB area = new AABB(origin.getX() + sx, origin.getY() + sy, origin.getZ() + sz,
                origin.getX() + ex, origin.getY() + ey, origin.getZ() + ez);
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, area)) {
            item.setPos(player.getX(), player.getY() + 1, player.getZ());
        }
    }

    private static void breakExtraBlock(String kind, ServerLevel level, ServerPlayer player, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || !matches(kind, state)) {
            return;
        }
        BlockUtils.harvestBlock(level, player, pos);
    }

    private static void tree(ServerLevel level, ServerPlayer player, BlockPos origin, BlockState state) {
        if (!state.is(BlockTags.LOGS)) {
            return;
        }
        Block block = state.getBlock();
        int breaks = 0;
        while (level.getBlockState(origin).is(block) && breaks++ < MAX_TREE_BREAKS) {
            BlockPos furthest = findFurthest(level, origin, block);
            if (!BlockUtils.harvestBlock(level, player, furthest)) {
                break;
            }
        }
        AABB area = new AABB(origin.getX() - 5, origin.getY() - 1, origin.getZ() - 5,
                origin.getX() + 5, origin.getY() + 64, origin.getZ() + 5);
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, area)) {
            item.setPos(origin.getX() + 0.5, origin.getY() + 0.5, origin.getZ() + 0.5);
            item.setNoPickUpDelay();
        }
    }

    private static BlockPos findFurthest(ServerLevel level, BlockPos origin, Block block) {
        BlockPos last = origin;
        double lastDistance = 0;
        boolean improved = true;
        while (improved) {
            improved = false;
            search:
            for (int x = -2; x <= 2; x++) {
                for (int y = 2; y >= -2; y--) {
                    for (int z = -2; z <= 2; z++) {
                        if (Math.abs(last.getX() + x - origin.getX()) > RANGE_HORIZONTAL
                                || Math.abs(last.getY() + y - origin.getY()) > RANGE_VERTICAL
                                || Math.abs(last.getZ() + z - origin.getZ()) > RANGE_HORIZONTAL) {
                            return last;
                        }
                        BlockPos candidate = last.offset(x, y, z);
                        BlockState state = level.getBlockState(candidate);
                        if (state.is(block) && state.is(BlockTags.LOGS)
                                && state.getDestroySpeed(level, candidate) >= 0.0F) {
                            double distance = candidate.distSqr(origin);
                            if (distance > lastDistance) {
                                lastDistance = distance;
                                last = candidate;
                                improved = true;
                                break search;
                            }
                        }
                    }
                }
            }
        }
        return last;
    }
}
