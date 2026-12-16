package arcaneresearch.common.lib.utils;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;




public final class PlayerItemHelper {

    private PlayerItemHelper() {
    }














    public static boolean give(Player player, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return true;
        }
        if (player.getInventory().add(stack)) {
            return true;
        }
        player.drop(stack, false, net.minecraft.util.Prediction.PREDICTED);
        return false;
    }
}
