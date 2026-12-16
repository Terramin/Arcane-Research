package arcaneresearch.common.items.consumables;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.api.capabilities.IPlayerWarp;
import org.jetbrains.annotations.NotNull;

public class ItemZombieBrain extends Item {
    public ItemZombieBrain() {
        super(RegistrationId.item(RegistrationId.item(new Properties()))
                .food(new FoodProperties.Builder()
                        .nutrition(4)
                        .saturationModifier(0.2f)
                        .build())
                .component(DataComponents.CONSUMABLE, Consumables.defaultFood()
                        .onConsume(new ApplyStatusEffectsConsumeEffect(
                                new MobEffectInstance(MobEffects.HUNGER, 30, 0), 0.8f))
                        .build()));
    }

    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack, Level level, @NotNull LivingEntity entity) {
        if (!level.isClientSide() && entity instanceof Player player) {
            if (level.getRandom().nextFloat() < 0.1f) {
                ArcaneresearchApi.internalMethods.addWarpToPlayer(player, 1, IPlayerWarp.EnumWarpType.NORMAL);
            } else {
                ArcaneresearchApi.internalMethods.addWarpToPlayer(player, 1 + level.getRandom().nextInt(3), IPlayerWarp.EnumWarpType.TEMPORARY);
            }
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
