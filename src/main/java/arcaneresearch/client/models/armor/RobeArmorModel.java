package arcaneresearch.client.models.armor;

import arcaneresearch.Arcaneresearch;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Thaumaturge's cloth robe armor model, ported from Thaumic Model 1.1.0
 * ({@code thaumicmodel.models.ModelRobeArmor}, 1.12.2).
 *
 * <p>The original model was a {@code ModelBiped} whose vanilla boxes were cleared and
 * replaced with a layered robe built from rotated cubes. The hierarchy is preserved
 * here: the custom groups are children of the standard humanoid parts, so the armor
 * inherits the wearer's pose (including armor stands) through
 * {@link net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer} property copying.</p>
 *
 * <p>Two variants exist, exactly like the original: the outer model for the chest,
 * boots and head slots ({@link #LAYER_LOCATION}) and the inner model for the legs slot
 * ({@link #INNER_LAYER_LOCATION}). The texture layout is the original 128x64 logical
 * space (the shipped texture is a 2x HD image).</p>
 */
@OnlyIn(Dist.CLIENT)
public class RobeArmorModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "robe_armor"), "main");
    public static final ModelLayerLocation INNER_LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "robe_armor_inner"), "main");

    public RobeArmorModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        return createLayer(false);
    }

    public static LayerDefinition createInnerBodyLayer() {
        return createLayer(true);
    }

    private static LayerDefinition createLayer(boolean legs) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(),
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(),
                PartPose.offset(5.0F, 2.0F, 0.0F));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(),
                PartPose.offset(1.9F, 12.0F, 0.0F));

        if (legs) {
            buildLegs(body, leftLeg, rightLeg);
        } else {
            buildRobe(body, leftArm, rightArm, leftLeg, rightLeg);
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Outer robe: torso, sleeves and boots. Mirrors {@code ModelRobeArmor(legs = false)}. */
    private static void buildRobe(PartDefinition body, PartDefinition leftArm, PartDefinition rightArm,
                                  PartDefinition leftLeg, PartDefinition rightLeg) {
        PartDefinition bodyGroup = body.addOrReplaceChild("Body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition shangyi = bodyGroup.addOrReplaceChild("shangyi",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, 0.6712F, -4.4741F, 8, 12, 4, new CubeDeformation(0.5F))
                        .texOffs(110, 45).addBox(3.0F, 10.6712F, -5.4741F, 3, 5, 6, new CubeDeformation(0.1F)),
                PartPose.offset(0.0F, -0.6712F, 2.4741F));
        shangyi.addOrReplaceChild("cube_r1",
                CubeListBuilder.create().texOffs(90, 44).addBox(-4.0F, -2.0F, -1.0F, 5, 7, 2),
                PartPose.offsetAndRotation(2.0F, 7.6712F, 0.5259F, 0.0F, 0.0F, 0.9599F));
        shangyi.addOrReplaceChild("cube_r2",
                CubeListBuilder.create().texOffs(87, 11).addBox(-2.0F, 0.0F, -3.0F, 2, 2, 6),
                PartPose.offsetAndRotation(5.0F, 9.6712F, -3.4741F, -0.7418F, -0.6109F, 0.0F));
        shangyi.addOrReplaceChild("cube_r3",
                CubeListBuilder.create().texOffs(87, 11).addBox(-2.0F, 0.0F, -3.0F, 2, 2, 6),
                PartPose.offsetAndRotation(5.0F, 9.6712F, -3.4741F, -0.3491F, 0.0F, 0.0F));
        shangyi.addOrReplaceChild("cube_r4",
                CubeListBuilder.create().texOffs(71, 56).addBox(-3.0F, -1.5F, 0.5F, 16, 2, 6),
                PartPose.offsetAndRotation(-3.3098F, 2.97F, -5.9741F, 0.0F, 0.0F, 1.0036F));
        shangyi.addOrReplaceChild("BodyLayer_r1",
                CubeListBuilder.create().texOffs(24, 0).addBox(-4.0F, -3.0F, -2.0F, 8, 8, 4, new CubeDeformation(0.5F)),
                PartPose.offsetAndRotation(0.0F, 15.8217F, -1.936F, 0.1745F, 0.0F, 0.0F));
        shangyi.addOrReplaceChild("BodyLayer_r2",
                CubeListBuilder.create().texOffs(30, 39).addBox(-4.0F, -3.0F, -1.5F, 8, 6, 3, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 1.3963F, 0.0F, 0.0F));
        shangyi.addOrReplaceChild("BodyLayer_r3",
                CubeListBuilder.create().texOffs(58, 11).addBox(-5.0F, -4.0F, -2.5F, 10, 7, 4),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.0071F, 0.0F, 0.0F));

        PartDefinition rightArmGroup = rightArm.addOrReplaceChild("RightArm", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition shangyi2 = rightArmGroup.addOrReplaceChild("shangyi2",
                CubeListBuilder.create()
                        .texOffs(112, 13).addBox(-8.0F, -24.0F, -2.0F, 4, 9, 4, new CubeDeformation(0.4F)),
                PartPose.offset(5.0F, 22.0F, 0.0F));
        shangyi2.addOrReplaceChild("RightArmLayer_r1",
                CubeListBuilder.create().texOffs(72, 27).addBox(-8.0F, -18.0F, -2.0F, 4, 5, 4, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(0.0F, -2.0F, 4.0F, 0.2182F, 0.0F, 0.0F));
        shangyi2.addOrReplaceChild("RightArmLayer_r2",
                CubeListBuilder.create().texOffs(55, 27).addBox(-8.0F, -18.0F, -2.0F, 4, 5, 4, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(-4.1456F, -0.7014F, -0.0034F, 0.0F, 0.0F, 0.2182F));

        PartDefinition leftArmGroup = leftArm.addOrReplaceChild("LeftArm", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition shangyi3 = leftArmGroup.addOrReplaceChild("shangyi3",
                CubeListBuilder.create()
                        .texOffs(112, 0).addBox(-8.0F, -22.0F, -6.0F, 4, 9, 4, new CubeDeformation(0.4F)),
                PartPose.offset(7.0F, 20.0F, 4.0F));
        shangyi3.addOrReplaceChild("RightArmLayer_r3",
                CubeListBuilder.create().texOffs(41, 27).addBox(-8.0F, -18.0F, -2.0F, 4, 5, 4, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(3.8611F, -1.2986F, -4.0034F, 0.0F, 0.0F, -0.2182F));
        shangyi3.addOrReplaceChild("RightArmLayer_r4",
                CubeListBuilder.create().texOffs(72, 27).addBox(-8.0F, -18.0F, -2.0F, 4, 5, 4, new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2182F, 0.0F, 0.0F));

        PartDefinition bootL = leftLeg.addOrReplaceChild("bootL", CubeListBuilder.create(), PartPose.offset(-2.0F, 12.0F, 0.0F));
        bootL.addOrReplaceChild("xiezi2",
                CubeListBuilder.create().texOffs(49, 1).addBox(-0.1F, -6.0F, -2.0F, 4, 6, 4, new CubeDeformation(0.5F)),
                PartPose.ZERO);
        PartDefinition bootR = rightLeg.addOrReplaceChild("bootR", CubeListBuilder.create(), PartPose.offset(2.0F, 12.0F, 0.0F));
        bootR.addOrReplaceChild("xiezi",
                CubeListBuilder.create().texOffs(49, 1).addBox(-3.9F, -6.0F, -2.0F, 4, 6, 4, new CubeDeformation(0.5F)),
                PartPose.ZERO);
    }

    /**
     * Inner robe: waist and leg wraps. Mirrors {@code ModelRobeArmor(legs = true)}
     * except the arm drapes, which are intentionally not ported (the chest robe
     * already provides the sleeves).
     */
    private static void buildLegs(PartDefinition body, PartDefinition leftLeg, PartDefinition rightLeg) {
        PartDefinition hip = body.addOrReplaceChild("Hip", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        hip.addOrReplaceChild("kuzi",
                CubeListBuilder.create()
                        .texOffs(16, 21).addBox(-4.0F, -24.0F, -2.0F, 8, 12, 4, new CubeDeformation(0.3F))
                        .texOffs(72, 0).addBox(-4.0F, -14.0F, -2.0F, 8, 2, 4, new CubeDeformation(0.4F)),
                PartPose.ZERO);

        PartDefinition rightLegGroup = rightLeg.addOrReplaceChild("RightLeg", CubeListBuilder.create(),
                PartPose.offset(0.1F, 0.0F, 0.0F));
        rightLegGroup.addOrReplaceChild("kuzi4",
                CubeListBuilder.create().texOffs(112, 26).addBox(-3.9F, -12.0F, -2.0F, 4, 12, 4, new CubeDeformation(0.3F)),
                PartPose.offset(1.9F, 12.0F, 0.0F));

        PartDefinition leftLegGroup = leftLeg.addOrReplaceChild("LeftLeg", CubeListBuilder.create(),
                PartPose.offset(-0.1F, 0.0F, 0.0F));
        leftLegGroup.addOrReplaceChild("kuzi5",
                CubeListBuilder.create().texOffs(112, 26).addBox(-0.1F, -12.0F, -2.0F, 4, 12, 4, new CubeDeformation(0.3F)),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
    }
}
