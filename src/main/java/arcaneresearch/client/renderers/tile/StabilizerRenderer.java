package arcaneresearch.client.renderers.tile;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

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
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.lib.UtilsFX;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.client.renderers.entity.TurretObjModel;
import arcaneresearch.common.tiles.aura.StabilizerTile;
import org.jetbrains.annotations.NotNull;

public class StabilizerRenderer implements BlockEntityRenderer<StabilizerTile, ARBlockEntityRenderState<StabilizerTile>> {
    private static final Identifier MODEL = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID,
            "models/block/node_converter.obj");
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID,
            "textures/models/node_stabilizer.png");
    private static final Identifier TEXTURE_OVER = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID,
            "textures/models/node_stabilizer_over.png");
    private static final Identifier BUBBLE = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID,
            "textures/misc/node_bubble.png");

    private static final float[] GLOW_RED = {1.0F, 0.2F, 0.2F};
    private static final float[] GLOW_WHITE = {1.0F, 1.0F, 1.0F};

    public StabilizerRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<StabilizerTile> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(StabilizerTile blockEntity, ARBlockEntityRenderState<StabilizerTile> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<StabilizerTile> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        // Base and over-layer share identical geometry with depth write; one bucket per run
        // keeps the over-layer strictly after the base layer instead of hash-order z-fighting.
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector,
                MultiBufferSource.Policy.STRICT_PER_RUN);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(@NotNull StabilizerTile tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = tile.getLevel();
        if (level == null) return;
        renderDevice(poseStack, buffer, tile.count, tile.getLock(), packedLight, packedOverlay);
    }

    public static void renderDevice(PoseStack poseStack, MultiBufferSource buffer,
                                    int count, int lock, int packedLight, int packedOverlay) {
        renderDevice(poseStack, buffer, count, lock, packedLight, packedOverlay, true);
    }

    public static void renderDevice(PoseStack poseStack, MultiBufferSource buffer,
                                    int count, int lock, int packedLight, int packedOverlay,
                                    boolean bubble) {
        if (poseStack == null || buffer == null) return;
        TurretObjModel model = TurretObjModel.load(MODEL);
        if (model == null) return;

        int ticks = playerTicks();
        float v = Math.max(0, count) / 100.0F;
        float[] glow = lock == 2 ? GLOW_RED : GLOW_WHITE;

        RenderType baseType = ArcaneRenderTypes.objSolidCulled(TEXTURE);
        RenderType overType = ArcaneRenderTypes.objSolidCulled(TEXTURE_OVER);
        RenderType bubbleType = ArcaneRenderTypes.additiveTextured(BUBBLE);

        VertexConsumer base = buffer.getBuffer(baseType);
        poseStack.pushPose();
        try {
            poseStack.translate(0.5, 0.0, 0.5);
            poseStack.rotate(Axis.XP.rotationDegrees(-90.0F));

            model.renderGroup(poseStack, base, "lock", packedLight, packedOverlay,
                    1.0F, 1.0F, 1.0F, 1.0F);

            for (int a = 0; a < 4; a++) {
                poseStack.pushPose();
                try {
                    poseStack.rotate(Axis.ZP.rotationDegrees(90.0F * a));
                    poseStack.rotate(Axis.YP.rotationDegrees(45.0F));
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
            poseStack.translate(0.5, 0.0, 0.5);
            poseStack.rotate(Axis.XP.rotationDegrees(-90.0F));

            for (int a = 0; a < 4; a++) {
                poseStack.pushPose();
                try {
                    poseStack.rotate(Axis.ZP.rotationDegrees(90.0F * a));
                    poseStack.rotate(Axis.YP.rotationDegrees(45.0F));
                    poseStack.translate(0.0, 0.0, v);
                    model.renderGroup(poseStack, over, "piston", glowLight(ticks, count, a),
                            packedOverlay, glow[0], glow[1], glow[2], 1.0F);
                } finally {
                    poseStack.popPose();
                }
            }
        } finally {
            poseStack.popPose();
        }

        if (bubble && count > 0) {
            float alphaPulse = Mth.sin(ticks / 8.0F) * 0.1F + 0.5F;
            float alpha = Math.clamp(count / 37.0F * alphaPulse, 0.0F, 1.0F);
            int color = lock == 1 ? 0xFFFFFF : 16729156;
            VertexConsumer bubbleQuad = buffer.getBuffer(bubbleType);
            poseStack.pushPose();
            try {
                UtilsFX.renderFacingQuad(poseStack, bubbleQuad, 0.5D, 1.5D, 0.5D,
                        1, 1, 0, 0.9F, color, alpha, LightCoordsUtil.FULL_BRIGHT);
            } finally {
                poseStack.popPose();
            }
        }
    }

    private static int glowLight(int ticks, int count, int piston) {
        float scale = Mth.sin((ticks + piston * 5) / 3.0F) * 0.1F + 0.9F;
        int glow = 50 + (int) (170.0F * Math.max(0, count) / 37.0F * scale);
        return LightCoordsUtil.pack(Math.min(15, Math.max(0, glow >> 4)), 0);
    }

    private static int playerTicks() {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        return player != null ? player.tickCount : 0;
    }
}