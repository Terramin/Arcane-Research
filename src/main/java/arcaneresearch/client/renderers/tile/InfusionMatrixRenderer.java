package arcaneresearch.client.renderers.tile;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.GraphicsPreset;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.ArcaneRenderPipelines;
import arcaneresearch.common.tiles.crafting.TileInfusionMatrix;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.LogLevel;
import arcaneresearch.debug.ProfileCategory;
import arcaneresearch.init.ModBlocks;

import java.util.Random;

public class InfusionMatrixRenderer implements BlockEntityRenderer<TileInfusionMatrix, ARBlockEntityRenderState<TileInfusionMatrix>> {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.RENDER);
    private static final Identifier TEXTURE_NORMAL =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/block/infuser_normal.png");
    private static final Identifier TEXTURE_ANCIENT =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/block/infuser_ancient.png");
    private static final Identifier TEXTURE_ELDRITCH =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/block/infuser_eldritch.png");

    private static final RenderType CUTOUT_NORMAL = RenderTypes.entityCutout(TEXTURE_NORMAL);
    private static final RenderType CUTOUT_ANCIENT = RenderTypes.entityCutout(TEXTURE_ANCIENT);
    private static final RenderType CUTOUT_ELDRITCH = RenderTypes.entityCutout(TEXTURE_ELDRITCH);
    private static final RenderType EMISSIVE_NORMAL = RenderTypes.entityTranslucentEmissive(TEXTURE_NORMAL);
    private static final RenderType EMISSIVE_ANCIENT = RenderTypes.entityTranslucentEmissive(TEXTURE_ANCIENT);
    private static final RenderType EMISSIVE_ELDRITCH = RenderTypes.entityTranslucentEmissive(TEXTURE_ELDRITCH);
    private static final RenderType HALO = RenderType.create("arcaneresearch_infusion_halo",
            RenderSetup.builder(stage -> ArcaneRenderPipelines.halo(stage)).createRenderSetup());

    private static final Quaternionf ROT_XP_90 = Axis.XP.rotationDegrees(90.0f);
    private static final Quaternionf ROT_YP_90 = Axis.YP.rotationDegrees(90.0f);
    private static final Quaternionf ROT_ZP_90 = Axis.ZP.rotationDegrees(90.0f);
    private static final Random HALO_RANDOM = new Random();

    private static final float CUBE_SCALE = 0.45f;
    private static final float CUBE_OFFSET = 0.25f;
    private static final float CUBE_SIZE = 0.5f;
    private static final int GLOW_LIGHT = 0x00F000F0;
    private static final float UV_T = 64.0f;

    public InfusionMatrixRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<TileInfusionMatrix> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TileInfusionMatrix blockEntity, ARBlockEntityRenderState<TileInfusionMatrix> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TileInfusionMatrix> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
        if (state.blockEntity.crafting && state.blockEntity.craftCount > 0) {
            renderHalo(poseStack, submitNodeCollector, state.blockEntity.craftCount);
        }
    }
public void render(@NotNull TileInfusionMatrix tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Minecraft mc = Minecraft.getInstance();

        float ticks = mc.player != null ? mc.player.tickCount + partialTicks : 0;
        float startUp = tile.startUp;
        boolean active = tile.active;
        int craftCount = tile.craftCount;
        LOGGER.once("render.matrix", LogLevel.DEBUG,
                "Rendering matrix {} (active={}, crafting={}, stability={}, craftCount={})",
                tile.getBlockPos(), active, tile.crafting, tile.stability, craftCount);

        poseStack.pushPose();
        try {
            poseStack.translate(0.5, 0.5, 0.5);
            if (startUp > 0) {
                poseStack.rotate(Axis.YP.rotationDegrees(ticks % 360.0f * startUp));
                poseStack.rotate(Axis.XP.rotationDegrees(35.0f * startUp));
                poseStack.rotate(Axis.ZP.rotationDegrees(45.0f * startUp));
            }

            float instability = Math.min(6.0f, 1.0f
                    + (tile.stability < 0 ? -tile.stability * 0.66f : 1.0f)
                    * (Math.min(craftCount, 50) / 50.0f));

            int kind = resolvePillarKind(tile);
            VertexConsumer cutoutConsumer = buffer.getBuffer(cutoutFor(kind));

            float wobbleBase = (active && startUp > 0) ? 0.01f * startUp * instability : 0.0f;
            float wX0 = Mth.sin(ticks / 15.0f) * wobbleBase;
            float wX1 = Mth.sin((ticks + 10) / 15.0f) * wobbleBase;
            float wY0 = Mth.sin(ticks / 14.0f) * wobbleBase;
            float wY1 = Mth.sin((ticks + 10) / 14.0f) * wobbleBase;
            float wZ0 = Mth.sin(ticks / 13.0f) * wobbleBase;
            float wZ1 = Mth.sin((ticks + 10) / 13.0f) * wobbleBase;

            for (int a = 0; a < 2; a++) {
                for (int b = 0; b < 2; b++) {
                    for (int c = 0; c < 2; c++) {
                        float wX = a == 0 ? wX0 : wX1;
                        float wY = b == 0 ? wY0 : wY1;
                        float wZ = c == 0 ? wZ0 : wZ1;
                        renderOneCube(poseStack, cutoutConsumer, packedLight, packedOverlay,
                                wX, wY, wZ, a, b, c, 1.0f, 1.0f, 1.0f, 1.0f, 0);
                    }
                }
            }

            if (active) {
                VertexConsumer glowConsumer = buffer.getBuffer(emissiveFor(kind));
                for (int a = 0; a < 2; a++) {
                    for (int b = 0; b < 2; b++) {
                        for (int c = 0; c < 2; c++) {
                            float wX = a == 0 ? wX0 : wX1;
                            float wY = b == 0 ? wY0 : wY1;
                            float wZ = c == 0 ? wZ0 : wZ1;
                            float pulse = (Mth.sin((ticks + a * 2 + b * 3 + c * 4) / 4.0f) * 0.1f + 0.2f) * startUp;
                            renderOneCube(poseStack, glowConsumer, GLOW_LIGHT, packedOverlay,
                                    wX, wY, wZ, a, b, c, 0.8f, 0.1f, 1.0f, pulse, 32);
                        }
                    }
                }
            }
        } finally {
            poseStack.popPose();
        }

        
        
    }

    private static int resolvePillarKind(TileInfusionMatrix tile) {
        Level level = tile.getLevel();
        if (level == null) return 0;
        BlockPos pos = tile.getBlockPos();
        BlockState pillarState = level.getBlockState(pos.offset(-1, -2, -1));
        if (ModBlocks.ANCIENT_PILLAR != null) {
            Block ancient = ModBlocks.ANCIENT_PILLAR.get();
            if (pillarState.is(ancient)) return 1;
        }
        if (ModBlocks.ELDRITCH_PILLAR != null) {
            Block eldritch = ModBlocks.ELDRITCH_PILLAR.get();
            if (pillarState.is(eldritch)) return 2;
        }
        return 0;
    }

    private static RenderType cutoutFor(int kind) {
        return switch (kind) {
            case 1 -> CUTOUT_ANCIENT;
            case 2 -> CUTOUT_ELDRITCH;
            default -> CUTOUT_NORMAL;
        };
    }

    private static RenderType emissiveFor(int kind) {
        return switch (kind) {
            case 1 -> EMISSIVE_ANCIENT;
            case 2 -> EMISSIVE_ELDRITCH;
            default -> EMISSIVE_NORMAL;
        };
    }

    private static void renderOneCube(PoseStack poseStack, VertexConsumer consumer,
                                      int packedLight, int packedOverlay,
                                      float wX, float wY, float wZ,
                                      int a, int b, int c,
                                      float r, float g, float b2, float alpha, int vOff) {
        int signA = (a == 0) ? -1 : 1;
        int signB = (b == 0) ? -1 : 1;
        int signC = (c == 0) ? -1 : 1;
        poseStack.pushPose();
        try {
            poseStack.translate(wX + signA * CUBE_OFFSET, wY + signB * CUBE_OFFSET, wZ + signC * CUBE_OFFSET);
            if (a > 0) poseStack.rotate(ROT_XP_90);
            if (b > 0) poseStack.rotate(ROT_YP_90);
            if (c > 0) poseStack.rotate(ROT_ZP_90);
            poseStack.scale(CUBE_SCALE, CUBE_SCALE, CUBE_SCALE);
            renderCube(poseStack, consumer, packedLight, packedOverlay, r, g, b2, alpha, vOff);
        } finally {
            poseStack.popPose();
        }
    }

    private static void renderCube(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay,
                                   float r, float g, float b, float a, int vOff) {
        Matrix4f matrix = poseStack.last().pose();
        float size = CUBE_SIZE;
        float t = UV_T;
        float v0 = vOff / t;
        float v1 = (vOff + 16) / t;
        float v2 = (vOff + 32) / t;
        addQuad(consumer, matrix, -size, size, -size, size, size, size, 0, 1, 0, r, g, b, a, packedLight,
                16 / t, v0, 32 / t, v1);
        addQuad(consumer, matrix, -size, -size, size, size, -size, -size, 0, -1, 0, r, g, b, a, packedLight,
                32 / t, v0, 48 / t, v1);
        addQuad(consumer, matrix, size, -size, -size, -size, size, -size, 0, 0, -1, r, g, b, a, packedLight,
                16 / t, v1, 32 / t, v2);
        addQuad(consumer, matrix, -size, -size, size, size, size, size, 0, 0, 1, r, g, b, a, packedLight,
                48 / t, v1, 64 / t, v2);
        addQuad(consumer, matrix, -size, -size, -size, -size, size, size, -1, 0, 0, r, g, b, a, packedLight,
                0 / t, v1, 16 / t, v2);
        addQuad(consumer, matrix, size, -size, size, size, size, -size, 1, 0, 0, r, g, b, a, packedLight,
                32 / t, v1, 48 / t, v2);
    }

    private static void addQuad(VertexConsumer consumer, Matrix4f matrix,
                                float x1, float y1, float z1, float x2, float y2, float z2,
                                float nx, float ny, float nz, float r, float g, float b, float a,
                                int light, float u0, float v0, float u1, float v1) {
        if (ny != 0) {
            consumer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
            consumer.addVertex(matrix, x1, y1, z2).setColor(r, g, b, a).setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
            consumer.addVertex(matrix, x2, y1, z2).setColor(r, g, b, a).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
            consumer.addVertex(matrix, x2, y1, z1).setColor(r, g, b, a).setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        } else if (nz != 0) {
            consumer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a).setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
            consumer.addVertex(matrix, x2, y1, z1).setColor(r, g, b, a).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
            consumer.addVertex(matrix, x2, y2, z1).setColor(r, g, b, a).setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
            consumer.addVertex(matrix, x1, y2, z1).setColor(r, g, b, a).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        } else {
            consumer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a).setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
            consumer.addVertex(matrix, x1, y1, z2).setColor(r, g, b, a).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
            consumer.addVertex(matrix, x1, y2, z2).setColor(r, g, b, a).setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
            consumer.addVertex(matrix, x1, y2, z1).setColor(r, g, b, a).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        }
    }

     




    private static void renderHalo(PoseStack poseStack, SubmitNodeCollector collector, int craftCount) {
        if (poseStack == null || collector == null) return;
        Minecraft mc = Minecraft.getInstance();
        
        int numSpikes = mc.options.graphicsPreset().get() == GraphicsPreset.FAST ? 10 : 20;
        float intensity = craftCount / 500.0f;
        float sizeFactor = Math.min(craftCount, 50) / 50.0f;

        Random random = HALO_RANDOM;
        random.setSeed(245L);

        poseStack.pushPose();
        try {
            poseStack.translate(0.5, 0.5, 0.5);
            for (int i = 0; i < numSpikes; i++) {
                poseStack.pushPose();
                try {
                    poseStack.rotate(Axis.XP.rotationDegrees(random.nextFloat() * 360.0f));
                    poseStack.rotate(Axis.YP.rotationDegrees(random.nextFloat() * 360.0f));
                    poseStack.rotate(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0f));
                    poseStack.rotate(Axis.XP.rotationDegrees(random.nextFloat() * 360.0f));
                    poseStack.rotate(Axis.YP.rotationDegrees(random.nextFloat() * 360.0f));
                    poseStack.rotate(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0f + intensity * 360.0f));
                    float length = (random.nextFloat() * 20.0f + 5.0f) / 20.0f * sizeFactor;
                    float width = (random.nextFloat() * 2.0f + 1.0f) / 20.0f * sizeFactor;
                    float alpha = 1.0f - intensity;
                    
                    
                    collector.submitCustomGeometry(poseStack, HALO, (pose, buf) -> {
                        Matrix4f matrix = pose.pose();
                        tri(buf, matrix, 0, 0, 0, 1.0f, 1.0f, 1.0f, alpha,
                                -0.866f * width, length, -0.5f * width, 1.0f, 0.0f, 1.0f, 0.0f,
                                0.866f * width, length, -0.5f * width, 1.0f, 0.0f, 1.0f, 0.0f);
                        tri(buf, matrix, 0, 0, 0, 1.0f, 1.0f, 1.0f, alpha,
                                0.866f * width, length, -0.5f * width, 1.0f, 0.0f, 1.0f, 0.0f,
                                0, length, width, 1.0f, 0.0f, 1.0f, 0.0f);
                        tri(buf, matrix, 0, 0, 0, 1.0f, 1.0f, 1.0f, alpha,
                                0, length, width, 1.0f, 0.0f, 1.0f, 0.0f,
                                -0.866f * width, length, -0.5f * width, 1.0f, 0.0f, 1.0f, 0.0f);
                    });
                } finally {
                    poseStack.popPose();
                }
            }
        } finally {
            poseStack.popPose();
        }
    }

    private static void tri(VertexConsumer buffer, Matrix4f matrix,
                            float x0, float y0, float z0, float r0, float g0, float b0, float a0,
                            float x1, float y1, float z1, float r1, float g1, float b1, float a1,
                            float x2, float y2, float z2, float r2, float g2, float b2, float a2) {
        buffer.addVertex(matrix, x0, y0, z0).setColor(r0, g0, b0, a0);
        buffer.addVertex(matrix, x1, y1, z1).setColor(r1, g1, b1, a1);
        buffer.addVertex(matrix, x2, y2, z2).setColor(r2, g2, b2, a2);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }
}