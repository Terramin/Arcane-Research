package arcaneresearch.common.items.consumables;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.api.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.api.capabilities.IPlayerWarp;
import arcaneresearch.common.lib.client.ClientFx;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModEffects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;







public class ItemSanitySoap extends Item {

    public ItemSanitySoap() {
        super(RegistrationId.item(RegistrationId.item(new Properties())));
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity user) {
        return SanitySoapRules.USE_DURATION;
    }

    @Override
    public @NotNull ItemUseAnimation getUseAnimation(@NotNull ItemStack stack) {
        return ItemUseAnimation.BLOCK;
    }

    @Override
    public @NotNull InteractionResult use(@NotNull Level level, Player player,
                                                          @NotNull InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void onUseTick(@NotNull Level level, @NotNull LivingEntity entity,
                          @NotNull ItemStack stack, int remainingUseDuration) {
        int ticks = SanitySoapRules.USE_DURATION - remainingUseDuration;
        if (ticks > SanitySoapRules.USE_THRESHOLD) {
            entity.stopUsingItem();
        }
        if (level.isClientSide()) {
            ClientFx.get().sanitySoapTick(level, entity);
        }
    }

    @Override
    public boolean releaseUsing(@NotNull ItemStack stack, @NotNull Level level,
                                @NotNull LivingEntity entity, int timeLeft) {
        int held = SanitySoapRules.USE_DURATION - timeLeft;
        if (!SanitySoapRules.isComplete(held) || !(entity instanceof Player player)) {
            return false;
        }

        stack.shrink(1);

        if (level.isClientSide()) {
            ClientFx.get().sanitySoapRelease(level, player);
        } else {
            cleanseWarp(player);
        }
        return true;
    }

     
    private static void cleanseWarp(Player player) {
        IPlayerWarp warp = ArcaneresearchCapabilities.getWarp(player);
        if (warp == null) {
            return;
        }

        boolean warpWard = player.hasEffect(ModEffects.WARP_WARD.holder());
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
