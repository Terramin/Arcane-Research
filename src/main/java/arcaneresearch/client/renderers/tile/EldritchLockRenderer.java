package arcaneresearch.client.renderers.tile;
import arcaneresearch.client.renderers.compat.ARItemRenderHelper;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.common.tiles.aura.EldritchLockTile;
import arcaneresearch.init.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

import java.util.Random;

public class EldritchLockRenderer implements BlockEntityRenderer<EldritchLockTile, ARBlockEntityRenderState<EldritchLockTile>> {
    private static final Identifier CUBE_TEX =
            Identifier.fromNamespaceAndPath("arcaneresearch", "textures/models/eldritch_cube.png");
    private static final Identifier TUNNEL =
            Identifier.fromNamespaceAndPath("arcaneresearch", "textures/misc/tunnel.png");
    private static final Identifier PARTICLEFIELD =
            Identifier.fromNamespaceAndPath("arcaneresearch", "textures/misc/particlefield.png");
    private static final Identifier PARTICLEFIELD32 =
            Identifier.fromNamespaceAndPath("arcaneresearch", "textures/misc/particlefield32.png");

    private static final RenderType CUBE_TYPE = RenderTypes.entityCutout(CUBE_TEX);
    private static final RenderType TUNNEL_TYPE = RenderTypes.entityTranslucent(TUNNEL);
    private static final RenderType PARTICLEFIELD_ADDITIVE = ArcaneRenderTypes.additiveTexturedNoCull(PARTICLEFIELD);
    private static final RenderType PARTICLEFIELD_TRANSLUCENT = RenderTypes.entityTranslucent(PARTICLEFIELD);
    private static final RenderType PARTICLEFIELD32_TYPE = RenderTypes.entityTranslucent(PARTICLEFIELD32);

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

    public EldritchLockRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<EldritchLockTile> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(EldritchLockTile blockEntity, ARBlockEntityRenderState<EldritchLockTile> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<EldritchLockTile> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(@NotNull EldritchLockTile te, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || te.getLevel() == null) return;

        double distSq = mc.player.distanceToSqr(te.getBlockPos().getX() + 0.5D, te.getBlockPos().getY() + 0.5D, te.getBlockPos().getZ() + 0.5D);
        boolean inrange = distSq < 512.0D;

        float count = te.getLevel().getGameTime() + partialTicks;
        Direction dir = Direction.from3DDataValue(te.getFacing() & 7);
        if (dir.getAxis().isVertical()) dir = Direction.NORTH;

        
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

        
        if (te.count >= 0) {
            poseStack.pushPose();
            poseStack.translate(0.5F + dir.getStepX() * 0.525F, 0.285F, 0.5F + dir.getStepZ() * 0.525F);
            switch (dir) {
                case EAST -> poseStack.rotate(Axis.YP.rotationDegrees(90.0F));
                case WEST -> poseStack.rotate(Axis.YP.rotationDegrees(270.0F));
                case NORTH -> poseStack.rotate(Axis.YP.rotationDegrees(180.0F));
                default -> { }
            }
            ItemStack key = new ItemStack(ModItems.RUNED_TABLET.get());
            ARItemRenderHelper.submitItem(buffer, poseStack, key, ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY, te.getLevel(), 0);
            poseStack.popPose();
        }

        
        renderPortalField(poseStack, buffer, dir, inrange);
    }

    private static void rotateAroundDir(PoseStack poseStack, Direction dir, float degrees) {
        if (dir.getStepX() != 0) poseStack.rotate(Axis.XP.rotationDegrees(degrees * dir.getStepX()));
        else if (dir.getStepY() != 0) poseStack.rotate(Axis.YP.rotationDegrees(degrees * dir.getStepY()));
        else poseStack.rotate(Axis.ZP.rotationDegrees(degrees * dir.getStepZ()));
    }

    private static void renderCube(PoseStack poseStack, VertexConsumer vc, int light) {
        Matrix4f m = poseStack.last().pose();
        float s = 0.5F; 
        
        
        quad(m, vc, -s, -s, s, s, -s, s, s, s, s, -s, s, s, 0, 0, 1, light, 48, 16, 64, 32, true);
        
        quad(m, vc, s, -s, -s, -s, -s, -s, -s, s, -s, s, s, -s, 0, 0, -1, light, 16, 16, 32, 32, true);
        
        quad(m, vc, -s, -s, -s, -s, -s, s, -s, s, s, -s, s, -s, -1, 0, 0, light, 0, 16, 16, 32, true);
        
        quad(m, vc, s, -s, s, s, -s, -s, s, s, -s, s, s, s, 1, 0, 0, light, 32, 16, 48, 32, true);
        
        quad(m, vc, -s, s, s, s, s, s, s, s, -s, -s, s, -s, 0, 1, 0, light, 16, 0, 32, 16, true);
        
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
        
        vc.addVertex(m, x1, y1, z1).setColor(255,255,255,255).setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx,ny,nz);
        vc.addVertex(m, x2, y2, z2).setColor(255,255,255,255).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx,ny,nz);
        vc.addVertex(m, x3, y3, z3).setColor(255,255,255,255).setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx,ny,nz);
        vc.addVertex(m, x4, y4, z4).setColor(255,255,255,255).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx,ny,nz);
    }

    private void renderPortalField(PoseStack poseStack, MultiBufferSource buffer, Direction dir, boolean inrange) {
        
        
        final float minA = -2.0F;
        final float maxA = 3.0F;
        final float minY = -2.0F;
        final float maxY = 3.0F;
        final float offset = 0.501F;

        poseStack.pushPose();

        VertexConsumer vc = buffer.getBuffer(RenderTypes.endPortal());
        Matrix4f m = poseStack.last().pose();
        if (dir.getAxis() == Direction.Axis.X) {
            
            vc.addVertex(m, offset, minY, minA);
            vc.addVertex(m, offset, minY, maxA);
            vc.addVertex(m, offset, maxY, maxA);
            vc.addVertex(m, offset, maxY, minA);
            
            vc.addVertex(m, offset, maxY, minA);
            vc.addVertex(m, offset, maxY, maxA);
            vc.addVertex(m, offset, minY, maxA);
            vc.addVertex(m, offset, minY, minA);
        } else {
            
            vc.addVertex(m, minA, minY, offset);
            vc.addVertex(m, maxA, minY, offset);
            vc.addVertex(m, maxA, maxY, offset);
            vc.addVertex(m, minA, maxY, offset);
            
            vc.addVertex(m, minA, maxY, offset);
            vc.addVertex(m, maxA, maxY, offset);
            vc.addVertex(m, maxA, minY, offset);
            vc.addVertex(m, minA, minY, offset);
        }

        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }
}
