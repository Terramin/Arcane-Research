package arcaneresearch.common.items.tainted;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import arcaneresearch.common.lib.utils.PlayerItemHelper;
import org.jetbrains.annotations.NotNull;

public class HollowDaggerItem extends Item {
    public HollowDaggerItem() {
        super(RegistrationId.item(new Item.Properties()).rarity(Rarity.UNCOMMON).stacksTo(1)
                .sword(TaintedMaterials.TOOL_HOLLOW, 1.0F, -1.6F)
                .repairable(net.minecraft.world.item.Items.BONE));
    }

    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(TaintedMaterials.TOOL_HOLLOW.repairItems());
    }

    @Override
    public void postHurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        super.postHurtEnemy(stack, target, attacker);
        if (!(attacker instanceof Player player) || attacker.level().isClientSide()) {
            return;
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
    }
}
