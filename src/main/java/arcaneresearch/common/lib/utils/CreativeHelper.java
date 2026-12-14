package arcaneresearch.common.lib.utils;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Creative-mode rules shared by item and block interactions.
 *
 * <p>Creative players do not consume items, fluids or durability. Before this
 * helper every interaction checked {@code player.getAbilities().instabuild}
 * itself, which drifted over time: some places consumed items in creative,
 * others did not. Centralising the check keeps the behaviour identical
 * everywhere and gives the rule a name.</p>
 *
 * <p>A missing player never counts as creative, so items are consumed unless
 * the caller checks for {@code null} first.</p>
 */
public final class CreativeHelper {

    private CreativeHelper() {
    }

    /**
     * @param player player to check, may be null
     * @return true when the player is in creative mode
     */
    public static boolean isCreative(@Nullable Player player) {
        return player != null && player.getAbilities().instabuild;
    }

    /**
     * @param player player to check, may be null
     * @return true when an interaction should consume items
     */
    public static boolean consumesItems(@Nullable Player player) {
        return !isCreative(player);
    }

    /**
     * Shrinks a stack unless the player is creative.
     *
     * @param player player performing the interaction
     * @param stack  stack to shrink, may be empty
     * @param amount amount to remove
     * @return true when the stack was shrunk
     */
    public static boolean consume(@Nullable Player player, @Nullable ItemStack stack, int amount) {
        if (!consumesItems(player) || stack == null || stack.isEmpty() || amount <= 0) {
            return false;
        }
        stack.shrink(amount);
        return true;
    }

    /**
     * Shrinks a stack by one unless the player is creative.
     *
     * @param player player performing the interaction
     * @param stack  stack to shrink
     * @return true when the stack was shrunk
     */
    public static boolean consumeOne(@Nullable Player player, @Nullable ItemStack stack) {
        return consume(player, stack, 1);
    }

    /**
     * Replaces one item of a held stack with a result stack.
     *
     * <p>In survival one item is consumed; in creative the held stack is kept,
     * like a vanilla bucket. The result goes into the inventory, or is dropped
     * when the inventory is full.</p>
     *
     * @param player holder of the stack
     * @param held   stack being used
     * @param result stack produced by the interaction, may be empty
     */
    public static void replaceOne(Player player, ItemStack held, ItemStack result) {
        consumeOne(player, held);
        PlayerItemHelper.give(player, result);
    }
}
