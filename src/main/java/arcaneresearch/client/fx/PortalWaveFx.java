package arcaneresearch.client.fx;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.portals.IPortalShape;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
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

    private PortalWaveFx() {
    }

    @SubscribeEvent
    public static void onSubmitCustomGeometry(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.gameRenderer.useImprovedTransparency()) {
            return;
        }
        float partialTicks = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 camPos = mc.gameRenderer.mainCamera().position();
        FxWaveShaders.setPortalTime((Util.getMillis() % 1000000L) / 1000.0F);
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof IPortalShape shape) {
                drawWave(entity, shape, partialTicks, camPos, event.getSubmitNodeCollector());
            }
        }
    }

    private static void drawWave(Entity entity, IPortalShape shape, float partialTicks, Vec3 camPos,
                                 SubmitNodeCollector collector) {
        double[] contour = shape.getContourBounds(partialTicks);
        double baseY = Mth.lerp(partialTicks, entity.yo, entity.getY());
        double halfWidth = contour[2] - 1.0 / 16.0;
        double y0 = contour[1] - baseY;
        double y1 = contour[0] - baseY;
        if (y1 - y0 < 0.05D) {
            return;
        }
        double centerY = (y0 + y1) * 0.5;
        float yaw = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot());
        Vec3 pos = shape.getPortalPlanePos(partialTicks);

        PoseStack pose = new PoseStack();
        pose.translate(
                (float) (pos.x - camPos.x),
                (float) (pos.y - camPos.y),
                (float) (pos.z - camPos.z));
        Vec3 normal = shape.getFacingNormal(partialTicks);
        double along = camPos.subtract(pos).dot(normal);
        double absAlong = Math.abs(along);
        if (absAlong < 0.1D) {
            double push = (0.1D - absAlong) * (along >= 0.0D ? 1.0D : -1.0D);
            pose.translate((float) (normal.x * push), (float) (normal.y * push), (float) (normal.z * push));
        }
        pose.rotate(Axis.YP.rotationDegrees(180.0F - yaw));

        float x0 = (float) -halfWidth;
        float x1 = (float) halfWidth;
        float fy0 = (float) y0;
        float fy1 = (float) y1;
        float center = (float) centerY;
        double distance = camPos.distanceTo(pos);
        float scale = Math.clamp(0.6F / ((float) distance + 0.2F), 0.05F, 0.5F);

        collector.submitCustomGeometry(pose, FxWaveShaders.portalWaveType(), (basePose, buffer) -> {
            float[][] corners = {
                    {x0, fy0},
                    {x1, fy0},
                    {x1, fy1},
                    {x0, fy1}
            };
            for (float[] corner : corners) {
                float rx = corner[0];
                float ry = corner[1] - center;
                float len = Mth.sqrt(rx * rx + ry * ry);
                float dirX = len > 1.0E-4F ? rx / len : 0.0F;
                float dirY = len > 1.0E-4F ? ry / len : 1.0F;
                buffer.addVertex(basePose.pose(), corner[0], corner[1], 0.0F)
                        .setUv(corner[0], ry)
                        .setColor(ARGB.colorFromFloat(1.0F, dirX * 0.5F + 0.5F, dirY * 0.5F + 0.5F, scale));
            }
        });
    }
}
