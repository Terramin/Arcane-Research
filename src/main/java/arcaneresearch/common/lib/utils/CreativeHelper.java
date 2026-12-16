package arcaneresearch.common.lib.utils;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;













public final class CreativeHelper {

    private CreativeHelper() {
    }





    public static boolean isCreative(@Nullable Player player) {
        return player != null && player.getAbilities().instabuild;
    }





    public static boolean consumesItems(@Nullable Player player) {
        return !isCreative(player);
    }









    public static boolean consume(@Nullable Player player, @Nullable ItemStack stack, int amount) {
        if (!consumesItems(player) || stack == null || stack.isEmpty() || amount <= 0) {
            return false;
        }
        stack.shrink(amount);
        return true;
    }








    public static boolean consumeOne(@Nullable Player player, @Nullable ItemStack stack) {
        return consume(player, stack, 1);
    }












    public static void replaceOne(Player player, ItemStack held, ItemStack result) {
        consumeOne(player, held);
        PlayerItemHelper.give(player, result);
    }
}
