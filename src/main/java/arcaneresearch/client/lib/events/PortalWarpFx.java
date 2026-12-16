package arcaneresearch.client.lib.events;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.ProfileCategory;
import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.jetbrains.annotations.NotNull;
import arcaneresearch.common.config.ModConfig;

import java.util.ArrayList;
import java.util.List;










public final class PortalWarpFx {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.RENDER);
    private static final Identifier SHADER = Identifier.fromNamespaceAndPath(
            Arcaneresearch.MODID, "teleport_warp");
    private static final long RAMP_IN_MS = 150L;
    private static final long HOLD_MS = 900L;
    private static final long RAMP_OUT_MS = 700L;
    private static final long TOTAL_MS = RAMP_IN_MS + HOLD_MS + RAMP_OUT_MS;

    private static boolean active;
    private static long startMs;

    private PortalWarpFx() {
    }

    public static void start() {
        @NotNull Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }
        if (ModConfig.CONFIG_GRAPHICS.disableShaders) {
            return;
        }
        if (active) {
            return; 
        }
        if (!mc.getShaderManager().isPostEffectValid(SHADER, LevelTargetBundle.MAIN_TARGETS)) {
            
            return;
        }
        active = true;
        startMs = Util.getMillis();
        setPostEffect(true);
        LOGGER.debug("Teleport warp shader started ({})", SHADER);
    }

     
    private static void setPostEffect(boolean on) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        List<Identifier> current = mc.player.getActivePostEffects();
        if (current.contains(SHADER) == on) {
            return;
        }
        List<Identifier> updated = new ArrayList<>(current);
        if (on) {
            updated.add(SHADER);
        } else {
            updated.remove(SHADER);
        }
        mc.player.setActivePostEffects(updated);
    }

    public static boolean isActive() {
        return active;
    }

    public static void onRenderTick(RenderFrameEvent.Pre event) {
        if (!active) {
            return;
        }
        @NotNull Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            active = false;
            setPostEffect(false);
            return;
        }
        long elapsed = Util.getMillis() - startMs;
        if (elapsed >= TOTAL_MS) {
            LOGGER.debug("Teleport warp shader finished after {}ms", elapsed);
            active = false;
            setPostEffect(false);
        }
    }

}
