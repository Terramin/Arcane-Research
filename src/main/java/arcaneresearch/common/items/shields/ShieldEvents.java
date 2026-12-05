package arcaneresearch.common.items.shields;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.init.ModItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Arcaneresearch.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ShieldEvents {
    private static final int SAP_TICKS = 100;
    private static final int SAP_AMPLIFIER = 0;
    private static final int WARDING_SHIELD_DAMAGE_MULTIPLIER = 2;

    private ShieldEvents() {}

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        LivingEntity blocker = event.getEntity();
        if (blocker.level().isClientSide || event.getAmount() <= 0.0F) {
            return;
        }
        ItemStack shield = blocker.getUseItem();
        if (shield.isEmpty() || !isWardingShield(shield) || !isActuallyBlocking(blocker, shield)) {
            return;
        }
        DamageSource source = event.getSource();
        if (!isWardedMagic(source) || !canBlockFromDirection(blocker, source)) {
            return;
        }

        // Magic/indirect magic bypass vanilla shields in 1.20.1; warding shields block them explicitly.
        event.setCanceled(true);
        hurtShield(blocker, shield, event.getAmount() * WARDING_SHIELD_DAMAGE_MULTIPLIER);
        blocker.level().playSound(null, blocker.getX(), blocker.getY(), blocker.getZ(),
                SoundEvents.SHIELD_BLOCK, blocker.getSoundSource(), 1.0F, 0.8F + blocker.level().random.nextFloat() * 0.4F);
    }

    @SubscribeEvent
    public static void onShieldBlock(ShieldBlockEvent event) {
        if (event.isCanceled()) {
            return;
        }
        LivingEntity blocker = event.getEntity();
        ItemStack shield = blocker.getUseItem();
        if (shield.isEmpty()) {
            return;
        }

        DamageSource source = event.getDamageSource();
        if (isVoidShield(shield) && !source.is(DamageTypeTags.IS_PROJECTILE)
                && source.getDirectEntity() instanceof LivingEntity attacker) {
            attacker.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, SAP_TICKS, SAP_AMPLIFIER), blocker);
        }
    }

    private static boolean isWardingShield(ItemStack stack) {
        return stack.is(ModItems.THAUMIUM_SHIELD.get()) || stack.is(ModItems.VOID_SHIELD.get());
    }

    private static boolean isVoidShield(ItemStack stack) {
        return stack.is(ModItems.VOID_SHIELD.get());
    }

    private static boolean isWardedMagic(DamageSource source) {
        return source.is(net.minecraft.world.damagesource.DamageTypes.MAGIC)
                || source.is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC);
    }

    private static boolean isActuallyBlocking(LivingEntity blocker, ItemStack shield) {
        if (!blocker.isBlocking()) {
            return false;
        }
        if (!(shield.getItem() instanceof ShieldItem)) {
            return false;
        }
        return shield.getUseDuration() - blocker.getUseItemRemainingTicks() >= 5;
    }

    private static boolean canBlockFromDirection(LivingEntity blocker, DamageSource source) {
        Vec3 sourcePos = source.getSourcePosition();
        if (sourcePos == null) {
            return false;
        }
        Vec3 view = blocker.getViewVector(1.0F);
        Vec3 toSource = sourcePos.vectorTo(blocker.position()).normalize();
        toSource = new Vec3(toSource.x, 0.0D, toSource.z);
        return toSource.dot(view) < 0.0D;
    }

    private static void hurtShield(LivingEntity blocker, ItemStack shield, float damage) {
        if (!(blocker instanceof Player player)) {
            return;
        }
        float baseDamage = damage / WARDING_SHIELD_DAMAGE_MULTIPLIER;
        int vanillaCost = baseDamage >= 3.0F ? 1 + net.minecraft.util.Mth.floor(baseDamage) : 1;
        int finalDamage = vanillaCost * WARDING_SHIELD_DAMAGE_MULTIPLIER;

        shield.hurtAndBreak(finalDamage, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
    }
}
