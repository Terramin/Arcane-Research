package arcaneresearch.client.renderers.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.spider.SpiderModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import arcaneresearch.common.entities.monster.EntityMindSpider;
import arcaneresearch.compat.RenderOrder;

public class MindSpiderRenderer extends MobRenderer<EntityMindSpider, MindSpiderRenderer.State, SpiderModel> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath("minecraft", "textures/entity/spider/spider.png");

    public static class State extends LivingEntityRenderState {
        public float alpha;
    }

    public MindSpiderRenderer(EntityRendererProvider.Context context) {
        super(context, new SpiderModel(context.bakeLayer(ModelLayers.SPIDER)), 0.5F);
        this.addLayer(new AlphaSpiderEyesLayer(this));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(EntityMindSpider entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.alpha = Math.min(0.1F, entity.tickCount / 100.0F);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }

    @Override
    protected RenderType getRenderType(State state, boolean bodyVisible,
                                       boolean translucent, boolean glowing) {
        return RenderTypes.entityTranslucent(getTextureLocation(state));
    }

    @Override
    protected int getModelTint(State state) {
        return ARGB.colorFromFloat(state.alpha, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public boolean shouldRender(EntityMindSpider entity, Frustum frustum, double x, double y, double z, float partialTicks) {
        if (!super.shouldRender(entity, frustum, x, y, z, partialTicks)) {
            return false;
        }
        String viewer = entity.getViewer();
        Minecraft mc = Minecraft.getInstance();
        return viewer.isEmpty() || (mc.player != null && viewer.equals(mc.player.getName().getString()));
    }

    @Override
    protected void scale(State state, PoseStack poseStack) {
        poseStack.scale(0.6F, 0.6F, 0.6F);
    }

    private static class AlphaSpiderEyesLayer extends RenderLayer<State, SpiderModel> {
        private static final RenderType SPIDER_EYES =
                RenderTypes.eyes(Identifier.withDefaultNamespace("textures/entity/spider/spider_eyes.png"));

        AlphaSpiderEyesLayer(MindSpiderRenderer renderer) {
            super(renderer);
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords,
                           State state, float yRot, float xRot) {
            submitNodeCollector.order(RenderOrder.next(submitNodeCollector, RenderOrder.WORLD))
                    .submitModel(getParentModel(), state, poseStack, SPIDER_EYES, lightCoords,
                            OverlayTexture.NO_OVERLAY,
                            ARGB.colorFromFloat(state.alpha, 1.0F, 1.0F, 1.0F), null, state.outlineColor);
        }
    }
}
