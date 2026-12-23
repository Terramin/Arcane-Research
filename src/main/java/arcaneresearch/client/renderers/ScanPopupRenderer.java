package arcaneresearch.client.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.lib.scan.ScanAspects;
import arcaneresearch.common.lib.scan.ScanKind;
import arcaneresearch.common.lib.scan.ScanReading;
import arcaneresearch.common.lib.scan.ScanResolver;
import arcaneresearch.common.lib.scan.ScanTarget;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.ProfileCategory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The scan popup / HUD model: what the thaumometer is currently aimed at and
 * what that target reads as.
 *
 * <p>It resolves live through {@link ScanResolver} and {@link ScanAspects} -
 * the same resolution the note is created from - instead of caching a
 * separate ray result, so the HUD can never show a target the server would
 * reject.</p>
 */
@OnlyIn(Dist.CLIENT)
public class ScanPopupRenderer {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.RENDER);

    /**
     * Legacy cached target fields. Kept for binary compatibility; the popup
     * resolves live and no longer reads them.
     */
    @Deprecated
    public static volatile Entity thaumTarget = null;
    @Deprecated
    public static volatile BlockPos thaumBlockTarget = null;

    private static boolean cachedValid;
    private static int cachedTick = Integer.MIN_VALUE;
    private static java.util.UUID cachedPlayer;
    private static ScanTarget cachedTarget = ScanTarget.none();
    @Nullable
    private static ScanReading cachedReading;

    /**
     * Resolves the aimed target at most once per player tick: the HUD, the
     * hand renderer and the key/name lookup all read the same result instead
     * of casting the same ray repeatedly.
     */
    private static ScanTarget resolveOnce(@Nullable Player player) {
        if (player == null) {
            return ScanTarget.none();
        }
        if (!cachedValid || cachedTick != player.tickCount
                || !java.util.Objects.equals(cachedPlayer, player.getUUID())) {
            cachedPlayer = player.getUUID();
            cachedTick = player.tickCount;
            cachedTarget = ScanResolver.resolve(player.level(), player);
            cachedReading = cachedTarget.isNone() || cachedTarget.kind() == ScanKind.SKY
                    ? null
                    : ScanAspects.reading(player.level(), player, cachedTarget);
            cachedValid = true;
        }
        return cachedTarget;
    }

    /** The reading of the aimed target, or null for sky/none. */
    @Nullable
    public static ScanReading getCurrentReading(@NotNull Player player) {
        ScanTarget target = resolveOnce(player);
        ScanReading reading = cachedReading;
        if (reading != null) {
            LOGGER.once("render.scan." + target.kind(), arcaneresearch.debug.LogLevel.DEBUG,
                    "Scan popup resolved {} to {} aspects", target, reading.aspects() == null
                            ? 0 : reading.aspects().size());
        }
        return reading;
    }

    @Nullable
    public static AspectList getCurrentAspects(@NotNull Player player) {
        ScanReading reading = getCurrentReading(player);
        return reading == null ? null : reading.aspects();
    }

    @Nullable
    public static Object getCurrentTarget(@NotNull Player player) {
        ScanTarget target = resolveOnce(player);
        return switch (target.kind()) {
            case ENTITY -> target.entity();
            case BLOCK, NODE -> target.pos();
            default -> null;
        };
    }

    @Deprecated
    public static void render(PoseStack poseStack, float partialTick) {
    }

    public static void reset() {
        thaumTarget = null;
        thaumBlockTarget = null;
        cachedValid = false;
        cachedPlayer = null;
        cachedTarget = ScanTarget.none();
        cachedReading = null;
    }
}
