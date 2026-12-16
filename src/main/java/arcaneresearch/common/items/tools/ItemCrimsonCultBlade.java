package arcaneresearch.common.items.tools;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.api.crit.CritTooltips;
import arcaneresearch.api.items.ICriticalGear;
import arcaneresearch.api.items.IWarpingGear;
import arcaneresearch.api.lifesteal.LifestealManager;
import arcaneresearch.api.lifesteal.LifestealStats;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;







public class ItemCrimsonCultBlade extends Item implements IWarpingGear, ICriticalGear {


    private static final LifestealStats LIFESTEAL_STATS = LifestealStats.of(75.0D, 1.0D);





    public ItemCrimsonCultBlade() {
        super(RegistrationId.item(new Item.Properties())
                .rarity(Rarity.EPIC)
                .sword(ToolMaterial.NETHERITE, 3.0F, -2.4F));
    }





    @Override
    public double getCritChance(ItemStack stack) {
        return 25.0D;
    }





    @Override
    public double getCritDamage(ItemStack stack) {
        return 50.0D;
    }





    @Override
    public void postHurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        if (!target.level().isClientSide()) {
            boolean canApplyEffects = true;


            if (target instanceof Player && attacker instanceof Player) {
                if (target.level() instanceof ServerLevel serverLevel && !serverLevel.isPvpAllowed()) {
                    canApplyEffects = false;
                }
            }
            if (canApplyEffects) {
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
                target.addEffect(new MobEffectInstance(MobEffects.HUNGER, 120, 0));


                if (attacker instanceof Player player) {
                    float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
                    LifestealManager.apply(player, target, LIFESTEAL_STATS, damage);
                }
            }
        }
        super.postHurtEnemy(stack, target, attacker);
    }





    @Override
    public int getWarp(ItemStack stack, Player player) {
        return 3;
    }





    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context,
                                @NotNull TooltipDisplay display, @NotNull Consumer<Component> tooltip,
                                @NotNull TooltipFlag flag) {
        tooltip.accept(Component.translatable("enchantment.special.sapgreat")
                .withStyle(style -> style.withColor(0x8B0000)));
        tooltip.accept(Component.translatable("enchantment.special.lifesteal")
                .withStyle(style -> style.withColor(0x8B0000)));
        java.util.List<Component> critLines = new java.util.ArrayList<>();
        CritTooltips.addGearTooltip(stack, critLines);
        critLines.forEach(tooltip);
        super.appendHoverText(stack, context, display, tooltip, flag);
    }
}
