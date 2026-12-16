package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARLivingEntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.LogLevel;
import arcaneresearch.debug.ProfileCategory;
import arcaneresearch.client.models.entity.CrossbowModel;
import arcaneresearch.common.entities.construct.EntityTurretCrossbow;
import org.jetbrains.annotations.NotNull;

public class TurretCrossbowRenderer extends MobRenderer<EntityTurretCrossbow, ARLivingEntityRenderState, CrossbowModel> {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.RENDER);
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/crossbow.png");
    public TurretCrossbowRenderer(EntityRendererProvider.Context context) {
        super(context, new CrossbowModel(context.bakeLayer(CrossbowModel.LAYER_LOCATION)), 0.5F);
    }
    @Override
    public Identifier getTextureLocation(ARLivingEntityRenderState state) {
        EntityTurretCrossbow entity = (EntityTurretCrossbow) state.entity;
        return TEXTURE;
    }
    
        @Override
    public ARLivingEntityRenderState createRenderState() {
        return new ARLivingEntityRenderState();
    }

    @Override
    public void extractRenderState(EntityTurretCrossbow entity, ARLivingEntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }
    @Override
    public void submit(ARLivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityTurretCrossbow) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(EntityTurretCrossbow entity, float entityYaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        entity.loadProgressForRender = entity.getLoadProgress(partialTicks);
        LOGGER.once("render.turret.basic", LogLevel.DEBUG,
                "Rendering basic turret {} (load={}, target={})", entity.getId(), entity.loadProgressForRender, entity.getTarget());
    }
    @Override
    protected void scale(ARLivingEntityRenderState state, PoseStack poseStack) {
        EntityTurretCrossbow entity = (EntityTurretCrossbow) state.entity;
        super.scale(state, poseStack);
    }
    @Override
    protected boolean shouldShowName(@NotNull EntityTurretCrossbow entity, double distanceToCameraSq) {
        return false;
    }
}
