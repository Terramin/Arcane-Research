package arcaneresearch.client.wards;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import java.util.function.Predicate;

 
public final class WardRenderHelper {
    private WardRenderHelper() {}

    private static final int[] CONNECTED = new int[] { 0, 0, 6, 6, 0, 0, 6, 6, 3, 3, 19, 15, 3, 3, 19, 15, 1, 1, 18, 18, 1, 1, 13, 13, 2, 2, 23, 31, 2, 2, 27, 14, 0, 0, 6, 6, 0, 0, 6, 6, 3, 3, 19, 15, 3, 3, 19, 15, 1, 1, 18, 18, 1, 1, 13, 13, 2, 2, 23, 31, 2, 2, 27, 14, 4, 4, 5, 5, 4, 4, 5, 5, 17, 17, 22, 26, 17, 17, 22, 26, 16, 16, 20, 20, 16, 16, 28, 28, 21, 21, 46, 42, 21, 21, 43, 38, 4, 4, 5, 5, 4, 4, 5, 5, 9, 9, 30, 12, 9, 9, 30, 12, 16, 16, 20, 20, 16, 16, 28, 28, 25, 25, 45, 37, 25, 25, 40, 32, 0, 0, 6, 6, 0, 0, 6, 6, 3, 3, 19, 15, 3, 3, 19, 15, 1, 1, 18, 18, 1, 1, 13, 13, 2, 2, 23, 31, 2, 2, 27, 14, 0, 0, 6, 6, 0, 0, 6, 6, 3, 3, 19, 15, 3, 3, 19, 15, 1, 1, 18, 18, 1, 1, 13, 13, 2, 2, 23, 31, 2, 2, 27, 14, 4, 4, 5, 5, 4, 4, 5, 5, 17, 17, 22, 26, 17, 17, 22, 26, 7, 7, 24, 24, 7, 7, 10, 10, 29, 29, 44, 41, 29, 29, 39, 33, 4, 4, 5, 5, 4, 4, 5, 5, 9, 9, 30, 12, 9, 9, 30, 12, 7, 7, 24, 24, 7, 7, 10, 10, 8, 8, 36, 35, 8, 8, 34, 11 };

    private static Identifier glass(int index) {
        return Identifier.fromNamespaceAndPath("arcaneresearch",
                "textures/block/warded_glass_" + (index + 1) + ".png");
    }

    public static int textureId(boolean[] bits) {
        int id = 0;
        for (int i = 0; i < 8; i++) {
            if (bits[i]) {
                id += 1 << i;
            }
        }
        return id >= 0 && id < CONNECTED.length ? CONNECTED[id] : 0;
    }

     
    public static boolean[] connectionBits(BlockPos pos, Direction face, Predicate<BlockPos> connected) {
        boolean[] b = new boolean[8];
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        if (face == Direction.DOWN || face == Direction.UP) {
            b[0] = connected.test(new BlockPos(x - 1, y, z - 1));
            b[1] = connected.test(new BlockPos(x, y, z - 1));
            b[2] = connected.test(new BlockPos(x + 1, y, z - 1));
            b[3] = connected.test(new BlockPos(x - 1, y, z));
            b[4] = connected.test(new BlockPos(x + 1, y, z));
            b[5] = connected.test(new BlockPos(x - 1, y, z + 1));
            b[6] = connected.test(new BlockPos(x, y, z + 1));
            b[7] = connected.test(new BlockPos(x + 1, y, z + 1));
        } else if (face == Direction.NORTH || face == Direction.SOUTH) {
            int dx = face == Direction.NORTH ? 1 : -1;
            b[0] = connected.test(new BlockPos(x + dx, y + 1, z));
            b[1] = connected.test(new BlockPos(x, y + 1, z));
            b[2] = connected.test(new BlockPos(x - dx, y + 1, z));
            b[3] = connected.test(new BlockPos(x + dx, y, z));
            b[4] = connected.test(new BlockPos(x - dx, y, z));
            b[5] = connected.test(new BlockPos(x + dx, y - 1, z));
            b[6] = connected.test(new BlockPos(x, y - 1, z));
            b[7] = connected.test(new BlockPos(x - dx, y - 1, z));
        } else {
            int dz = face == Direction.EAST ? 1 : -1;
            b[0] = connected.test(new BlockPos(x, y + 1, z + dz));
            b[1] = connected.test(new BlockPos(x, y + 1, z));
            b[2] = connected.test(new BlockPos(x, y + 1, z - dz));
            b[3] = connected.test(new BlockPos(x, y, z + dz));
            b[4] = connected.test(new BlockPos(x, y, z - dz));
            b[5] = connected.test(new BlockPos(x, y - 1, z + dz));
            b[6] = connected.test(new BlockPos(x, y - 1, z));
            b[7] = connected.test(new BlockPos(x, y - 1, z - dz));
        }
        return b;
    }

     





    private static final float[][][] FACES = {
        {{0,0,0,0,0},{0,0,1,0,1},{1,0,1,1,1},{1,0,0,1,0}},       
        {{0,1,0,0,0},{1,1,0,1,0},{1,1,1,1,1},{0,1,1,0,1}},       
        {{1,1,0,0,0},{0,1,0,1,0},{0,0,0,1,1},{1,0,0,0,1}},       
        {{0,1,1,0,0},{1,1,1,1,0},{1,0,1,1,1},{0,0,1,0,1}},       
        {{0,1,0,0,0},{0,1,1,1,0},{0,0,1,1,1},{0,0,0,0,1}},       
        {{1,1,1,0,0},{1,1,0,1,0},{1,0,0,1,1},{1,0,1,0,1}}        
    };

     
    public static void renderBlock(PoseStack pose, SubmitNodeCollector collector, BlockPos pos,
                                   Predicate<BlockPos> connected,
                                   float r, float g, float b, float alpha, Vec3 camera) {
        renderBlock(pose, collector, pos, connected, r, g, b, alpha, camera,
                RenderTypes::entityTranslucent);
    }

    public static void renderBlock(PoseStack pose, SubmitNodeCollector collector, BlockPos pos,
                                   Predicate<BlockPos> connected,
                                   float r, float g, float b, float alpha, Vec3 camera,
                                   java.util.function.Function<Identifier, RenderType> renderTypes) {
        pose.pushPose();
        pose.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
        for (Direction face : Direction.values()) {
            if (connected.test(pos.relative(face))) {
                continue;
            }
            Identifier tex = glass(textureId(connectionBits(pos, face, connected)));
            RenderType type = renderTypes.apply(tex);
            collector.submitCustomGeometry(pose, type, (p, buffer) -> {
                Matrix4f matrix = p.pose();
                for (float[] v : FACES[face.ordinal()]) {
                    buffer.addVertex(matrix, v[0], v[1], v[2]).setColor(r, g, b, alpha)
                            .setUv(v[3], v[4]).setOverlay(OverlayTexture.NO_OVERLAY)
                            .setLight(0xF000F0).setNormal(0.0F, 1.0F, 0.0F);
                }
            });
        }
        pose.popPose();
    }

     
    public static void renderAxis(PoseStack pose, SubmitNodeCollector collector, BlockPos pos, Vec3 camera,
                                  boolean dx, boolean dy, boolean dz, float partialTick) {
        if (!dx && !dy && !dz) return;
        net.minecraft.client.player.LocalPlayer player = Minecraft.getInstance().player;
        float tick = player != null ? player.tickCount + partialTick : 0F;
        float r = (float) Math.sin(tick / 4F + pos.getX()) * 0.2F + 0.3F;
        float g = (float) Math.sin(tick / 3F + pos.getY()) * 0.2F + 0.3F;
        float b = (float) Math.sin(tick / 2F + pos.getZ()) * 0.2F + 0.8F;
        Identifier arrows = Identifier.fromNamespaceAndPath("arcaneresearch",
                "textures/misc/architect_arrows.png");
        pose.pushPose();
        pose.translate(pos.getX() + 0.5 - camera.x, pos.getY() + 0.5 - camera.y,
                pos.getZ() + 0.5 - camera.z);
        RenderType type = RenderTypes.entityTranslucent(arrows);
        Matrix4f matrix = pose.last().pose();
        if (dx) {
            drawArrow(pose, collector, type, 1F, 0F, 0F, r, g, b);
            drawArrow(pose, collector, type, -1F, 0F, 0F, r, g, b);
        }
        if (dy) {
            drawArrow(pose, collector, type, 0F, 1F, 0F, r, g, b);
            drawArrow(pose, collector, type, 0F, -1F, 0F, r, g, b);
        }
        if (dz) {
            drawArrow(pose, collector, type, 0F, 0F, 1F, r, g, b);
            drawArrow(pose, collector, type, 0F, 0F, -1F, r, g, b);
        }
        pose.popPose();
    }

    private static void drawArrow(PoseStack pose, SubmitNodeCollector collector, RenderType type,
                                  float nx, float ny, float nz,
                                  float r, float g, float b) {
        collector.submitCustomGeometry(pose, type, (p, builder) -> {
            Matrix4f matrix = p.pose();
            float s = 0.5F;
            if (nx != 0) {
                quad(builder, matrix, nx * s, -s, 0, 0, 0, r, g, b);
                quad(builder, matrix, nx * s, s, 0, 1, 0, r, g, b);
                quad(builder, matrix, -nx * s, s, 0, 1, 1, r, g, b);
                quad(builder, matrix, -nx * s, -s, 0, 0, 1, r, g, b);
                quad(builder, matrix, nx * s, 0, -s, 0, 0, r, g, b);
                quad(builder, matrix, nx * s, 0, s, 1, 0, r, g, b);
                quad(builder, matrix, -nx * s, 0, s, 1, 1, r, g, b);
                quad(builder, matrix, -nx * s, 0, -s, 0, 1, r, g, b);
            } else if (ny != 0) {
                quad(builder, matrix, -s, ny * s, 0, 0, 0, r, g, b);
                quad(builder, matrix, s, ny * s, 0, 1, 0, r, g, b);
                quad(builder, matrix, s, -ny * s, 0, 1, 1, r, g, b);
                quad(builder, matrix, -s, -ny * s, 0, 0, 1, r, g, b);
                quad(builder, matrix, 0, ny * s, -s, 0, 0, r, g, b);
                quad(builder, matrix, 0, ny * s, s, 1, 0, r, g, b);
                quad(builder, matrix, 0, -ny * s, s, 1, 1, r, g, b);
                quad(builder, matrix, 0, -ny * s, -s, 0, 1, r, g, b);
            } else {
                quad(builder, matrix, -s, 0, nz * s, 0, 0, r, g, b);
                quad(builder, matrix, s, 0, nz * s, 1, 0, r, g, b);
                quad(builder, matrix, s, 0, -nz * s, 1, 1, r, g, b);
                quad(builder, matrix, -s, 0, -nz * s, 0, 1, r, g, b);
                quad(builder, matrix, 0, -s, nz * s, 0, 0, r, g, b);
                quad(builder, matrix, 0, s, nz * s, 1, 0, r, g, b);
                quad(builder, matrix, 0, s, -nz * s, 1, 1, r, g, b);
                quad(builder, matrix, 0, -s, -nz * s, 0, 1, r, g, b);
            }
        });
    }

    private static void quad(VertexConsumer buffer, Matrix4f matrix,
                             float x, float y, float z, float u, float v,
                             float r, float g, float b) {
        buffer.addVertex(matrix, x, y, z).setColor(r, g, b, 0.33F).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0)
                .setNormal(0.0F, 0.0F, 1.0F);
    }
}
