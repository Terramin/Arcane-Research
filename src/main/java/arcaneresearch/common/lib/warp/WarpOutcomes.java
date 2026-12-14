package arcaneresearch.common.lib.warp;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.api.capabilities.IPlayerWarp;
import arcaneresearch.common.config.ModConfig;
import arcaneresearch.common.lib.network.PacketHandler;
import arcaneresearch.common.lib.network.misc.PacketMiscEvent;
import arcaneresearch.common.lib.utils.WarpRules;
import arcaneresearch.init.ModEffects;

/**
 * The standard 1.12.2 warp outcome table.
 *
 * <p>The bands are inclusive and reproduce the original {@code if (eff <= n)}
 * chain exactly, including the single-value clarity outcome at 76 and the
 * three mist incursion bands that summon guardians.</p>
 */
public final class WarpOutcomes {

    private static final int MAX_MIST_GUARDIANS = 8;

    private static final WarpOutcomeTable STANDARD = WarpOutcomeTable.builder()
            .band(1, 4, WarpOutcomes::creeperHiss)
            .band(5, 8, WarpOutcomes::distantBlast)
            .band(9, 12, (player, roll) -> WarpMessages.send(player, 11))
            .band(13, 16, WarpOutcomes::visExhaust)
            .band(17, 20, WarpOutcomes::thaumarhia)
            .band(21, 24, WarpOutcomes::unnaturalHunger)
            .band(25, 28, (player, roll) -> WarpMessages.send(player, 12))
            .band(29, 32, (player, roll) -> mist(player, 1))
            .band(33, 36, WarpOutcomes::blurredVision)
            .band(37, 40, WarpOutcomes::sunScorned)
            .band(41, 44, WarpOutcomes::miningFatigue)
            .band(45, 48, WarpOutcomes::infectiousVisExhaust)
            .band(49, 52, WarpOutcomes::nightVision)
            .band(53, 56, WarpOutcomes::deathGaze)
            .band(57, 60, (player, roll) -> spiderSwarm(player, roll, false))
            .band(61, 64, (player, roll) -> WarpMessages.send(player, 13))
            .band(65, 68, (player, roll) -> mist(player, roll.warp() / 30))
            .band(69, 72, WarpOutcomes::blindness)
            .band(73, 75, WarpOutcomes::lingeringHunger)
            .band(76, 76, WarpOutcomes::clarity)
            .band(77, 80, WarpOutcomes::lingeringHunger)
            .band(81, 88, WarpOutcomes::cultistPortal)
            .band(89, 92, (player, roll) -> spiderSwarm(player, roll, true))
            .band(93, Integer.MAX_VALUE, (player, roll) -> mist(player, roll.warp() / 15))
            .build();

    private WarpOutcomes() {
    }

    /**
     * Returns the standard warp outcome table.
     *
     * @return the immutable 1.12.2 outcome table
     */
    public static WarpOutcomeTable standard() {
        return STANDARD;
    }

    private static void creeperHiss(Player player, WarpRoll roll) {
        if (!ModConfig.CONFIG_GRAPHICS.nostress) {
            player.level().playSound(null, player.blockPosition(), SoundEvents.CREEPER_PRIMED,
                    SoundSource.AMBIENT, 1.0f, 0.5f);
        }
    }

    private static void distantBlast(Player player, WarpRoll roll) {
        if (ModConfig.CONFIG_GRAPHICS.nostress) {
            return;
        }
        Level level = player.level();
        double x = player.getX() + (level.random.nextFloat() - level.random.nextFloat()) * 10.0f;
        double y = player.getY() + (level.random.nextFloat() - level.random.nextFloat()) * 10.0f;
        double z = player.getZ() + (level.random.nextFloat() - level.random.nextFloat()) * 10.0f;
        level.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE, SoundSource.AMBIENT, 4.0f,
                (1.0f + (level.random.nextFloat() - level.random.nextFloat()) * 0.2f) * 0.7f);
    }

    private static void visExhaust(Player player, WarpRoll roll) {
        applyEffect(player, warpEffect(new MobEffectInstance(ModEffects.VIS_EXHAUST.get(),
                5000, roll.amplifier(), true, true), false), 1);
    }

    private static void thaumarhia(Player player, WarpRoll roll) {
        applyEffect(player, warpEffect(new MobEffectInstance(ModEffects.THAUMARHIA.get(),
                roll.scaledTicks(10, 32000), 0, true, true), false), 15);
    }

    private static void unnaturalHunger(Player player, WarpRoll roll) {
        applyEffect(player, warpEffect(new MobEffectInstance(ModEffects.UNNATURAL_HUNGER.get(),
                5000, roll.amplifier(), true, true), true), 2);
    }

    private static void lingeringHunger(Player player, WarpRoll roll) {
        applyEffect(player, warpEffect(new MobEffectInstance(ModEffects.UNNATURAL_HUNGER.get(),
                6000, roll.amplifier(), true, true), true), 2);
    }

    private static void blurredVision(Player player, WarpRoll roll) {
        applyEffect(player, new MobEffectInstance(ModEffects.BLURRED_VISION.get(),
                roll.scaledTicks(10, 32000), 0, true, true), 0);
    }

    private static void sunScorned(Player player, WarpRoll roll) {
        applyEffect(player, warpEffect(new MobEffectInstance(ModEffects.SUN_SCORNED.get(),
                5000, roll.amplifier(), true, true), false), 5);
    }

    private static void miningFatigue(Player player, WarpRoll roll) {
        applyEffect(player, new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 1200,
                roll.amplifier(), true, true), 9);
    }

    private static void infectiousVisExhaust(Player player, WarpRoll roll) {
        applyEffect(player, warpEffect(new MobEffectInstance(ModEffects.INFECTIOUS_VIS_EXHAUST.get(),
                6000, roll.amplifier(), false, true), false), 1);
    }

    private static void nightVision(Player player, WarpRoll roll) {
        applyEffect(player, new MobEffectInstance(MobEffects.NIGHT_VISION,
                roll.scaledTicks(40, 6000), 0, true, true), 10);
    }

    private static void deathGaze(Player player, WarpRoll roll) {
        applyEffect(player, warpEffect(new MobEffectInstance(ModEffects.DEATH_GAZE.get(),
                6000, roll.amplifier(), true, true), false), 4);
    }

    private static void blindness(Player player, WarpRoll roll) {
        applyEffect(player, new MobEffectInstance(MobEffects.BLINDNESS,
                roll.scaledTicks(5, 32000), 0, true, true), 0);
    }

    private static void clarity(Player player, WarpRoll roll) {
        if (roll.normalWarp() > 0) {
            ArcaneresearchApi.internalMethods.addWarpToPlayer(player, -1, IPlayerWarp.EnumWarpType.NORMAL);
        }
        WarpMessages.send(player, 14);
    }

    /**
     * Runs a mist incursion: a long fog effect, up to eight guardians and
     * the matching message.
     *
     * @param player    player the event happened to
     * @param guardians requested guardian count, clamped to 8
     */
    private static void mist(Player player, int guardians) {
        if (player instanceof ServerPlayer serverPlayer) {
            PacketHandler.sendToPlayer(new PacketMiscEvent(PacketMiscEvent.MIST_EVENT), serverPlayer);
        }
        int count = Math.min(MAX_MIST_GUARDIANS, guardians);
        for (int i = 0; i < count; ++i) {
            WarpSummons.guardian(player);
        }
        WarpMessages.send(player, 6);
    }

    /**
     * Spawns a spider swarm and announces it.
     *
     * @param player player the event happened to
     * @param roll   resolved roll, the swarm size scales with its warp
     * @param real   {@code true} for hostile spiders, {@code false} for illusions
     */
    private static void spiderSwarm(Player player, WarpRoll roll, boolean real) {
        WarpSummons.mindSpiders(player, roll.warp(), real);
        WarpMessages.send(player, 7);
    }

    private static void cultistPortal(Player player, WarpRoll roll) {
        if (WarpSummons.cultistPortal(player)) {
            WarpMessages.send(player, 16);
        }
    }

    /**
     * Applies an effect and optionally announces it, swallowing the
     * {@link RuntimeException} some effects throw when they cannot be added.
     *
     * @param player  player to affect
     * @param effect  effect to add
     * @param message warp message index, or 0 for no message
     */
    private static void applyEffect(Player player, MobEffectInstance effect, int message) {
        try {
            player.addEffect(effect);
        } catch (Exception ignored) {
        }
        if (message > 0) {
            WarpMessages.send(player, message);
        }
    }

    /**
     * Removes milk from an effect's curative items. Hunger additionally gets
     * bread and zombie brain as the only cures, exactly as in 1.12.2.
     *
     * @param effect effect to adjust
     * @param hunger whether hunger-specific cures apply
     * @return the same effect instance
     */
    private static MobEffectInstance warpEffect(MobEffectInstance effect, boolean hunger) {
        return WarpRules.applyWarpCuratives(effect, hunger);
    }
}
