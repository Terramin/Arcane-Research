package arcaneresearch.common.items.armor;

import arcaneresearch.Arcaneresearch;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import static arcaneresearch.common.items.armor.ArcaneArmorItem.material;
import static arcaneresearch.common.items.armor.ArcaneArmorItem.withAsset;












public final class ArcaneArmorMaterials {
    public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> NO_REPAIR =
            net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,
                    Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "no_repair"));
    public static final ResourceKey<EquipmentAsset> THAUMIUM_ASSET = equipment("thaumium");
    public static final ResourceKey<EquipmentAsset> VOID_ASSET = equipment("void");
    public static final ResourceKey<EquipmentAsset> VOID_ROBE_ASSET = equipment("void_robe");
    public static final ResourceKey<EquipmentAsset> ROBE_ASSET = equipment("robe");
    public static final ResourceKey<EquipmentAsset> FORTRESS_ASSET = equipment("fortress");
    public static final ResourceKey<EquipmentAsset> CULTIST_PLATE_ASSET = equipment("cultist_plate");
    public static final ResourceKey<EquipmentAsset> CULTIST_ROBE_ASSET = equipment("cultist_robe");
    public static final ResourceKey<EquipmentAsset> CULTIST_LEADER_ASSET = equipment("cultist_leader");
    public static final ResourceKey<EquipmentAsset> CULTIST_BOOTS_ASSET = equipment("cultist_boots");
    public static final ResourceKey<EquipmentAsset> TRAVELLER_ASSET = equipment("traveller");
    public static final ResourceKey<EquipmentAsset> GOGGLES_ASSET = equipment("goggles");
    public static final ResourceKey<EquipmentAsset> SHADOW_FORTRESS_ASSET = equipment("shadow_fortress");
    public static final ResourceKey<EquipmentAsset> VOID_FORTRESS_ASSET = equipment("void_fortress");
    public static final ResourceKey<EquipmentAsset> AWAKENED_ASSET = equipment("awakened");
    public static final ResourceKey<EquipmentAsset> ICHORCLOTH_ASSET = equipment("ichorcloth");

    public static final ArmorMaterial THAUMIUM = material(25, 2, 6, 5, 2, 25,
            SoundEvents.ARMOR_EQUIP_IRON, 1.0F, 0.0F, THAUMIUM_ASSET);




    public static final ArmorMaterial SPECIAL = material(25, 1, 3, 2, 1, 25,
            SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F);
    public static final ArmorMaterial ROBE = material(25, 1, 3, 2, 1, 25,
            SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, ROBE_ASSET);
    public static final ArmorMaterial GOGGLES = material(25, 1, 3, 2, 1, 25,
            SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, GOGGLES_ASSET);
    public static final ArmorMaterial TRAVELLER = material(25, 1, 3, 2, 1, 25,
            SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, TRAVELLER_ASSET);
    public static final ArmorMaterial VOID = material(10, 3, 8, 6, 3, 10,
            SoundEvents.ARMOR_EQUIP_CHAIN, 1.0F, 0.0F, VOID_ASSET);
    public static final ArmorMaterial VOIDROBE = material(18, 4, 9, 7, 4, 10,
            SoundEvents.ARMOR_EQUIP_LEATHER, 2.0F, 0.0F, VOID_ROBE_ASSET);
    public static final ArmorMaterial FORTRESS = material(40, 3, 7, 6, 3, 25,
            SoundEvents.ARMOR_EQUIP_IRON, 3.0F, 0.1F, FORTRESS_ASSET);
    public static final ArmorMaterial CULTIST_PLATE = material(18, 2, 6, 5, 2, 13,
            SoundEvents.ARMOR_EQUIP_IRON, 0.0F, 0.0F, NO_REPAIR, CULTIST_PLATE_ASSET);
    public static final ArmorMaterial CULTIST_ROBE = material(17, 2, 5, 4, 2, 13,
            SoundEvents.ARMOR_EQUIP_CHAIN, 0.0F, 0.0F, NO_REPAIR, CULTIST_ROBE_ASSET);
    public static final ArmorMaterial CULTIST_LEADER = material(30, 3, 7, 6, 3, 20,
            SoundEvents.ARMOR_EQUIP_IRON, 1.0F, 0.0F, NO_REPAIR, CULTIST_LEADER_ASSET);
    public static final ArmorMaterial CULTIST_BOOTS = withAsset(ArmorMaterials.IRON, CULTIST_BOOTS_ASSET);

    private ArcaneArmorMaterials() {
    }

    private static ResourceKey<EquipmentAsset> equipment(String name) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID,
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, name));
    }
}
