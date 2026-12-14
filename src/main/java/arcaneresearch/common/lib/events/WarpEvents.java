package arcaneresearch.common.lib.events;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.api.capabilities.IPlayerWarp;
import arcaneresearch.api.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.common.items.armor.ItemFortressArmor;
import arcaneresearch.common.lib.network.PacketHandler;
import arcaneresearch.common.lib.network.misc.PacketMiscEvent;
import arcaneresearch.common.lib.utils.WarpRules;
import arcaneresearch.common.lib.utils.WarpVisionRules;
import arcaneresearch.common.lib.warp.WarpMessages;
import arcaneresearch.common.lib.warp.WarpOutcomes;
import arcaneresearch.common.lib.warp.WarpRoll;
import arcaneresearch.init.ModEffects;

import java.util.List;

/**
 * Server-side warp events: the periodic warp roll, warp-gated research and
 * the Death Gaze cone.
 *
 * <p>The rolled outcomes live in {@link WarpOutcomes}, creature placement in
 * {@code WarpSummons} and narration in {@link WarpMessages}.</p>
 */
public final class WarpEvents {

    private WarpEvents() {
    }

    /**
     * Runs one scheduled warp check.
     *
     * <p>Called every 2000 ticks while the player is neither in wuss mode nor
     * protected by Warp Ward. The warp counter decides whether an event
     * happens; when it does, an effect strength is rolled and dispatched
     * through the 1.12.2 outcome table.</p>
     *
     * @param player player to check
     */
    public static void checkWarpEvent(Player player) {
        if (player.level().isClientSide) return;
        IPlayerWarp wc = ArcaneresearchCapabilities.getWarp(player);
        if (wc == null) return;
        ArcaneresearchApi.internalMethods.addWarpToPlayer(player, -1, IPlayerWarp.EnumWarpType.TEMPORARY);
        int tw = wc.get(IPlayerWarp.EnumWarpType.TEMPORARY);
        int nw = wc.get(IPlayerWarp.EnumWarpType.NORMAL);
        int pw = wc.get(IPlayerWarp.EnumWarpType.PERMANENT);
        int warp = tw + nw + pw;
        int actualWarp = pw + nw;
        int gearWarp = getWarpFromGear(player);
        warp += gearWarp;
        int warpCounter = wc.getCounter();
        int r = player.level().random.nextInt(100);
        if (warpCounter > 0 && warp > 0 && r <= Math.sqrt(warpCounter)) {
            warp = Math.min(100, (warp + warp + warpCounter) / 3);
            warpCounter = WarpRules.nextCounter(warpCounter, gearWarp);
            wc.setCounter(warpCounter);
            int eff = player.level().random.nextInt(warp) + gearWarp;
            ItemStack helm = player.getInventory().armor.get(3);
            if (helm.getItem() instanceof ItemFortressArmor
                    && ItemFortressArmor.hasMask(helm)
                    && ItemFortressArmor.getMaskType(helm) == 0) {
                eff -= 2 + player.level().random.nextInt(4);
            }
            if (player instanceof ServerPlayer serverPlayer) {
                PacketHandler.sendToPlayer(new PacketMiscEvent(PacketMiscEvent.WARP_EVENT), serverPlayer);
            }
            if (eff > 0) {
                WarpRoll roll = new WarpRoll(eff, warp, nw);
                WarpOutcomes.standard().select(eff).ifPresent(outcome -> outcome.apply(player, roll));
            }
            if (actualWarp > 10 && !ArcaneresearchCapabilities.knowsResearch(player, "BATHSALTS")
                    && !ArcaneresearchCapabilities.knowsResearch(player, "!BATHSALTS")) {
                WarpMessages.send(player, 8);
                ArcaneresearchApi.internalMethods.completeResearch(player, "!BATHSALTS");
            }
        }
        if (player instanceof ServerPlayer serverPlayer) {
            wc.sync(serverPlayer);
        }
    }

    /**
     * Grants the warp-gated lore research deterministically. Unlike the random
     * warp event, this runs on every scheduled check, so reaching the
     * threshold can never be missed because of an unlucky die roll, an empty
     * warp counter, wuss mode or a warp ward.
     *
     * @param player player to check
     */
    public static void checkWarpResearch(Player player) {
        if (player.level().isClientSide) return;
        if (ArcaneresearchApi.internalMethods == null) return;
        IPlayerWarp wc = ArcaneresearchCapabilities.getWarp(player);
        if (wc == null) return;

        // Only permanent and normal warp count - temporary warp and gear warp
        // are deliberately excluded, exactly as in the original warp event.
        int actualWarp = wc.get(IPlayerWarp.EnumWarpType.PERMANENT)
                + wc.get(IPlayerWarp.EnumWarpType.NORMAL);
        grantWarpResearch(player, actualWarp);
    }

    private static void grantWarpResearch(Player player, int actualWarp) {
        // Strict '>' thresholds are intentional: 26+ / 51+ is required.
        if (actualWarp > 25 && !ArcaneresearchCapabilities.knowsResearchStrict(player, "ELDRITCHMINOR")) {
            ArcaneresearchApi.internalMethods.completeResearch(player, "ELDRITCHMINOR");
        }
        if (actualWarp > 50 && !ArcaneresearchCapabilities.knowsResearchStrict(player, "ELDRITCHMAJOR")) {
            ArcaneresearchApi.internalMethods.completeResearch(player, "ELDRITCHMAJOR");
        }
    }

    /**
     * Forces one warp effect roll, used by the debug command to reproduce a
     * specific outcome (for example 30 for a lone guardian) without waiting
     * for a random warp event.
     *
     * @param player   player the effect happens to
     * @param strength effect strength, matching the 1.12.2 {@code eff} value
     */
    public static void forceWarpEffect(Player player, int strength) {
        if (player.level().isClientSide) {
            return;
        }
        IPlayerWarp wc = ArcaneresearchCapabilities.getWarp(player);
        int total = wc != null ? wc.getTotalWarp() : 0;
        int warp = Math.min(100, Math.max(strength, total));
        int nw = wc != null ? wc.get(IPlayerWarp.EnumWarpType.NORMAL) : 0;
        WarpRoll roll = new WarpRoll(strength, warp, nw);
        WarpOutcomes.standard().select(strength).ifPresent(outcome -> outcome.apply(player, roll));
    }

    /**
     * Applies Death Gaze to living entities inside the cone and line of sight.
     *
     * @param player player carrying the Death Gaze effect
     */
    public static void checkDeathGaze(Player player) {
        if (player.level().isClientSide) return;
        MobEffectInstance effect = player.getEffect(ModEffects.DEATH_GAZE.get());
        if (effect == null) return;
        int amplifier = effect.getAmplifier();
        int range = Math.min(8 + amplifier * 3, 24);
        Level level = player.level();
        AABB searchBox = player.getBoundingBox().inflate(range, range, range);
        List<Entity> entities = level.getEntities(player, searchBox);
        Vec3 playerLook = player.getLookAngle();
        Vec3 playerEyes = player.getEyePosition();
        // 0.75 is a cone aperture in radians in the original, not a cosine.
        double[] apex = {playerEyes.x, playerEyes.y, playerEyes.z};
        Vec3 axisEnd = playerLook.scale(range).add(playerEyes);
        double[] axis = {axisEnd.x, axisEnd.y, axisEnd.z};
        for (Entity entity : entities) {
            if (!(entity instanceof LivingEntity living)) continue;
            if (!entity.isAlive()) continue;
            if (living.hasEffect(MobEffects.WITHER)) continue;
            double[] target = {entity.getX(),
                    entity.getBoundingBox().minY + entity.getBbHeight() / 2, entity.getZ()};
            if (!WarpVisionRules.isLyingInCone(target, apex, axis, 0.75f)) {
                continue;
            }
            if (level.clip(new ClipContext(playerEyes, entity.getEyePosition(),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getType()
                    != HitResult.Type.MISS) {
                continue;
            }
            if (entity instanceof Player targetPlayer) {
                if (level.getServer() != null && !level.getServer().isPvpAllowed()) {
                    continue;
                }
            }
            living.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
            living.setLastHurtByPlayer(player);
            if (living instanceof PathfinderMob mob) {
                mob.setTarget(player);
            }
        }
    }

    private static int getWarpFromGear(Player player) {
        int warp = PlayerEvents.getFinalWarp(player.getMainHandItem(), player);
        for (ItemStack armor : player.getInventory().armor) {
            warp += PlayerEvents.getFinalWarp(armor, player);
        }
        final int[] curiosWarp = {0};
        arcaneresearch.common.lib.compat.CuriosCompat.forEachCuriosItem(player,
                stack -> curiosWarp[0] += PlayerEvents.getFinalWarp(stack, player));
        return warp + curiosWarp[0];
    }
}
