package arcaneresearch.api.crit;

import arcaneresearch.api.crit.events.CriticalHitAppliedEvent;
import arcaneresearch.api.crit.events.CriticalHitEvent;
import arcaneresearch.api.items.ICriticalGear;
import com.google.common.collect.ImmutableMultimap;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;





public final class CritManager {


    private static final Identifier CHANCE_MODIFIER_ID =
            Identifier.fromNamespaceAndPath("arcaneresearch", "crit_chance");
    private static final Identifier DAMAGE_MODIFIER_ID =
            Identifier.fromNamespaceAndPath("arcaneresearch", "crit_damage");

    private CritManager() {
    }





    public static CritStats resolveStats(Player player) {
        return CritModifiers.apply(player, CritStats.fromPlayer(player));
    }





    public static void addGearModifiers(ImmutableMultimap.Builder<Attribute, AttributeModifier> builder,
                                        EquipmentSlot slot, ItemStack stack) {


        if (slot != EquipmentSlot.MAINHAND || !(stack.getItem() instanceof ICriticalGear gear)) {
            return;
        }
        double chance = gear.getCritChance(stack);
        double damage = gear.getCritDamage(stack);
        if (chance > 0.0D) {
            builder.put(CritAttributes.CRIT_CHANCE.get(), new AttributeModifier(CHANCE_MODIFIER_ID,
                    chance, AttributeModifier.Operation.ADD_VALUE));
        }
        if (damage > 0.0D) {
            builder.put(CritAttributes.CRIT_DAMAGE.get(), new AttributeModifier(DAMAGE_MODIFIER_ID,
                    damage, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    public static void addGearModifiers(net.neoforged.neoforge.event.ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof ICriticalGear gear)) {
            return;
        }
        double chance = gear.getCritChance(stack);
        double damage = gear.getCritDamage(stack);
        if (chance > 0.0D) {
            event.addModifier(CritAttributes.CRIT_CHANCE.holder(), new AttributeModifier(CHANCE_MODIFIER_ID,
                    chance, AttributeModifier.Operation.ADD_VALUE), net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND);
        }
        if (damage > 0.0D) {
            event.addModifier(CritAttributes.CRIT_DAMAGE.holder(), new AttributeModifier(DAMAGE_MODIFIER_ID,
                    damage, AttributeModifier.Operation.ADD_VALUE), net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND);
        }
    }












    public static boolean tryCriticalHit(Player player, Entity target) {


        if (!CritConfig.isEnabled()) {
            return false;
        }


        if (player.level().isClientSide() || !(target instanceof LivingEntity)) {
            return false;
        }
        CritStats stats = resolveStats(player);


        if (!stats.canCrit() || player.getRandom().nextFloat() >= stats.getChanceMultiplier()) {
            return false;
        }





        float attackDamage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float critDamage = (float) (attackDamage * stats.getDamageMultiplier());



        CriticalHitEvent event = new CriticalHitEvent(player, target, stats, critDamage);
        if (CriticalHitEvent.BUS.post(event)) {
            return false;
        }
        float finalDamage = event.getDamage();
        if (finalDamage <= 0.0F) {
            return false;
        }



        target.hurt(player.damageSources().playerAttack(player), finalDamage);


        playFeedback(player, target);


        CriticalHitAppliedEvent.BUS.post(new CriticalHitAppliedEvent(player, target, finalDamage));
        return true;
    }





    public static void playFeedback(Player player, Entity target) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.crit(target);
    }
}
