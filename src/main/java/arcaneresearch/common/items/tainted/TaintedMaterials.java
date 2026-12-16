package arcaneresearch.common.items.tainted;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.EnumMap;
import java.util.Map;

public final class TaintedMaterials {
    public static final ToolMaterial TOOL_HOLLOW = new ToolMaterial(
            BlockTags.INCORRECT_FOR_STONE_TOOL, 200, 4.0F, -0.5F, 5, ItemTags.STONE_TOOL_MATERIALS);



    public static final ToolMaterial TOOL_SHADOW = new ToolMaterial(
            BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 2500, 17.0F, 6.0F, 30, ItemTags.NETHERITE_TOOL_MATERIALS);

    public static final ArmorMaterial ARMOR_SHADOWFORTRESS = armor(
            new int[]{4, 10, 6, 0}, 3000, 30, 3.0F, 0.0F);

    public static final ArmorMaterial ARMOR_VOIDFORTRESS = armor(
            new int[]{4, 8, 6, 0}, 300, 30, 2.0F, 0.0F);






    private static ArmorMaterial armor(int[] protection, int durabilityFactor,
                                       int enchantmentValue, float toughness, float knockback) {
        return new ArmorMaterial(
                durabilityFactor,
                defense(protection),
                enchantmentValue,
                SoundEvents.ARMOR_EQUIP_IRON,
                toughness,
                knockback,
                ItemTags.REPAIRS_IRON_ARMOR,
                EquipmentAssets.IRON);
    }




    private static Map<ArmorType, Integer> defense(int[] protection) {
        Map<ArmorType, Integer> map = new EnumMap<>(ArmorType.class);
        map.put(ArmorType.HELMET, protection[0]);
        map.put(ArmorType.CHESTPLATE, protection[1]);
        map.put(ArmorType.LEGGINGS, protection[2]);
        map.put(ArmorType.BOOTS, protection[3]);
        return map;
    }

    public static int durability(ArmorType type, int factor) {
        int unit = switch (type) {
            case HELMET -> 13;
            case CHESTPLATE -> 15;
            case LEGGINGS -> 16;
            case BOOTS -> 11;
            case BODY -> 16;
        };
        return unit * factor;
    }

    private TaintedMaterials() {
    }
}
