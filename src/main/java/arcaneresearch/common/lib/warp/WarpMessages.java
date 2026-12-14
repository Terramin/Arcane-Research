package arcaneresearch.common.lib.warp;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import arcaneresearch.message.api.StoryMessage;
import arcaneresearch.message.api.StoryTellingAPI;

/**
 * Delivers the 1.12.2 warp messages ({@code warp.text.1} .. {@code warp.text.16}).
 *
 * <p>The original sent a chat message; this port uses the story-telling API so
 * the text is styled and timed like the rest of the mod's narration.</p>
 */
public final class WarpMessages {

    private static final int MIN_DISPLAY_TIME = 300;
    private static final int MILLIS_PER_CHARACTER = 5;
    private static final int FADE_IN = 100;

    private WarpMessages() {
    }

    /**
     * Sends a warp message to the player.
     *
     * @param player server-side player to notify
     * @param index  message index, 1 through 16
     */
    public static void send(Player player, int index) {
        if (player instanceof ServerPlayer serverPlayer) {
            Component message = get(index);
            StoryTellingAPI.send(new StoryMessage(StoryMessage.NO_TITLE, message, StoryMessage.NONE,
                    0xFFFFFF, 0xFFFFFF,
                    Math.max(MIN_DISPLAY_TIME, message.getString().length() * MILLIS_PER_CHARACTER),
                    FADE_IN, false, true), serverPlayer);
        }
    }

    /**
     * Resolves a warp message by index.
     *
     * @param index message index, 1 through 16
     * @return the translated message, or a generic fallback for unknown indices
     */
    public static Component get(int index) {
        if (index >= 1 && index <= 16) {
            return Component.literal("§5§o").append(Component.translatable("warp.text." + index));
        }
        return Component.literal("§5§oThe warp consumes you...");
    }
}
