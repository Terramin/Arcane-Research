package arcaneresearch.client.renderers.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.entities.monster.EntityThaumicSlime;
import arcaneresearch.compat.RenderOrder;

public class ThaumicSlimeRenderer extends MobRenderer<EntityThaumicSlime, SlimeRenderState, SlimeModel> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/tslime.png");

    public ThaumicSlimeRenderer(EntityRendererProvider.Context context) {
        super(context, new SlimeModel(context.bakeLayer(ModelLayers.SLIME)), 0.25F);
        this.addLayer(new ThaumicSlimeOuterLayer(this, context.getModelSet()));
    }

    @Override
    public SlimeRenderState createRenderState() {
        return new SlimeRenderState();
    }

    @Override
    public void extractRenderState(EntityThaumicSlime entity, SlimeRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.size = entity.getSize();
        state.squish = Mth.lerp(partialTicks, entity.oSquish, entity.squish);
        state.shadowRadius = 0.25F * entity.getSize();
    }

    @Override
    public Identifier getTextureLocation(SlimeRenderState state) {
        return TEXTURE;
    }

    @Override
    protected void scale(SlimeRenderState state, PoseStack poseStack) {
        float scale = 0.999F;
        poseStack.scale(scale, scale, scale);
        float size = state.size;
        float squish = state.squish / (size * 0.5F + 1.0F);
        float factor = 1.0F / (squish + 1.0F);
        poseStack.scale(factor * size, 1.0F / factor * size, factor * size);
    }

    /**
     * 1.20.1 rendered the translucent outer cube with the renderer's own texture
     * (tslime.png). The 26.4 vanilla layer hardcodes the plain slime texture, so
     * the shell is reimplemented here with the mod texture.
     */
    private static class ThaumicSlimeOuterLayer extends RenderLayer<SlimeRenderState, SlimeModel> {
        private final SlimeModel model;

        ThaumicSlimeOuterLayer(RenderLayerParent<SlimeRenderState, SlimeModel> renderer, EntityModelSet modelSet) {
            super(renderer);
            this.model = new SlimeModel(modelSet.bakeLayer(ModelLayers.SLIME_OUTER));
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords,
                           SlimeRenderState state, float yRot, float xRot) {
            boolean appearsGlowingWithInvisibility = state.appearsGlowing() && state.isInvisible;
            if (!state.isInvisible || appearsGlowingWithInvisibility) {
                int overlayCoords = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
                int order = RenderOrder.next(submitNodeCollector, RenderOrder.WORLD);
                submitNodeCollector.order(order)
                        .submitModel(
                                this.model,
                                state,
                                poseStack,
                                appearsGlowingWithInvisibility
                                        ? RenderTypes.outline(TEXTURE)
                                        : RenderTypes.entityTranslucent(TEXTURE),
                                lightCoords,
                                overlayCoords,
                                state.outlineColor
                        );
            }
        }
    }
}
