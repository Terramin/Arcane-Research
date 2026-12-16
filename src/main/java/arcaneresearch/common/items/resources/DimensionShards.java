package arcaneresearch.common.items.resources;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.Arcaneresearch;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;









public final class DimensionShards {
    public static final String NETHER_SHARD_ID = "nether_shard";
    public static final String ENDER_SHARD_ID = "ender_shard";

    public static final Identifier NETHER_SHARD = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, NETHER_SHARD_ID);
    public static final Identifier ENDER_SHARD = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, ENDER_SHARD_ID);

    private static final Identifier MAIN_TAB =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");

    private DimensionShards() {
    }

    public static void register(net.neoforged.neoforge.registries.DeferredRegister<Item> items) {
        RegistrationId.register(items, NETHER_SHARD.getPath(), () -> new Item(RegistrationId.item(new Item.Properties()).stacksTo(64).rarity(Rarity.EPIC)));
        RegistrationId.register(items, ENDER_SHARD.getPath(), () -> new Item(RegistrationId.item(new Item.Properties()).stacksTo(64).rarity(Rarity.EPIC)));
    }

    public static Item netherShard() {
        return BuiltInRegistries.ITEM.getValue(NETHER_SHARD);
    }

    public static Item enderShard() {
        return BuiltInRegistries.ITEM.getValue(ENDER_SHARD);
    }
}
