package arcaneresearch.client.models.entity;
import arcaneresearch.client.renderers.compat.AREntityModel;
import net.minecraft.util.ARGB;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.entities.monster.tainted.EntityTaintacle;
public class TaintacleModel<T extends Entity> extends AREntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "taintacle"), "main");
    private static final int MAX_SEGMENTS = 13;
    private static final int SMALL_TIP = 4;
    private static final int NORMAL_TIP = 8;
    private static final int GIANT_TIP = 12;
    // 1.20.1's renderToBuffer tapered the chain with a 0.88 pose scale applied after
    // every part. 26.4 renders the ModelPart tree directly (Model#renderToBuffer is
    // final), so the taper is carried by the ModelPart scales instead. A part's scale
    // also scales its children's offsets, so each child offset is pre-multiplied by
    // the taper: that keeps every segment pivot (and the tip orb/head) exactly where
    // the 1.20.1 pose stack put it, instead of letting the chain stretch apart.
    private static final float SEGMENT_TAPER = 0.88F;
    private static final float SEGMENT_OFFSET = -8.0F * SEGMENT_TAPER;
    private final ModelPart base;
    private final ModelPart[] segments = new ModelPart[MAX_SEGMENTS];
    private final ModelPart[] orbs = new ModelPart[MAX_SEGMENTS];
    private final ModelPart[] heads = new ModelPart[MAX_SEGMENTS];
    private int visibleTip = NORMAL_TIP;
    private int visibleAnchor = NORMAL_TIP;
    public TaintacleModel(ModelPart root) {
        super(root);
        this.base = root.getChild("base");
        ModelPart current = this.base;
        for (int i = 0; i < MAX_SEGMENTS; i++) {
            current = current.getChild("segment" + i);
            this.segments[i] = current;
        }
        for (int tip : new int[]{SMALL_TIP, NORMAL_TIP, GIANT_TIP}) {
            this.orbs[tip] = this.segments[tip].getChild("tip_orb");
            this.heads[tip] = this.segments[tip].getChild("head");
        }
    }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition base = partdefinition.addOrReplaceChild("base",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        PartDefinition currentParent = base;
        for (int i = 0; i < MAX_SEGMENTS; i++) {
            currentParent = currentParent.addOrReplaceChild("segment" + i,
                    CubeListBuilder.create()
                            .texOffs(0, 16)
                            .addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, CubeDeformation.NONE),
                    PartPose.offset(0.0F, SEGMENT_OFFSET, 0.0F));
        }
        for (int tip : new int[]{SMALL_TIP, NORMAL_TIP, GIANT_TIP}) {
            PartDefinition anchor = findSegment(partdefinition, tip);
            anchor.addOrReplaceChild("tip_orb",
                    CubeListBuilder.create()
                            .texOffs(0, 56)
                            .addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, CubeDeformation.NONE),
                    PartPose.offset(0.0F, SEGMENT_OFFSET, 0.0F));
            anchor.addOrReplaceChild("head",
                    CubeListBuilder.create()
                            .texOffs(0, 32)
                            .addBox(-6.0F, -6.0F, -6.0F, 12.0F, 12.0F, 12.0F, CubeDeformation.NONE),
                    PartPose.offset(0.0F, SEGMENT_OFFSET, 0.0F));
        }
        return LayerDefinition.create(meshdefinition, 64, 64);
    }
    private static PartDefinition findSegment(PartDefinition root, int index) {
        PartDefinition current = root.getChild("base");
        for (int i = 0; i <= index; i++) {
            current = current.getChild("segment" + i);
        }
        return current;
    }
    public static int chainLengthFor(Entity entity) {
        if (entity instanceof EntityTaintacle taintacle) {
            return Math.max(2, Math.min(MAX_SEGMENTS + 1, taintacle.getLength()));
        }
        return NORMAL_TIP + 2;
    }
    private static void renderOwn(ModelPart part, ModelPart childToHide, PoseStack poseStack,
                                  VertexConsumer vertexConsumer, int packedLight, int packedOverlay,
                                  float red, float green, float blue, float alpha) {
        if (childToHide != null) {
            boolean visible = childToHide.visible;
            childToHide.visible = false;
            part.render(poseStack, vertexConsumer, packedLight, packedOverlay, ARGB.colorFromFloat(alpha, red, green, blue));
            childToHide.visible = visible;
        } else {
            part.render(poseStack, vertexConsumer, packedLight, packedOverlay, ARGB.colorFromFloat(alpha, red, green, blue));
        }
    }
    private static void renderOwnTip(ModelPart part, ModelPart next, ModelPart orb, ModelPart head,
                                     PoseStack poseStack, VertexConsumer vertexConsumer,
                                     int packedLight, int packedOverlay,
                                     float red, float green, float blue, float alpha) {
        boolean nextVis = next != null && next.visible;
        boolean orbVis = orb != null && orb.visible;
        boolean headVis = head != null && head.visible;
        if (next != null) next.visible = false;
        if (orb != null) orb.visible = false;
        if (head != null) head.visible = false;
        part.render(poseStack, vertexConsumer, packedLight, packedOverlay, ARGB.colorFromFloat(alpha, red, green, blue));
        if (next != null) next.visible = nextVis;
        if (orb != null) orb.visible = orbVis;
        if (head != null) head.visible = headVis;
    }
    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        int tipIndex = chainLengthFor(entity) - 2;
        int anchor = tipIndex <= SMALL_TIP ? SMALL_TIP
                : tipIndex <= NORMAL_TIP ? NORMAL_TIP : GIANT_TIP;
        this.visibleTip = tipIndex;
        this.visibleAnchor = anchor;
        for (int i = 0; i < MAX_SEGMENTS; i++) {
            this.segments[i].visible = i <= tipIndex;
        }
        for (int tip : new int[]{SMALL_TIP, NORMAL_TIP, GIANT_TIP}) {
            boolean show = tip == anchor && tip == tipIndex;
            this.orbs[tip].visible = show;
            this.heads[tip].visible = show;
        }
        float flail = 1.0f;
        float ht = 0.0f;
        if (entity instanceof EntityTaintacle taintacle) {
            flail = taintacle.flailIntensity;
            ht = taintacle.hurtTime;
        }
        float mod = 0.0625f * 0.2f;
        float fs = (flail > 1.0f) ? 3.0f : (1.0f - mod);
        float fi = flail + ((ht > 0.0f) ? mod : (-mod));
        this.base.xRot = 0.0f;
        // Model#renderToBuffer is final in 26.4, so the per-segment taper of the
        // original renderToBuffer is applied through ModelPart scales instead
        // (see SEGMENT_TAPER / SEGMENT_OFFSET for the matching pivot offsets).
        for (int k = 0; k < MAX_SEGMENTS; k++) {
            float scale = k <= tipIndex ? SEGMENT_TAPER : 1.0F;
            this.segments[k].xScale = scale;
            this.segments[k].yScale = scale;
            this.segments[k].zScale = scale;
            if (k <= tipIndex) {
                this.segments[k].xRot = 0.15f * fi * Mth.sin(ageInTicks * 0.1f * fs - k / 2.0f);
                this.segments[k].zRot = 0.1f / fi * Mth.sin(ageInTicks * 0.15f - k / 2.0f);
            }
        }
        for (int tip : new int[]{SMALL_TIP, NORMAL_TIP, GIANT_TIP}) {
            float scale = tip == anchor && tip == tipIndex ? SEGMENT_TAPER : 1.0F;
            this.orbs[tip].xScale = scale;
            this.orbs[tip].yScale = scale;
            this.orbs[tip].zScale = scale;
            this.heads[tip].xScale = scale;
            this.heads[tip].yScale = scale;
            this.heads[tip].zScale = scale;
        }
    }
    
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer,
                               int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        int tipIndex = this.visibleTip;
        int anchor = this.visibleAnchor;
        if (tipIndex < 0) {
            this.base.render(poseStack, vertexConsumer, packedLight, packedOverlay, ARGB.colorFromFloat(alpha, red, green, blue));
            return;
        }
        renderOwn(this.base, this.segments[0],
                poseStack, vertexConsumer, packedLight, packedOverlay,
                red, green, blue, alpha);
        poseStack.pushPose();
        this.base.translateAndRotate(poseStack);
        // The taper is carried by the ModelPart scales (SEGMENT_TAPER); scaling the
        // pose stack here as well would compress the chain twice.
        for (int k = 0; k <= tipIndex; k++) {
            boolean isTip = k == tipIndex;
            boolean isAnchor = k == anchor;
            if (isTip && isAnchor) {
                renderOwnTip(this.segments[k], k + 1 <= tipIndex ? this.segments[k + 1] : null,
                        this.orbs[anchor], this.heads[anchor],
                        poseStack, vertexConsumer, packedLight, packedOverlay,
                        red, green, blue, alpha);
                poseStack.pushPose();
                this.segments[k].translateAndRotate(poseStack);
                this.orbs[anchor].render(poseStack, vertexConsumer, packedLight, packedOverlay, ARGB.colorFromFloat(alpha, red, green, blue));
                this.heads[anchor].render(poseStack, vertexConsumer, packedLight, packedOverlay, ARGB.colorFromFloat(alpha, red, green, blue));
                poseStack.popPose();
            } else {
                renderOwn(this.segments[k], k + 1 <= tipIndex ? this.segments[k + 1] : null,
                        poseStack, vertexConsumer, packedLight, packedOverlay,
                        red, green, blue, alpha);
            }
            if (!isTip) {
                this.segments[k].translateAndRotate(poseStack);
            }
        }
        poseStack.popPose();
    }
    public void renderWithAlpha(PoseStack poseStack, VertexConsumer vertexConsumer,
                                int packedLight, int packedOverlay, float alpha) {
        renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay,
                0.88F, 0.88F, 0.88F, alpha);
    }
}
