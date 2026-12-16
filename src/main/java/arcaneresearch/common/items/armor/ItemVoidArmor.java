package arcaneresearch.common.items.armor;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.api.items.IRunicArmor;
import arcaneresearch.api.items.IWarpingGear;
import arcaneresearch.init.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.ArmorType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ItemVoidArmor extends ArcaneArmorItem implements IWarpingGear, IRunicArmor {
    @Override
    public int getRunicCharge(ItemStack stack) {
        return 0;
    }

    public ItemVoidArmor(ArmorType type) {
        super(ArcaneArmorMaterials.VOID, type,
                RegistrationId.item(new Item.Properties()).rarity(Rarity.UNCOMMON), ModItems.VOID_METAL_INGOT.get());
    }

    public static ItemVoidArmor createHelmet() {
        return new ItemVoidArmor(ArmorType.HELMET);
    }

    public static ItemVoidArmor createChestplate() {
        return new ItemVoidArmor(ArmorType.CHESTPLATE);
    }

    public static ItemVoidArmor createLeggings() {
        return new ItemVoidArmor(ArmorType.LEGGINGS);
    }

    public static ItemVoidArmor createBoots() {
        return new ItemVoidArmor(ArmorType.BOOTS);
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return repair.is(ModItems.VOID_METAL_INGOT.get()) || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull ServerLevel level, @NotNull Entity entity,
                              @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (stack.isDamaged() && entity.tickCount % 20 == 0 && entity instanceof LivingEntity) {
            stack.setDamageValue(stack.getDamageValue() - 1);
        }
    }

    @Nullable
    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        if (slot == EquipmentSlot.LEGS) {
            return "arcaneresearch:textures/entity/armor/void_2.png";
        }
        return "arcaneresearch:textures/entity/armor/void_1.png";
    }

    @Override
    public int getWarp(ItemStack itemstack, Player player) {
        return 1;
    }
}
