package arcaneresearch.common.items.shields;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.api.items.IWarpingGear;
import arcaneresearch.common.items.tools.voidmetal.VoidTool;
import arcaneresearch.init.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class VoidShieldItem extends ShieldItem implements IWarpingGear {

    public VoidShieldItem() {
        super(RegistrationId.item(RegistrationId.item(new Properties())).durability(512).stacksTo(1).enchantable(10).repairable(ModItems.VOID_METAL_INGOT.get()));
    }

    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return VoidTool.canRepair(repair);
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull ServerLevel level, @NotNull Entity entity,
                              @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        VoidTool.repairOverTime(stack, entity);
    }

    public int getEnchantmentValue() {
        return 10;
    }

    @Override
    public int getWarp(ItemStack itemstack, Player player) {
        return 1;
    }
}
