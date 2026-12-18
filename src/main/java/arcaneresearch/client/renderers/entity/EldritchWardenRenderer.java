package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARLivingEntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.models.entity.EldritchGuardianModel;
import arcaneresearch.common.entities.monster.boss.EntityEldritchWarden;
public class EldritchWardenRenderer extends MobRenderer<EntityEldritchWarden, ARLivingEntityRenderState, EldritchGuardianModel<EntityEldritchWarden>> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/eldritch_warden.png");
    public EldritchWardenRenderer(EntityRendererProvider.Context context) {
        super(context, new EldritchGuardianModel<>(context.bakeLayer(EldritchGuardianModel.LAYER_LOCATION)), 0.6F);
    }
    @Override
    public Identifier getTextureLocation(ARLivingEntityRenderState state) {
        EntityEldritchWarden entity = (EntityEldritchWarden) state.entity;
        return TEXTURE;
    }
    @Override
    protected RenderType getRenderType(ARLivingEntityRenderState state, boolean bodyVisible,
                                       boolean translucent, boolean glowing) {
        return RenderTypes.entityTranslucent(getTextureLocation(state));
    }
    @Override
    protected void scale(ARLivingEntityRenderState state, PoseStack poseStack) {
        EntityEldritchWarden entity = (EntityEldritchWarden) state.entity;
        poseStack.scale(1.5F, 1.5F, 1.5F);
    }
    @Override
    protected int getModelTint(ARLivingEntityRenderState state) {
        EntityEldritchWarden entity = (EntityEldritchWarden) state.entity;
        float alpha = arcaneresearch.common.world.maze.MazeFeature.DIMENSION.equals(entity.level().dimension())
                ? 1.0f : EldritchGuardianRenderer.ghostAlpha(entity);
        return net.minecraft.util.ARGB.colorFromFloat(alpha, 1.0f, 1.0f, 1.0f);
    }
    
        @Override
    public ARLivingEntityRenderState createRenderState() {
        return new ARLivingEntityRenderState();
    }

    @Override
    public void extractRenderState(EntityEldritchWarden entity, ARLivingEntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }
    @Override
    public void submit(ARLivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityEldritchWarden) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(EntityEldritchWarden entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.renderAlpha = arcaneresearch.common.world.maze.MazeFeature.DIMENSION.equals(entity.level().dimension())
                ? 1.0f : EldritchGuardianRenderer.ghostAlpha(entity);
        if (entity.getSpawnTimer() > 0) {
            poseStack.translate(0.0F, -entity.getBbHeight() * (entity.getSpawnTimer() / 150.0F), 0.0F);
        }
    }
}
