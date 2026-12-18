package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARLivingEntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.models.entity.TaintSeedModel;
import arcaneresearch.common.entities.monster.tainted.EntityTaintSeed;
public class TaintSeedRenderer extends MobRenderer<EntityTaintSeed, ARLivingEntityRenderState, TaintSeedModel<EntityTaintSeed>> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/taintseed.png");
    public TaintSeedRenderer(EntityRendererProvider.Context context) {
        super(context, new TaintSeedModel<>(context.bakeLayer(TaintSeedModel.LAYER_LOCATION)), 0.4F);
    }
    @Override
    public Identifier getTextureLocation(ARLivingEntityRenderState state) {
        EntityTaintSeed entity = (EntityTaintSeed) state.entity;
        return TEXTURE;
    }
    @Override
    public ARLivingEntityRenderState createRenderState() {
        return new ARLivingEntityRenderState();
    }

    @Override
    public void extractRenderState(EntityTaintSeed entity, ARLivingEntityRenderState state, float partialTicks) {
        state.entity = entity;
        state.partialTick = partialTicks;
        super.extractRenderState(entity, state, partialTicks);
    }

    @Override
    protected float getShadowRadius(ARLivingEntityRenderState state) {
        return state.entity instanceof arcaneresearch.common.entities.monster.tainted.EntityTaintSeedPrime
                ? 0.6F : 0.5F;
    }

    @Override
    protected void scale(ARLivingEntityRenderState state, PoseStack poseStack) {
        EntityTaintSeed entity = (EntityTaintSeed) state.entity;
        float height = entity.getBbHeight();
        float hc = height * 10.0f;
        float grow = 0.0f;
        if (entity.tickCount < hc) {
            grow = (hc - entity.tickCount) / hc * height;
        }
        float s = height / 2.0f;
        float offset = (((height == 3.0f) ? 0.6f : 1.2f) + grow) + 1.501f * (s - 1.0f);
        poseStack.translate(0.0f, offset, 0.0f);
        float age = entity.tickCount + state.partialTick;
        float pulse = 1.0f + 0.03f * (float) Math.sin(age / 12.0f);
        poseStack.scale(s * pulse, s, s * pulse);
    }
}
