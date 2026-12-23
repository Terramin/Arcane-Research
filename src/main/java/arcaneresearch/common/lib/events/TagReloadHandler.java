package arcaneresearch.common.lib.events;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.ArcaneresearchApi;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;

 
@EventBusSubscriber(modid = Arcaneresearch.MODID)
public final class TagReloadHandler {

    private TagReloadHandler() {
    }

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        // A reload is a rebuild, not a one-shot flush: derived entries are
        // dropped, retained tag registrations re-applied and the recipe index
        // invalidated, all under one generation bump.
        ArcaneresearchApi.reloadAspectTags();
    }
}
