package arcaneresearch.common.items.armor;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.api.items.IRunicArmor;
import arcaneresearch.common.entities.monster.EntityInhabitedZombie;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.ArmorType;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class ItemCultistPlateArmor extends ArcaneArmorItem implements IRunicArmor {
    @Override
    public int getRunicCharge(ItemStack stack) {
        return 0;
    }

    public ItemCultistPlateArmor(ArmorType type) {
        // 26.4 repairs through the REPAIRABLE component, so iron has to be supplied here;
        // isValidRepairItem below is only a Java-level helper and is never called by the game.
        super(ArcaneArmorMaterials.CULTIST_PLATE, type,
                RegistrationId.item(new net.minecraft.world.item.Item.Properties())
                        .stacksTo(1)
                        .rarity(Rarity.UNCOMMON), net.minecraft.world.item.Items.IRON_INGOT);
    }

    public static ItemCultistPlateArmor createHelmet() {
        return new ItemCultistPlateArmor(ArmorType.HELMET);
    }

    public static ItemCultistPlateArmor createChestplate() {
        return new ItemCultistPlateArmor(ArmorType.CHESTPLATE);
    }

    public static ItemCultistPlateArmor createLeggings() {
        return new ItemCultistPlateArmor(ArmorType.LEGGINGS);
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return repair.is(net.minecraft.world.item.Items.IRON_INGOT) || super.isValidRepairItem(toRepair, repair);
    }

    @Nullable
    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        if (entity instanceof EntityInhabitedZombie) {
            return "arcaneresearch:textures/entity/armor/zombie_plate_armor.png";
        }
        return "arcaneresearch:textures/entity/armor/cultist_plate_armor.png";
    }
}
