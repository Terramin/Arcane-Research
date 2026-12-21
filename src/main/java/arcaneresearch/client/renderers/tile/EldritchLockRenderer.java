package arcaneresearch.client.renderers.tile;

import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.common.tiles.aura.EldritchLockTile;
import arcaneresearch.init.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

import java.util.Random;

@OnlyIn(Dist.CLIENT)
public class EldritchLockRenderer implements BlockEntityRenderer<EldritchLockTile> {
    private static final ResourceLocation CUBE_TEX =
            ResourceLocation.fromNamespaceAndPath("arcaneresearch", "textures/models/eldritch_cube.png");
    private static final ResourceLocation TUNNEL =
            ResourceLocation.fromNamespaceAndPath("arcaneresearch", "textures/misc/tunnel.png");
    private static final ResourceLocation PARTICLEFIELD =
            ResourceLocation.fromNamespaceAndPath("arcaneresearch", "textures/misc/particlefield.png");
    private static final ResourceLocation PARTICLEFIELD32 =
            ResourceLocation.fromNamespaceAndPath("arcaneresearch", "textures/misc/particlefield32.png");

    private static final RenderType CUBE_TYPE = RenderType.entityCutoutNoCull(CUBE_TEX);
    private static final RenderType TUNNEL_TYPE = RenderType.entityTranslucent(TUNNEL);
    private static final RenderType PARTICLEFIELD_ADDITIVE = ArcaneRenderTypes.additiveTexturedNoCull(PARTICLEFIELD);
    private static final RenderType PARTICLEFIELD_TRANSLUCENT = RenderType.entityTranslucent(PARTICLEFIELD);
    private static final RenderType PARTICLEFIELD32_TYPE = RenderType.entityTranslucent(PARTICLEFIELD32);

    private static final int LAYERS = 16;
    private static final float[] LAYER_BRIGHTNESS = new float[LAYERS];
    private static final float[] LAYER_UV_SCALE = new float[LAYERS];
    private static final float[] LAYER_RGB_R = new float[LAYERS];
    private static final float[] LAYER_RGB_G = new float[LAYERS];
    private static final float[] LAYER_RGB_B = new float[LAYERS];
    private static final float[] LAYER_ROT_COS = new float[LAYERS];
    private static final float[] LAYER_ROT_SIN = new float[LAYERS];

    static {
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

    private final ItemRenderer itemRenderer;

    public EldritchLockRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(@NotNull EldritchLockTile te, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || te.getLevel() == null) return;

        double distSq = mc.player.distanceToSqr(te.getBlockPos().getX() + 0.5D, te.getBlockPos().getY() + 0.5D, te.getBlockPos().getZ() + 0.5D);
        boolean inrange = distSq < 512.0D;

        float count = te.getLevel().getGameTime() + partialTicks;
        Direction dir = Direction.from3DDataValue(te.getFacing() & 7);
        if (dir.getAxis().isVertical()) dir = Direction.NORTH;

        // Rotating cube arms (faithful to TC TileEldritchLockRenderer)
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        VertexConsumer cubeVc = buffer.getBuffer(CUBE_TYPE);
        for (int u = 0; u < 4; u++) {
            poseStack.pushPose();
            rotateAroundDir(poseStack, dir, 90.0F * u);
            int limit = 5 - (te.count + u * 5) / 20;
            for (int a = 1; a < limit; a++) {
                poseStack.pushPose();
                poseStack.translate(0.0D, 0.25F + 0.5F * a, 0.0D);
                float w = Mth.sin((count + (a * 10) + (u * 20)) / 20.0F) * 0.1F;
                if (a == 1 || a == 4) w = w / 2.0F + 0.2F;
                poseStack.scale(0.5F + w, 0.5F, 0.5F + w);
                renderCube(poseStack, cubeVc, packedLight);
                poseStack.popPose();
            }
            poseStack.popPose();
        }
        poseStack.popPose();

        // Floating key item when activated
        if (te.count >= 0) {
            poseStack.pushPose();
            poseStack.translate(0.5F + dir.getStepX() * 0.525F, 0.285F, 0.5F + dir.getStepZ() * 0.525F);
            switch (dir) {
                case EAST -> poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
                case WEST -> poseStack.mulPose(Axis.YP.rotationDegrees(270.0F));
                case NORTH -> poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
                default -> { }
            }
            ItemStack key = new ItemStack(ModItems.RUNED_TABLET.get());
            itemRenderer.renderStatic(key, ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY, poseStack, buffer, te.getLevel(), 0);
            poseStack.popPose();
        }

        // Portal field on facing side (faithful TC 1.7.10 16-layer tunnel/particlefield effect)
        renderPortalField(poseStack, buffer, dir, inrange);
    }

    private static void rotateAroundDir(PoseStack poseStack, Direction dir, float degrees) {
        if (dir.getStepX() != 0) poseStack.mulPose(Axis.XP.rotationDegrees(degrees * dir.getStepX()));
        else if (dir.getStepY() != 0) poseStack.mulPose(Axis.YP.rotationDegrees(degrees * dir.getStepY()));
        else poseStack.mulPose(Axis.ZP.rotationDegrees(degrees * dir.getStepZ()));
    }

    private static void renderCube(PoseStack poseStack, VertexConsumer vc, int light) {
        Matrix4f m = poseStack.last().pose();
        float s = 0.5F; // TC ModelCube box: -8..8 in 1/16 units = 1.0 block
        // Standard MC 64x64 box UV (16x16x16, texOff 0,0), mirror=true flips U.
        // south +Z: (48,16)-(64,32)
        quad(m, vc, -s, -s, s, s, -s, s, s, s, s, -s, s, s, 0, 0, 1, light, 48, 16, 64, 32, true);
        // north -Z: (16,16)-(32,32)
        quad(m, vc, s, -s, -s, -s, -s, -s, -s, s, -s, s, s, -s, 0, 0, -1, light, 16, 16, 32, 32, true);
        // west -X: (0,16)-(16,32)
        quad(m, vc, -s, -s, -s, -s, -s, s, -s, s, s, -s, s, -s, -1, 0, 0, light, 0, 16, 16, 32, true);
        // east +X: (32,16)-(48,32)
        quad(m, vc, s, -s, s, s, -s, -s, s, s, -s, s, s, s, 1, 0, 0, light, 32, 16, 48, 32, true);
        // top +Y: (16,0)-(32,16)
        quad(m, vc, -s, s, s, s, s, s, s, s, -s, -s, s, -s, 0, 1, 0, light, 16, 0, 32, 16, true);
        // bottom -Y: (32,0)-(48,16)
        quad(m, vc, -s, -s, -s, s, -s, -s, s, -s, s, -s, -s, s, 0, -1, 0, light, 32, 0, 48, 16, true);
    }

    private static void quad(Matrix4f m, VertexConsumer vc,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             float x4, float y4, float z4,
                             float nx, float ny, float nz, int light,
                             int u0px, int v0px, int u1px, int v1px, boolean mirror) {
        float u0 = u0px / 64.0F;
        float v0 = v0px / 64.0F;
        float u1 = u1px / 64.0F;
        float v1 = v1px / 64.0F;
        if (mirror) {
            float t = u0; u0 = u1; u1 = t;
        }
        // vertex order: bottom-left, bottom-right, top-right, top-left in texture space
        vc.vertex(m, x1, y1, z1).color(255,255,255,255).uv(u0, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nx,ny,nz).endVertex();
        vc.vertex(m, x2, y2, z2).color(255,255,255,255).uv(u1, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nx,ny,nz).endVertex();
        vc.vertex(m, x3, y3, z3).color(255,255,255,255).uv(u1, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nx,ny,nz).endVertex();
        vc.vertex(m, x4, y4, z4).color(255,255,255,255).uv(u0, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nx,ny,nz).endVertex();
    }

    private void renderPortalField(PoseStack poseStack, MultiBufferSource buffer, Direction dir, boolean inrange) {
        // Faithful TC lock portal field: a 5x5 plane through the block center on the lock axis.
        // TC draws N/S as a Z-plane and W/E as an X-plane, both at block-center (x/z + 0.5).
        final float minA = -2.0F;
        final float maxA = 3.0F;
        final float minY = -2.0F;
        final float maxY = 3.0F;
        final float offset = 0.501F;

        poseStack.pushPose();

        VertexConsumer vc = buffer.getBuffer(RenderType.endPortal());
        Matrix4f m = poseStack.last().pose();
        if (dir.getAxis() == Direction.Axis.X) {
            // EAST/WEST: plane at fixed X, spans Z (horizontal) and Y (vertical)
            vc.vertex(m, offset, minY, minA).endVertex();
            vc.vertex(m, offset, minY, maxA).endVertex();
            vc.vertex(m, offset, maxY, maxA).endVertex();
            vc.vertex(m, offset, maxY, minA).endVertex();
            // back face
            vc.vertex(m, offset, maxY, minA).endVertex();
            vc.vertex(m, offset, maxY, maxA).endVertex();
            vc.vertex(m, offset, minY, maxA).endVertex();
            vc.vertex(m, offset, minY, minA).endVertex();
        } else {
            // NORTH/SOUTH: plane at fixed Z, spans X (horizontal) and Y (vertical)
            vc.vertex(m, minA, minY, offset).endVertex();
            vc.vertex(m, maxA, minY, offset).endVertex();
            vc.vertex(m, maxA, maxY, offset).endVertex();
            vc.vertex(m, minA, maxY, offset).endVertex();
            // back face
            vc.vertex(m, minA, maxY, offset).endVertex();
            vc.vertex(m, maxA, maxY, offset).endVertex();
            vc.vertex(m, maxA, minY, offset).endVertex();
            vc.vertex(m, minA, minY, offset).endVertex();
        }

        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull EldritchLockTile tile) {
        return true;
    }
}
