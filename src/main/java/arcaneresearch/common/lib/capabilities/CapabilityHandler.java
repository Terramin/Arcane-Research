package arcaneresearch.common.lib.capabilities;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import arcaneresearch.Arcaneresearch;

@EventBusSubscriber(modid = Arcaneresearch.MODID)
public class CapabilityHandler {
    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerEntity(ArcaneresearchCapabilities.KNOWLEDGE, EntityTypes.PLAYER,
                (player, context) -> player.getData(PlayerKnowledge.ATTACHMENT));
        event.registerEntity(ArcaneresearchCapabilities.WARP, EntityTypes.PLAYER,
                (player, context) -> player.getData(PlayerWarp.ATTACHMENT));
        Arcaneresearch.LOGGER.info("Arcaneresearch capabilities registered");
    }

    @SubscribeEvent
    public static void registerAttachments(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, PlayerKnowledge.ID,
                () -> PlayerKnowledge.ATTACHMENT);
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, PlayerWarp.ID,
                () -> PlayerWarp.ATTACHMENT);
        event.register(NeoForgeRegistries.Keys.INGREDIENT_TYPES,
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "empty"),
                () -> arcaneresearch.common.lib.crafting.JsonRecipeCodec.EMPTY_TYPE);
    }
}
