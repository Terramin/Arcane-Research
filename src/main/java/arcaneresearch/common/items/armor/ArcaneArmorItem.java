package arcaneresearch.common.items.armor;

import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;






public class ArcaneArmorItem extends Item {
    private final ArmorMaterial material;
    private final ArmorType armorType;

    public ArcaneArmorItem(ArmorMaterial material, ArmorType type, Item.Properties properties) {
        this(material, type, properties, 0, (Item[]) null);
    }

    public ArcaneArmorItem(ArmorMaterial material, ArmorType type, Item.Properties properties,
                           @Nullable Item... repairItems) {
        this(material, type, properties, 0, repairItems);
    }

    public ArcaneArmorItem(ArmorMaterial material, ArmorType type, Item.Properties properties,
                           int durability, @Nullable Item... repairItems) {
        super(armorProperties(properties, material, type, durability, repairItems));
        this.material = material;
        this.armorType = type;
    }

    private static Item.Properties armorProperties(Item.Properties properties, ArmorMaterial material,
                                                  ArmorType type, int durability, @Nullable Item[] repairItems) {
        Item.Properties result = properties.humanoidArmor(material, type);
        if (durability > 0) {
            result = result.durability(durability);
        }
        if (repairItems != null && repairItems.length > 0) {
            HolderSet<Item> repairs = HolderSet.direct(
                    Arrays.stream(repairItems).map(Item::builtInRegistryHolder).toList());
            result = result.component(DataComponents.REPAIRABLE, new Repairable(repairs));
        }
        return result;
    }

    public ArmorMaterial getMaterial() {
        return material;
    }

    public ArmorType getType() {
        return armorType;
    }

    public EquipmentSlot getEquipmentSlot() {
        return armorType.getSlot();
    }

    public int getDefense() {
        return material.defense().getOrDefault(armorType, 0);
    }

    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return toRepair.isValidRepairItem(repair);
    }

    public boolean canBeDepleted() {
        return true;
    }

    @Nullable
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return null;
    }

    public static ArmorMaterial material(int durabilityFactor, int helmet, int chestplate, int leggings,
                                        int boots, int enchantmentValue, net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> equipSound,
                                        float toughness, float knockbackResistance) {
        return material(durabilityFactor, helmet, chestplate, leggings, boots, enchantmentValue, equipSound,
                toughness, knockbackResistance, EquipmentAssets.IRON);
    }





    public static ArmorMaterial material(int durabilityFactor, int helmet, int chestplate, int leggings,
                                        int boots, int enchantmentValue, net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> equipSound,
                                        float toughness, float knockbackResistance,
                                        ResourceKey<EquipmentAsset> assetId) {
        return material(durabilityFactor, helmet, chestplate, leggings, boots, enchantmentValue, equipSound,
                toughness, knockbackResistance, ItemTags.REPAIRS_IRON_ARMOR, assetId);
    }

    public static ArmorMaterial material(int durabilityFactor, int helmet, int chestplate, int leggings,
                                        int boots, int enchantmentValue, net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> equipSound,
                                        float toughness, float knockbackResistance,
                                        net.minecraft.tags.TagKey<Item> repairIngredient,
                                        ResourceKey<EquipmentAsset> assetId) {
        Map<ArmorType, Integer> defense = new EnumMap<>(ArmorType.class);
        defense.put(ArmorType.HELMET, helmet);
        defense.put(ArmorType.CHESTPLATE, chestplate);
        defense.put(ArmorType.LEGGINGS, leggings);
        defense.put(ArmorType.BOOTS, boots);
        return new ArmorMaterial(durabilityFactor, defense, enchantmentValue, equipSound, toughness,
                knockbackResistance, repairIngredient, assetId);
    }







    public static ArmorMaterial withAsset(ArmorMaterial material, ResourceKey<EquipmentAsset> assetId) {
        if (material.assetId().equals(assetId)) {
            return material;
        }
        return new ArmorMaterial(material.durability(), material.defense(), material.enchantmentValue(),
                material.equipSound(), material.toughness(), material.knockbackResistance(),
                material.repairIngredient(), assetId);
    }
}
