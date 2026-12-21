package arcaneresearch.client.renderers;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import arcaneresearch.api.items.IArchitect;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.LogLevel;
import arcaneresearch.debug.ProfileCategory;
import java.util.ArrayList;
public class ArchitectOverlayRenderer {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.RENDER);
    private static final Identifier CFRAME =
            Identifier.fromNamespaceAndPath("arcaneresearch", "textures/misc/frame_corner.png");
    private static final Identifier SFRAME =
            Identifier.fromNamespaceAndPath("arcaneresearch", "textures/misc/frame_side.png");
    private static final int[][] MOS = {
            {4, 5, 6, 7}, {0, 1, 2, 3}, {0, 1, 4, 5},
            {2, 3, 6, 7}, {0, 2, 4, 6}, {1, 3, 5, 7}};
    private static final int[][] ROTMAT = {
            {0, 90, 270, 180}, {270, 180, 0, 90}, {180, 90, 270, 0},
            {0, 270, 90, 180}, {270, 180, 0, 90}, {180, 270, 90, 0}};
    public static boolean shouldRender(Player player, ItemStack stack) {
        if (!(stack.getItem() instanceof IArchitect architect)) {
            return false;
        }
        BlockHitResult target = architect.getArchitectMOP(stack, player.level(), player);
        if (target == null) {
            return false;
        }
        ArrayList<BlockPos> blocks = getCachedBlocks(architect, stack, player.level(), target, player);
        return blocks != null && !blocks.isEmpty();
    }

    public static boolean renderArchitect(PoseStack poseStack, Player player,
                                          ItemStack stack, float partialTick,
                                          SubmitNodeCollector collector) {
        if (!(stack.getItem() instanceof IArchitect architect) || collector == null) {
            return false;
        }
        Level level = player.level();
        BlockHitResult target = architect.getArchitectMOP(stack, level, player);
        if (target == null) {
            return false;
        }
        ArrayList<BlockPos> blocks = getCachedBlocks(architect, stack, level, target, player);
        if (blocks == null || blocks.isEmpty()) {
            return false;
        }
        LOGGER.once("render.architect", LogLevel.DEBUG,
                "Architect overlay: {} blocks around {}", blocks.size(), target.getBlockPos());
        Vec3 cameraPos = Minecraft.getInstance().gameRenderer.mainCamera().position();
        try (ArcaneLogger.Timing ignored = LOGGER.timer("render.architect")) {
            arcaneresearch.client.wards.WardRenderHelper.renderAxis(poseStack, collector,
                    target.getBlockPos(), cameraPos,
                    architect.showAxis(stack, level, player, target.getDirection(), IArchitect.EnumAxis.X),
                    architect.showAxis(stack, level, player, target.getDirection(), IArchitect.EnumAxis.Y),
                    architect.showAxis(stack, level, player, target.getDirection(), IArchitect.EnumAxis.Z),
                    partialTick);
            for (BlockPos pos : blocks) {
                float r = (float) (0.3 + 0.2 * Math.sin(player.tickCount / 2.0F + pos.getX()));
                float g = (float) (0.3 + 0.2 * Math.sin(player.tickCount / 3.0F + pos.getY()));
                float b = (float) (0.8 + 0.2 * Math.sin(player.tickCount / 4.0F + pos.getZ()));
                arcaneresearch.client.wards.WardRenderHelper.renderBlock(poseStack, collector, pos,
                        blocks::contains, r, g, b, 0.2F, cameraPos,
                        ArcaneRenderTypes::additiveTexturedNoCullNoDepth);
                drawOverlayBlock(poseStack, collector, pos, blocks, cameraPos);
            }
        }
        return true;
    }
    private static long cacheTime;
    private static String cacheKey;
    private static ArrayList<BlockPos> cacheBlocks;

    private static ArrayList<BlockPos> getCachedBlocks(IArchitect architect, ItemStack stack,
                                                       Level level, BlockHitResult target, Player player) {
        long now = System.currentTimeMillis();
        String key = target.getBlockPos() + ":" + target.getDirection() + ":"
                + (stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY).copyTag().isEmpty() ? "" : stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getIntOr("areax", 0) + "/" + stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getIntOr("areay", 0) + "/" + stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getIntOr("areaz", 0) + "/" + stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getIntOr("aread", 0));
        if (cacheBlocks != null && key.equals(cacheKey) && now - cacheTime < 100L) {
            return cacheBlocks;
        }
        cacheTime = now;
        cacheKey = key;
        cacheBlocks = architect.getArchitectBlocks(stack, level, target.getBlockPos(),
                target.getDirection(), player);
        return cacheBlocks;
    }

    private static boolean isConnectedBlock(ArrayList<BlockPos> blocks, BlockPos pos) {
        return blocks.contains(pos);
    }
    private static boolean[] getConnectedSides(ArrayList<BlockPos> blocks, BlockPos pos) {
        boolean[] bitMatrix = new boolean[8];
        bitMatrix[0] = !isConnectedBlock(blocks, pos.offset(-1, 0, 0))
                && !isConnectedBlock(blocks, pos.offset(0, 0, -1))
                && !isConnectedBlock(blocks, pos.offset(0, 1, 0));
        bitMatrix[1] = !isConnectedBlock(blocks, pos.offset(1, 0, 0))
                && !isConnectedBlock(blocks, pos.offset(0, 0, -1))
                && !isConnectedBlock(blocks, pos.offset(0, 1, 0));
        bitMatrix[2] = !isConnectedBlock(blocks, pos.offset(-1, 0, 0))
                && !isConnectedBlock(blocks, pos.offset(0, 0, 1))
                && !isConnectedBlock(blocks, pos.offset(0, 1, 0));
        bitMatrix[3] = !isConnectedBlock(blocks, pos.offset(1, 0, 0))
                && !isConnectedBlock(blocks, pos.offset(0, 0, 1))
                && !isConnectedBlock(blocks, pos.offset(0, 1, 0));
        bitMatrix[4] = !isConnectedBlock(blocks, pos.offset(-1, 0, 0))
                && !isConnectedBlock(blocks, pos.offset(0, 0, -1))
                && !isConnectedBlock(blocks, pos.offset(0, -1, 0));
        bitMatrix[5] = !isConnectedBlock(blocks, pos.offset(1, 0, 0))
                && !isConnectedBlock(blocks, pos.offset(0, 0, -1))
                && !isConnectedBlock(blocks, pos.offset(0, -1, 0));
        bitMatrix[6] = !isConnectedBlock(blocks, pos.offset(-1, 0, 0))
                && !isConnectedBlock(blocks, pos.offset(0, 0, 1))
                && !isConnectedBlock(blocks, pos.offset(0, -1, 0));
        bitMatrix[7] = !isConnectedBlock(blocks, pos.offset(1, 0, 0))
                && !isConnectedBlock(blocks, pos.offset(0, 0, 1))
                && !isConnectedBlock(blocks, pos.offset(0, -1, 0));
        return bitMatrix;
    }
    private static void drawOverlayBlock(PoseStack poseStack, SubmitNodeCollector collector, BlockPos pos,
                                         ArrayList<BlockPos> blocks, Vec3 cameraPos) {
        boolean[] bitMatrix = getConnectedSides(blocks, pos);
        poseStack.pushPose();
        poseStack.translate(pos.getX() + 0.5D - cameraPos.x,
                pos.getY() + 0.5D - cameraPos.y, pos.getZ() + 0.5D - cameraPos.z);
        for (Direction face : Direction.values()) {
            if (isConnectedBlock(blocks, pos.relative(face))) {
                continue;
            }
            poseStack.pushPose();
            org.joml.Vector3f axis = new org.joml.Vector3f(
                    -face.getStepY(), face.getStepX(), -face.getStepZ());
            poseStack.rotate(Axis.of(axis).rotationDegrees(90.0F));
            if (face.getStepZ() < 0) {
                poseStack.translate(0.0D, 0.0D, -0.5D);
            } else {
                poseStack.translate(0.0D, 0.0D, 0.5D);
            }
            poseStack.rotate(Axis.ZN.rotationDegrees(90));
            drawTexturedQuad(poseStack, collector, SFRAME, 0.1F);
            for (int a = 0; a < 4; a++) {
                if (bitMatrix[MOS[face.ordinal()][a]]) {
                    poseStack.pushPose();
                    poseStack.rotate(Axis.ZP.rotationDegrees(ROTMAT[face.ordinal()][a]));
                    drawTexturedQuad(poseStack, collector, CFRAME, 0.66F);
                    poseStack.popPose();
                }
            }
            poseStack.popPose();
        }
        poseStack.popPose();
    }
    private static void drawTexturedQuad(PoseStack poseStack, SubmitNodeCollector collector,
                                         Identifier texture, float alpha) {
        int tint = net.minecraft.util.ARGB.colorFromFloat(alpha, 1.0F, 1.0F, 1.0F);
        collector.submitCustomGeometry(poseStack, ArcaneRenderTypes.additiveTexturedNoCullNoDepth(texture),
                (pose, buffer) -> {
                    Matrix4f matrix = pose.pose();
                    buffer.addVertex(matrix, -0.5F, 0.5F, 0).setColor(tint)
                            .setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0, 0, 1);
                    buffer.addVertex(matrix, 0.5F, 0.5F, 0).setColor(tint)
                            .setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0, 0, 1);
                    buffer.addVertex(matrix, 0.5F, -0.5F, 0).setColor(tint)
                            .setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0, 0, 1);
                    buffer.addVertex(matrix, -0.5F, -0.5F, 0).setColor(tint)
                            .setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0, 0, 1);
                });
    }
    public static ItemStack getHeldArchitectStack(Player player) {
        ItemStack main = player.getMainHandItem();
        if (!main.isEmpty() && main.getItem() instanceof IArchitect) {
            return main;
        }
        ItemStack off = player.getOffhandItem();
        if (!off.isEmpty() && off.getItem() instanceof IArchitect) {
            return off;
        }
        return ItemStack.EMPTY;
    }
    public static Direction fallbackSide(BlockHitResult target) {
        return target != null ? target.getDirection() : Direction.UP;
    }
}
