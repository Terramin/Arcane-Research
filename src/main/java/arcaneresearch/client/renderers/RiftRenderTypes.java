package arcaneresearch.client.renderers;

import arcaneresearch.compat.LayerClass;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class RiftRenderTypes {
    private static RenderType halo;
    private static RenderType haloNoDepth;
    private static RenderType core;
    private static RenderType coreNoDepth;

    private RiftRenderTypes() {
    }

    public static RenderType halo() {
        if (halo == null) {
            halo = make("arcaneresearch_rift_halo", ArcaneRenderPipelines.RIFT_HALO, LayerClass.ADDITIVE);
        }
        return halo;
    }

    public static RenderType haloNoDepth() {
        if (haloNoDepth == null) {
            haloNoDepth = make("arcaneresearch_rift_halo_no_depth", ArcaneRenderPipelines.RIFT_HALO_NO_DEPTH, LayerClass.XRAY);
        }
        return haloNoDepth;
    }

    public static RenderType core() {
        if (core == null) {
            core = make("arcaneresearch_rift_core", ArcaneRenderPipelines.RIFT_CORE, LayerClass.ALPHA, true);
        }
        return core;
    }

    public static RenderType coreNoDepth() {
        if (coreNoDepth == null) {
            coreNoDepth = make("arcaneresearch_rift_core_no_depth", ArcaneRenderPipelines.RIFT_CORE_NO_DEPTH, LayerClass.XRAY, true);
        }
        return coreNoDepth;
    }

    private static RenderType make(String name, RenderPipeline pipeline, LayerClass layerClass) {
        return make(name, pipeline, layerClass, false);
    }

    private static RenderType make(String name, RenderPipeline pipeline, LayerClass layerClass, boolean sortOnUpload) {
        RenderSetup.RenderSetupBuilder builder = RenderSetup.nonOitBuilder(pipeline)
                .withTexture("Sampler0", AbstractEndPortalRenderer.END_SKY_LOCATION)
                .withTexture("Sampler1", AbstractEndPortalRenderer.END_PORTAL_LOCATION);
        if (sortOnUpload) {
            builder.sortOnUpload();
        }
        RenderType type = RenderType.create(name, builder.createRenderSetup());
        LayerClass.register(type, layerClass);
        return type;
    }
}
