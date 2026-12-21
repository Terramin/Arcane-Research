package arcaneresearch.client.renderers.tile;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import arcaneresearch.common.tiles.aura.NodeConverterTile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.client.renderers.entity.TurretObjModel;

public class NodeConverterRenderer implements BlockEntityRenderer<NodeConverterTile, ARBlockEntityRenderState<NodeConverterTile>> {
    private static final Identifier MODEL = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID,
            "models/block/node_converter.obj");
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID,
            "textures/block/node_converter.png");
    private static final Identifier TEXTURE_OVER = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID,
            "textures/block/node_converter_over.png");

    private static final float[] GLOW_STATUS_2 = {1.0F, 0.0F, 0.3F};
    private static final float[] GLOW_STATUS_1 = {1.0F, 0.6F, 0.1F};
    private static final float[] GLOW_STATUS_DEFAULT = {0.5F, 1.0F, 0.5F};

    private static final Quaternionf ROT_XP_90 = Axis.XP.rotationDegrees(90.0F);
    private static final Quaternionf ROT_YP_45 = Axis.YP.rotationDegrees(45.0F);
    private static final Quaternionf[] PISTON_ROTATIONS = new Quaternionf[4];

    static {
        for (int a = 0; a < 4; a++) {
            PISTON_ROTATIONS[a] = Axis.ZP.rotationDegrees(90.0F * a);
        }
    }

    public NodeConverterRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<NodeConverterTile> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(NodeConverterTile blockEntity, ARBlockEntityRenderState<NodeConverterTile> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<NodeConverterTile> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        // Base and over-layer share identical geometry with depth write; one bucket per run
        // keeps the over-layer strictly after the base layer instead of hash-order z-fighting.
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector,
                MultiBufferSource.Policy.STRICT_PER_RUN);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(@NotNull NodeConverterTile tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = tile.getLevel();
        if (level == null) return;
        renderDevice(poseStack, buffer, tile.count, tile.status, packedLight, packedOverlay);
    }

    public static void renderDevice(PoseStack poseStack, MultiBufferSource buffer,
                                    int count, int status, int packedLight, int packedOverlay) {
        if (poseStack == null || buffer == null) return;
        TurretObjModel model = TurretObjModel.load(MODEL);
        if (model == null) return;

        int ticks = playerTicks();
        float v = Math.min(50, Math.max(0, count)) / 137.0F;
        float[] glow = statusColor(status);
        int glowLightBase = glowLightForPiston(ticks, v, 0);

        RenderType baseType = ArcaneRenderTypes.objSolidCulled(TEXTURE);
        RenderType overType = ArcaneRenderTypes.objSolidCulled(TEXTURE_OVER);

        VertexConsumer base = buffer.getBuffer(baseType);
        poseStack.pushPose();
        try {
            poseStack.translate(0.5, 1.0, 0.5);
            poseStack.rotate(ROT_XP_90);

            model.renderGroup(poseStack, base, "lock", packedLight, packedOverlay,
                    1.0F, 1.0F, 1.0F, 1.0F);

            for (int a = 0; a < 4; a++) {
                poseStack.pushPose();
                try {
                    poseStack.rotate(PISTON_ROTATIONS[a]);
                    poseStack.rotate(ROT_YP_45);
                    poseStack.translate(0.0, 0.0, v);
                    model.renderGroup(poseStack, base, "piston", packedLight, packedOverlay,
                            1.0F, 1.0F, 1.0F, 1.0F);
                } finally {
                    poseStack.popPose();
                }
            }
        } finally {
            poseStack.popPose();
        }

        VertexConsumer over = buffer.getBuffer(overType);
        poseStack.pushPose();
        try {
            poseStack.translate(0.5, 1.0, 0.5);
            poseStack.rotate(ROT_XP_90);

            model.renderGroup(poseStack, over, "lock", glowLightBase, packedOverlay,
                    glow[0], glow[1], glow[2], 1.0F);

            for (int a = 0; a < 4; a++) {
                poseStack.pushPose();
                try {
                    poseStack.rotate(PISTON_ROTATIONS[a]);
                    poseStack.rotate(ROT_YP_45);
                    poseStack.translate(0.0, 0.0, v);
                    model.renderGroup(poseStack, over, "piston", glowLightForPiston(ticks, v, a),
                            packedOverlay, glow[0], glow[1], glow[2], 1.0F);
                } finally {
                    poseStack.popPose();
                }
            }
        } finally {
            poseStack.popPose();
        }
    }

    private static float[] statusColor(int status) {
        if (status == 2) return GLOW_STATUS_2;
        if (status == 1) return GLOW_STATUS_1;
        return GLOW_STATUS_DEFAULT;
    }

    private static int glowLightForPiston(int ticks, float v, int offset) {
        float scale = Mth.sin((ticks + offset * 5) / 3.0F) * 0.1F + 0.9F;
        int glow = 50 + (int) (170.0F * v * 2.5F * scale);
        return LightCoordsUtil.pack(Math.min(15, Math.max(0, glow >> 4)), 0);
    }

    private static int playerTicks() {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        return player != null ? player.tickCount : 0;
    }
}