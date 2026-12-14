package arcaneresearch.common.items.consumables;

import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.api.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.api.capabilities.IPlayerWarp;
import arcaneresearch.client.fx.SanitySoapFx;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModEffects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

/**
 * Мыло рассудка: при использовании снимает обычный варп (с бонусами от
 * защиты от варпа и очищающей жидкости) и полностью очищает временный.
 * Числовые правила вынесены в {@link SanitySoapRules}, клиентские эффекты —
 * в {@link SanitySoapFx}.
 */
public class ItemSanitySoap extends Item {

    public ItemSanitySoap() {
        super(new Properties());
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack) {
        return SanitySoapRules.USE_DURATION;
    }

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player,
                                                          @NotNull InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }

    @Override
    public void onUseTick(@NotNull Level level, @NotNull LivingEntity entity,
                          @NotNull ItemStack stack, int remainingUseDuration) {
        int ticks = SanitySoapRules.USE_DURATION - remainingUseDuration;
        if (ticks > SanitySoapRules.USE_THRESHOLD) {
            entity.stopUsingItem();
        }
        if (level.isClientSide) {
            SanitySoapFx.onUseTick(level, entity);
        }
    }

    @Override
    public void releaseUsing(@NotNull ItemStack stack, @NotNull Level level,
                             @NotNull LivingEntity entity, int timeLeft) {
        int held = SanitySoapRules.USE_DURATION - timeLeft;
        if (!SanitySoapRules.isComplete(held) || !(entity instanceof Player player)) {
            return;
        }

        stack.shrink(1);

        if (level.isClientSide) {
            SanitySoapFx.onRelease(level, player);
        } else {
            cleanseWarp(player);
        }
    }

    /** Снимает варп: обычный на величину бонусов, временный — полностью. */
    private static void cleanseWarp(Player player) {
        IPlayerWarp warp = ArcaneresearchCapabilities.getWarp(player);
        if (warp == null) {
            return;
        }

        boolean warpWard = player.hasEffect(ModEffects.WARP_WARD.get());
        boolean inPurifyingFluid = player.level().getBlockState(player.blockPosition())
                .is(ModBlocks.PURIFYING_FLUID.get());
        int amount = SanitySoapRules.cleansedAmount(warpWard, inPurifyingFluid);

        if (warp.get(IPlayerWarp.EnumWarpType.NORMAL) > 0) {
            ArcaneresearchApi.internalMethods.addWarpToPlayer(
                    player, -amount, IPlayerWarp.EnumWarpType.NORMAL);
        }

        int temporary = warp.get(IPlayerWarp.EnumWarpType.TEMPORARY);
        if (temporary > 0) {
            ArcaneresearchApi.internalMethods.addWarpToPlayer(
                    player, -temporary, IPlayerWarp.EnumWarpType.TEMPORARY);
        }
    }
}
