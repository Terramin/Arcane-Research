package arcaneresearch.common.lib.scan;

import arcaneresearch.common.lib.utils.EntityUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.MoonPhase;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The platform seam of the scan subsystem.
 *
 * <p>Everything that differs between the 26.4 and 1.20.1 code bases lives
 * here: ray helper signatures, block clone-stack lookup, overlay messages,
 * world clock access and the sky model. The rest of
 * {@code arcaneresearch.common.lib.scan} is platform independent.</p>
 *
 * <p>This is the 26.4 implementation: timeline-driven sky through
 * environment attributes, identifiers, and {@code sendOverlayMessage}.</p>
 */
public final class ScanPlatform {

    private ScanPlatform() {
    }

    public static BlockHitResult blockRay(Level level, Player player, double range) {
        return EntityUtils.blockRay(level, player, range);
    }

    public static Entity pointedEntity(Level level, Player player, double range, float padding) {
        return EntityUtils.getPointedEntity(level, player,
                ScanResolver.ENTITY_EXPAND, range, padding, true);
    }

    /** The stack the player would pick from this block, with player context. */
    public static ItemStack cloneStack(Level level, BlockPos pos, Player viewer) {
        if (level == null || pos == null) {
            return ItemStack.EMPTY;
        }
        BlockState state = level.getBlockState(pos);
        ItemStack stack = state.getCloneItemStack(pos, level, true, viewer);
        return stack == null ? ItemStack.EMPTY : stack;
    }

    public static void overlay(Player player, Component message) {
        if (player != null && message != null) {
            player.sendOverlayMessage(message);
        }
    }

    /** Whether the player holds a thaumometer in either hand. */
    public static boolean holdingThaumometer(Player player) {
        if (player == null) {
            return false;
        }
        try {
            var thaum = arcaneresearch.init.ModItems.THAUMOMETER.get();
            return player.getMainHandItem().getItem() == thaum
                    || player.getOffhandItem().getItem() == thaum;
        } catch (Exception e) {
            return false;
        }
    }

    /** Day number of the overworld clock (moon phases, celestial note keys). */
    public static long worldDay(Level level) {
        return level.getOverworldClockTime() / 24000L;
    }

    /** One sample of the visible sky, in the shared body-angle convention. */
    public static ScanSkyModel.SkySample sky(Level level, Player player) {
        var attributes = level.environmentAttributes();
        Vec3 where = player.position();
        float sunAngle = attributes.getValue(EnvironmentAttributes.SUN_ANGLE, where);
        float moonAngle = attributes.getValue(EnvironmentAttributes.MOON_ANGLE, where);
        MoonPhase phase = attributes.getValue(EnvironmentAttributes.MOON_PHASE, where);
        int moonPhase = phase == null
                ? (int) (level.getOverworldClockTime() / 24000L % 8L)
                : phase.index();
        float sunElevation = ScanSkyAngles.elevation(sunAngle);
        float moonElevation = ScanSkyAngles.elevation(moonAngle);
        return new ScanSkyModel.SkySample(
                sunElevation < 0.0F,
                ScanSkyAngles.bodyAngleFromAttribute(sunAngle),
                ScanSkyAngles.bodyAngleFromAttribute(moonAngle),
                sunElevation >= 0.0F,
                moonElevation >= 0.0F,
                moonPhase);
    }
}
