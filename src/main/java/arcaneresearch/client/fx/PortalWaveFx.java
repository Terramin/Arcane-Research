package arcaneresearch.client.fx;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.portals.IPortalShape;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

 





@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class PortalWaveFx {

    private static final RenderType WAVE_TYPE = RenderTypes.debugQuads();

    private PortalWaveFx() {
    }

    @SubscribeEvent
    public static void onSubmitCustomGeometry(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        float partialTicks = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 camPos = mc.gameRenderer.mainCamera().position();
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof IPortalShape shape) {
                drawWave(entity, shape, partialTicks, camPos,
                        event.getPoseStack(), event.getSubmitNodeCollector());
            }
        }
    }

    private static void drawWave(Entity entity, IPortalShape shape, float partialTicks, Vec3 camPos,
                                 PoseStack poseStack, SubmitNodeCollector collector) {
        double[] contour = shape.getContourBounds(partialTicks);
        double baseY = Mth.lerp(partialTicks, entity.yo, entity.getY());
        double halfWidth = contour[2] - 1.0 / 16.0;
        double y0 = contour[1] - baseY;
        double y1 = contour[0] - baseY;
        if (y1 - y0 < 0.05D) {
            return;
        }
        float yaw = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot());
        Vec3 pos = shape.getPortalPlanePos(partialTicks);

        PoseStack pose = new PoseStack();
        pose.translate(
                (float) (pos.x - camPos.x),
                (float) (pos.y - camPos.y),
                (float) (pos.z - camPos.z));
        pose.rotate(Axis.YP.rotationDegrees(180.0F - yaw));

        float x0 = (float) -halfWidth;
        float x1 = (float) halfWidth;
        float fy0 = (float) y0;
        float fy1 = (float) y1;
        float time = (Util.getMillis() % 1000000L) / 1000.0F;
        collector.submitCustomGeometry(pose, WAVE_TYPE, (basePose, buffer) -> {
            float wave = 0.5F + 0.5F * Mth.sin(time * 2.0F + fy0);
            int color = ARGB.colorFromFloat(0.35F, 0.6F + 0.3F * wave, 0.2F, 1.0F);
            buffer.addVertex(basePose.pose(), x0, fy0, 0.0F).setColor(color);
            buffer.addVertex(basePose.pose(), x1, fy0, 0.0F).setColor(color);
            buffer.addVertex(basePose.pose(), x1, fy1, 0.0F).setColor(color);
            buffer.addVertex(basePose.pose(), x0, fy1, 0.0F).setColor(color);
        });
    }
}
