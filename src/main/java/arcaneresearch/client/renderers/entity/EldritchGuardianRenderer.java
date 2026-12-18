package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARLivingEntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Difficulty;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.models.entity.EldritchGuardianModel;
import arcaneresearch.common.entities.monster.EntityEldritchGuardian;
public class EldritchGuardianRenderer extends MobRenderer<EntityEldritchGuardian, ARLivingEntityRenderState, EldritchGuardianModel<EntityEldritchGuardian>> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/eldritch_guardian.png");
    public EldritchGuardianRenderer(EntityRendererProvider.Context context) {
        super(context, new EldritchGuardianModel<>(context.bakeLayer(EldritchGuardianModel.LAYER_LOCATION)), 0.5F);
    }
    @Override
    public Identifier getTextureLocation(ARLivingEntityRenderState state) {
        EntityEldritchGuardian entity = (EntityEldritchGuardian) state.entity;
        return TEXTURE;
    }
    @Override
    protected RenderType getRenderType(ARLivingEntityRenderState state, boolean bodyVisible,
                                       boolean translucent, boolean glowing) {
        return RenderTypes.entityTranslucent(getTextureLocation(state));
    }
    @Override
    protected int getModelTint(ARLivingEntityRenderState state) {
        EntityEldritchGuardian entity = (EntityEldritchGuardian) state.entity;
        return net.minecraft.util.ARGB.colorFromFloat(
                entity.isTransparent() ? ghostAlpha(entity) : 1.0f, 1.0f, 1.0f, 1.0f);
    }
    
        @Override
    public ARLivingEntityRenderState createRenderState() {
        return new ARLivingEntityRenderState();
    }

    @Override
    public void extractRenderState(EntityEldritchGuardian entity, ARLivingEntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }
    @Override
    public void submit(ARLivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityEldritchGuardian) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(EntityEldritchGuardian entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.renderAlpha = entity.isTransparent() ? ghostAlpha(entity) : 1.0f;
    }
     










    static float ghostAlpha(net.minecraft.world.entity.Entity entity) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return 1.0f;
        }
        float visRange = entity.level().getDifficulty() == Difficulty.HARD ? 576.0f : 1024.0f;
        float fadeStart = 256.0f;
        double distSq = entity.distanceToSqr(player.getX(), player.getY(), player.getZ());
        if (distSq < fadeStart) {
            return 0.6f;
        }
        return (1.0f - Math.min(visRange - fadeStart, (float) distSq - fadeStart)
                / (visRange - fadeStart)) * 0.6f;
    }
}
