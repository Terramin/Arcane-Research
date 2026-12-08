package arcaneresearch.client.renderers.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import arcaneresearch.common.tiles.aura.EldritchPortalTile;

@OnlyIn(Dist.CLIENT)
public class EldritchPortalRenderer implements BlockEntityRenderer<EldritchPortalTile> {
    private static final ResourceLocation PORTAL_TEX =
            ResourceLocation.fromNamespaceAndPath("arcaneresearch", "textures/misc/eldritch_portal.png");

    public EldritchPortalRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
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
        // TC 1.7.10: camera-facing billboard, but X/Z scaled by scale and Y by scaley (world-upright).
        Vector3f left = Minecraft.getInstance().gameRenderer.getMainCamera().getLeftVector();
        Vector3f up = Minecraft.getInstance().gameRenderer.getMainCamera().getUpVector();
        Vector3f right = new Vector3f(-left.x(), -left.y(), -left.z());
        // TC 1.7.10 TileEldritchPortalRenderer uses v1=-right-up, v2=-right+up,
        // v3=+right+up, v4=+right-up with u following the up vector and v the
        // right vector. That 90-degree UV swap is what makes the portal texture
        // lie horizontally; mapping u to right/v to up renders it vertically.
        Vector3f[] corners = {
                new Vector3f(right).mul(-1.0F).add(new Vector3f(up).mul(-1.0F)), // bottom-left  (v1)
                new Vector3f(right).mul(-1.0F).add(new Vector3f(up).mul(1.0F)),  // top-left     (v2)
                new Vector3f(right).mul(1.0F).add(new Vector3f(up).mul(1.0F)),   // top-right    (v3)
                new Vector3f(right).mul(1.0F).add(new Vector3f(up).mul(-1.0F)),  // bottom-right (v4)
        };
        float[] us = {u0, u1, u1, u0};
        float[] vs = {1.0F, 1.0F, 0.0F, 0.0F};
        com.mojang.blaze3d.vertex.VertexConsumer builder =
                buffer.getBuffer(RenderType.entityTranslucent(PORTAL_TEX));
        for (int i = 0; i < 4; i++) {
            Vector3f corner = corners[i];
            builder.vertex(poseStack.last().pose(), corner.x() * scale, corner.y() * scaley, corner.z() * scale)
                    .color(1.0F, 0.0F, 1.0F, 1.0F)
                    .uv(us[i], vs[i])
                    .overlayCoords(packedOverlay)
                    .uv2(0xF000F0)
                    .normal(poseStack.last().normal(), 0.0F, 1.0F, 0.0F)
                    .endVertex();
        }
        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull EldritchPortalTile tile) {
        return true;
    }
}
