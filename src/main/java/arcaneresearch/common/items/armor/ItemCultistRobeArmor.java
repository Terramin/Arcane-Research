package arcaneresearch.common.items.armor;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.api.items.IRunicArmor;
import arcaneresearch.api.items.IVisDiscountGear;
import arcaneresearch.api.items.IWarpingGear;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.ArmorType;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class ItemCultistRobeArmor extends ArcaneArmorItem implements IVisDiscountGear, IWarpingGear, IRunicArmor {
    @Override
    public int getRunicCharge(ItemStack stack) {
        return 0;
    }

    public ItemCultistRobeArmor(ArmorType type) {
        // 26.4 repairs through the REPAIRABLE component, so iron has to be supplied here;
        // isValidRepairItem below is only a Java-level helper and is never called by the game.
        super(ArcaneArmorMaterials.CULTIST_ROBE, type,
                RegistrationId.item(new net.minecraft.world.item.Item.Properties())
                        .stacksTo(1)
                        .rarity(Rarity.UNCOMMON), net.minecraft.world.item.Items.IRON_INGOT);
    }

    public static ItemCultistRobeArmor createHelmet() {
        return new ItemCultistRobeArmor(ArmorType.HELMET);
    }

    public static ItemCultistRobeArmor createChestplate() {
        return new ItemCultistRobeArmor(ArmorType.CHESTPLATE);
    }

    public static ItemCultistRobeArmor createLeggings() {
        return new ItemCultistRobeArmor(ArmorType.LEGGINGS);
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return repair.is(net.minecraft.world.item.Items.IRON_INGOT) || super.isValidRepairItem(toRepair, repair);
    }

    @Nullable
    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return "arcaneresearch:textures/entity/armor/cultist_robe_armor.png";
    }

    @Override
    public int getVisDiscount(ItemStack stack, Player player) {
        return 1;
    }

    @Override
    public int getWarp(ItemStack itemstack, Player player) {
        return 1;
    }
}
