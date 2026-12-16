package arcaneresearch.common.items.tools;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.common.lib.utils.CreativeHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;

public class ItemBoneBow extends BowItem {
    private static int debugShots = 0;

    public ItemBoneBow() {
        super(RegistrationId.item(new Item.Properties()).durability(512).stacksTo(1).enchantable(3).repairable(Items.BONE));
    }

    private static int enchantLevel(Level level, ResourceKey<Enchantment> key, ItemStack stack) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .get(key)
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack))
                .orElse(0);
    }

    @Override
    public void onUseTick(@NotNull Level level, @NotNull LivingEntity entity, @NotNull ItemStack stack, int remainingUseDuration) {
        if (entity instanceof Player player
                && getUseDuration(stack, entity) - remainingUseDuration > 18) {
            player.releaseUsingItem();
        }
    }

    @Override
    public boolean releaseUsing(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) {
            return false;
        }
        boolean infinite = CreativeHelper.isCreative(player)
                || enchantLevel(level, Enchantments.INFINITY, stack) > 0;
        ItemStack ammo = player.getProjectile(stack);
        int charge = this.getUseDuration(stack, entity) - timeLeft;
        charge = EventHooks.onArrowLoose(stack, level, player, charge);
        if (charge < 0) {
            return false;
        }
        float power = charge / 10.0F;
        power = (power * power + power * 2.0F) / 3.0F;
        if (debugShots < 5) {
            debugShots++;
            arcaneresearch.Arcaneresearch.LOGGER.info(
                    "[BowRelease] side={} charge={} power={} ammo={}",
                    level.isClientSide() ? "client" : "server", charge, power, ammo);
        }
        if (power < 0.1F) {
            return false;
        }
        if (power > 1.0F) {
            power = 1.0F;
        }
        boolean noConsume = infinite && ammo.is(Items.ARROW);
        if (!level.isClientSide()) {
            ArrowItem arrowItem = ammo.getItem() instanceof ArrowItem arrow ? arrow : (ArrowItem) Items.ARROW;
            AbstractArrow arrow = arrowItem.createArrow(level, ammo, player, stack);
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, power * 2.5F, 1.0F);
            double baseDamage = 2.5D;
            int powerLevel = enchantLevel(level, Enchantments.POWER, stack);
            if (powerLevel > 0) {
                baseDamage += (double) powerLevel * 0.5D + 0.5D;
            }
            arrow.setBaseDamage(baseDamage);
            if (enchantLevel(level, Enchantments.FLAME, stack) > 0) {
                arrow.igniteForSeconds(100.0F);
            }
            stack.hurtAndBreak(1, player, player.getUsedItemHand());
            if (noConsume || (CreativeHelper.isCreative(player)
                    && (ammo.is(Items.SPECTRAL_ARROW) || ammo.is(Items.TIPPED_ARROW)))) {
                arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            }
            level.addFreshEntity(arrow);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT,
                SoundSource.PLAYERS, 1.0F,
                1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F);
        if (!noConsume && CreativeHelper.consumesItems(player)) {
            ammo.shrink(1);
            if (ammo.isEmpty()) {
                player.getInventory().removeItem(ammo);
            }
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return true;
    }

    @Override
    public @NotNull InteractionResult use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        return super.use(level, player, hand);
    }
}
