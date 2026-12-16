package arcaneresearch.common.items.tools.elemental;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class ElementalPickaxeItem extends Item implements ElementalTool {
    public ElementalPickaxeItem() {
        super(ElementalTool.createProperties()
                .pickaxe(ElementalTool.MATERIAL, 1.0F, -2.8F)
                .repairable(arcaneresearch.init.ModItems.THAUMIUM_INGOT.get()));
    }

    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return ElementalTool.canRepair(repair);
    }

    @Override
    public void postHurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        if (!attacker.level().isClientSide()
                && (!(target instanceof Player) || isPvPEnabled(attacker.level()))) {
            target.igniteForSeconds(2.0F);
        }
        super.postHurtEnemy(stack, target, attacker);
    }

    private boolean isPvPEnabled(Level level) {
        return !(level instanceof ServerLevel serverLevel) || serverLevel.isPvpAllowed();
    }
}
