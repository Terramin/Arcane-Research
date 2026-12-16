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
import arcaneresearch.client.models.entity.PechModel;
import arcaneresearch.client.renderers.entity.mob.PechHeldItemLayer;
import arcaneresearch.common.entities.monster.EntityPech;
public class PechRenderer extends MobRenderer<EntityPech, ARLivingEntityRenderState, PechModel> {
    private static final Identifier TEXTURE_FORAGER =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/pech_forage.png");
    private static final Identifier TEXTURE_MAGE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/pech_thaum.png");
    private static final Identifier TEXTURE_STALKER =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/pech_stalker.png");
    public PechRenderer(EntityRendererProvider.Context context) {
        super(context, new PechModel(context.bakeLayer(PechModel.LAYER_LOCATION)), 0.4F);
        this.addLayer(new PechHeldItemLayer(this, context.getItemModelResolver()));
    }
    @Override
    public Identifier getTextureLocation(ARLivingEntityRenderState state) {
        EntityPech entity = (EntityPech) state.entity;
        return switch (entity.getPechType()) {
            case EntityPech.TYPE_MAGE -> TEXTURE_MAGE;
            case EntityPech.TYPE_FORAGER -> TEXTURE_STALKER;
            default -> TEXTURE_FORAGER;
        };
    }
    
        @Override
    public ARLivingEntityRenderState createRenderState() {
        return new ARLivingEntityRenderState();
    }

    @Override
    public void extractRenderState(EntityPech entity, ARLivingEntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }
    @Override
    public void submit(ARLivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityPech) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(EntityPech entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        double yOffset = 0.0;
        if (entity.isShiftKeyDown()) {
            yOffset = -0.125;
        }
        poseStack.pushPose();
        poseStack.translate(0.0, yOffset, 0.0);
        poseStack.popPose();
    }
}
