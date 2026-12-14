package arcaneresearch.common.lib.utils;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Small helpers for handing items to a player.
 */
public final class PlayerItemHelper {

    private PlayerItemHelper() {
    }

    /**
     * Gives a stack to the player. When the inventory is full the stack is
     * dropped at the player's position instead of being lost.
     *
     * <p>If the inventory accepts only part of the stack, the remainder is
     * dropped as well. Call this on the server side: dropping is a world
     * mutation and must not run on the client.</p>
     *
     * @param player receiver, must not be null
     * @param stack  stack to give, may be empty
     * @return true when the whole stack fitted into the inventory, false when
     *         at least part of it was dropped
     */
    public static boolean give(Player player, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return true;
        }
        if (player.getInventory().add(stack)) {
            return true;
        }
        player.drop(stack, false);
        return false;
    }
}
