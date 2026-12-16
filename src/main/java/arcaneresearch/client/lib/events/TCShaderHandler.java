package arcaneresearch.client.lib.events;

import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.ProfileCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.init.ModEffects;

import java.util.ArrayList;
import java.util.List;







public final class TCShaderHandler {
    public static final int SHADER_DESAT = 0;
    public static final int SHADER_BLUR = 1;
    public static final int SHADER_HUNGER = 2;
    public static final int SHADER_SUNSCORNED = 3;
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.RENDER);
    private static final Identifier[] SHADERS = {
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "desaturatetc"),
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "blurtc"),
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "hunger"),
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "sunscorned")
    };
    static Identifier active = null;
    private static Identifier failed = null;

    static boolean isBlurActive() {
        return active != null && active.getPath().endsWith("blurtc");
    }

    private TCShaderHandler() {
    }

    public static void tick() {
        @NotNull Minecraft mc = Minecraft.getInstance();
        if (arcaneresearch.common.config.ModConfig.CONFIG_GRAPHICS.disableShaders) {
            stop(mc);
            return;
        }
        Player player = mc.player;
        if (player == null || mc.level == null) {
            stop(mc);
            return;
        }
        if (PortalWarpFx.isActive()) {
            return;
        }
        Identifier want = desiredShader(player);
        if (want == null) {
            stop(mc);
            return;
        }
        if (want.equals(active)) {
            return;
        }
        if (want.equals(failed)) {
            return;
        }
        apply(mc, want);
    }

    private static Identifier desiredShader(Player player) {
        if (player.hasEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.DEATH_GAZE.get()))) {
            return SHADERS[SHADER_DESAT];
        } else if (player.hasEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.BLURRED_VISION.get()))) {
            return SHADERS[SHADER_BLUR];
        } else if (player.hasEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.SUN_SCORNED.get()))) {
            return SHADERS[SHADER_SUNSCORNED];
        }
        return null;
    }

    private static void apply(Minecraft mc, Identifier want) {
        if (mc.player == null) {
            return;
        }
        if (!mc.getShaderManager().isPostEffectValid(want, LevelTargetBundle.MAIN_TARGETS)) {
            
            failed = want;
            LOGGER.debug("Post shader not available: {}", want);
            return;
        }
        setEffect(mc, active, false);
        setEffect(mc, want, true);
        active = want;
        failed = null;
        LOGGER.debug("Post shader requested: {}", want);
    }

    private static void stop(@NotNull Minecraft mc) {
        if (active != null) {
            LOGGER.debug("Post shader deactivated: {}", active);
            setEffect(mc, active, false);
        }
        active = null;
        failed = null;
    }

     
    private static void setEffect(Minecraft mc, Identifier id, boolean on) {
        if (mc.player == null || id == null) {
            return;
        }
        List<Identifier> current = mc.player.getActivePostEffects();
        if (current.contains(id) == on) {
            return;
        }
        List<Identifier> updated = new ArrayList<>(current);
        if (on) {
            updated.add(id);
        } else {
            updated.remove(id);
        }
        mc.player.setActivePostEffects(updated);
    }
}
