package arcaneresearch.client.tint;

import arcaneresearch.Arcaneresearch;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

 








public final class ItemTintSourceTypes {
    public static final DeferredRegister<MapCodec<? extends ItemTintSource>> TINT_SOURCE_TYPES =
            DeferredRegister.create(ClientRegistries.ITEM_TINT_SOURCE_TYPE, Arcaneresearch.MODID);

    static {
        TINT_SOURCE_TYPES.register("aspect_container", () -> ItemTints.AspectContainer.MAP_CODEC);
        TINT_SOURCE_TYPES.register("block_color", () -> ItemTints.BlockColor.MAP_CODEC);
        TINT_SOURCE_TYPES.register("banner", () -> ItemTints.Banner.MAP_CODEC);
        TINT_SOURCE_TYPES.register("caster_focus", () -> ItemTints.CasterFocus.MAP_CODEC);
        TINT_SOURCE_TYPES.register("focus", () -> ItemTints.Focus.MAP_CODEC);
        TINT_SOURCE_TYPES.register("golem_material", () -> ItemTints.GolemMaterial.MAP_CODEC);
        TINT_SOURCE_TYPES.register("dyeable", () -> ItemTints.Dyeable.MAP_CODEC);
        TINT_SOURCE_TYPES.register("foliage", () -> ItemTints.Foliage.MAP_CODEC);
        TINT_SOURCE_TYPES.register("research_note", () -> ItemTints.ResearchNote.MAP_CODEC);
    }

    private ItemTintSourceTypes() {
    }

    public static void register(IEventBus modBus) {
        TINT_SOURCE_TYPES.register(modBus);
    }
}
