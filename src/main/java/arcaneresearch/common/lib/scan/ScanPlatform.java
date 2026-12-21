package arcaneresearch.common.lib.scan;

import arcaneresearch.common.lib.utils.EntityUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The platform seam of the scan subsystem.
 *
 * <p>Everything that differs between the 26.4 and 1.20.1 code bases lives
 * here: ray helper signatures, block clone-stack lookup, overlay messages,
 * world clock access and the sky model. The rest of
 * {@code arcaneresearch.common.lib.scan} is platform independent.</p>
 *
 * <p>This is the 1.20.1 implementation: linear day time sky, resource
 * locations, and {@code displayClientMessage(..., true)}.</p>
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

    /** The stack the player would pick from this block, with hit context. */
    public static ItemStack cloneStack(Level level, BlockPos pos, Player viewer) {
        if (level == null || pos == null) {
            return ItemStack.EMPTY;
        }
        BlockState state = level.getBlockState(pos);
        BlockHitResult hit = blockRay(level, viewer, ScanResolver.RANGE);
        ItemStack stack = state.getCloneItemStack(hit, level, pos, viewer);
        return stack == null ? ItemStack.EMPTY : stack;
    }

    public static void overlay(Player player, Component message) {
        if (player != null && message != null) {
            player.displayClientMessage(message, true);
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

    /** Day number of the level clock (moon phases, celestial note keys). */
    public static long worldDay(Level level) {
        return level.getDayTime() / 24000L;
    }

    /** One sample of the visible sky, in the shared body-angle convention. */
    public static ScanSkyModel.SkySample sky(Level level, Player player) {
        long dayTime = level.getDayTime();
        int celestial = ScanSkyAngles.celestialAngle(dayTime);
        int phase = (int) (dayTime / 24000L % 8L);
        if (ScanSkyAngles.legacyNight(dayTime)) {
            return new ScanSkyModel.SkySample(true, celestial, celestial - 180,
                    false, true, phase);
        }
        return new ScanSkyModel.SkySample(false, celestial, celestial + 180,
                true, false, phase);
    }
}
