package arcaneresearch.client.renderers.tile;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.common.tiles.aura.TileNodeEnergized;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class EnergizedNodeRenderer implements BlockEntityRenderer<TileNodeEnergized, ARBlockEntityRenderState<TileNodeEnergized>> {
     
    private static final Identifier RING_TEX = Identifier.fromNamespaceAndPath(
            Arcaneresearch.MODID, "textures/item/lightningringv.png");
    private static final int RING_FRAMES = 16;
    private static final int FULLBRIGHT = 0xF000F0;

    public EnergizedNodeRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<TileNodeEnergized> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TileNodeEnergized blockEntity, ARBlockEntityRenderState<TileNodeEnergized> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TileNodeEnergized> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(TileNodeEnergized tile, float partialTicks, PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        net.minecraft.world.entity.Entity camEntity = Minecraft.getInstance().getCameraEntity();
        LivingEntity viewer = camEntity instanceof LivingEntity ? (LivingEntity) camEntity : null;
        Player player = viewer instanceof Player ? (Player) viewer : null;

        poseStack.pushPose();
        AuraNodeRenderHelper.renderNode(poseStack, buffer, tile.getAuraBase(), tile.getNodeType(),
                tile.getNodeModifier(), tile.getBlockPos(), viewer,
                new Vector3f(0.5F, 0.5F, 0.5F), 1.0F,
                AuraNodeRenderHelper.resolve(player, true), partialTicks);
        
        
        renderRing(poseStack, buffer, tile);
        poseStack.popPose();
    }

    private static void renderRing(PoseStack poseStack, MultiBufferSource buffer,
                                   TileNodeEnergized tile) {
        long nano = System.nanoTime();
        int frame = (int) ((nano / 40000000L + tile.getBlockPos().getX()) % RING_FRAMES);
        if (frame < 0) frame += RING_FRAMES;

        Quaternionf cam = Minecraft.getInstance().gameRenderer.mainCamera().rotation();
        Vector3f right = new Vector3f(1.0F, 0.0F, 0.0F).rotate(cam);
        Vector3f up = new Vector3f(0.0F, 1.0F, 0.0F).rotate(cam);
        Vector3f face = new Vector3f(0.0F, 0.0F, 1.0F).rotate(cam);

        float scale = 0.33F;
        float u0 = (float) frame / RING_FRAMES;
        float u1 = (float) (frame + 1) / RING_FRAMES;
        float[][] corners = {{-scale, -scale}, {-scale, scale}, {scale, scale}, {scale, -scale}};
        float[][] uvs = {{u1, 0.0F}, {u1, 1.0F}, {u0, 1.0F}, {u0, 0.0F}};
        Vector3f center = new Vector3f(0.5F, 0.5F, 0.5F);

        VertexConsumer consumer = buffer.getBuffer(ArcaneRenderTypes.additiveTexturedNoCull(RING_TEX));
        for (int i = 0; i < 4; i++) {
            float px = center.x() + right.x() * corners[i][0] + up.x() * corners[i][1];
            float py = center.y() + right.y() * corners[i][0] + up.y() * corners[i][1];
            float pz = center.z() + right.z() * corners[i][0] + up.z() * corners[i][1];
            consumer.addVertex(poseStack.last().pose(), px, py, pz)
                    .setColor(1.0F, 1.0F, 1.0F, 0.9F)
                    .setUv(uvs[i][0], uvs[i][1])
                    .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                    .setLight(FULLBRIGHT)
                    .setNormal(poseStack.last(), face.x(), face.y(), face.z())
                    ;
        }
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }
}
