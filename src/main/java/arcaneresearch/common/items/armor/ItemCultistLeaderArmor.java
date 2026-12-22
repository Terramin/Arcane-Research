package arcaneresearch.common.items.armor;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.api.items.IRunicArmor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.ArmorType;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class ItemCultistLeaderArmor extends ArcaneArmorItem implements IRunicArmor {
    @Override
    public int getRunicCharge(ItemStack stack) {
        return 0;
    }

    public ItemCultistLeaderArmor(ArmorType type) {
        // 26.4 repairs through the REPAIRABLE component, so iron has to be supplied here;
        // isValidRepairItem below is only a Java-level helper and is never called by the game.
        super(ArcaneArmorMaterials.CULTIST_LEADER, type,
                RegistrationId.item(new net.minecraft.world.item.Item.Properties())
                        .stacksTo(1)
                        .rarity(Rarity.RARE), net.minecraft.world.item.Items.IRON_INGOT);
    }

    public static ItemCultistLeaderArmor createHelmet() {
        return new ItemCultistLeaderArmor(ArmorType.HELMET);
    }

    public static ItemCultistLeaderArmor createChestplate() {
        return new ItemCultistLeaderArmor(ArmorType.CHESTPLATE);
    }

    public static ItemCultistLeaderArmor createLeggings() {
        return new ItemCultistLeaderArmor(ArmorType.LEGGINGS);
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return repair.is(net.minecraft.world.item.Items.IRON_INGOT) || super.isValidRepairItem(toRepair, repair);
    }

    @Nullable
    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return "arcaneresearch:textures/entity/armor/cultist_leader_armor.png";
    }
}
