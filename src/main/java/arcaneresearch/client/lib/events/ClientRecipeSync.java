package arcaneresearch.client.lib.events;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.internal.CommonInternals;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class ClientRecipeSync {
    private static final Set<Identifier> SYNCED = ConcurrentHashMap.newKeySet();

    private ClientRecipeSync() {
    }

    @SubscribeEvent
    public static void onRecipesReceived(RecipesReceivedEvent event) {
        clear();
        for (RecipeHolder<?> holder : event.getRecipeMap().values()) {
            Identifier id = holder.id().identifier();
            CommonInternals.craftingRecipeCatalogFake.put(id, holder.value());
            SYNCED.add(id);
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }

    private static void clear() {
        for (Identifier id : SYNCED) {
            CommonInternals.craftingRecipeCatalogFake.remove(id);
        }
        SYNCED.clear();
    }
}
