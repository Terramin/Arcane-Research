package arcaneresearch.common.items.resources;

import arcaneresearch.Arcaneresearch;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

/** Ported from KamiFeature: standalone ichor-chain materials. */
public final class IchorMaterials {
    public static final ResourceLocation ICHOR = id("ichor");
    public static final ResourceLocation ICHOR_CLOTH = id("ichor_cloth");
    public static final ResourceLocation ICHORIUM_INGOT = id("ichorium_ingot");
    public static final ResourceLocation ICHORIUM_NUGGET = id("ichorium_nugget");

    private static final ResourceLocation MAIN_TAB =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");

    private IchorMaterials() {
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    public static void register(net.minecraftforge.registries.DeferredRegister<Item> items) {
        for (ResourceLocation id : new ResourceLocation[]{
                ICHOR, ICHOR_CLOTH, ICHORIUM_INGOT, ICHORIUM_NUGGET}) {
            items.register(id.getPath(),
                    () -> new Item(new Item.Properties().stacksTo(64).rarity(Rarity.EPIC)));
        }
    }

}
