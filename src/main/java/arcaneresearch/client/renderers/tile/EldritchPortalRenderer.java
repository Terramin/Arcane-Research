package arcaneresearch.client.renderers.tile;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.common.tiles.aura.EldritchPortalTile;

public class EldritchPortalRenderer implements BlockEntityRenderer<EldritchPortalTile, ARBlockEntityRenderState<EldritchPortalTile>> {
    private static final Identifier PORTAL_TEX =
            Identifier.fromNamespaceAndPath("arcaneresearch", "textures/misc/eldritch_portal.png");

    public EldritchPortalRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<EldritchPortalTile> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(EldritchPortalTile blockEntity, ARBlockEntityRenderState<EldritchPortalTile> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<EldritchPortalTile> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(EldritchPortalTile tile, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        float open = tile.opencount + partialTicks;
        float c = Math.min(30.0F, open);
        float e = Math.min(5.0F, open);
        float scale = e / 5.0F;
        float scaley = c / 30.0F;
        long time = System.nanoTime() / 50_000_000L;
        int frame = (int) (time % 16);
        float u0 = frame / 16.0F;
        float u1 = u0 + 0.0625F;
        
        Vector3f left = new Vector3f(Minecraft.getInstance().gameRenderer.mainCamera().leftVector());
        Vector3f up = new Vector3f(Minecraft.getInstance().gameRenderer.mainCamera().upVector());
        Vector3f right = new Vector3f(-left.x(), -left.y(), -left.z());
        
        
        
        
        Vector3f[] corners = {
                new Vector3f(right).mul(-1.0F).add(new Vector3f(up).mul(-1.0F)), 
                new Vector3f(right).mul(-1.0F).add(new Vector3f(up).mul(1.0F)),  
                new Vector3f(right).mul(1.0F).add(new Vector3f(up).mul(1.0F)),   
                new Vector3f(right).mul(1.0F).add(new Vector3f(up).mul(-1.0F)),  
        };
        float[] us = {u0, u1, u1, u0};
        float[] vs = {1.0F, 1.0F, 0.0F, 0.0F};
        // 26.4's RenderTypes.entityTranslucent uses the PER_FACE lighting variant, which flips
        // the light for back faces. This quad is wound clockwise (back-facing from the camera),
        // so it took the -light branch: max(0, -0.808) on both lights leaves only the 0.4
        // ambient term, i.e. it rendered at 40% brightness. 1.20.1's entity_translucent shader
        // used minecraft_mix_light with the plain vertex normal and no face flip.
        // translucentPortal keeps that cardinal lighting (Lighting.DEFAULT) and, like TC
        // 1.7.10's glDepthMask(false), does not write depth.
        com.mojang.blaze3d.vertex.VertexConsumer builder =
                buffer.getBuffer(ArcaneRenderTypes.translucentPortal(PORTAL_TEX));
        for (int i = 0; i < 4; i++) {
            Vector3f corner = corners[i];
            builder.addVertex(poseStack.last().pose(), corner.x() * scale, corner.y() * scaley, corner.z() * scale)
                    .setColor(1.0F, 0.0F, 1.0F, 1.0F)
                    .setUv(us[i], vs[i])
                    .setOverlay(packedOverlay)
                    .setLight(0xF000F0)
                    .setNormal(poseStack.last(), 0.0F, 1.0F, 0.0F)
                    ;
        }
        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }
}
