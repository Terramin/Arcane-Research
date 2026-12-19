package arcaneresearch.client.renderers.entity;

import arcaneresearch.client.models.entity.PortalModel;
import arcaneresearch.common.entities.EntityPortal;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import arcaneresearch.client.renderers.compat.ARLivingEntityRenderState;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class PortalRenderer extends MobRenderer<EntityPortal, ARLivingEntityRenderState, PortalModel<EntityPortal>> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath("arcaneresearch", "textures/entity/portal.png");
    private static final Identifier GLOW_TEXTURE =
            Identifier.fromNamespaceAndPath("arcaneresearch", "textures/entity/glowportal.png");

    private static final RenderType BODY_TYPE = RenderTypes.entityCutout(TEXTURE);
    private static final RenderType BODY_FADE_TYPE = RenderTypes.entityTranslucent(TEXTURE);
    private static final RenderType GLOW_TYPE = RenderTypes.eyes(GLOW_TEXTURE);

    private static final int SECONDS_PER_TICK_GROUP = 20;

    public PortalRenderer(EntityRendererProvider.Context context) {
        super(context, new PortalModel<>(context.bakeLayer(PortalModel.LAYER_LOCATION)), 0f);

        this.addLayer(new RenderLayer<ARLivingEntityRenderState, PortalModel<EntityPortal>>(this) {
            @Override
            public void submit(@NotNull PoseStack poseStack, @NotNull SubmitNodeCollector submitNodeCollector, int packedLight,
                               @NotNull ARLivingEntityRenderState state, float yRot, float xRot) {
                PortalModel<EntityPortal> model = this.getParentModel();
                float fade = model.getFadeAlpha();
                if (fade <= 0.001F) {
                    return;
                }
                MultiBufferSource.BufferSource bufferSource = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
                VertexConsumer consumer = bufferSource.getBuffer(GLOW_TYPE);
                model.renderToBuffer(
                        poseStack, consumer, 0xF000F0,
                        OverlayTexture.NO_OVERLAY,
                        fade, fade, fade, 1.0F);
                bufferSource.endBatch();
            }
        });
    }

    @Override
    public @NotNull Identifier getTextureLocation(@NotNull ARLivingEntityRenderState state) {
        return TEXTURE;
    }

    @Override
    public ARLivingEntityRenderState createRenderState() {
        return new ARLivingEntityRenderState();
    }

    @Override
    public void extractRenderState(EntityPortal entity, ARLivingEntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
        // The portal is rendered with its own yaw (as in 1.20.1); yBodyRot lags behind and
        // gets clamped to 50 degrees from yRot, which would rotate the plane away from its hitbox.
        state.bodyRot = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot());
    }

    @Override
    public void submit(ARLivingEntityRenderState state, PoseStack poseStack,
                       SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        EntityPortal entity = (EntityPortal) state.entity;
        MultiBufferSource.BufferSource bufferSource = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        float alpha = entity.getFadeAlpha(state.partialTick);
        this.model.setFadeAlpha(alpha);
        if (alpha > 0.001f) {
            renderLifetimeTimer(entity, state.partialTick, poseStack, submitNodeCollector, state.lightCoords);
            super.submit(state, poseStack, submitNodeCollector, camera);
        }
        bufferSource.endBatch();
    }

    @Override
    protected RenderType getRenderType(@NotNull ARLivingEntityRenderState state,
                                       boolean bodyVisible, boolean translucent, boolean glowing) {
        if (this.model.getFadeAlpha() < 0.999f) {
            return BODY_FADE_TYPE;
        }
        return BODY_TYPE;
    }

    private void renderLifetimeTimer(EntityPortal entity, float partialTicks,
                                     @NotNull PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight) {
        if (entity.isClosing() || entity.getOpenFraction(partialTicks) < 0.999f) {
            return;
        }
        int lifetime = entity.getDisplayedLifetime();
        if (lifetime <= 0) {
            return;
        }

        String text = Integer.toString((lifetime + SECONDS_PER_TICK_GROUP - 1) / SECONDS_PER_TICK_GROUP);
        float scale = 0.025F;

        poseStack.pushPose();
        poseStack.translate(0.0D, entity.getBbHeight() + 0.3D, 0.0D);
        poseStack.rotate(Minecraft.getInstance().gameRenderer.mainCamera().rotation());
        poseStack.scale(-scale, -scale, scale);
        Font font = this.getFont();
        float halfWidth = -font.width(text) / 2.0F;
        submitNodeCollector.submitText(poseStack, halfWidth, 0.0F, FormattedCharSequence.forward(text, net.minecraft.network.chat.Style.EMPTY),
                false, Font.DisplayMode.NORMAL, packedLight, 0xFFFFFFFF, 0x40000000, 0);
        poseStack.popPose();
    }
}
