package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARLivingEntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.LogLevel;
import arcaneresearch.debug.ProfileCategory;
import arcaneresearch.api.golems.ISealDisplayer;
import arcaneresearch.api.golems.parts.GolemMaterial;
import arcaneresearch.client.models.entity.GolemModel;
import arcaneresearch.common.golems.EntityArcaneresearchGolem;
import arcaneresearch.common.lib.utils.EntityUtils;
public class GolemRenderer extends MobRenderer<EntityArcaneresearchGolem, ARLivingEntityRenderState, GolemModel> {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.RENDER);
    private static final Identifier DEFAULT_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/golems/mat_wood.png");
    private final GolemObjLayer objLayer;
    public GolemRenderer(EntityRendererProvider.Context context) {
        super(context, new GolemModel(context.bakeLayer(GolemModel.LAYER_LOCATION)), 0.3F);
        this.objLayer = new GolemObjLayer(this);
    }
    private static boolean holdsSealDisplayer(Player player) {
        return player.getMainHandItem().getItem() instanceof ISealDisplayer
                || player.getOffhandItem().getItem() instanceof ISealDisplayer;
    }
    @Override
    public Identifier getTextureLocation(ARLivingEntityRenderState state) {
        EntityArcaneresearchGolem entity = (EntityArcaneresearchGolem) state.entity;
        if (entity.getProperties() != null && entity.getProperties().getMaterial() != null) {
            GolemMaterial material = entity.getProperties().getMaterial();
            if (material.texture != null) {
                return material.texture;
            }
        }
        return DEFAULT_TEXTURE;
    }
    
        @Override
    public ARLivingEntityRenderState createRenderState() {
        return new ARLivingEntityRenderState();
    }

    @Override
    public void extractRenderState(EntityArcaneresearchGolem entity, ARLivingEntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }
    @Override
    public void submit(ARLivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityArcaneresearchGolem) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
    @Override
    protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(EntityArcaneresearchGolem entity, float partialTicks) {
        return entity.getBoundingBox().inflate(0.6, 1.2, 0.6);
    }
public void render(EntityArcaneresearchGolem entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        Player player = Minecraft.getInstance().player;
        boolean visible = !entity.isInvisible();
        boolean translucent = !visible && player != null && !entity.isInvisibleTo(player);
        LOGGER.once("render.golem", LogLevel.DEBUG,
                "Rendering golem {} (visible={}, translucent={})", entity, visible, translucent);
        if (visible || translucent) {
            if (translucent) {
                objLayer.setGhost(1.0F, 1.0F, 1.0F, 0.15F, false);
            }
            renderObjParts(entity, partialTicks, poseStack, buffer, packedLight);
            objLayer.clearGhost();
        }
        if (player != null && player.isShiftKeyDown() && holdsSealDisplayer(player)
                && !EntityUtils.canEntityBeSeen(player, entity.getX(),
                entity.getY() + entity.getBbHeight() / 2.0, entity.getZ())) {
            objLayer.setGhost(0.25F, 0.25F, 0.25F, 0.25F, true);
            renderObjParts(entity, partialTicks, poseStack, buffer, packedLight);
            objLayer.clearGhost();
        }
    }
    private void renderObjParts(EntityArcaneresearchGolem entity, float partialTicks,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float limbSwing = entity.walkAnimation.position(partialTicks);
        float limbSwingAmount = entity.walkAnimation.speed(partialTicks);
        float ageInTicks = entity.tickCount + partialTicks;
        float bodyYaw = Mth.lerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float netHeadYaw = Mth.wrapDegrees(Mth.lerp(partialTicks,
                entity.yHeadRotO, entity.yHeadRot) - bodyYaw);
        float headPitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        poseStack.pushPose();
        arcaneresearch.client.renderers.entity.golem.GolemRenderHelper.applyBodyRotation(
                poseStack, entity, partialTicks, bodyYaw);
        objLayer.renderLayer(poseStack, buffer, packedLight, entity, limbSwing,
                limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
        poseStack.popPose();
    }
}
