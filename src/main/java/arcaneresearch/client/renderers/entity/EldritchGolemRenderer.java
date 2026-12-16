package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARLivingEntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.models.entity.EldritchGolemModel;
import arcaneresearch.common.entities.monster.boss.EntityEldritchGolem;
public class EldritchGolemRenderer extends MobRenderer<EntityEldritchGolem, ARLivingEntityRenderState, EldritchGolemModel> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/eldritch_golem.png");
    public EldritchGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new EldritchGolemModel(context.bakeLayer(EldritchGolemModel.LAYER_LOCATION)), 0.7F);
    }
    @Override
    public Identifier getTextureLocation(ARLivingEntityRenderState state) {
        EntityEldritchGolem entity = (EntityEldritchGolem) state.entity;
        return TEXTURE;
    }
    @Override
    public ARLivingEntityRenderState createRenderState() {
        return new ARLivingEntityRenderState();
    }

    @Override
    public void extractRenderState(EntityEldritchGolem entity, ARLivingEntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    protected void scale(ARLivingEntityRenderState state, PoseStack poseStack) {
        EntityEldritchGolem entity = (EntityEldritchGolem) state.entity;
        poseStack.scale(1.7F, 1.7F, 1.7F);
    }
}
