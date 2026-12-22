package arcaneresearch.client.lib.events;
import net.minecraft.client.gui.GuiPipeline;
import arcaneresearch.api.wands.FocusItem;
import arcaneresearch.client.gui.GuiRenderHelper;
import arcaneresearch.init.ModItems;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.HudLayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.LogLevel;
import arcaneresearch.debug.ProfileCategory;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.capabilities.IPlayerKnowledge;
import arcaneresearch.api.wands.IFocusHost;
import arcaneresearch.api.research.ResearchCategory;
import arcaneresearch.api.research.ScanningManager;
import arcaneresearch.client.fx.FXDispatcher;
import arcaneresearch.client.lib.AspectRenderer;
import arcaneresearch.client.lib.NotifyHandler;
import arcaneresearch.client.renderers.ScanPopupRenderer;
import arcaneresearch.common.items.tools.ItemSanityChecker;
import arcaneresearch.common.items.tools.ItemThaumometer;
import arcaneresearch.common.world.aura.AuraChunk;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;
@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public class HudHandler {
    private static final ArcaneLogger RENDER_LOGGER = ArcaneLogger.forCategory(ProfileCategory.RENDER);
    public static final Queue<KnowledgeGainTracker> knowledgeGainTrackers = new ConcurrentLinkedQueue<>();
    private static final Identifier HUD_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/gui/base_hud.png");
    
    private static final Identifier THAUMOMETER_FLASK =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/gui/thaumometer_flask.png");
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#######.#");
    private static final float MAX_VIS = 525.0f;

    private static final Identifier[] KNOW_TYPE = {
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/research/knowledge_theory.png"),
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/research/knowledge_observation.png")
    };
    private static final Identifier VIGNETTE_TEX =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/vignette.png");
    public static AuraChunk currentAura = new AuraChunk(null, (short) 0, 0.0f, 0.0f);
    public static float kgFade = 0f;
    private static int warpVignette = 0;
    private static float targetBrightness = 1.0f;
    private static float prevVignetteBrightness = 0.0f;
    private static ItemStack lastPickedItem = ItemStack.EMPTY;
    private static int lastPickedCount = 0;
    private static long lastPickedRecountTick = -1;
    public static final HudLayer WARP_VIGNETTE = graphics -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.isHidden()) return;
        float brightness = 1.0f - targetBrightness;
        prevVignetteBrightness += (brightness - prevVignetteBrightness) * 0.01f;
        if (prevVignetteBrightness <= 0.0f) return;
        float b = prevVignetteBrightness
                * (1.0f + Mth.sin(mc.player.tickCount / 2.0f) * 0.1f);
        int sw = graphics.guiWidth();
        int sh = graphics.guiHeight();
        float clamped = Math.min(1.0f, Math.max(0.0f, b));
        int tint = net.minecraft.util.ARGB.colorFromFloat(1.0f, clamped, clamped, clamped);
        graphics.blit(GuiPipeline.VIGNETTE, VIGNETTE_TEX, 0, 0, 0.0f, 0.0f, sw, sh, sw, sh, tint);
    };
    public static final HudLayer HUNGER_TINT = graphics -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.isHidden()) return;
        if (!mc.player.hasEffect(arcaneresearch.init.ModEffects.UNNATURAL_HUNGER.holder())) return;
        float pulse = 0.85f + 0.15f * (float) Math.sin(mc.player.tickCount * 0.05f);
        int alpha = (int) (0x55 * 0.35f * pulse);
        graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(),
                net.minecraft.util.ARGB.color(alpha, 0x481204));
    };
    public static final HudLayer ARCANERESEARCH_HUD = graphics -> {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.gui.hud.isHidden()) return;
        float partialTick = graphics.partialTicks();
        int yOffset = 0;
        int bottomOffset = 0;
        boolean holdingThaumometer = false;
        for (int hand = 0; hand < 2; hand++) {
            ItemStack stack = hand == 0 ? player.getMainHandItem() : player.getOffhandItem();
            if (stack.isEmpty()) continue;
            if (stack.getItem() instanceof ItemThaumometer) {
                renderThaumometerHud(graphics, mc, player, yOffset, partialTick);
                yOffset += 80;
                holdingThaumometer = true;
            } else if (stack.getItem() instanceof ItemSanityChecker) {
                renderSanityHud(graphics, mc, player, yOffset);
                yOffset += 76;
            }
        }
        RENDER_LOGGER.once("render.hud", LogLevel.DEBUG,
                "Arcane HUD overlay: thaumometer={}, knowledgeGains={}", holdingThaumometer, kgFade);
        if (false && holdingThaumometer) {
            renderScanTargetHud(graphics, mc, player, graphics.guiWidth(), graphics.guiHeight());
        }
        if (kgFade > 0f) {
            renderKnowledgeGains(graphics, mc, partialTick);
        }
    };

    public static final HudLayer NOTIFICATIONS = graphics -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.isHidden()) return;
        long time = System.nanoTime() / 1000000L;
        NotifyHandler.handleNotifications(graphics, time);
    };
    public static Identifier getKnowledgeTypeIcon(int ordinal) {
        if (ordinal < 0 || ordinal >= KNOW_TYPE.length) {
            return KNOW_TYPE[0];
        }
        return KNOW_TYPE[ordinal];
    }
    public static void tickKnowledgeGains() {
        if (knowledgeGainTrackers.isEmpty()) {
            if (kgFade > 0f) {
                kgFade--;
            }
            return;
        }
        kgFade += 10f;
        if (kgFade > 40f) {
            kgFade = 40f;
        }
        for (KnowledgeGainTracker current : knowledgeGainTrackers.toArray(new KnowledgeGainTracker[0])) {
            if (current.progress > 0) {
                current.progress--;
            } else {
                knowledgeGainTrackers.remove(current);
            }
        }
    }
    public static void tickWarpVignette() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.hasEffect(arcaneresearch.init.ModEffects.DEATH_GAZE.holder())) {
            warpVignette = 10;
        }
        try {
            if (warpVignette > 0) {
                --warpVignette;
                targetBrightness = 0.0f;
            } else {
                targetBrightness = 1.0f;
            }
        } catch (Exception ignored) {
        }
    }
    @SubscribeEvent
    public static void registerOverlays(RegisterHudLayersEvent event) {
        event.registerAboveAll(Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_hud"), ARCANERESEARCH_HUD);
        event.registerAboveAll(Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_warp_vignette"), WARP_VIGNETTE);
        event.registerAboveAll(Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_hunger_tint"), HUNGER_TINT);
        event.registerAboveAll(Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_notifications"), NOTIFICATIONS);
        Arcaneresearch.LOGGER.info("Registered Arcaneresearch HUD overlay");
    }
    private static ItemStack thaumonomiconIcon;

    private static ItemStack getThaumonomiconIcon() {
        if (thaumonomiconIcon == null || thaumonomiconIcon.isEmpty()) {
            thaumonomiconIcon = new ItemStack(ModItems.THAUMONOMICON.get());
        }
        return thaumonomiconIcon;
    }

    private static void renderKnowledgeGains(GuiGraphicsExtractor graphics, Minecraft mc, float partialTick) {
        int ww = mc.getWindow().getGuiScaledWidth();
        int hh = mc.getWindow().getGuiScaledHeight();
        // 1.20.1 faded the book icon with setShaderColor(1,1,1, kgFade/40f).
        // 26.4's item atlas blit has no colour, so the icon goes through the
        // picture-in-picture path that can submit per-vertex alpha.
        float fade = Math.max(0f, Math.min(1f, kgFade / 40f));
        if (fade > 0.01f) {
            arcaneresearch.client.lib.FadedItemPipState.submit(
                    graphics, getThaumonomiconIcon(), fade, ww - 17, hh - 17);
        }
        int depth = 0;
        for (KnowledgeGainTracker current : knowledgeGainTrackers.toArray(new KnowledgeGainTracker[0])) {
            Random rand = new Random(current.seed);
            float s = 16f;
            float x = ww / 4f + rand.nextInt(32);
            float y = hh / 3f + rand.nextInt(32);
            if (current.progress < current.max * 0.66f) {
                float q = (current.progress - partialTick) / (current.max * 0.66f);
                s *= q;
                float m = (float) Math.sin(q * Math.PI - Math.PI / 2) * 0.5f + 0.5f;
                y *= m;
                float d = (float) Math.sin(m * Math.PI * 0.5);
                x *= d;
            } else {
                float wot = current.max - current.progress + partialTick;
                float wot2 = wot / (current.max * 0.33f);
                float m = (float) Math.sin(wot2 * Math.PI * 2 - Math.PI / 2) * 0.5f + 1.5f;
                if (wot2 < 0.5f) {
                    s *= wot2 * 2f;
                }
                s *= m;
            }
            float xx = ww - 12 + rand.nextInt(8) - x;
            float yy = hh - 12 + rand.nextInt(8) - y;
            Player hudPlayer = mc.player;
            if (current.sparks && hudPlayer != null
                    && hudPlayer.getRandom().nextInt((int) (1.0f + current.progress / (float) current.max * 10.0f)) == 0) {
                net.minecraft.util.RandomSource prand = hudPlayer.getRandom();
                float r = 1.0f;
                float g = (189 + prand.nextInt(67)) / 255.0f;
                float b = (64 + prand.nextInt(192)) / 255.0f;
                FXDispatcher.INSTANCE.drawSimpleSparkleGui(prand,
                        xx + prand.nextGaussian() * 5.0, yy + prand.nextGaussian() * 5.0,
                        prand.nextGaussian(), prand.nextGaussian(),
                        24.0f, r, g, b, prand.nextInt(5), 0.9f, -1.0f);
            }
            graphics.pose().pushMatrix();
            graphics.pose().translate(xx + 8, yy + 8);
            graphics.pose().rotate((float) Math.toRadians(84 + rand.nextInt(12)));
            float half = s / 2f;
            graphics.blit(GuiPipeline.TEXTURED, KNOW_TYPE[current.type.ordinal()], (int) -half, (int) -half, 0, 0, (int) s, (int) s, 16, 16, 16, 16,
                    net.minecraft.util.ARGB.color((int) (255.0f * kgFade / 40.0f), 0xFFFFFF));
            if (current.category != null && current.category.hasIcon()) {
                int cs = (int) (s * 0.75f);
                GuiRenderHelper.renderCategoryIcon(graphics,
                        current.category, -cs / 2, -cs / 2, cs);
            }
            float flash = 0f;
            if (current.progress > current.max * 0.9f) {
                flash = (current.max - current.progress + partialTick) / (current.max * 0.1f);
            } else if (current.progress < current.max * 0.1f) {
                flash = 1f - (current.progress - partialTick) / (current.max * 0.1f);
            }
            if (flash > 0f && flash <= 1f) {
                int flashSize = (int) (64f * (0.25f + 0.25f
                        * (float) Math.sin(flash * Math.PI * 2 - Math.PI / 2)));
                graphics.blit(GuiPipeline.TEXTURED, KNOW_TYPE[current.type.ordinal()], -flashSize / 2, -flashSize / 2, 0, 0, flashSize, flashSize, 16, 16, 16, 16,
                        net.minecraft.util.ARGB.colorFromFloat(0.5f * (1f - flash * 0.5f), 1f, 0.9f, 0.5f));
            }
            graphics.pose().popMatrix();
            depth++;
        }
    }
    private static void renderThaumometerHud(GuiGraphicsExtractor graphics, Minecraft mc, Player player,
                                             int yOffset, float partialTicks) {
        float base = Math.clamp(currentAura != null ? currentAura.getBase() : 100, 0, MAX_VIS) / MAX_VIS;
        float vis = Math.clamp(currentAura != null ? currentAura.getVis() : 50, 0, MAX_VIS) / MAX_VIS;
        float flux = Math.clamp(currentAura != null ? currentAura.getFlux() : 10, 0, MAX_VIS) / MAX_VIS;
        float count = player.tickCount + partialTicks;
        float count2 = player.tickCount / 3f + partialTicks;
        if (flux + vis > 1f) {
            float m = 1f / (flux + vis);
            base *= m;
            vis *= m;
            flux *= m;
        }
        graphics.pose().pushMatrix();
        graphics.pose().translate(2, yOffset);
        if (vis > 0f) {
            float start = 10f + (1f - vis) * 64f;
            graphics.pose().pushMatrix();
            graphics.pose().translate(5, start);
            graphics.pose().scale(1f, vis);
            graphics.blit(GuiPipeline.TEXTURED, HUD_TEXTURE, 0, 0, 96, 0, 8, 64, 192, 128,
                    net.minecraft.util.ARGB.colorFromFloat(1f, 0.7f, 0.4f, 0.9f));
            graphics.pose().popMatrix();
            graphics.blit(GuiPipeline.NAUSEA_OVERLAY, HUD_TEXTURE, 5, (int) start, 176, (int) (count % 64), 8, (int) (vis * 64), 192, 128,
                    net.minecraft.util.ARGB.colorFromFloat(1f, 0.5f, 0.5f, 0.5f));
            if (player.isShiftKeyDown()) {
                graphics.pose().pushMatrix();
                graphics.pose().translate(16, start);
                graphics.pose().scale(0.5f, 0.5f);
                graphics.text(mc.font, DECIMAL_FORMAT.format(currentAura != null ? currentAura.getVis() : 0),
                        0, 0, 0xFFEE99FF, false);
                graphics.pose().popMatrix();
                }
        }
        if (flux > 0f) {
            float start = 10f + (1f - flux - vis) * 64f;
            graphics.pose().pushMatrix();
            graphics.pose().translate(5, start);
            graphics.pose().scale(1f, flux);
            graphics.blit(GuiPipeline.TEXTURED, HUD_TEXTURE, 0, 0, 96, 0, 8, 64, 192, 128,
                    net.minecraft.util.ARGB.colorFromFloat(1f, 0.25f, 0.1f, 0.3f));
            graphics.pose().popMatrix();
            graphics.blit(GuiPipeline.NAUSEA_OVERLAY, HUD_TEXTURE, 5, (int) start, 184, (int) (64 - count2 % 64), 8, (int) (flux * 64), 192, 128,
                    net.minecraft.util.ARGB.colorFromFloat(1f, 0.35f, 0.2f, 0.5f));
            if (player.isShiftKeyDown()) {
                graphics.pose().pushMatrix();
                graphics.pose().translate(16, start - 4);
                graphics.pose().scale(0.5f, 0.5f);
                graphics.text(mc.font, DECIMAL_FORMAT.format(currentAura != null ? currentAura.getFlux() : 0),
                        0, 0, 0xFFAA33BB, false);
                graphics.pose().popMatrix();
                }
        }
        graphics.blit(GuiPipeline.TEXTURED, THAUMOMETER_FLASK, 1, 1, 0, 0, 16, 80, 16, 80);
        graphics.blit(GuiPipeline.TEXTURED, HUD_TEXTURE, 2, (int) (8 + (1 - base) * 64), 88, 84, 14, 5, 192, 128);
        graphics.pose().popMatrix();
    }
    /**
     * @deprecated unused legacy HUD; kept for reference. {@link ScanPopupRenderer#getCurrentReading(Player)}
     *             is the current model.
     */
    @Deprecated(forRemoval = true)
    private static void renderScanTargetHud(GuiGraphicsExtractor graphics, Minecraft mc, Player player,
                                            int screenWidth, int screenHeight) {
        AspectList tags = ScanPopupRenderer.getCurrentAspects(player);
        if (tags == null || tags.size() == 0) {
            return;
        }
        Object target = ScanPopupRenderer.getCurrentTarget(player);
        boolean scannable = false;
        try {
            scannable = target != null && ScanningManager.isThingStillScannable(player, target);
        } catch (Exception ignored) {
        }
        int cx = screenWidth / 2;
        int y = screenHeight / 2 + 12;
        Component status = Component.translatable(scannable ? "arcaneresearch.hud.scan_new" : "arcaneresearch.hud.scan_known");
        int sw = mc.font.width(status);
        graphics.text(mc.font, status, cx - sw / 2, y, scannable ? 0xFF55FFFF : 0xFFAAAAAA, true);
        y += 10;
        java.util.List<Aspect> aspects = java.util.Arrays.asList(tags.getAspectsSortedByAmount());
        final int perRow = 8;
        final int pitch = 20;
        for (int row = 0; row * perRow < aspects.size(); row++) {
            int from = row * perRow;
            int to = Math.min(aspects.size(), from + perRow);
            java.util.List<Aspect> slice = aspects.subList(from, to);
            int rowWidth = slice.size() * pitch - (pitch - 16);
            int x = cx - rowWidth / 2;
            for (Aspect aspect : slice) {
                AspectRenderer.drawAspect(graphics, x, y, aspect, tags.getAmount(aspect));
                x += pitch;
            }
            y += 20;
        }
    }
    private static void renderSanityHud(GuiGraphicsExtractor graphics, Minecraft mc, Player player, int yOffset) {
        arcaneresearch.api.capabilities.IPlayerWarp warp =
                arcaneresearch.api.capabilities.ArcaneresearchCapabilities.getWarp(player);
        int p = warp != null ? warp.get(arcaneresearch.api.capabilities.IPlayerWarp.EnumWarpType.PERMANENT) : 0;
        int s = warp != null ? warp.get(arcaneresearch.api.capabilities.IPlayerWarp.EnumWarpType.NORMAL) : 0;
        int t = warp != null ? warp.get(arcaneresearch.api.capabilities.IPlayerWarp.EnumWarpType.TEMPORARY) : 0;
        float tw = p + s + t;
        float mod = 1f;
        if (tw > 100f) {
            mod = 100f / tw;
            tw = 100f;
        }
        int gap = (int) ((100f - tw) / 100f * 48f);
        int wt = (int) (t / 100f * 48f * mod);
        int ws = (int) (s / 100f * 48f * mod);
        graphics.pose().pushMatrix();
        graphics.pose().translate(0, yOffset);
        graphics.blit(GuiPipeline.TEXTURED, HUD_TEXTURE, 1, 1, 104, 0, 20, 76, 192, 128);
        if (t > 0) {
            graphics.blit(GuiPipeline.TEXTURED, HUD_TEXTURE, 7, 21 + gap, 144, gap, 8, wt + gap, 192, 128,
                    net.minecraft.util.ARGB.colorFromFloat(1f, 1f, 0.5f, 1f));
        }
        if (s > 0) {
            graphics.blit(GuiPipeline.TEXTURED, HUD_TEXTURE, 7, 21 + wt + gap, 144, wt + gap, 8, wt + ws + gap, 192, 128,
                    net.minecraft.util.ARGB.colorFromFloat(1f, 0.75f, 0f, 0.75f));
        }
        if (p > 0) {
            graphics.blit(GuiPipeline.TEXTURED, HUD_TEXTURE, 7, 21 + wt + ws + gap, 144, wt + ws + gap, 8, 48, 192, 128,
                    net.minecraft.util.ARGB.colorFromFloat(1f, 0.5f, 0f, 0.5f));
        }
        graphics.blit(GuiPipeline.TEXTURED, HUD_TEXTURE, 1, 1, 124, 0, 20, 76, 192, 128);
        if (tw >= 100f) {
            java.util.Random rng = new java.util.Random();
            graphics.pose().pushMatrix();
            graphics.pose().scale(0.75f, 0.75f);
            graphics.blit(GuiPipeline.TEXTURED, HUD_TEXTURE, 3 + rng.nextInt(2), 3 + rng.nextInt(2), 152, 0, 20, 16, 192, 128);
            graphics.pose().popMatrix();
        }
        graphics.pose().popMatrix();
    }
    private static void drawColoredRect(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
        graphics.fill(x, y, x + width, y + height, color);
    }
    private static void drawColoredRect(GuiGraphicsExtractor graphics, int x, int y, int width, int height,
                                        int color, float alpha) {
        int a = (int) (((color >> 24) & 0xFF) * alpha);
        int finalColor = (a << 24) | (color & 0x00FFFFFF);
        graphics.fill(x, y, x + width, y + height, finalColor);
    }
    public static void updateAura(AuraChunk aura) {
        currentAura = aura;
    }
    public static void updateAura(float base, float vis, float flux) {
        if (currentAura == null) {
            currentAura = new AuraChunk(null, (short) 0, vis, flux);
        }
        currentAura.setBase((short) base);
        currentAura.setVis(vis);
        currentAura.setFlux(flux);
    }
    public static class KnowledgeGainTracker {
        final IPlayerKnowledge.EnumKnowledgeType type;
        final ResearchCategory category;
        final int max;
        final long seed;
        int progress;
        boolean sparks;
        public KnowledgeGainTracker(IPlayerKnowledge.EnumKnowledgeType type, ResearchCategory category,
                                    int progress, long seed) {
            this.sparks = false;
            this.type = type;
            this.category = category;
            if (type == IPlayerKnowledge.EnumKnowledgeType.THEORY) {
                progress += 10;
            }
            this.progress = progress;
            this.max = progress;
            this.seed = seed;
        }
    }
}
