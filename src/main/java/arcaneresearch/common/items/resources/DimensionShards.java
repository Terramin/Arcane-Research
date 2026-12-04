package arcaneresearch.common.items.resources;

import arcaneresearch.Arcaneresearch;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Ported from ThaumicTinkerBase: the two "dimensional shard" items
 * (DIMENSION_SHARDS research) and their creative-tab entries.
 *
 * <p>Everything here is self-contained: registration is done through the mod
 * event bus so no existing Java file has to be edited. Move the code into the
 * regular init classes when integrating the port.</p>
 */
public final class DimensionShards {
    public static final String NETHER_SHARD_ID = "nether_shard";
    public static final String ENDER_SHARD_ID = "ender_shard";

    public static final ResourceLocation NETHER_SHARD = ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, NETHER_SHARD_ID);
    public static final ResourceLocation ENDER_SHARD = ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, ENDER_SHARD_ID);

    private static final ResourceLocation MAIN_TAB =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");

    private DimensionShards() {
    }

    public static void register(net.minecraftforge.registries.DeferredRegister<Item> items) {
        items.register(NETHER_SHARD.getPath(), () -> new Item(new Item.Properties().stacksTo(64).rarity(Rarity.EPIC)));
        items.register(ENDER_SHARD.getPath(), () -> new Item(new Item.Properties().stacksTo(64).rarity(Rarity.EPIC)));
    }

    public static Item netherShard() {
        return ForgeRegistries.ITEMS.getValue(NETHER_SHARD);
    }

    public static Item enderShard() {
        return ForgeRegistries.ITEMS.getValue(ENDER_SHARD);
    }
}
