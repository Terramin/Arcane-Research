package arcaneresearch.client.renderers.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.SlimeOuterLayer;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.entities.monster.EntityThaumicSlime;

public class ThaumicSlimeRenderer extends MobRenderer<EntityThaumicSlime, SlimeRenderState, SlimeModel> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/tslime.png");

    public ThaumicSlimeRenderer(EntityRendererProvider.Context context) {
        super(context, new SlimeModel(context.bakeLayer(ModelLayers.SLIME)), 0.25F);
        this.addLayer(new SlimeOuterLayer(this, context.getModelSet()));
    }

    @Override
    public SlimeRenderState createRenderState() {
        return new SlimeRenderState();
    }

    @Override
    public void extractRenderState(EntityThaumicSlime entity, SlimeRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.size = entity.getSize();
        state.squish = Mth.lerp(partialTicks, entity.oSquish, entity.squish);
        state.shadowRadius = 0.25F * entity.getSize();
    }

    @Override
    public Identifier getTextureLocation(SlimeRenderState state) {
        return TEXTURE;
    }

    @Override
    protected void scale(SlimeRenderState state, PoseStack poseStack) {
        float scale = 0.999F;
        poseStack.scale(scale, scale, scale);
        float size = state.size;
        float squish = state.squish / (size * 0.5F + 1.0F);
        float factor = 1.0F / (squish + 1.0F);
        poseStack.scale(factor * size, 1.0F / factor * size, factor * size);
    }
}
