package arcaneresearch.api;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import arcaneresearch.Arcaneresearch;

import java.util.EnumMap;
import java.util.Map;

public class ArcaneresearchMaterials {




    private static final TagKey<Item> REPAIR_INGOTS =
            TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "ingots"));

    public static final ToolMaterial TOOLMAT_THAUMIUM = new ToolMaterial(
            BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 500, 7.0F, 2.5F, 22, REPAIR_INGOTS);
    public static final ToolMaterial TOOLMAT_VOID = new ToolMaterial(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 150, 8.0F, 3.0F, 10, REPAIR_INGOTS);
    public static final ToolMaterial TOOLMAT_ELEMENTAL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2031, 9.0F, 4.5F, 25, REPAIR_INGOTS);

    public static final ArmorMaterial ARMORMAT_THAUMIUM = new ArmorMaterial(
            25, defense(2, 5, 6, 2), 25, SoundEvents.ARMOR_EQUIP_IRON, 1.0F, 0.0F,
            REPAIR_INGOTS, armorAsset("thaumium"));
    public static final ArmorMaterial ARMORMAT_SPECIAL = new ArmorMaterial(
            25, defense(1, 2, 3, 1), 25, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F,
            ItemTags.REPAIRS_LEATHER_ARMOR, armorAsset("special"));
    public static final ArmorMaterial ARMORMAT_VOID = new ArmorMaterial(
            10, defense(3, 6, 8, 3), 10, SoundEvents.ARMOR_EQUIP_CHAIN, 1.0F, 0.0F,
            REPAIR_INGOTS, armorAsset("void"));
    public static final ArmorMaterial ARMORMAT_VOIDROBE = new ArmorMaterial(
            18, defense(4, 7, 9, 4), 10, SoundEvents.ARMOR_EQUIP_LEATHER, 2.0F, 0.0F,
            REPAIR_INGOTS, armorAsset("void_robe"));
    public static final ArmorMaterial ARMORMAT_FORTRESS = new ArmorMaterial(
            40, defense(3, 6, 7, 3), 25, SoundEvents.ARMOR_EQUIP_IRON, 3.0F, 0.1F,
            REPAIR_INGOTS, armorAsset("fortress"));
    public static final ArmorMaterial ARMORMAT_CULTIST_PLATE = new ArmorMaterial(
            18, defense(2, 5, 6, 2), 13, SoundEvents.ARMOR_EQUIP_IRON, 0.0F, 0.0F,
            ItemTags.REPAIRS_IRON_ARMOR, armorAsset("cultist_plate"));
    public static final ArmorMaterial ARMORMAT_CULTIST_ROBE = new ArmorMaterial(
            17, defense(2, 4, 5, 2), 13, SoundEvents.ARMOR_EQUIP_CHAIN, 0.0F, 0.0F,
            ItemTags.REPAIRS_IRON_ARMOR, armorAsset("cultist_robe"));
    public static final ArmorMaterial ARMORMAT_CULTIST_LEADER = new ArmorMaterial(
            30, defense(3, 6, 7, 3), 20, SoundEvents.ARMOR_EQUIP_IRON, 1.0F, 0.0F,
            ItemTags.REPAIRS_IRON_ARMOR, armorAsset("cultist_leader"));





    private static Map<ArmorType, Integer> defense(int boots, int legs, int chest, int helmet) {
        Map<ArmorType, Integer> map = new EnumMap<>(ArmorType.class);
        map.put(ArmorType.BOOTS, boots);
        map.put(ArmorType.LEGGINGS, legs);
        map.put(ArmorType.CHESTPLATE, chest);
        map.put(ArmorType.HELMET, helmet);
        map.put(ArmorType.BODY, 0);
        return map;
    }









    private static ResourceKey<EquipmentAsset> armorAsset(String name) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID,
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, name));
    }
}
