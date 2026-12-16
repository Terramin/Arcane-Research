package arcaneresearch.message;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.lib.network.PacketHandler;
import arcaneresearch.message.api.ClientStoryMessageSender;
import arcaneresearch.message.api.NetworkClientStoryMessageHandler;
import arcaneresearch.message.api.PacketStoryMessage;
import arcaneresearch.message.api.StoryTelling;
import arcaneresearch.message.api.StoryTellingAPI;
import arcaneresearch.message.api.PacketStoryMessageAck;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class StoryTellingInit {

    private StoryTellingInit() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            StoryTelling.setAckSender((id, status) ->
                    PacketHandler.sendToServer(new PacketStoryMessageAck(id, status)));
            PacketStoryMessage.setClientHandler(NetworkClientStoryMessageHandler::handle);
            StoryTellingAPI.setClientSender(ClientStoryMessageSender::send);
        });
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterHudLayersEvent event) {
        event.registerAboveAll(
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "storytelling"),
                g -> StoryTelling.render(g, g.partialTicks(), g.guiWidth(), g.guiHeight()));
    }
}
