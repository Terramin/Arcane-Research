package arcaneresearch.client.lib.events;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.ProfileCategory;
import arcaneresearch.invscan.mixin.PostChainAccessor;
import arcaneresearch.invscan.mixin.PostPassAccessor;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.system.MemoryStack;
import arcaneresearch.common.config.ModConfig;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;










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
    private static GpuBuffer warpUniforms;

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
        updateWarpUniforms(0L);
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
            return;
        }
        updateWarpUniforms(elapsed);
    }

    private static void updateWarpUniforms(long elapsed) {
        Minecraft mc = Minecraft.getInstance();
        PostChain chain = mc.getShaderManager().getPostChain(SHADER, LevelTargetBundle.MAIN_TARGETS);
        if (chain == null) {
            return;
        }
        float time = (Util.getMillis() % 1000000000L) / 1000.0F;
        float strength = strengthAt(elapsed);
        int width = mc.gameRenderer.mainRenderTarget().width;
        int height = mc.gameRenderer.mainRenderTarget().height;
        float aspect = width / (float) Math.max(height, 1);
        for (PostPass pass : ((PostChainAccessor) chain).arcaneresearch$getPasses()) {
            Map<String, GpuBuffer> uniforms = ((PostPassAccessor) pass).arcaneresearch$getCustomUniforms();
            GpuBuffer current = uniforms.get("WarpConfig");
            if (current == null) {
                continue;
            }
            if (warpUniforms == null || warpUniforms.isClosed() || warpUniforms.size() != current.size()) {
                warpUniforms = RenderSystem.getDevice().createBuffer(
                        () -> "Arcaneresearch warp uniforms",
                        GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, current.size());
            }
            uniforms.put("WarpConfig", warpUniforms);
            try (MemoryStack stack = MemoryStack.stackPush()) {
                ByteBuffer data = Std140Builder.onStack(stack, (int) warpUniforms.size())
                        .putFloat(time)
                        .putFloat(strength)
                        .putVec2(0.5F, 0.5F)
                        .putFloat(aspect)
                        .get();
                RenderSystem.getDevice().createCommandEncoder().writeToBuffer(warpUniforms.slice(), data);
            }
        }
    }

    static float strengthAt(long elapsed) {
        float value;
        if (elapsed <= RAMP_IN_MS) {
            value = elapsed / (float) RAMP_IN_MS;
        } else {
            elapsed -= RAMP_IN_MS;
            if (elapsed <= HOLD_MS) {
                value = 1.0F;
            } else {
                value = 1.0F - (elapsed - HOLD_MS) / (float) RAMP_OUT_MS;
            }
        }
        value = Math.max(0.0F, Math.min(1.0F, value));
        return value * value * (3.0F - 2.0F * value);
    }

}
