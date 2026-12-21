package arcaneresearch.discovered.scan;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.lib.scan.ScanAspects;
import arcaneresearch.common.lib.scan.ScanResolver;
import arcaneresearch.common.lib.scan.ScanTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Backwards-compatible facade over the scan core.
 *
 * <p>The real implementation lives in {@code arcaneresearch.common.lib.scan}:
 * {@link ScanResolver} (target priority), {@link ScanAspects} (aspects, keys,
 * knowledge) and {@link arcaneresearch.common.lib.scan.ScanService} (server path). This class only keeps the
 * historical entry points that other subsystems (note table, commands,
 * inventory scan) still call.</p>
 */
public final class ScanTargets {
    /** Kept from the original: interaction range of the thaumometer. */
    public static final double RANGE = ScanResolver.RANGE;

    private ScanTargets() {
    }

    public static BlockHitResult blockRay(Level level, Player player, double range) {
        return ScanResolver.blockRay(level, player, range);
    }

    /** Wallet key of a resolved target (see {@link ScanAspects#keyFor}). */
    public static String scannedKey(Level level, ScanTarget target, Player viewer) {
        return ScanAspects.keyFor(level, target, viewer);
    }

    /** Aspects of a resolved target (see {@link ScanAspects#aspectsFor}). */
    public static AspectList aspectsFor(Level level, ScanTarget target, Player viewer) {
        return ScanAspects.aspectsFor(level, target, viewer);
    }

    public static AspectList entityAspects(Entity entity) {
        return ScanAspects.entityAspects(entity);
    }

    public static AspectList nodeAspects(Level level, BlockPos pos) {
        return ScanAspects.nodeAspects(level, pos);
    }

    public static boolean validScan(Player player, AspectList aspects) {
        return ScanAspects.validScan(player, aspects);
    }

    /** Whether the player has researched the aspect (canonical key). */
    public static boolean known(Player player, Aspect aspect) {
        return ScanAspects.isKnown(player, aspect);
    }

    /** Whether the player holds a thaumometer in either hand. */
    public static boolean holdingThaumometer(Player player) {
        return arcaneresearch.common.lib.scan.ScanPlatform.holdingThaumometer(player);
    }
}
