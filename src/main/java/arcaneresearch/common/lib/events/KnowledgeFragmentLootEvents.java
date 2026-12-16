package arcaneresearch.common.lib.events;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.lib.research.KnowledgeFragmentDrops;
import arcaneresearch.init.ModItems;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.ints.UniformGenerator;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.Set;







@EventBusSubscriber(modid = Arcaneresearch.MODID)
public final class KnowledgeFragmentLootEvents {

    private static final Set<ResourceKey<LootTable>> GENERIC_CHESTS = Set.of(
            BuiltInLootTables.SIMPLE_DUNGEON,
            BuiltInLootTables.DESERT_PYRAMID,
            BuiltInLootTables.JUNGLE_TEMPLE,
            BuiltInLootTables.ABANDONED_MINESHAFT,
            BuiltInLootTables.STRONGHOLD_CORRIDOR,
            BuiltInLootTables.STRONGHOLD_CROSSING);

    private KnowledgeFragmentLootEvents() {
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        ResourceKey<LootTable> key = event.getKey();
        boolean library = BuiltInLootTables.STRONGHOLD_LIBRARY.equals(key);
        boolean generic = GENERIC_CHESTS.contains(key);
        if ((!library && !generic) || ModItems.KNOWLEDGE_FRAGMENT == null) {
            return;
        }

        int min = library ? KnowledgeFragmentDrops.LIBRARY_MIN : KnowledgeFragmentDrops.OTHER_MIN;
        int max = library ? KnowledgeFragmentDrops.LIBRARY_MAX : KnowledgeFragmentDrops.OTHER_MAX;
        float chance = library
                ? KnowledgeFragmentDrops.STRONGHOLD_LIBRARY_CHANCE
                : KnowledgeFragmentDrops.OTHER_CHEST_CHANCE;



        LootPool pool = LootPool.lootPool()
                .add(LootItem.lootTableItem(ModItems.KNOWLEDGE_FRAGMENT.get()))
                .setRolls(Holder.direct(new UniformGenerator(
                        Holder.direct(new ConstantValue(min)),
                        Holder.direct(new ConstantValue(max + 1)))))
                .when(LootItemRandomChanceCondition.randomChance(chance))
                .build();
        event.getTable().addPool(pool);
    }
}
