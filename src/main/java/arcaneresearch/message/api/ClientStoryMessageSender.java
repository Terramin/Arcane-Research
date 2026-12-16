package arcaneresearch.message.api;

import net.neoforged.api.distmarker.Dist;

import java.util.UUID;
import java.util.function.BiConsumer;

public final class ClientStoryMessageSender {

    private ClientStoryMessageSender() {
    }

    public static void send(StoryMessage msg, BiConsumer<UUID, DeliveryStatus> callback) {
        StoryTelling.say(msg, callback);
    }
}