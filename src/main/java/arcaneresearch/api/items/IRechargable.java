package arcaneresearch.api.items;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

// TODO: Typo in the type name (IRechargable -> IRechargeable); rename and keep a legacy alias if needed.
public interface IRechargable {
    // TODO: Current charge is not part of the contract - it lives in NBT via RechargeHelper, so every
    //  consumer repeats instanceof + NBT handling. Add getCharge/setCharge default methods here.
    int getMaxCharge(ItemStack stack, LivingEntity entity);

    // TODO: No caller in the repo (the HUD never queries it) and EnumChargeDisplay.NEVER is never
    //  returned by the in-repo implementations; wire it into the HUD or remove it.
    EnumChargeDisplay showInHud(ItemStack stack, LivingEntity entity);

    enum EnumChargeDisplay {
        NEVER,
        NORMAL,
        PERIODIC
    }
}
