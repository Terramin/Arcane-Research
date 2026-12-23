package arcaneresearch.client.lib.events;

import net.minecraft.world.item.ItemStack;

/**
 * Explicit item context for the tooltip gather mixin.
 *
 * <p>{@code GuiGraphicsExtractor.tooltipStack} is not a reliable context: the
 * nine-argument {@code setTooltipForNextFrame} never sets it and only some
 * overloads reset it, so a direct call could inherit the previous stack. The
 * stack overloads push their stack here and clear it in a finally, and a
 * direct nine-argument call reads no context at all.</p>
 */
public final class TooltipStackContext {

    private static final ThreadLocal<ItemStack> CURRENT = new ThreadLocal<>();

    private TooltipStackContext() {
    }

    /** Sets the item context of the current tooltip call. */
    public static void push(ItemStack stack) {
        CURRENT.set(stack == null ? ItemStack.EMPTY : stack);
    }

    /** @return the current item context, or {@link ItemStack#EMPTY} when there is none */
    public static ItemStack current() {
        ItemStack stack = CURRENT.get();
        return stack == null ? ItemStack.EMPTY : stack;
    }

    /** Clears the item context; always called from a finally block. */
    public static void clear() {
        CURRENT.remove();
    }
}
