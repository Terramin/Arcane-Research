package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARLivingEntityRenderState;
import net.minecraft.util.LightCoordsUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.LogLevel;
import arcaneresearch.debug.ProfileCategory;
import arcaneresearch.client.lib.UtilsFX;
import arcaneresearch.client.models.entity.ArcaneBoreModel;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.common.entities.construct.EntityArcaneBore;
import org.jetbrains.annotations.NotNull;

public class ArcaneBoreRenderer extends MobRenderer<EntityArcaneBore, ARLivingEntityRenderState, ArcaneBoreModel> {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.RENDER);
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/arcanebore.png");
    private static final Identifier BEAM_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/beam1.png");
    public ArcaneBoreRenderer(EntityRendererProvider.Context context) {
        super(context, new ArcaneBoreModel(context.bakeLayer(ArcaneBoreModel.LAYER_LOCATION)), 0.5F);
    }
    private static Vec3 rotateAroundY(Vec3 vec, float angle) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        double x = vec.x * cos + vec.z * sin;
        double z = -vec.x * sin + vec.z * cos;
        return new Vec3(x, vec.y, z);
    }
    private static Vec3 rotateAroundZ(Vec3 vec, float angle) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        double x = vec.x * cos + vec.y * sin;
        double y = vec.y * cos - vec.x * sin;
        return new Vec3(x, y, vec.z);
    }
    @Override
    public Identifier getTextureLocation(ARLivingEntityRenderState state) {
        EntityArcaneBore entity = (EntityArcaneBore) state.entity;
        return TEXTURE;
    }
    @Override
    protected RenderType getRenderType(ARLivingEntityRenderState state, boolean bodyVisible, boolean translucent, boolean glowing) {
        return RenderTypes.entityTranslucent(getTextureLocation(state));
    }
    
        @Override
    public ARLivingEntityRenderState createRenderState() {
        return new ARLivingEntityRenderState();
    }

    @Override
    public void extractRenderState(EntityArcaneBore entity, ARLivingEntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
        float headRot = Mth.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot);
        state.bodyRot = 0.0F;
        state.yRot = Mth.wrapDegrees(headRot) * (state.isUpsideDown ? -1.0F : 1.0F);
    }
    @Override
    public void submit(ARLivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        super.submit(state, poseStack, submitNodeCollector, camera);
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityArcaneBore) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
    }
public void render(EntityArcaneBore entity, float entityYaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        LOGGER.once("render.bore", LogLevel.DEBUG,
                "Rendering bore {} (active={}, digging={}, pickaxe={}, target={})",
                entity.getId(), entity.isActive(), entity.isClientDigging(), entity.hasValidInventory(), entity.getDigTarget());
        if (entity.isClientDigging() && entity.isActive() && entity.hasValidInventory()) {
            try (ArcaneLogger.Timing ignored = LOGGER.timer("render.bore.beam")) {
                renderMiningBeam(entity, partialTicks, poseStack, buffer, packedLight);
            }
        }
    }
    private void renderMiningBeam(EntityArcaneBore entity, float partialTicks,
                                  PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float yaw = Mth.lerp(partialTicks, entity.yHeadRotO, entity.getYHeadRot());
        float pitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        Vec3 offset = new Vec3(0.5, 0.075, 0.0);
        offset = rotateAroundZ(offset, pitch * Mth.DEG_TO_RAD);
        offset = rotateAroundY(offset, -((yaw + 90.0F) * Mth.DEG_TO_RAD));
        poseStack.translate(offset.x, entity.getEyeHeight() + offset.y, offset.z);
        renderGlow(poseStack, buffer, entity.tickCount, partialTicks);
        renderBeam(poseStack, buffer, entity, partialTicks, yaw, pitch, packedLight);
        poseStack.popPose();
    }
    private void renderGlow(PoseStack poseStack, MultiBufferSource buffer, int tickCount, float partialTicks) {
        VertexConsumer builder = buffer.getBuffer(ArcaneRenderTypes.additiveTextured(UtilsFX.NODE_TEXTURE));
        int frame = 96 + tickCount % 32;
        UtilsFX.renderBillboardQuad(poseStack, builder, 0.5F, 32, 32, frame,
                0.0F, 1.0F, 0.4F, 0.8F, LightCoordsUtil.pack(13, 0));
    }
    private void renderBeam(PoseStack poseStack, MultiBufferSource buffer,
                            EntityArcaneBore entity, float partialTicks, float yaw, float pitch, int packedLight) {
        float beamLength = 5.0F;
        float beamWidth = 0.15F;
        float opacity = 0.4F;
        float rotation = (entity.level().getGameTime() % 72L) * 5L + 5.0F * partialTicks;
        float time = entity.tickCount + partialTicks;
        float scroll = time * 0.2F - Mth.floor(time * 0.1F);
        poseStack.pushPose();
        poseStack.rotate(Axis.XN.rotationDegrees(90.0F));
        poseStack.rotate(Axis.ZN.rotationDegrees(180.0F + yaw));
        poseStack.rotate(Axis.XN.rotationDegrees(pitch));
        poseStack.rotate(Axis.YP.rotationDegrees(rotation));
        VertexConsumer vertexConsumer = buffer.getBuffer(ArcaneRenderTypes.additiveTextured(BEAM_TEXTURE));
        for (int i = 0; i < 3; i++) {
            poseStack.rotate(Axis.YP.rotationDegrees(60.0F));
            PoseStack.Pose pose = poseStack.last();
            float u0 = 0.0F;
            float u1 = 1.0F;
            float v0 = -1.0F + scroll + i / 3.0F;
            float v1 = beamLength + v0;
            int beamLight = LightCoordsUtil.pack(12, 0);
            int r = (int) (0.0F * 255);
            int g = (int) (1.0F * 255);
            int b = (int) (0.4F * 255);
            int a = (int) (opacity * 255);
            vertexConsumer.addVertex(pose.pose(), 0.0F, beamLength, 0.0F)
                    .setColor(r, g, b, a)
                    .setUv(u1, v1)
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(beamLight)
                    .setNormal(pose, 0.0F, 1.0F, 0.0F)
                    ;
            vertexConsumer.addVertex(pose.pose(), -beamWidth, 0.0F, 0.0F)
                    .setColor(r, g, b, a)
                    .setUv(u1, v0)
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(beamLight)
                    .setNormal(pose, 0.0F, 1.0F, 0.0F)
                    ;
            vertexConsumer.addVertex(pose.pose(), beamWidth, 0.0F, 0.0F)
                    .setColor(r, g, b, a)
                    .setUv(u0, v0)
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(beamLight)
                    .setNormal(pose, 0.0F, 1.0F, 0.0F)
                    ;
            vertexConsumer.addVertex(pose.pose(), 0.0F, beamLength, 0.0F)
                    .setColor(r, g, b, a)
                    .setUv(u0, v1)
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(beamLight)
                    .setNormal(pose, 0.0F, 1.0F, 0.0F)
                    ;
        }
        poseStack.popPose();
    }
    @Override
    protected boolean shouldShowName(@NotNull EntityArcaneBore entity, double distanceToCameraSq) {
        return false;
    }
}
