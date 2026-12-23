package arcaneresearch.common.lib.events;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.config.ConfigAspects;
import arcaneresearch.common.config.ConfigResearch;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;





@EventBusSubscriber(modid = Arcaneresearch.MODID)
public final class ServerRecipeEvents {
    private ServerRecipeEvents() {
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        rebuild(event.getServer());
    }

    @SubscribeEvent
    public static void onDatapackSync(net.neoforged.neoforge.event.OnDatapackSyncEvent event) {
        event.sendRecipes(
                net.minecraft.world.item.crafting.RecipeType.CRAFTING,
                arcaneresearch.init.ModRecipeTypes.ARCANE_WORKBENCH.get(),
                arcaneresearch.init.ModRecipeTypes.CRUCIBLE.get(),
                arcaneresearch.init.ModRecipeTypes.INFUSION.get());
    }

    @SubscribeEvent
    public static void onReloadListeners(AddServerReloadListenersEvent event) {

        event.addListener(
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "recipe_dependent_data"),
                (ResourceManagerReloadListener) manager -> {
                    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
                    if (server != null) {
                        server.execute(() -> {
                            if (ServerLifecycleHooks.getCurrentServer() == server) {
                                rebuild(server);
                            }
                        });
                    }
                });
    }

    private static void rebuild(MinecraftServer server) {
        if (server == null) {
            return;
        }
        // The recipe index is data-derived: a reload path must drop it, not
        // only the JEI plugin.
        arcaneresearch.common.lib.crafting.ArcaneresearchCraftingManager.invalidateCaches();
        ConfigAspects.registerPotionAspects(server.getRecipeManager());
        ConfigResearch.registerScannableEnchantments(server.registryAccess());
    }
}
