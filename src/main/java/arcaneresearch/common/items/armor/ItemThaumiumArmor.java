package arcaneresearch.common.items.armor;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.api.items.IRunicArmor;
import arcaneresearch.init.ModItems;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.ArmorType;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class ItemThaumiumArmor extends ArcaneArmorItem implements IRunicArmor {
    @Override
    public int getRunicCharge(ItemStack stack) {
        return 0;
    }

    public ItemThaumiumArmor(ArmorType type) {
        super(ArcaneArmorMaterials.THAUMIUM, type,
                RegistrationId.item(new Item.Properties()).rarity(Rarity.UNCOMMON), ModItems.THAUMIUM_INGOT.get());
    }

    public static ItemThaumiumArmor createHelmet() {
        return new ItemThaumiumArmor(ArmorType.HELMET);
    }

    public static ItemThaumiumArmor createChestplate() {
        return new ItemThaumiumArmor(ArmorType.CHESTPLATE);
    }

    public static ItemThaumiumArmor createLeggings() {
        return new ItemThaumiumArmor(ArmorType.LEGGINGS);
    }

    public static ItemThaumiumArmor createBoots() {
        return new ItemThaumiumArmor(ArmorType.BOOTS);
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return repair.is(ModItems.THAUMIUM_INGOT.get()) || super.isValidRepairItem(toRepair, repair);
    }

    @Nullable
    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        if (slot == EquipmentSlot.LEGS) {
            return "arcaneresearch:textures/entity/armor/thaumium_2.png";
        }
        return "arcaneresearch:textures/entity/armor/thaumium_1.png";
    }
}
