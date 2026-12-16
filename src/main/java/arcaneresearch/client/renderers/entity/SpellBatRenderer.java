package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARLivingEntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.models.entity.SpellBatModel;
import arcaneresearch.common.entities.monster.EntitySpellBat;
public class SpellBatRenderer extends MobRenderer<EntitySpellBat, ARLivingEntityRenderState, SpellBatModel> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/spellbat.png");
    public SpellBatRenderer(EntityRendererProvider.Context context) {
        super(context, new SpellBatModel(context.bakeLayer(SpellBatModel.LAYER_LOCATION)), 0.25F);
    }
    @Override
    public Identifier getTextureLocation(ARLivingEntityRenderState state) {
        EntitySpellBat entity = (EntitySpellBat) state.entity;
        return TEXTURE;
    }
    @Override
    public ARLivingEntityRenderState createRenderState() {
        return new ARLivingEntityRenderState();
    }

    @Override
    public void extractRenderState(EntitySpellBat entity, ARLivingEntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    protected RenderType getRenderType(ARLivingEntityRenderState state, boolean bodyVisible, boolean translucent,
                                       boolean glowing) {
        return RenderTypes.entityTranslucent(getTextureLocation(state));
    }
    @Override
    protected void scale(ARLivingEntityRenderState state, PoseStack poseStack) {
        EntitySpellBat entity = (EntitySpellBat) state.entity;
        poseStack.scale(0.35F, 0.35F, 0.35F);
    }
    @Override
    protected void setupRotations(ARLivingEntityRenderState state, PoseStack poseStack, float bodyRot,
                                  float entityScale) {
        super.setupRotations(state, poseStack, bodyRot, entityScale);
        poseStack.translate(0.0F, -0.1F, 0.0F);
    }
    @Override
    protected int getBlockLightLevel(EntitySpellBat entity, BlockPos pos) {
        return 15;
    }
    @Override
    protected int getSkyLightLevel(EntitySpellBat entity, BlockPos pos) {
        return 15;
    }
}
