package arcaneresearch.client.renderers.entity;

import arcaneresearch.client.renderers.compat.ARHumanoidRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.entities.monster.boss.EntityCultistLeader;

public class CultistLeaderRenderer extends HumanoidMobRenderer<EntityCultistLeader, ARHumanoidRenderState, HumanoidModel<ARHumanoidRenderState>> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/cultist.png");

    public CultistLeaderRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(CultistRenderer.createCultistLayer().bakeRoot()), 0.5F);
        this.addLayer(new ItemInHandLayer<>(this));
        this.addLayer(new HumanoidArmorLayer<>(this,
                ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), HumanoidModel::new),
                context.getEquipmentRenderer()));
    }

    @Override
    public ARHumanoidRenderState createRenderState() {
        return new ARHumanoidRenderState();
    }

    @Override
    public void extractRenderState(EntityCultistLeader entity, ARHumanoidRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    public Identifier getTextureLocation(ARHumanoidRenderState state) {
        return TEXTURE;
    }

    @Override
    protected void scale(ARHumanoidRenderState state, PoseStack poseStack) {
        super.scale(state, poseStack);
        poseStack.scale(1.15F, 1.15F, 1.15F);
    }
}
