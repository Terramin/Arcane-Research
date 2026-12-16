package arcaneresearch.common.lib.warp;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import arcaneresearch.message.api.StoryMessage;
import arcaneresearch.message.api.StoryTellingAPI;







public final class WarpMessages {

    private static final int MIN_DISPLAY_TIME = 300;
    private static final int MILLIS_PER_CHARACTER = 5;
    private static final int FADE_IN = 100;

    private WarpMessages() {
    }







    public static void send(Player player, int index) {
        if (player instanceof ServerPlayer serverPlayer) {
            Component message = get(index);
            StoryTellingAPI.send(new StoryMessage(StoryMessage.NO_TITLE, message, StoryMessage.NONE,
                    0xFFFFFF, 0xFFFFFF,
                    Math.max(MIN_DISPLAY_TIME, message.getString().length() * MILLIS_PER_CHARACTER),
                    FADE_IN, false, true), serverPlayer);
        }
    }







    public static Component get(int index) {
        if (index >= 1 && index <= 16) {
            return Component.literal("§5§o").append(Component.translatable("warp.text." + index));
        }
        return Component.literal("§5§oThe warp consumes you...");
    }
}
