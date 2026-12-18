package arcaneresearch.client.fx;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.TCRenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

public final class FxWaveShaders {
    private static final Identifier PORTAL_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/portal.png");
    private static final Identifier SCAN_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/item/scanscreen.png");

    private static volatile float portalTime;
    private static volatile float scanProgress;

    private static final TextureTransform PORTAL_TRANSFORM = new TextureTransform(
            "arcaneresearch_portal_wave", () -> new Matrix4f().translation(0.0F, portalTime, 0.0F));
    private static final TextureTransform SCAN_TRANSFORM = new TextureTransform(
            "arcaneresearch_scan_ripple", () -> new Matrix4f().translation(0.0F, scanProgress, 0.0F));

    private static final RenderType PORTAL_WAVE = RenderType.create(
            "arcaneresearch_portal_wave",
            RenderSetup.builder(stage -> TCRenderPipelines.PORTAL_WAVE)
                    .withTexture("Sampler0", PORTAL_TEXTURE)
                    .setTextureTransform(PORTAL_TRANSFORM)
                    .createRenderSetup());

    private static final RenderType SCAN_RIPPLE = RenderType.create(
            "arcaneresearch_scan_ripple",
            RenderSetup.builder(stage -> TCRenderPipelines.SCAN_RIPPLE)
                    .withTexture("Sampler0", SCAN_TEXTURE)
                    .setTextureTransform(SCAN_TRANSFORM)
                    .createRenderSetup());

    private static final RenderType PLAYER_GLITCH = RenderType.create(
            "arcaneresearch_player_glitch",
            RenderSetup.nonOitBuilder(TCRenderPipelines.PLAYER_GLITCH).createRenderSetup());

    private FxWaveShaders() {
    }

    public static RenderType portalWaveType() {
        return PORTAL_WAVE;
    }

    public static RenderType scanRippleType() {
        return SCAN_RIPPLE;
    }

    public static void setPortalTime(float seconds) {
        portalTime = seconds;
    }

    public static void setScanProgress(float progress) {
        scanProgress = progress;
    }

    public static RenderType playerGlitchType() {
        return PLAYER_GLITCH;
    }
}
