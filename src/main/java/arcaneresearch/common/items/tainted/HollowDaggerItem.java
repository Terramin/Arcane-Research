package arcaneresearch.common.items.tainted;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import arcaneresearch.common.lib.utils.PlayerItemHelper;
import org.jetbrains.annotations.NotNull;

public class HollowDaggerItem extends SwordItem {
    public HollowDaggerItem() {
        super(TaintedMaterials.TOOL_HOLLOW, 1, -1.6F,
                new Properties().rarity(Rarity.UNCOMMON).stacksTo(1));
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return TaintedMaterials.TOOL_HOLLOW.getRepairIngredient().test(repair)
                || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        if (!(attacker instanceof Player player) || attacker.level().isClientSide) {
            return result;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack held = player.getInventory().getItem(i);
            if (held.isEmpty()
                    || !(held.getItem() instanceof arcaneresearch.common.items.consumables.ItemPhial phial)
                    || !phial.isEmpty(held)) {
                continue;
            }
            held.shrink(1);
            ItemStack blood = new ItemStack(TaintedItems.CRIMSON_BLOOD.get());
            PlayerItemHelper.give(player, blood);
            attacker.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.6F, 1.0F);
            break;
        }
        return result;
    }
}
