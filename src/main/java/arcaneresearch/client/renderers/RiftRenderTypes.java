package arcaneresearch.client.renderers;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class RiftRenderTypes {
    private static RenderType halo;
    private static RenderType core;

    private RiftRenderTypes() {
    }

    public static RenderType halo() {
        if (halo == null) {
            halo = make("arcaneresearch_rift_halo", TCRenderPipelines.RIFT_HALO);
        }
        return halo;
    }

    public static RenderType core() {
        if (core == null) {
            core = make("arcaneresearch_rift_core", TCRenderPipelines.RIFT_CORE);
        }
        return core;
    }

    private static RenderType make(String name, RenderPipeline pipeline) {
        RenderSetup setup = RenderSetup.nonOitBuilder(pipeline)
                .withTexture("Sampler0", AbstractEndPortalRenderer.END_SKY_LOCATION)
                .withTexture("Sampler1", AbstractEndPortalRenderer.END_PORTAL_LOCATION)
                .createRenderSetup();
        return RenderType.create(name, setup);
    }
}
