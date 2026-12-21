package arcaneresearch.discovered.client;

import arcaneresearch.client.lib.GalacticText;
import arcaneresearch.helper.IDsHelper;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.discovered.note.ItemDiscoveredResearchNote;
import arcaneresearch.api.research.notes.NoteData;
import arcaneresearch.discovered.note.DiscoveredNotes;

@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public class DiscoveredNoteHandRenderer {
    private static final Identifier PARCHMENT =
            IDsHelper.mod("textures/misc/parchment.png");
    private static final Identifier UNKNOWN_TAG =
            IDsHelper.mod("textures/aspects/_unknown.png");
    private static final int TEXT_COLOR = 0xFF685E4A;
    /** Ink used for the question-mark placeholder of an aspect that is not studied yet. */
    private static final int UNKNOWN_TAG_COLOR = TEXT_COLOR;
    /** Opacity of a studied aspect's icon (0x96 = 150). */
    private static final int KNOWN_TAG_ALPHA = 0x96;

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        AbstractClientPlayer player = mc.player;
        if (player == null) {
            return;
        }
        ItemStack off = player.getOffhandItem();
        if (!off.isEmpty()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }
        if (!(stack.getItem() instanceof ItemDiscoveredResearchNote)) {
            return;
        }
        event.setCanceled(true);
        PoseStack pose = event.getPoseStack();
        SubmitNodeCollector collector = event.getSubmitNodeCollector();
        int light = event.getPackedLight();
        float swing = event.getSwingProgress();
        float sqrtSwing = Mth.sqrt(swing);
        pose.pushPose();
        float ySwing = -0.2F * Mth.sin(swing * Mth.PI);
        float zSwing = -0.4F * Mth.sin(sqrtSwing * Mth.PI);
        pose.translate(0.0F, -ySwing / 2.0F, zSwing);
        float tilt = mapTilt(event.getInterpolatedPitch());
        pose.translate(0.0F, 0.04F + event.getEquipProgress() * -1.2F + tilt * -0.5F, -0.72F);
        pose.rotate(Axis.XP.rotationDegrees(tilt * -85.0F));
        pose.pushPose();
        pose.rotate(Axis.YP.rotationDegrees(90.0F));
        renderMapHand(mc, pose, collector, light, HumanoidArm.RIGHT, player);
        renderMapHand(mc, pose, collector, light, HumanoidArm.LEFT, player);
        pose.popPose();
        pose.rotate(Axis.XP.rotationDegrees(Mth.sin(sqrtSwing * Mth.PI) * 20.0F));
        pose.scale(2.0F, 2.0F, 2.0F);
        pose.rotate(Axis.YP.rotationDegrees(180.0F));
        pose.rotate(Axis.ZP.rotationDegrees(180.0F));
        pose.scale(0.38F, 0.38F, 0.38F);
        pose.translate(-0.5F, -0.5F, 0.0F);
        renderNotes(mc, stack, pose, collector, light);
        pose.popPose();
    }

    private static float mapTilt(float xRot) {
        float tilt = Math.max(0.0F, Math.min(1.0F, 1.0F - xRot / 45.0F + 0.1F));
        return -Mth.cos(tilt * Mth.PI) * 0.5F + 0.5F;
    }

    private static void renderMapHand(Minecraft mc, PoseStack pose, SubmitNodeCollector collector,
                                      int light, HumanoidArm arm, AbstractClientPlayer player) {
        pose.pushPose();
        float invert = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        pose.rotate(Axis.YP.rotationDegrees(92.0F));
        pose.rotate(Axis.XP.rotationDegrees(45.0F));
        pose.rotate(Axis.ZP.rotationDegrees(invert * -41.0F));
        pose.translate(invert * 0.3F, -1.1F, 0.45F);
        if (mc.getEntityRenderDispatcher().getRenderer(player)
                instanceof net.minecraft.client.renderer.entity.player.AvatarRenderer<?> renderer) {
            Identifier skinTexture = player.getSkin().body().texturePath();
            boolean sleeve = player.isModelPartShown(arm == HumanoidArm.RIGHT
                    ? net.minecraft.world.entity.player.PlayerModelPart.RIGHT_SLEEVE
                    : net.minecraft.world.entity.player.PlayerModelPart.LEFT_SLEEVE);
            if (arm == HumanoidArm.RIGHT) {
                renderer.submitRightHand(pose, collector, light, skinTexture, sleeve);
            } else {
                renderer.submitLeftHand(pose, collector, light, skinTexture, sleeve);
            }
        }
        pose.popPose();
    }

    private static void quad(PoseStack pose, SubmitNodeCollector collector, RenderType type,
                             float x0, float y0, float x1, float y1,
                             int r, int g, int b, int a, int light) {
        collector.submitCustomGeometry(pose, type, (entry, vc) -> {
            vc.addVertex(entry, x0, y1, 0.0F).setColor(r, g, b, a).setUv(0.0F, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(entry, 0.0F, 0.0F, -1.0F);
            vc.addVertex(entry, x1, y1, 0.0F).setColor(r, g, b, a).setUv(1.0F, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(entry, 0.0F, 0.0F, -1.0F);
            vc.addVertex(entry, x1, y0, 0.0F).setColor(r, g, b, a).setUv(1.0F, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(entry, 0.0F, 0.0F, -1.0F);
            vc.addVertex(entry, x0, y0, 0.0F).setColor(r, g, b, a).setUv(0.0F, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(entry, 0.0F, 0.0F, -1.0F);
        });
    }

    private static void text(Minecraft mc, PoseStack pose, SubmitNodeCollector collector,
                             FormattedCharSequence text, float x, float y, int light) {
        if (mc == null || text == null) {
            return;
        }
        collector.submitText(pose, x, y, text, false,
                Font.DisplayMode.NORMAL, light, TEXT_COLOR, 0, 0);
    }

    private static Component scrambled(Component in) {
        return GalacticText.scramble(in, 0);
    }

    private static void renderNotes(Minecraft mc, ItemStack stack, PoseStack pose,
                                    SubmitNodeCollector collector, int light) {
        if (mc == null || stack == null || pose == null || collector == null) {
            return;
        }
        Font font = mc.font;
        pose.scale(0.0078125F, 0.0078125F, 0.0078125F);
        quad(pose, collector, RenderTypes.text(PARCHMENT),
                -7.0F, -7.0F, 135.0F, 135.0F,
                255, 255, 255, 255, light);
        NoteData data = NoteData.read(stack);
        if (data.key == null) {
            return;
        }
        Aspect[] tags = data.tags;
        int[] haveArr = data.have;
        int[] needArr = data.need;
        int haveLen = haveArr == null ? 0 : haveArr.length;
        int needLen = needArr == null ? 0 : needArr.length;
        float total = data.getTotalProgress();
        Component name = DiscoveredNotes.researchName(data.key);
        Component title = name == null ? Component.literal(data.key) : name;
        if (total < 0.2F) {
            title = scrambled(title);
        }
        pose.pushPose();
        pose.translate(10.0F, 10.0F, -0.04F);
        int width = font.width(title);
        if (width > 110) {
            float scale = 110.0F / width;
            pose.scale(scale, scale, scale);
        }
        text(mc, pose, collector, title.getVisualOrderText(), 0.0F, 0.0F, light);
        pose.popPose();
        int index = 0;
        if (tags != null) {
            for (int a = 0; a < tags.length; a++) {
                Aspect tag = tags[a];
                if (tag == null) {
                    continue;
                }
                int have = a < haveLen ? haveArr[a] : 0;
                float tagProgress = data.getTagProgress(tag);
                boolean known = tagProgress >= 0.3F;
                // Unstudied aspects keep their slot and show the question-mark
                // placeholder instead of leaving an empty space.
                Identifier icon = known ? tag.getImage() : null;
                if (icon == null) {
                    icon = UNKNOWN_TAG;
                }
                float x = 15.0F + (index % 4) * 30.0F;
                float y = 28.0F + (index / 4) * 13.0F;
                int color = known ? tag.getColor() : UNKNOWN_TAG_COLOR;
                int r = (color >> 16) & 0xFF;
                int g = (color >> 8) & 0xFF;
                int b = color & 0xFF;
                int alpha = known ? KNOWN_TAG_ALPHA : (UNKNOWN_TAG_COLOR >>> 24) & 0xFF;
                pose.pushPose();
                pose.translate(x, y, -0.02F);
                pose.scale(6.0F, 6.0F, 3.0F);
                quad(pose, collector, RenderTypes.text(icon),
                        -1.0F, -1.0F, 1.0F, 1.0F,
                        r, g, b, alpha, light);
                pose.popPose();
                if (tagProgress >= 0.333332F) {
                    int need = a < needLen ? needArr[a] : 0;
                    int completion = need <= 0 ? 100
                            : (int) ((float) Math.min(have, need) / need * 100.0F);
                    pose.pushPose();
                    pose.translate(x, y, -0.02F);
                    pose.scale(0.56F, 0.56F, 1.0F);
                    text(mc, pose, collector,
                            Component.literal(completion + "%").getVisualOrderText(),
                            13.0F, -3.0F, light);
                    pose.popPose();
                }
                index++;
            }
        }
        Component desc = describe(data.key);
        if (desc != null) {
            float startY = 25.0F + (1 + (index - 1) / 4) * 13.0F;
            float availH = Math.max(0.0F, 130.0F - startY);
            DiscoveredNoteText.Fit fit = DiscoveredNoteText.parchmentFit(
                    font, desc, total < 0.5F, 180, 0.63F, availH, 0.30F);
            List<FormattedCharSequence> lines = fit.lines();
            float scale = fit.scale();
            pose.pushPose();
            pose.translate(11.0F, startY, -0.02F);
            pose.scale(scale, scale, 1.0F);
            for (int i = 0; i < lines.size(); i++) {
                text(mc, pose, collector, lines.get(i), 0.0F, i * font.lineHeight, light);
            }
            pose.popPose();
        }
    }

    private static Component describe(String key) {
        return DiscoveredNotes.researchText(key);
    }
}
