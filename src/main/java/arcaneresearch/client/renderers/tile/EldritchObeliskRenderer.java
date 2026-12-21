package arcaneresearch.client.renderers.tile;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import arcaneresearch.common.tiles.aura.EldritchObeliskTile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.client.renderers.ArcaneRenderPipelines;
import arcaneresearch.client.renderers.entity.TurretObjModel;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;

import java.util.Random;

public class EldritchObeliskRenderer implements BlockEntityRenderer<EldritchObeliskTile, ARBlockEntityRenderState<EldritchObeliskTile>> {
    private static final Identifier CAP_MODEL =
            Identifier.fromNamespaceAndPath("arcaneresearch", "models/obj/obelisk_cap.obj");
    private static final Identifier TUNNEL =
            Identifier.fromNamespaceAndPath("arcaneresearch", "textures/misc/tunnel.png");
    private static final Identifier PARTICLEFIELD =
            Identifier.fromNamespaceAndPath("arcaneresearch", "textures/misc/particlefield.png");
    private static final Identifier PARTICLEFIELD32 =
            Identifier.fromNamespaceAndPath("arcaneresearch", "textures/misc/particlefield32.png");
    private static final Identifier SIDE =
            Identifier.fromNamespaceAndPath("arcaneresearch", "textures/models/obelisk_side.png");
    private static final Identifier CAP =
            Identifier.fromNamespaceAndPath("arcaneresearch", "textures/models/obelisk_cap.png");
    private static final Identifier SIDE_OUTER =
            Identifier.fromNamespaceAndPath("arcaneresearch", "textures/models/obelisk_side_2.png");
    private static final Identifier CAP_OUTER =
            Identifier.fromNamespaceAndPath("arcaneresearch", "textures/models/obelisk_cap_2.png");

    // Per-layer state reconstructed from the original Thaumcraft obelisk renderer
    // (TileEldritchObeliskRenderer.drawPlane*):
    //   - lighting is disabled for every plane layer (glDisable(GL_LIGHTING)) and the
    //     depth mask is left untouched (depth test and write enabled);
    //   - layer 0 (tunnel) is alpha blended (SRC_ALPHA, ONE_MINUS_SRC_ALPHA);
    //   - layer 1 switches the blend to (ONE, ONE);
    //   - the far-LOD particlefield32 quad is drawn with blending disabled (opaque).
    // The layers 1-15 blend is the one place where the additive state of the original
    // cannot be used literally: particlefield.png is 94.5% opaque black, and additive
    // blending adds nothing for black, so the wall loses its dark background entirely
    // (most obvious up close, where the sparse star texels are magnified). 1.20.1 uses
    // entity_translucent for these layers, which keeps the opaque background and the
    // stars on top of it; alpha is used here as well, unlit like the original.
    // The tunnel and star layers write depth, so farther walls are correctly rejected
    // while the coplanar layers of the near wall pass (GEQUAL). Side sheets and caps
    // keep the 1.20.1 depth-writing translucent shards.
    //
    // Layer order: 26.4 batches custom geometry per RenderType into a HashMap and
    // executes the batches in hash order, so the opaque tunnel could be drawn after
    // the star layers and cover them. Each layer group is therefore pinned to its own
    // submit order (SubmitNodeStorage executes orders ascending).
    private static final int CATEGORY_TUNNEL = 0;
    private static final int CATEGORY_STARS = 1;
    private static final int CATEGORY_SIDE = 2;
    private static final int CATEGORY_CAP = 3;
    private static final RenderType TUNNEL_TYPE = unlitAlphaDepthNoCull("obelisk_tunnel", TUNNEL);
    // Layers 1-15 are alpha blended like 1.20.1's entity_translucent: the star texture is
    // 94.5% opaque black, and additive blending would drop that black entirely (the wall
    // then has no darkening at all, most obvious up close where the sparse star texels are
    // magnified). Alpha keeps the opaque dark background and the stars on top of it.
    private static final RenderType PARTICLEFIELD_STARS = unlitAlphaDepthNoCull("obelisk_particlefield", PARTICLEFIELD);
    // The original far-LOD quad is drawn with blending disabled: an opaque dark
    // starfield wall, not an additive (and therefore invisible) one.
    private static final RenderType PARTICLEFIELD32_TYPE = solidNoCull("obelisk_particlefield32", PARTICLEFIELD32);
    private static final RenderType SIDE_INNER_TYPE = sortedDepthNoCull("obelisk_side", SIDE);
    private static final RenderType SIDE_OUTER_TYPE = sortedDepthNoCull("obelisk_side_outer", SIDE_OUTER);
    private static final RenderType CAP_INNER_TYPE = ArcaneRenderTypes.golemGhost(CAP);
    private static final RenderType CAP_OUTER_TYPE = ArcaneRenderTypes.golemGhost(CAP_OUTER);

    private static RenderType sortedDepthNoCull(String name, Identifier texture) {
        RenderSetup setup = RenderSetup.builder(
                        stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(
                                ArcaneRenderPipelines.TRANSLUCENT_DEPTH_NO_CULL_VARIANT, stage)))
                .withTexture("Sampler0", texture)
                .useLightmap()
                .useOverlay()
                .affectsCrumbling()
                .sortOnUpload()
                .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                .createRenderSetup();
        return RenderType.create(name, setup);
    }

    private static RenderType unlitAlphaDepthNoCull(String name, Identifier texture) {
        RenderSetup setup = RenderSetup.builder(
                        stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(
                                ArcaneRenderPipelines.UNLIT_ALPHA_DEPTH_NO_CULL_VARIANT, stage)))
                .withTexture("Sampler0", texture)
                .useLightmap()
                .useOverlay()
                .affectsCrumbling()
                .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                .createRenderSetup();
        return RenderType.create(name, setup);
    }

    private static RenderType solidNoCull(String name, Identifier texture) {
        RenderSetup setup = RenderSetup.builder(
                        stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(
                                ArcaneRenderPipelines.SOLID_NO_CULL_VARIANT, stage)))
                .withTexture("Sampler0", texture)
                .useLightmap()
                .useOverlay()
                .createRenderSetup();
        return RenderType.create(name, setup);
    }

    private static int categoryFor(RenderType type) {
        if (type == TUNNEL_TYPE) {
            return CATEGORY_TUNNEL;
        }
        if (type == SIDE_INNER_TYPE || type == SIDE_OUTER_TYPE) {
            return CATEGORY_SIDE;
        }
        if (type == CAP_INNER_TYPE || type == CAP_OUTER_TYPE) {
            return CATEGORY_CAP;
        }
        return CATEGORY_STARS;
    }

    private static final Quaternionf[] YAW_ROTATIONS = new Quaternionf[4];
    private static final Quaternionf ROT_XP_90 = Axis.XP.rotationDegrees(90.0F);
    private static final Quaternionf ROT_XP_NEG_90 = Axis.XP.rotationDegrees(-90.0F);

    private static final int LAYERS = 16;
    private static final int WALL_HEIGHT = 3;
    private static final float HALF_WIDTH = 0.5F;
    private static final float LOCAL_Z = 0.5F;

    private static final float[] LAYER_BRIGHTNESS = new float[LAYERS];
    private static final float[] LAYER_UV_SCALE = new float[LAYERS];
    private static final float[] LAYER_RGB_R = new float[LAYERS];
    private static final float[] LAYER_RGB_G = new float[LAYERS];
    private static final float[] LAYER_RGB_B = new float[LAYERS];
    private static final float[] LAYER_ROT_COS = new float[LAYERS];
    private static final float[] LAYER_ROT_SIN = new float[LAYERS];

    private static final float[] YAW_COS = new float[4];
    private static final float[] YAW_SIN = new float[4];
    private static final boolean[] YAW_USE_X = new boolean[4];

    static {
        for (int i = 0; i < 4; i++) {
            float yawDeg = i * 90.0F;
            YAW_ROTATIONS[i] = Axis.YP.rotationDegrees(yawDeg);
            float rad = (float) Math.toRadians(yawDeg);
            YAW_COS[i] = (float) Math.cos(rad);
            YAW_SIN[i] = (float) Math.sin(rad);
            YAW_USE_X[i] = (i == 1 || i == 3);
        }

        Random rng = new Random(31100L);
        for (int i = 0; i < LAYERS; i++) {
            float brightness = 1.0F / (16 - i + 1.0F);
            float uvScale = 0.0625F;
            if (i == 0) {
                brightness = 0.1F;
                uvScale = 0.125F;
            }
            if (i == 1) {
                uvScale = 0.5F;
            }
            LAYER_BRIGHTNESS[i] = brightness;
            LAYER_UV_SCALE[i] = uvScale;

            float r = rng.nextFloat() * 0.5F + 0.1F;
            float g = rng.nextFloat() * 0.5F + 0.4F;
            float b = rng.nextFloat() * 0.5F + 0.5F;
            if (i == 0) {
                r = g = b = 1.0F;
            }
            LAYER_RGB_R[i] = r;
            LAYER_RGB_G[i] = g;
            LAYER_RGB_B[i] = b;

            float angleDeg = (i * i * 4321 + i * 9) * 2.0F;
            float rad = (float) Math.toRadians(angleDeg);
            LAYER_ROT_COS[i] = Mth.cos(rad);
            LAYER_ROT_SIN[i] = Mth.sin(rad);
        }
    }

    private static final class CapModelHolder {
        static final TurretObjModel MODEL = load();

        private static TurretObjModel load() {
            try {
                return TurretObjModel.load(CAP_MODEL);
            } catch (Throwable ignored) {
                return null;
            }
        }
    }

    public EldritchObeliskRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<EldritchObeliskTile> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(EldritchObeliskTile blockEntity, ARBlockEntityRenderState<EldritchObeliskTile> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<EldritchObeliskTile> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector,
                MultiBufferSource.Policy.BY_CATEGORY, EldritchObeliskRenderer::categoryFor);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(@NotNull EldritchObeliskTile tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = tile.getLevel();
        if (level == null) return;
        BlockPos pos = tile.getBlockPos();

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) return;

        boolean inRange = player.distanceToSqr(
                pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) < 512.0D;

        float time = player.tickCount + partialTicks;
        float bob = Mth.sin(time / 10.0F) * 0.1F + 0.1F;
        float scroll = (System.currentTimeMillis() % 700000L) / 250000.0F;

        try {
            renderWall(poseStack, buffer, pos, 1.0F + bob, 0, inRange, scroll);
            renderWall(poseStack, buffer, pos, 1.0F + bob, 2, inRange, scroll);
            renderWall(poseStack, buffer, pos, 1.0F + bob, 1, inRange, scroll);
            renderWall(poseStack, buffer, pos, 1.0F + bob, 3, inRange, scroll);
        } catch (Throwable ignored) {
        }

        boolean outer = false;
        try {
            Identifier dimLoc = level.dimension().identifier();
            outer = dimLoc.getPath().contains("outer");
        } catch (Exception ignored) {
        }

        try {
            VertexConsumer sideConsumer = buffer.getBuffer(outer ? SIDE_OUTER_TYPE : SIDE_INNER_TYPE);
            for (int a = 0; a < 4; a++) {
                poseStack.pushPose();
                try {
                    poseStack.translate(0.5F, 1.0F + bob, 0.5F);
                    poseStack.rotate(YAW_ROTATIONS[a]);
                    poseStack.translate(0.0D, 0.0D, -0.505D);
                    quad(poseStack, sideConsumer, packedLight);
                } finally {
                    poseStack.popPose();
                }
            }
        } catch (Throwable ignored) {
        }

        try {
            TurretObjModel cap = CapModelHolder.MODEL;
            if (cap != null) {
                VertexConsumer capConsumer = buffer.getBuffer(outer ? CAP_OUTER_TYPE : CAP_INNER_TYPE);

                poseStack.pushPose();
                try {
                    poseStack.translate(0.5F, 1.0F + bob, 0.5F);
                    poseStack.rotate(ROT_XP_90);
                    cap.renderGroup(poseStack, capConsumer, "Cap", packedLight, packedOverlay,
                            1.0F, 1.0F, 1.0F, 1.0F);
                } finally {
                    poseStack.popPose();
                }

                poseStack.pushPose();
                try {
                    poseStack.translate(0.5F, 4.0F + bob, 0.5F);
                    poseStack.rotate(ROT_XP_NEG_90);
                    cap.renderGroup(poseStack, capConsumer, "Cap", packedLight, packedOverlay,
                            1.0F, 1.0F, 1.0F, 1.0F);
                } finally {
                    poseStack.popPose();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void renderWall(PoseStack poseStack, MultiBufferSource buffer, BlockPos pos,
                                   float y, int yawIndex,
                                   boolean inRange, float scroll) {
        if (!inRange) {
            VertexConsumer consumer = buffer.getBuffer(PARTICLEFIELD32_TYPE);
            poseStack.pushPose();
            try {
                poseStack.translate(0.5F + (float) 0.0, y, 0.5F + (float) 0.0);
                poseStack.rotate(YAW_ROTATIONS[yawIndex]);
                Matrix4f matrix = poseStack.last().pose();
                consumer.addVertex(matrix, -0.5F, 0.0F, 0.5F).setColor(0.5F, 0.5F, 0.5F, 1.0F).setUv(1.0F, 1.0F)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0F, 0.0F, 1.0F);
                consumer.addVertex(matrix, -0.5F, WALL_HEIGHT, 0.5F).setColor(0.5F, 0.5F, 0.5F, 1.0F).setUv(1.0F, 0.0F)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0F, 0.0F, 1.0F);
                consumer.addVertex(matrix, 0.5F, WALL_HEIGHT, 0.5F).setColor(0.5F, 0.5F, 0.5F, 1.0F).setUv(0.0F, 0.0F)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0F, 0.0F, 1.0F);
                consumer.addVertex(matrix, 0.5F, 0.0F, 0.5F).setColor(0.5F, 0.5F, 0.5F, 1.0F).setUv(0.0F, 1.0F)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0F, 0.0F, 1.0F);
            } finally {
                poseStack.popPose();
            }
            return;
        }

        float yawCos = YAW_COS[yawIndex];
        float yawSin = YAW_SIN[yawIndex];
        boolean useX = YAW_USE_X[yawIndex];
        float bx = pos.getX();
        float by = pos.getY();
        float bz = pos.getZ();

        float hw_c = HALF_WIDTH * yawCos;
        float hw_s = HALF_WIDTH * yawSin;
        float lz_s = LOCAL_Z * yawSin;
        float lz_c = LOCAL_Z * yawCos;
        float rxLeft = -hw_c + lz_s;
        float rzLeft = hw_s + lz_c;
        float rxRight = hw_c + lz_s;
        float rzRight = -hw_s + lz_c;

        float leftBase;
        float rightBase;
        if (useX) {
            leftBase = bz + 0.5F + (float) 0.0 + rzLeft;
            rightBase = bz + 0.5F + (float) 0.0 + rzRight;
        } else {
            leftBase = bx + 0.5F + (float) 0.0 + rxLeft;
            rightBase = bx + 0.5F + (float) 0.0 + rxRight;
        }
        float vBaseBottom = by + y;
        float vBaseTop = by + y + WALL_HEIGHT;

        for (int i = 0; i < LAYERS; i++) {
            float brightness = LAYER_BRIGHTNESS[i];
            float uvScale = LAYER_UV_SCALE[i];
            float r = LAYER_RGB_R[i] * brightness;
            float g = LAYER_RGB_G[i] * brightness;
            float b = LAYER_RGB_B[i] * brightness;

            RenderType texType;
            if (i == 0) {
                texType = TUNNEL_TYPE;
            } else {
                texType = PARTICLEFIELD_STARS;
            }
            VertexConsumer consumer = buffer.getBuffer(texType);

            float uLeft = leftBase * uvScale + scroll;
            float uRight = rightBase * uvScale + scroll;
            float vBottom = vBaseBottom * uvScale + scroll;
            float vTop = vBaseTop * uvScale + scroll;

            float cu = (uLeft + uRight) * 0.5F;
            float cv = (vBottom + vTop) * 0.5F;
            float du = (uLeft - uRight) * 0.5F;
            float dv = (vBottom - vTop) * 0.5F;

            float rotCos = LAYER_ROT_COS[i];
            float rotSin = LAYER_ROT_SIN[i];
            float a = du * rotCos;
            float bb = du * rotSin;
            float c = dv * rotCos;
            float d = dv * rotSin;

            float u0 = cu + a - d;
            float v0 = cv + bb + c;
            float u1 = cu + a + d;
            float v1 = cv + bb - c;
            float u2 = cu - a + d;
            float v2 = cv - bb - c;
            float u3 = cu - a - d;
            float v3 = cv - bb + c;

            poseStack.pushPose();
            try {
                poseStack.translate(0.5F + (float) 0.0, y, 0.5F + (float) 0.0);
                poseStack.rotate(YAW_ROTATIONS[yawIndex]);
                poseStack.translate(0.0F, 0.0F, LOCAL_Z);
                Matrix4f matrix = poseStack.last().pose();
                consumer.addVertex(matrix, -HALF_WIDTH, 0.0F, 0.0F)
                        .setColor(r, g, b, 1.0F).setUv(u0, v0)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0)
                        .setNormal(0.0F, 0.0F, 1.0F);
                consumer.addVertex(matrix, -HALF_WIDTH, WALL_HEIGHT, 0.0F)
                        .setColor(r, g, b, 1.0F).setUv(u1, v1)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0)
                        .setNormal(0.0F, 0.0F, 1.0F);
                consumer.addVertex(matrix, HALF_WIDTH, WALL_HEIGHT, 0.0F)
                        .setColor(r, g, b, 1.0F).setUv(u2, v2)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0)
                        .setNormal(0.0F, 0.0F, 1.0F);
                consumer.addVertex(matrix, HALF_WIDTH, 0.0F, 0.0F)
                        .setColor(r, g, b, 1.0F).setUv(u3, v3)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0)
                        .setNormal(0.0F, 0.0F, 1.0F);
            } finally {
                poseStack.popPose();
            }
        }
    }

    private static void quad(PoseStack poseStack, VertexConsumer consumer, int packedLight) {
        Matrix4f matrix = poseStack.last().pose();
        consumer.addVertex(matrix, (float) -0.5, (float) 3.0, 0.0F).setColor(255, 255, 255, 255).setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 0.0F, -1.0F);
        consumer.addVertex(matrix, (float) 0.5, (float) 3.0, 0.0F).setColor(255, 255, 255, 255).setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 0.0F, -1.0F);
        consumer.addVertex(matrix, (float) 0.5, (float) 0.0, 0.0F).setColor(255, 255, 255, 255).setUv(1.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 0.0F, -1.0F);
        consumer.addVertex(matrix, (float) -0.5, (float) 0.0, 0.0F).setColor(255, 255, 255, 255).setUv(0.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 0.0F, -1.0F);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(EldritchObeliskTile blockEntity) {
        // 26.4 frustum-culls block entity renderers with the *renderer* extension box
        // (BlockEntityRenderDispatcher.tryExtractRenderState -> renderer.getRenderBoundingBox).
        // Without this override the culling box is a single block at the base, so the whole
        // five-block column disappears as soon as the player stands close and looks up.
        return blockEntity.getRenderBoundingBox();
    }
}