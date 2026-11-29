package arcaneresearch.common.necromancy;

import arcaneresearch.common.items.tools.GearExtras;

import arcaneresearch.Arcaneresearch;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Ported from GearEvents.onDrops: an activated Blood Sword converts mob drops into soul aspects. */
@Mod.EventBusSubscriber(modid = Arcaneresearch.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SoulDrops {
    private static final float BLOCK_DAMAGE = 3.0F;
    private static final float STRIKE_DAMAGE = 2.0F;
    private static int handleNext;

    private SoulDrops() {
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingAttackEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) {
            return;
        }
        boolean handle = handleNext == 0;
        if (!handle) {
            handleNext--;
        }
        if (entity instanceof Player player && handle && player.isUsingItem()
                && player.getUseItem().getItem() instanceof GearExtras.BloodSwordItem) {
            event.setCanceled(true);
            handleNext = 3;
            player.hurt(entity.damageSources().magic(), BLOCK_DAMAGE);
        }
        if (handle) {
            Entity direct = event.getSource().getDirectEntity();
            if (direct instanceof LivingEntity attacker
                    && attacker.getMainHandItem().getItem() instanceof GearExtras.BloodSwordItem) {
                attacker.hurt(attacker.damageSources().magic(), STRIKE_DAMAGE);
            }
        }
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        var source = event.getSource();
        if (!source.is(DamageTypes.PLAYER_ATTACK) || !(source.getEntity() instanceof Player player)) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof GearExtras.BloodSwordItem)
                || !GearExtras.BloodSwordItem.isActivated(stack)) {
            return;
        }
        Souls.MobAspect recipe = Souls.MobAspect.forEntity(event.getEntity());
        if (recipe == null) {
            return;
        }
        handleNext = 0;
        event.getDrops().clear();
        Entity entity = event.getEntity();
        for (net.minecraft.world.item.ItemStack soul : soulsFor(recipe)) {
            ItemEntity drop = new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), soul);
            drop.setPickUpDelay(10);
            event.getDrops().add(drop);
        }
    }

    private static ItemStack[] soulsFor(Souls.MobAspect recipe) {
        ItemStack[] result = new ItemStack[3];
        for (int i = 0; i < 3; i++) {
            result[i] = Souls.soulStack(recipe.aspects().get(i));
        }
        return result;
    }
}
