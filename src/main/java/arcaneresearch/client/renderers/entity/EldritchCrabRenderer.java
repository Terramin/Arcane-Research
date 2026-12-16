package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARLivingEntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.models.entity.EldritchCrabModel;
import arcaneresearch.common.entities.monster.EntityEldritchCrab;
public class EldritchCrabRenderer extends MobRenderer<EntityEldritchCrab, ARLivingEntityRenderState, EldritchCrabModel> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/crab.png");
    public EldritchCrabRenderer(EntityRendererProvider.Context context) {
        super(context, new EldritchCrabModel(context.bakeLayer(EldritchCrabModel.LAYER_LOCATION)), 0.5F);
    }
    @Override
    public Identifier getTextureLocation(ARLivingEntityRenderState state) {
        EntityEldritchCrab entity = (EntityEldritchCrab) state.entity;
        return TEXTURE;
    }
    @Override
    public ARLivingEntityRenderState createRenderState() {
        return new ARLivingEntityRenderState();
    }

    @Override
    public void extractRenderState(EntityEldritchCrab entity, ARLivingEntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    protected void scale(ARLivingEntityRenderState state, PoseStack poseStack) {
        EntityEldritchCrab entity = (EntityEldritchCrab) state.entity;
        poseStack.scale(0.8F, 0.8F, 0.8F);
    }
}
