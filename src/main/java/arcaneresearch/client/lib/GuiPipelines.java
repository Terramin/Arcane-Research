package arcaneresearch.client.lib;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.GuiRenderPipelineVariant;

/**
 * Extra GUI pipelines. The 1.20.1 HUD drew glows and sparkles with
 * {@code blendFunc(SRC_ALPHA, ONE)} ("lightning"); 26.4 bakes blending into the
 * GUI pipeline, so the textured GUI pipeline is copied with that blend.
 */
public final class GuiPipelines {
    /** Textured GUI pipeline with additive (SRC_ALPHA, ONE) blending. */
    public static final GuiPipeline ADDITIVE_TEXTURED = GuiPipeline.of(() ->
            RenderPipelines.gui(new RenderPipelines.GuiParameters(GuiRenderPipelineVariant.TEXTURED))
                    .toBuilder()
                    .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
                    .build());

    private GuiPipelines() {
    }
}
