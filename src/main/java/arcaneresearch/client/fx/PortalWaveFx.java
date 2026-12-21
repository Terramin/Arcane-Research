package arcaneresearch.client.fx;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.portals.IPortalShape;
import arcaneresearch.client.renderers.ArcaneRenderPipelines;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Refracting wave drawn over the "screen" of every portal shape. Vertices carry the world-space
 * radial direction and the vertex shader turns it into screen-space direction and scale with the
 * real projection/model-view matrices, matching the 1.20.1 effect.
 */
@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class PortalWaveFx {
    private static final double QUAD_PUSH_MARGIN = 0.1D;
    private static final int VERTEX_SIZE = DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize();

    private PortalWaveFx() {
    }

    static boolean isActive() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.gameRenderer.useImprovedTransparency()) {
            return false;
        }
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof IPortalShape) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void onAfterLevel(RenderLevelStageEvent.AfterLevel event) {
        Minecraft mc = Minecraft.getInstance();
        if (!isActive()) {
            return;
        }
        if (ScreenCapture.capturedView() == null) {
            return;
        }
        float partialTicks = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 camPos = mc.gameRenderer.mainCamera().position();
        List<Vertex> vertices = buildVertices(mc, partialTicks, camPos);
        if (vertices.isEmpty()) {
            return;
        }
        draw(event, vertices);
    }

    private static List<Vertex> buildVertices(Minecraft mc, float partialTicks, Vec3 camPos) {
        List<Vertex> vertices = new ArrayList<>();
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof IPortalShape shape)) {
                continue;
            }
            double[] contour = shape.getContourBounds(partialTicks);
            double baseY = Mth.lerp(partialTicks, entity.yo, entity.getY());
            double halfWidth = contour[2] - 1.0 / 16.0;
            double y0 = contour[1] - baseY;
            double y1 = contour[0] - baseY;
            if (y1 - y0 < 0.05D) {
                continue;
            }
            double centerY = (y0 + y1) * 0.5;
            float yaw = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot());
            Vec3 pos = shape.getPortalPlanePos(partialTicks);
            Vec3 normal = shape.getFacingNormal(partialTicks);

            double along = camPos.subtract(pos).dot(normal);
            double absAlong = Math.abs(along);
            double push = absAlong < QUAD_PUSH_MARGIN
                    ? (QUAD_PUSH_MARGIN - absAlong) * (along >= 0.0D ? 1.0D : -1.0D)
                    : 0.0D;

            Matrix4f portalRot = new Matrix4f().rotationY((float) Math.toRadians(180.0F - yaw));

            float fx0 = (float) -halfWidth;
            float fx1 = (float) halfWidth;
            float fy0 = (float) y0;
            float fy1 = (float) y1;
            float center = (float) centerY;
            float[][] corners = {
                    {fx0, fy0},
                    {fx1, fy0},
                    {fx1, fy1},
                    {fx0, fy1}
            };
            for (float[] corner : corners) {
                float rx = corner[0];
                float ry = corner[1] - center;
                float len = Mth.sqrt(rx * rx + ry * ry);
                Vector3f localDir = len > 1.0E-4F
                        ? new Vector3f(rx / len, ry / len, 0.0F)
                        : new Vector3f(0.0F, 1.0F, 0.0F);
                Vector3f worldDir = portalRot.transformPosition(new Vector3f(localDir));

                Vector3f cornerWorld = portalRot.transformPosition(new Vector3f(corner[0], corner[1], 0.0F));
                float vx = (float) (pos.x - camPos.x) + cornerWorld.x + (float) (normal.x * push);
                float vy = (float) (pos.y - camPos.y) + cornerWorld.y + (float) (normal.y * push);
                float vz = (float) (pos.z - camPos.z) + cornerWorld.z + (float) (normal.z * push);
                vertices.add(new Vertex(vx, vy, vz, corner[0], corner[1] - center,
                        worldDir.x, worldDir.y, worldDir.z));
            }
        }
        return vertices;
    }

    private static void draw(RenderLevelStageEvent.AfterLevel event, List<Vertex> vertices) {
        Minecraft mc = Minecraft.getInstance();
        GpuBufferSlice projection = RenderSystem.getProjectionMatrixBuffer();
        GpuBuffer globals = RenderSystem.getGlobalSettingsUniform();
        if (projection == null || globals == null) {
            return;
        }

        ByteBuffer data = ByteBuffer.allocateDirect(vertices.size() * VERTEX_SIZE).order(ByteOrder.nativeOrder());
        for (Vertex vertex : vertices) {
            data.putFloat(vertex.x()).putFloat(vertex.y()).putFloat(vertex.z());
            data.putFloat(vertex.u()).putFloat(vertex.v());
            data.put((byte) pack(vertex.dirX())).put((byte) pack(vertex.dirY()))
                    .put((byte) pack(vertex.dirZ())).put((byte) 255);
        }
        data.flip();

        GpuBufferSlice vertexData = RenderSystem.getDevice().createCommandEncoder()
                .transientMemory().uploadGpu(data, 4L, GpuBuffer.USAGE_VERTEX);

        float time = (Util.getMillis() % 1000000L) / 1000.0F;
        Matrix4f textureMatrix = new Matrix4f().translation(0.0F, time, 0.0F);
        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms()
                .writeTransform(new Matrix4f(event.getModelViewMatrix()), textureMatrix);

        int indexCount = vertices.size() / 4 * 6;
        RenderTarget main = mc.gameRenderer.mainRenderTarget();
        if (main.getColorTextureView() == null || main.getDepthTextureView() == null) {
            return;
        }
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                () -> "Arcaneresearch portal wave", RenderPassLayouts.COLOR_DEPTH,
                main.getColorTextureView(), Optional.empty(),
                main.getDepthTextureView(), OptionalDouble.empty())) {
            pass.setPipeline(RenderSystem.getCompiledPipeline(ArcaneRenderPipelines.PORTAL_WAVE, pass.activeSubpass()));
            pass.setUniform("Projection", projection);
            pass.setUniform("Globals", globals);
            pass.setUniform("DynamicTransforms", dynamicTransforms);
            pass.setUniform("Sampler0", ScreenCapture.capturedView(), ScreenCapture.capturedSampler());
            pass.setVertexBuffer(0, vertexData);
            RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
            pass.setIndexBuffer(indices.getBuffer(indexCount), indices.type());
            pass.drawIndexed(indexCount, 1, 0, 0, 0);
        }
    }

    private static int pack(float component) {
        return Math.max(0, Math.min(255, Math.round((component * 0.5F + 0.5F) * 255.0F)));
    }

    private record Vertex(float x, float y, float z, float u, float v,
                          float dirX, float dirY, float dirZ) {
    }
}
