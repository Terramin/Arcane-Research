package arcaneresearch.client.renderers.item;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import arcaneresearch.Arcaneresearch;
public class EldritchPortalItemRenderer implements net.minecraft.client.renderer.special.SpecialModelRenderer<ItemSpecialArg> {
    private static final Identifier PORTAL_TEX =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/eldritch_portal.png");
    private static final int FRAMES = 16;
    private static final int FULLBRIGHT = 0xF000F0;
    public EldritchPortalItemRenderer() {
    }
    
        @Override
    public void submit(@org.jetbrains.annotations.Nullable ItemSpecialArg argument, PoseStack poseStack,
                       net.minecraft.client.renderer.SubmitNodeCollector submitNodeCollector,
                       int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        ItemStack stack = argument == null ? ItemStack.EMPTY : argument.stack();
        ItemDisplayContext context = argument == null ? ItemDisplayContext.NONE : argument.context();
        this.renderByItem(stack, context, poseStack, buffer,
                lightCoords, overlayCoords);
        buffer.endBatch();
    }

    @Override
    public void getExtents(java.util.function.Consumer<org.joml.Vector3fc> output) {
    }

    @Override
    public ItemSpecialArg extractArgument(ItemStack stack) {
        return new ItemSpecialArg(stack, ItemDisplayContext.NONE);
    }
public void renderByItem(ItemStack stack, ItemDisplayContext transform, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        float ctxScale = 1.0F;
        if (transform == ItemDisplayContext.GUI || transform == ItemDisplayContext.FIXED) {
            ctxScale = 0.9F;
        } else if (transform == ItemDisplayContext.GROUND) {
            ctxScale = 0.7F;
        }
        long time = System.nanoTime() / 50_000_000L;
        int frame = (int) (time % FRAMES);
        float u0 = frame / (float) FRAMES;
        float u1 = u0 + 1.0F / FRAMES;
        Vector3f right = new Vector3f(1.0F, 0.0F, 0.0F);
        Vector3f up = new Vector3f(0.0F, 1.0F, 0.0F);
        Vector3f face = new Vector3f(0.0F, 0.0F, 1.0F);
        try {
            org.joml.Matrix4f inv = new org.joml.Matrix4f(poseStack.last().pose());
            inv.invert();
            if (transform != ItemDisplayContext.GUI) {
                inv.rotate(Minecraft.getInstance().gameRenderer.mainCamera().rotation());
            }
            inv.transformDirection(right);
            inv.transformDirection(up);
            inv.transformDirection(face);
            right.normalize();
            up.normalize();
            face.normalize();
        } catch (Exception ignored) {
            right.set(1.0F, 0.0F, 0.0F);
            up.set(0.0F, 1.0F, 0.0F);
            face.set(0.0F, 0.0F, 1.0F);
        }
        Vector3f center = new Vector3f(0.0F, 0.0F, 0.0F);
        float scale = 0.5F * ctxScale;
        // Same as the block entity: cardinal lighting instead of the PER_FACE variant that
        // darkens back faces, and no depth write (TC 1.7.10 disabled the depth mask).
        emitQuad(poseStack, buffer.getBuffer(
                        arcaneresearch.client.renderers.ArcaneRenderTypes.translucentPortal(PORTAL_TEX)),
                center, right, up, face, scale, scale,
                1.0F, 0.0F, 1.0F, 1.0F, u0, u1, packedOverlay);
        float core = 0.18F * ctxScale;
        emitQuad(poseStack,
                buffer.getBuffer(
                        arcaneresearch.client.renderers.ArcaneRenderTypes.additiveTexturedNoCull(PORTAL_TEX)),
                center, right, up, face, core, core,
                1.0F, 0.6F, 1.0F, 0.65F, u0, u1, packedOverlay);
        poseStack.popPose();
    }
    private static void emitQuad(PoseStack poseStack, VertexConsumer builder, Vector3f center,
                                 Vector3f right, Vector3f up, Vector3f face,
                                 float halfX, float halfY,
                                 float r, float g, float b, float a,
                                 float u0, float u1, int packedOverlay) {
        
        
        float[][] corners = {{-halfX, -halfY}, {-halfX, halfY}, {halfX, halfY}, {halfX, -halfY}};
        float[][] uvs = {{u0, 1.0F}, {u1, 1.0F}, {u1, 0.0F}, {u0, 0.0F}};
        for (int i = 0; i < 4; i++) {
            float px = center.x() + right.x() * corners[i][0] + up.x() * corners[i][1];
            float py = center.y() + right.y() * corners[i][0] + up.y() * corners[i][1];
            float pz = center.z() + right.z() * corners[i][0] + up.z() * corners[i][1];
            builder.addVertex(poseStack.last().pose(), px, py, pz)
                    .setColor(r, g, b, a)
                    .setUv(uvs[i][0], uvs[i][1])
                    .setOverlay(packedOverlay)
                    .setLight(FULLBRIGHT)
                    .setNormal(poseStack.last(), face.x(), face.y(), face.z())
                    ;
        }
    }
}
