package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARLivingEntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.models.entity.TaintacleModel;
import arcaneresearch.common.entities.monster.tainted.EntityTaintacle;
public class TaintacleRenderer extends MobRenderer<EntityTaintacle, ARLivingEntityRenderState, TaintacleModel<EntityTaintacle>> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/taintacle.png");
    public TaintacleRenderer(EntityRendererProvider.Context context) {
        super(context, new TaintacleModel<>(context.bakeLayer(TaintacleModel.LAYER_LOCATION)), 0.6F);
    }
    @Override
    public Identifier getTextureLocation(ARLivingEntityRenderState state) {
        EntityTaintacle entity = (EntityTaintacle) state.entity;
        return TEXTURE;
    }
    @Override
    public ARLivingEntityRenderState createRenderState() {
        return new ARLivingEntityRenderState();
    }

    @Override
    public void extractRenderState(EntityTaintacle entity, ARLivingEntityRenderState state, float partialTicks) {
        state.entity = entity;
        state.partialTick = partialTicks;
        super.extractRenderState(entity, state, partialTicks);
    }

    @Override
    protected float getShadowRadius(ARLivingEntityRenderState state) {
        if (state.entity instanceof arcaneresearch.common.entities.monster.boss.EntityTaintacleGiant) {
            return 1.3333F;
        } else if (state.entity instanceof arcaneresearch.common.entities.monster.tainted.EntityTaintacleSmall) {
            return 0.2F;
        }
        return 0.6F;
    }

    @Override
    protected void scale(ARLivingEntityRenderState state, PoseStack poseStack) {
        EntityTaintacle entity = (EntityTaintacle) state.entity;
        float height = entity.getBbHeight();
        float hc = height * 10.0f;
        float grow = 0.0f;
        if (entity.tickCount < hc) {
            grow = (hc - entity.tickCount) / hc * height;
        }
        float s = height / 3.0f;
        float off = ((height == 3.0f) ? 0.6f : 1.2f) + grow + 1.501f * (s - 1.0f);
        poseStack.translate(0.0f, off, 0.0f);
        poseStack.scale(s, s, s);
    }
}
