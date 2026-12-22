package arcaneresearch.client.lib;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.ItemRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * Ghost item render types.
 *
 * <p>1.20.1 rebuilt every item layer with {@code blendFunc(SRC_ALPHA, ONE)}
 * ("lightning"). 26.4 keeps blending inside the {@link RenderPipeline}, so the
 * vanilla item pipelines are copied with that blend function instead of
 * reusing the plain translucent item sheets.</p>
 */
public final class GhostRenderTypes {
    private static final Map<ItemRenderPipelineVariant, RenderPipeline> PIPELINES = new ConcurrentHashMap<>();
    private static final Map<Key, RenderType> TYPES = new ConcurrentHashMap<>();

    private GhostRenderTypes() {
    }

    /** The vanilla item pipeline for {@code variant}, re-blended additively. */
    public static RenderPipeline pipeline(ItemRenderPipelineVariant variant) {
        return pipeline(variant, null);
    }

    /**
     * Non-OIT stages get the additive re-blend; OIT stages keep vanilla's OIT
     * pipelines (they are order-independent already and must keep their
     * transmittance/accumulate targets).
     */
    public static RenderPipeline pipeline(ItemRenderPipelineVariant variant, @Nullable OitStage stage) {
        if (stage != null) {
            return RenderPipelines.item(new RenderPipelines.ItemParameters(variant, stage));
        }
        return PIPELINES.computeIfAbsent(variant, key ->
                RenderPipelines.item(new RenderPipelines.ItemParameters(key, null))
                        .toBuilder()
                        .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
                        .build());
    }

    public static RenderType of(Identifier atlas, ItemStackRenderState.FoilType foilType) {
        return TYPES.computeIfAbsent(new Key(atlas, foilType), GhostRenderTypes::create);
    }

    private static RenderType create(Key key) {
        ItemRenderPipelineVariant variant = switch (key.foilType()) {
            case NONE -> ItemRenderPipelineVariant.TRANSLUCENT;
            case STANDARD -> ItemRenderPipelineVariant.TRANSLUCENT_GLINT;
            case SPECIAL -> ItemRenderPipelineVariant.TRANSLUCENT_GLINT_SPECIAL;
        };
        RenderSetup.RenderSetupBuilder builder = RenderSetup.builder(stage -> pipeline(variant, stage))
                .withTexture("Sampler0", key.atlas())
                .useLightmap()
                .useOverlay();
        if (key.foilType() != ItemStackRenderState.FoilType.NONE) {
            builder.withTexture("GlintSampler", ItemFeatureRenderer.ENCHANTED_GLINT_ITEM)
                    .setTextureTransform(TextureTransform.GLINT_TEXTURING);
        }
        return RenderType.create("arcaneresearch_ghost_item", builder.createRenderSetup());
    }

    private record Key(Identifier atlas, ItemStackRenderState.FoilType foilType) {
    }
}
