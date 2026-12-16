package arcaneresearch.client.itemmodel;

import arcaneresearch.Arcaneresearch;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

 










public final class ItemModelPropertyTypes {
    public static final DeferredRegister<MapCodec<? extends ConditionalItemModelProperty>> CONDITIONAL =
            DeferredRegister.create(ClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, Arcaneresearch.MODID);
    public static final DeferredRegister<MapCodec<? extends RangeSelectItemModelProperty>> RANGE_SELECT =
            DeferredRegister.create(ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, Arcaneresearch.MODID);

    static {
        CONDITIONAL.register("focus", () -> ItemModelProperties.CasterFocus.MAP_CODEC);
        CONDITIONAL.register("linked", () -> ItemModelProperties.MirrorLinked.MAP_CODEC);
        CONDITIONAL.register("stored", () -> ItemModelProperties.ThaumonomiconStored.MAP_CODEC);
        CONDITIONAL.register("complete", () -> ItemModelProperties.ResearchComplete.MAP_CODEC);

        RANGE_SELECT.register("fill", () -> ItemModelProperties.JarFill.MAP_CODEC);
        RANGE_SELECT.register("cap", () -> ItemModelProperties.WandCapIndex.MAP_CODEC);
        RANGE_SELECT.register("rod", () -> ItemModelProperties.WandRodIndex.MAP_CODEC);
        RANGE_SELECT.register("charm_frame", () -> ItemModelProperties.CharmFrame.MAP_CODEC);
        RANGE_SELECT.register("type", () -> ItemModelProperties.VariantType.MAP_CODEC);
    }

    private ItemModelPropertyTypes() {
    }

    public static void register(IEventBus modBus) {
        CONDITIONAL.register(modBus);
        RANGE_SELECT.register(modBus);
    }
}
