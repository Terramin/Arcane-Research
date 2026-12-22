package arcaneresearch.common.items.armor;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.api.items.IGoggles;
import arcaneresearch.api.items.IRevealer;
import arcaneresearch.api.items.IRunicArmor;
import arcaneresearch.api.items.IVisDiscountGear;
import arcaneresearch.init.ModItems;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.ArmorType;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import javax.annotation.Nullable;

public class ItemGoggles extends ArcaneArmorItem implements IVisDiscountGear, IRevealer, IGoggles, ICurioItem, IRunicArmor {
    @Override
    public int getRunicCharge(ItemStack stack) {
        return 0;
    }

    /**
     * The armour material alone would give the helmet 325 durability (13 * 25), but
     * 1.20.1 passed an explicit 350 to {@code Item.Properties#durability}, and
     * {@code ArmorItem#defaultDurability} never replaces an existing value - the
     * effective 1.20.1 durability was therefore 350. Keep that value explicit so it
     * does not silently depend on the order of the property calls.
     */
    private static final int DURABILITY = 350;

    public ItemGoggles() {
        super(ArcaneArmorMaterials.GOGGLES, ArmorType.HELMET,
                RegistrationId.item(new net.minecraft.world.item.Item.Properties())
                        .stacksTo(1)
                        .rarity(Rarity.RARE), DURABILITY, ModItems.BRASS_INGOT.get(),
                ModItems.ENCHANTED_FABRIC.get());
    }

    @Override
    public int getVisDiscount(ItemStack stack, Player player) {
        return 5;
    }

    @Override
    public boolean showNodes(ItemStack itemstack, LivingEntity player) {
        return true;
    }

    @Override
    public boolean showIngamePopups(ItemStack itemstack, LivingEntity player) {
        return true;
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return repair.is(ModItems.BRASS_INGOT.get()) || super.isValidRepairItem(toRepair, repair);
    }

    @Nullable
    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return "arcaneresearch:textures/entity/armor/goggles.png";
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return slotContext.identifier().equals("head");
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return true;
    }
}
