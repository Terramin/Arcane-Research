package arcaneresearch.client.renderers.tile;
import arcaneresearch.client.renderers.compat.ARItemRenderHelper;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import arcaneresearch.client.renderers.TCRenderTypes;
import arcaneresearch.init.ModItems;


 



public final class RiftMonitorMeter {
    private static ItemStack thaumometer;

    private RiftMonitorMeter() {
    }

     
    public static final float X = 0.5f;
    public static final float Y = 0.875f;
    public static final float Z = 0.5f;
    public static final float SCALE = 0.25f;

    private static ItemStack thaumometer() {
        if (thaumometer == null) {
            thaumometer = new ItemStack(ModItems.THAUMOMETER.get());
        }
        return thaumometer;
    }

     
    public static void renderAtRest(PoseStack poseStack, MultiBufferSource buffer,
                                    int packedLight, int packedOverlay, Level level) {
        poseStack.pushPose();
        poseStack.translate(X, Y, Z);
        poseStack.scale(SCALE, SCALE, SCALE);
        render(poseStack, buffer, packedLight, packedOverlay, level);
        poseStack.popPose();
    }

     





    public static void render(PoseStack poseStack, MultiBufferSource buffer,
                              int packedLight, int packedOverlay, Level level) {
        poseStack.translate(0.5, 0.5, 0.5);
        ARItemRenderHelper.submitItem(buffer, poseStack, thaumometer(), ItemDisplayContext.NONE,
                packedLight, packedOverlay, level, 0);
    }

     
    public static void renderAtRestNoDepth(PoseStack poseStack, MultiBufferSource buffer,
                                           int packedLight, int packedOverlay, Level level) {
        poseStack.pushPose();
        poseStack.translate(X, Y, Z);
        poseStack.scale(SCALE, SCALE, SCALE);
        renderNoDepth(poseStack, buffer, packedLight, packedOverlay, level);
        poseStack.popPose();
    }

     




    public static void renderNoDepth(PoseStack poseStack, MultiBufferSource buffer,
                                     int packedLight, int packedOverlay, Level level) {
        render(poseStack, buffer, packedLight, packedOverlay, level);
    }
}
