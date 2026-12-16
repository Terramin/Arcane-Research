package arcaneresearch.ingametest;
import net.minecraft.core.registries.Registries;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectHelper;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.lib.crafting.ArcaneresearchCraftingManager;
import arcaneresearch.init.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EntityType;

 




public final class AspectCoverageGameTest {

     
    private static final Identifier[] MUST_HAVE = {
            Identifier.parse("minecraft:dirt"),
            Identifier.parse("minecraft:stone"),
            Identifier.parse("minecraft:cobblestone"),
            Identifier.parse("minecraft:sand"),
            Identifier.parse("minecraft:gravel"),
            Identifier.parse("minecraft:iron_ingot"),
            Identifier.parse("minecraft:gold_ingot"),
            Identifier.parse("minecraft:copper_ingot"),
            Identifier.parse("minecraft:redstone"),
            Identifier.parse("minecraft:glowstone_dust"),
            Identifier.parse("minecraft:oak_log"),
            Identifier.parse("minecraft:leather")
    };

    static {
        
        
        StructureUtils.testStructuresSourceDir = java.nio.file.Path.of("ingametest");
    }

     
    private static final Set<String> ALLOWED_EMPTY_ENTITIES = new HashSet<>(Arrays.asList(
            "minecraft:area_effect_cloud", "minecraft:block_display", "minecraft:falling_block",
            "minecraft:interaction", "minecraft:item", "minecraft:item_display",
            "minecraft:lightning_bolt", "minecraft:marker", "minecraft:text_display",
            "minecraft:player", "minecraft:fishing_bobber",
            "minecraft:oak_boat", "minecraft:spruce_boat", "minecraft:birch_boat", "minecraft:jungle_boat",
            "minecraft:acacia_boat", "minecraft:cherry_boat", "minecraft:dark_oak_boat", "minecraft:pale_oak_boat",
            "minecraft:mangrove_boat", "minecraft:poplar_boat", "minecraft:bamboo_raft",
            "minecraft:oak_chest_boat", "minecraft:spruce_chest_boat", "minecraft:birch_chest_boat",
            "minecraft:jungle_chest_boat", "minecraft:acacia_chest_boat", "minecraft:cherry_chest_boat",
            "minecraft:dark_oak_chest_boat", "minecraft:pale_oak_chest_boat", "minecraft:mangrove_chest_boat",
            "minecraft:poplar_chest_boat", "minecraft:bamboo_chest_raft",
            "minecraft:splash_potion", "minecraft:lingering_potion",
            "minecraft:ominous_item_spawner", "minecraft:wind_charge",
            "minecraft:breeze_wind_charge", "minecraft:ice_ball",
            "minecraft:mannequin", "minecraft:cushion"));

    private AspectCoverageGameTest() {
    }

     





    public static void collectVanillaItemsWithoutAspects(GameTestHelper helper) {
        int checked = 0;
        int empty = 0;
        StringBuilder all = new StringBuilder();

        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) {
                continue;
            }
            Identifier id = BuiltInRegistries.ITEM.getKey(item);
            if (id == null || !"minecraft".equals(id.getNamespace())) {
                continue;
            }
            checked++;
            AspectList aspects = ArcaneresearchCraftingManager.getObjectTags(new ItemStack(item));
            if (aspects == null || aspects.size() == 0) {
                empty++;
                all.append(id).append(' ');
            }
        }

        for (Identifier id : MUST_HAVE) {
            Item item = BuiltInRegistries.ITEM.getValue(id);
            if (item == null || item == Items.AIR) {
                helper.fail("Missing vanilla item " + id);
                return;
            }
            AspectList aspects = ArcaneresearchCraftingManager.getObjectTags(new ItemStack(item));
            if (aspects == null || aspects.size() == 0) {
                helper.fail("No aspects for " + id + " — aspect registration is not applied");
                return;
            }
        }

        Arcaneresearch.LOGGER.info(
                "Aspect coverage: {} of {} vanilla items have no aspects.", empty, checked);
        Arcaneresearch.LOGGER.info("Items without aspects: {}", all.toString().trim());

        
        
        try {
            Files.writeString(Paths.get("aspect-coverage-missing.txt"),
                    "Checked " + checked + " vanilla items, " + empty + " without aspects:\n"
                            + all.toString().trim().replace(' ', '\n') + "\n");
        } catch (IOException e) {
            Arcaneresearch.LOGGER.warn("Could not write aspect coverage report", e);
        }

        if (empty > 0) {
            helper.fail(empty + " vanilla items still have no aspects; see run/aspect-coverage-missing.txt");
            return;
        }
        helper.succeed();
    }

     





    public static void collectEntitiesWithoutAspects(GameTestHelper helper) {
        int checked = 0;
        int empty = 0;
        Set<String> missing = new HashSet<>();
        StringBuilder all = new StringBuilder();

        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (id == null || !"minecraft".equals(id.getNamespace())) {
                continue;
            }
            checked++;
            if (AspectHelper.getEntityAspects(id) == null) {
                empty++;
                missing.add(id.toString());
                all.append(id).append(' ');
            }
        }

        Arcaneresearch.LOGGER.info(
                "Entity aspect coverage: {} of {} vanilla entities have no aspects.", empty, checked);
        Arcaneresearch.LOGGER.info("Entities without aspects: {}", all.toString().trim());
        try {
            Files.writeString(Paths.get("entity-aspect-coverage-missing.txt"),
                    "Checked " + checked + " vanilla entities, " + empty + " without aspects:\n"
                            + all.toString().trim().replace(' ', '\n') + "\n");
        } catch (IOException e) {
            Arcaneresearch.LOGGER.warn("Could not write entity aspect coverage report", e);
        }

        Set<String> unexpected = new HashSet<>(missing);
        unexpected.removeAll(ALLOWED_EMPTY_ENTITIES);
        if (!unexpected.isEmpty()) {
            helper.fail("Entities without aspects outside the technical whitelist: " + unexpected);
            return;
        }
        helper.succeed();
    }

     





    public static void modItemAspects(GameTestHelper helper) {
        AspectList amulet = ArcaneresearchCraftingManager.getObjectTags(
                new ItemStack(ModItems.CRIMSON_CULT_AMULET.get()));
        if (amulet == null || amulet.getAmount(Aspect.ELDRITCH) < 1) {
            helper.fail("Crimson cult amulet has no eldritch aspect");
            return;
        }

        for (Aspect aspect : Aspect.aspects.values()) {
            if (aspect == null) {
                continue;
            }
            ItemStack label = new ItemStack(ModItems.LABEL_FILLED.get());
            net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA, label, tag -> tag.putString("aspect", aspect.getTag()));
            AspectList found = ArcaneresearchCraftingManager.getObjectTags(label);
            if (found == null || found.getAmount(aspect) < 1) {
                helper.fail("Marked label " + aspect.getTag() + " resolves no aspect");
                return;
            }
        }
        helper.succeed();
    }
}
