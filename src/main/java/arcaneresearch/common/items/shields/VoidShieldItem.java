package arcaneresearch.common.items.shields;

import arcaneresearch.api.items.IWarpingGear;
import arcaneresearch.common.items.tools.voidmetal.VoidTool;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class VoidShieldItem extends ShieldItem implements IWarpingGear {

    public VoidShieldItem() {
        super(new Properties().durability(512));
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return VoidTool.canRepair(repair) || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        VoidTool.repairOverTime(stack, entity);
    }

    @Override
    public int getEnchantmentValue() {
        return 10;
    }

    @Override
    public int getWarp(ItemStack itemstack, Player player) {
        return 1;
    }
}
