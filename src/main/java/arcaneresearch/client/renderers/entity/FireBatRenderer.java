package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARLivingEntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.models.entity.FireBatModel;
import arcaneresearch.common.entities.monster.EntityFireBat;
public class FireBatRenderer extends MobRenderer<EntityFireBat, ARLivingEntityRenderState, FireBatModel> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/firebat.png");
    public FireBatRenderer(EntityRendererProvider.Context context) {
        super(context, new FireBatModel(context.bakeLayer(FireBatModel.LAYER_LOCATION)), 0.25F);
    }
    @Override
    public Identifier getTextureLocation(ARLivingEntityRenderState state) {
        EntityFireBat entity = (EntityFireBat) state.entity;
        return TEXTURE;
    }
    @Override
    public ARLivingEntityRenderState createRenderState() {
        return new ARLivingEntityRenderState();
    }

    @Override
    public void extractRenderState(EntityFireBat entity, ARLivingEntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    protected void scale(ARLivingEntityRenderState state, PoseStack poseStack) {
        EntityFireBat entity = (EntityFireBat) state.entity;
        poseStack.scale(0.35F, 0.35F, 0.35F);
    }
    @Override
    protected void setupRotations(ARLivingEntityRenderState state, PoseStack poseStack, float bodyRot,
                                  float entityScale) {
        super.setupRotations(state, poseStack, bodyRot, entityScale);
        EntityFireBat entity = (EntityFireBat) state.entity;
        if (!entity.getIsBatHanging()) {
            poseStack.translate(0.0F, Mth.cos(state.ageInTicks * 0.3F) * 0.1F, 0.0F);
        } else {
            poseStack.translate(0.0F, -0.1F, 0.0F);
        }
    }
}
