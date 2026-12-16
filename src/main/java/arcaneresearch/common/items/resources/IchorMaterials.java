package arcaneresearch.common.items.resources;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.core.registries.Registries;

import arcaneresearch.Arcaneresearch;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

 
public final class IchorMaterials {
    public static final Identifier ICHOR = id("ichor");
    public static final Identifier ICHOR_CLOTH = id("ichor_cloth");
    public static final Identifier ICHORIUM_INGOT = id("ichorium_ingot");
    public static final Identifier ICHORIUM_NUGGET = id("ichorium_nugget");

    private static final Identifier MAIN_TAB =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");

    private IchorMaterials() {
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    public static void register(net.neoforged.neoforge.registries.DeferredRegister<Item> items) {
        for (Identifier id : new Identifier[]{
                ICHOR, ICHOR_CLOTH, ICHORIUM_INGOT, ICHORIUM_NUGGET}) {
            RegistrationId.register(items, id.getPath(),
                    () -> new Item(RegistrationId.item(new Item.Properties()).stacksTo(64).rarity(Rarity.EPIC)));
        }
    }

}
