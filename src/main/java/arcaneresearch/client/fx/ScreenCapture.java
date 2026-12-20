package arcaneresearch.client.fx;

import arcaneresearch.Arcaneresearch;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * Captures the main framebuffer into a texture that screen-space shaders can sample.
 * <p>
 * The capture is taken in {@link RenderLevelStageEvent.AfterLevel}: the world is fully drawn, the
 * level render pass is closed, and the first-person hand has not been rendered yet. Both
 * {@link ScanRippleFx} (drawn with the hand) and {@link PortalWaveFx} (drawn on portal screens)
 * sample this texture.
 */
@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class ScreenCapture implements TextureHandle {

    public static final Identifier LOCATION =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "dynamic/screen_capture");

    private static final ScreenCapture INSTANCE = new ScreenCapture();

    private static boolean registered;
    private static boolean capturedThisFrame;

    private GpuTexture texture;
    private GpuTextureView view;
    private GpuSampler sampler;
    private int width;
    private int height;

    private ScreenCapture() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAfterLevel(RenderLevelStageEvent.AfterLevel event) {
        capturedThisFrame = false;
        if (!ScanRippleFx.active() && !PortalWaveFx.isActive()) {
            return;
        }
        capture();
    }

    /**
     * Copies the main framebuffer into the dynamic capture texture. Idempotent within a frame.
     */
    public static void capture() {
        if (capturedThisFrame) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        RenderTarget main = mc.gameRenderer.mainRenderTarget();
        if (main.width <= 0 || main.height <= 0 || main.getColorTexture() == null) {
            return;
        }
        ensureRegistered(mc);
        capturedThisFrame = true;
        INSTANCE.resize(main.width, main.height);
        RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(
                main.getColorTexture(), INSTANCE.texture,
                0, 0, 0, 0, 0, main.width, main.height);
    }

    public static GpuTextureView capturedView() {
        return INSTANCE.view;
    }

    public static GpuSampler capturedSampler() {
        return INSTANCE.sampler;
    }

    private static void ensureRegistered(Minecraft mc) {
        if (registered) {
            return;
        }
        registered = true;
        mc.getTextureManager().registerProvider(LOCATION,
                new ExternalTextureProvider(INSTANCE, (identifier, dir) -> {
                }));
    }

    private void resize(int newWidth, int newHeight) {
        if (this.texture != null && this.width == newWidth && this.height == newHeight) {
            return;
        }
        this.close();
        this.width = newWidth;
        this.height = newHeight;
        this.texture = RenderSystem.getDevice().createTexture(
                () -> "Arcaneresearch screen capture",
                GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING,
                GpuFormat.RGBA8_UNORM, newWidth, newHeight, 1, 1);
        this.view = RenderSystem.getDevice().createTextureView(this.texture);
        this.sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
    }

    @Override
    public GpuTextureView textureView() {
        return this.view;
    }

    @Override
    public GpuSampler sampler() {
        return this.sampler;
    }

    private void close() {
        if (this.view != null) {
            this.view.close();
            this.view = null;
        }
        if (this.texture != null) {
            this.texture.close();
            this.texture = null;
        }
        this.sampler = null;
    }
}
