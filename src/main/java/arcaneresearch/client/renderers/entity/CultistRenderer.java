package arcaneresearch.client.renderers.entity;

import arcaneresearch.client.renderers.compat.ARHumanoidRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.entities.monster.cult.EntityCultist;
import arcaneresearch.common.entities.monster.cult.EntityCultistCleric;

public class CultistRenderer extends HumanoidMobRenderer<EntityCultist, ARHumanoidRenderState, HumanoidModel<ARHumanoidRenderState>> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/cultist.png");

    /**
     * The cultist skin's left arm/leg texture regions are exact mirror copies
     * of the right ones, so the vanilla non-mirrored left limbs show the wrong
     * faces. Rebuilding the player layer with mirrored left parts makes the
     * left limbs the exact mirror of the right ones.
     */
    public static LayerDefinition createCultistLayer() {
        MeshDefinition mesh = PlayerModel.createMesh(CubeDeformation.NONE, false);
        PartDefinition root = mesh.getRoot();
        PartDefinition leftArm = root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(40, 16).mirror()
                        .addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(5.0F, 2.0F, 0.0F));
        leftArm.addOrReplaceChild("left_sleeve",
                CubeListBuilder.create().texOffs(48, 48).mirror()
                        .addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)),
                PartPose.ZERO);
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(0, 16).mirror()
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(1.9F, 12.0F, 0.0F));
        leftLeg.addOrReplaceChild("left_pants",
                CubeListBuilder.create().texOffs(0, 48).mirror()
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    public CultistRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<ARHumanoidRenderState>(createCultistLayer().bakeRoot()) {
            @Override
            public void setupAnim(ARHumanoidRenderState state) {
                super.setupAnim(state);
                if (state.entity instanceof EntityCultistCleric cleric && cleric.isRitualist()) {
                    
                    float sway = Mth.sin(state.ageInTicks * 0.1F) * 0.05F;
                    this.rightArm.xRot = (float) -Math.PI / 2.0F + sway;
                    this.leftArm.xRot = (float) -Math.PI / 2.0F - sway;
                    this.rightArm.yRot = -0.1F;
                    this.leftArm.yRot = 0.1F;
                    this.rightArm.zRot = 0.0F;
                    this.leftArm.zRot = 0.0F;
                }
            }
        }, 0.5F);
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
    public void extractRenderState(EntityCultist entity, ARHumanoidRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARHumanoidRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        EntityCultist entity = (EntityCultist) state.entity;
        poseStack.pushPose();
        if (entity instanceof EntityCultistCleric cleric && cleric.isRitualist()) {
            int seed = new java.util.Random(entity.getId()).nextInt(1000);
            float time = entity.tickCount + state.partialTick + seed;
            float bob = Mth.sin(time / 9.0F) * 0.1F + 0.21F;
            poseStack.translate(0.0, bob, 0.0);
        }
        super.submit(state, poseStack, submitNodeCollector, camera);
        poseStack.popPose();
    }

    @Override
    public Identifier getTextureLocation(ARHumanoidRenderState state) {
        return TEXTURE;
    }
}
