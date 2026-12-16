package arcaneresearch.client.renderers.entity.golem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import arcaneresearch.api.golems.IGolemAPI;
public final class GolemRenderHooks {
    private GolemRenderHooks() {
    }
    public static void rotateDeg(PoseStack poseStack, float deg, float ax, float ay, float az) {
        if (deg == 0.0f) {
            return;
        }
        if (ax == 1.0f && ay == 0.0f && az == 0.0f) {
            poseStack.rotate(Axis.XP.rotationDegrees(deg));
        } else if (ax == -1.0f && ay == 0.0f && az == 0.0f) {
            poseStack.rotate(Axis.XN.rotationDegrees(deg));
        } else if (ax == 0.0f && ay == 1.0f && az == 0.0f) {
            poseStack.rotate(Axis.YP.rotationDegrees(deg));
        } else if (ax == 0.0f && ay == -1.0f && az == 0.0f) {
            poseStack.rotate(Axis.YN.rotationDegrees(deg));
        } else if (ax == 0.0f && ay == 0.0f && az == 1.0f) {
            poseStack.rotate(Axis.ZP.rotationDegrees(deg));
        } else if (ax == 0.0f && ay == 0.0f && az == -1.0f) {
            poseStack.rotate(Axis.ZN.rotationDegrees(deg));
        } else {
            Vector3f axis = new Vector3f(ax, ay, az);
            axis.normalize();
            poseStack.rotate(new Quaternionf().setAngleAxis(
                    (float) Math.toRadians(deg), axis.x, axis.y, axis.z));
        }
    }
    public static VertexConsumer cutout(MultiBufferSource buffer, Identifier tex) {
        return buffer.getBuffer(RenderTypes.entityCutout(tex));
    }
    public static void renderHeldItem(IGolemAPI golem, PoseStack poseStack, MultiBufferSource buffer,
                                      int packedLight, int packedOverlay, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        boolean block = stack.getItem() instanceof BlockItem;
        rotateDeg(poseStack, 90.0f, -1.0f, 0.0f, 0.0f);
        poseStack.scale(0.375f, 0.375f, 0.375f);
        poseStack.translate(0.0f, 0.25f, -1.5f);
        if (!block) {
            poseStack.translate(0.0f, -0.6f, 0.0f);
        }
        submitItem(stack, poseStack, buffer,
                packedLight, packedOverlay, golem.getGolemWorld());
        poseStack.popPose();
    }
    public static void renderCarried(IGolemAPI golem, PoseStack poseStack, MultiBufferSource buffer,
                                     int packedLight, int packedOverlay, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        boolean block = stack.getItem() instanceof BlockItem;
        poseStack.scale(0.375f, 0.375f, 0.375f);
        poseStack.translate(0.0f, 0.33f, 0.825f);
        if (!block) {
            poseStack.translate(0.0f, 0.0f, -0.25f);
        }
        submitItem(stack, poseStack, buffer,
                packedLight, packedOverlay, golem.getGolemWorld());
        poseStack.popPose();
    }
    private static void submitItem(ItemStack stack, PoseStack poseStack, MultiBufferSource buffer,
                                   int packedLight, int packedOverlay, net.minecraft.world.level.Level level) {
        if (!(buffer instanceof MultiBufferSource.BufferSource source)) {
            return;
        }
        net.minecraft.client.renderer.item.ItemStackRenderState itemState = new net.minecraft.client.renderer.item.ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(itemState, stack, ItemDisplayContext.HEAD, level, null, 0);
        itemState.submit(poseStack, source.collector(), packedLight, packedOverlay, 0);
    }}
