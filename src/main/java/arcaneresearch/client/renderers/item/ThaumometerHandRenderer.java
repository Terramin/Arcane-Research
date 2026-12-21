package arcaneresearch.client.renderers.item;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.research.ScanningManager;
import arcaneresearch.client.fx.ScanRippleFx;
import arcaneresearch.common.items.tools.ItemThaumometer;
import arcaneresearch.common.lib.scan.ScanAspects;
import arcaneresearch.common.lib.scan.ScanHandAnimation;
import arcaneresearch.common.lib.scan.ScanReading;
import arcaneresearch.client.renderers.ScanPopupRenderer;
import arcaneresearch.common.lib.utils.EntityUtils;
@Mod.EventBusSubscriber(modid = Arcaneresearch.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ThaumometerHandRenderer {
    private static final ResourceLocation SCANSCREEN =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/item/scanscreen.png");
    private static final ResourceLocation UNKNOWN_TAG =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/aspects/_unknown.png");
    private static final ScanHandAnimation ANIMATION = new ScanHandAnimation();
    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        AbstractClientPlayer player = mc.player;
        Level level = mc.level;
        if (player == null || level == null) {
            return;
        }
        boolean off = event.getHand() == InteractionHand.OFF_HAND;
        if (off && isThaumometer(player.getMainHandItem())) {
            event.setCanceled(true);
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !(stack.getItem() instanceof ItemThaumometer)) {
            return;
        }
        if (off) {
            return;
        }
        if (!mc.options.getCameraType().isFirstPerson()) {
            return;
        }
        event.setCanceled(true);
        PoseStack pose = event.getPoseStack();
        MultiBufferSource buffer = event.getMultiBufferSource();
        int light = event.getPackedLight();
        boolean using = player.isUsingItem() && isThaumometer(player.getUseItem());
        boolean useDown = mc.options.keyUse.isDown()
                && (isThaumometer(player.getMainHandItem())
                        || isThaumometer(player.getOffhandItem()));
        float swing = ANIMATION.swing(player.tickCount, useDown, using, event.getSwingProgress());
        pose.pushPose();
        float sqrtSwing = Mth.sqrt(swing);
        float ySwing = -0.2F * Mth.sin(swing * Mth.PI);
        float zSwing = -0.4F * Mth.sin(sqrtSwing * Mth.PI);
        pose.translate(0.0F, -ySwing / 2.0F, zSwing);
        pose.translate(0.0F, 0.04F + event.getEquipProgress() * -1.2F, -0.72F);
        pose.mulPose(Axis.XP.rotationDegrees((player.getXRot() - player.xRotO) * 0.1F));
        pose.mulPose(Axis.YP.rotationDegrees((player.getYRot() - player.yRotO) * 0.1F));
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(90.0F));
        renderMapHand(mc, pose, buffer, light, HumanoidArm.RIGHT, player);
        renderMapHand(mc, pose, buffer, light, HumanoidArm.LEFT, player);
        pose.popPose();
        pose.pushPose();
        pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(sqrtSwing * Mth.PI) * 8.0F));
        pose.mulPose(Axis.XP.rotationDegrees(80.0F));
        pose.scale(0.4F, 0.4F, 0.4F);
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.scale(1.6666667F, 1.6666667F, 1.6666667F);
        try {
            mc.getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light,
                    OverlayTexture.NO_OVERLAY, pose, buffer, level, 0);
        } catch (Exception ignored) {
        }
        pose.popPose();
        pose.pushPose();
        pose.translate(0.0F, 0.02F, 0.0F);
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        int flick = flicker(player);
        quad(pose, buffer, RenderType.text(SCANSCREEN),
                -1.25F, -1.25F, 1.25F, 1.25F, 0.0F,
                0.0F, 0.0F, 1.0F, 1.0F, 255, 255, 255, 255, flick);
        ScanRippleFx.drawScreen(pose, buffer, -1.25F, -1.25F, 1.25F, 1.25F, -0.002F);
        renderScanOverlay(mc, player, level, pose, buffer, flick);
        pose.popPose();
        pose.popPose();
        pose.popPose();
        if (buffer instanceof MultiBufferSource.BufferSource source) {
            source.endBatch();
        }
    }
    private static void renderScanOverlay(Minecraft mc, Player player, Level level,
            PoseStack pose, MultiBufferSource buffer, int flick) {
        Target target = resolveTarget(player, level);
        if (target == null) {
            return;
        }
        AspectList aspects = target.aspects;
        if (aspects != null && aspects.size() > 0) {
            int posX = 0;
            int posY = 0;
            int aa = aspects.size();
            int baseX = Math.min(5, aa) * 8;
            for (Aspect aspect : aspects.getAspectsSortedByAmount()) {
                if (aspect == null) {
                    continue;
                }
                pose.pushPose();
                pose.translate(0.0F, 0.0F, -0.01F);
                pose.scale(0.01125F, 0.01125F, 0.01125F);
                int px = -baseX + posX * 16;
                int py = -8 + posY * 16;
                boolean known = ScanAspects.isKnown(player, aspect);
                ResourceLocation icon = known
                        ? aspect.getImage()
                        : UNKNOWN_TAG;
                int color = known ? aspect.getColor() : 0xFFFFFF;
                int r = (color >> 16) & 0xFF;
                int g = (color >> 8) & 0xFF;
                int b = color & 0xFF;
                quad(pose, buffer, RenderType.text(icon),
                        px, py, px + 16.0F, py + 16.0F, 0.01F,
                        0.0F, 0.0F, 1.0F, 1.0F, r, g, b, 255, flick);
                int amount = aspects.getAmount(aspect);
                if (amount > 1) {
                    pose.pushPose();
                    pose.scale(0.5F, 0.5F, 0.5F);
                    String am = String.valueOf(amount);
                    mc.font.drawInBatch(am, (px + 16) * 2.0F - mc.font.width(am), (py + 16) * 2.0F - 8.0F,
                            0xFFFFFF, false, pose.last().pose(), buffer, Font.DisplayMode.NORMAL, 0, flick);
                    pose.popPose();
                }
                pose.popPose();
                posX++;
                if (posX >= 5 - posY) {
                    aa -= 5 - posY;
                    posX = 0;
                    posY++;
                    baseX = Math.min(Math.max(5 - posY, 1), Math.max(aa, 1)) * 8;
                }
            }
        }
        String text = target.name;
        if (text == null || text.isEmpty()) {
            text = "?";
        }
        pose.pushPose();
        pose.translate(0.0F, -0.25F, -0.01F);
        Font font = mc.font;
        int sw = font.width(text);
        float scale = 0.0075F;
        if (sw > 90) {
            scale -= 3.75E-5F * (sw - 90);
        }
        pose.scale(scale, scale, scale);
        font.drawInBatch(text, -sw / 2.0F, 0.0F, 0xFFFFFF, false,
                pose.last().pose(), buffer, Font.DisplayMode.NORMAL, 0, flick);
        pose.popPose();
    }
    private static Target resolveTarget(Player player, Level level) {
        ScanReading reading = ScanPopupRenderer.getCurrentReading(player);
        if (reading == null) {
            return null;
        }
        AspectList aspects = reading.aspects();
        Object scanObject = reading.target().scanObject();
        if (aspects != null && scanObject != null
                && ScanningManager.isThingStillScannable(player, scanObject)) {
            aspects = null;
        }
        return new Target(reading.name(), aspects);
    }
    private record Target(String name, AspectList aspects) {
    }
    private static boolean isThaumometer(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof ItemThaumometer;
    }
    private static int flicker(Player player) {
        float s = Mth.sin((player.tickCount + player.level().random.nextInt(2)) * 0.7F);
        return (int) (190.0F + s * 10.0F + 10.0F);
    }
    private static void renderMapHand(Minecraft mc, PoseStack pose, MultiBufferSource buffer,
            int light, HumanoidArm arm, AbstractClientPlayer player) {
        pose.pushPose();
        float invert = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        pose.mulPose(Axis.YP.rotationDegrees(92.0F));
        pose.mulPose(Axis.XP.rotationDegrees(45.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(invert * -41.0F));
        pose.translate(invert * 0.3F, -1.1F, 0.45F);
        PlayerRenderer renderer = (PlayerRenderer) mc.getEntityRenderDispatcher().getRenderer(player);
        if (arm == HumanoidArm.RIGHT) {
            renderer.renderRightHand(pose, buffer, light, player);
        } else {
            renderer.renderLeftHand(pose, buffer, light, player);
        }
        pose.popPose();
    }
    private static void quad(PoseStack pose, MultiBufferSource buffer, RenderType type,
            float x0, float y0, float x1, float y1, float z,
            float u0, float v0, float u1, float v1,
            int r, int g, int b, int a, int light) {
        VertexConsumer vc = buffer.getBuffer(type);
        var m = pose.last().pose();
        vc.vertex(m, x0, y1, z).color(r, g, b, a).uv(u0, v1)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0.0F, 0.0F, -1.0F).endVertex();
        vc.vertex(m, x1, y1, z).color(r, g, b, a).uv(u1, v1)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0.0F, 0.0F, -1.0F).endVertex();
        vc.vertex(m, x1, y0, z).color(r, g, b, a).uv(u1, v0)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0.0F, 0.0F, -1.0F).endVertex();
        vc.vertex(m, x0, y0, z).color(r, g, b, a).uv(u0, v0)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0.0F, 0.0F, -1.0F).endVertex();
    }
}
