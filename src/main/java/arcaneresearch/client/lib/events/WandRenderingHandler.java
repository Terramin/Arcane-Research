package arcaneresearch.client.lib.events;
import net.minecraft.client.gui.GuiPipeline;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.client.event.RenderHudEvent;

import arcaneresearch.api.wands.IFocusHost;
import arcaneresearch.api.wands.FocusItem;
import arcaneresearch.client.renderers.ArchitectOverlayRenderer;
import arcaneresearch.common.items.casters.ItemFocusPouch;
import arcaneresearch.common.lib.network.PacketHandler;
import arcaneresearch.common.lib.network.wand.PacketWandFocusChangeToServer;
import top.theillusivec4.curios.api.CuriosApi;
import java.util.HashMap;
import java.util.TreeMap;
public class WandRenderingHandler {
    static float radialHudScale = 0.0F;
    public static boolean leftMouseDown = false;
    public static ItemStack heldWand(Player player) {
        ItemStack main = player.getMainHandItem();
        if (main != null && !main.isEmpty() && main.getItem() instanceof IFocusHost) {
            return main;
        }
        ItemStack off = player.getOffhandItem();
        if (off != null && !off.isEmpty() && off.getItem() instanceof IFocusHost) {
            return off;
        }
        return ItemStack.EMPTY;
    }    final Identifier radialTex = Identifier.parse("arcaneresearch:textures/misc/radial.png");
    final Identifier radial2Tex = Identifier.parse("arcaneresearch:textures/misc/radial2.png");
    TreeMap<String, Integer> foci = new TreeMap<>();
    HashMap<String, ItemStack> fociItem = new HashMap<>();
    HashMap<String, Boolean> fociHover = new HashMap<>();
    HashMap<String, Float> fociScale = new HashMap<>();
    long lastTime = 0L;
    boolean lastState = false;
    boolean centerArmed = false;
    boolean centerRemoveHover = false;
    private static void drawSpinningRing(GuiGraphicsExtractor graphics, Identifier texture,
                                         int cx, int cy, float size, float spin) {
        if (size <= 0.5F) {
            return;
        }
        graphics.pose().pushMatrix();
        graphics.pose().translate(cx, cy);
        graphics.pose().rotate((float) Math.toRadians(spin));
        int s = (int) size;
        graphics.blit(GuiPipeline.TEXTURED, texture, -s / 2, -s / 2, 0, 0, s, s, s, s,
                net.minecraft.util.ARGB.colorFromFloat(0.78F, 0.5F, 0.5F, 0.5F));
        graphics.pose().popMatrix();
    }
    private static boolean isValidFocus(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof FocusItem)) {
            return false;
        }
        return !(stack.getItem() instanceof arcaneresearch.common.items.casters.ItemFocus)
                || arcaneresearch.common.items.casters.ItemFocus.getPackage(stack) != null;
    }

    public void handleFociRadial(Minecraft mc, long time, RenderHudEvent event) {
        if (mc.player == null || heldWand(mc.player).isEmpty()) {
            if (!KeyHandler.radialActive && radialHudScale <= 0.0F) {
                return;
            }
        }
        if (!KeyHandler.radialActive && radialHudScale <= 0.0F) {
            return;
        }
        if (KeyHandler.radialActive) {
            if (mc.gui.screen() != null) {
                KeyHandler.radialActive = false;
                KeyHandler.radialLock = true;
                return;
            }
            if (radialHudScale == 0.0F) {
                this.foci.clear();
                this.fociItem.clear();
                this.fociHover.clear();
                this.fociScale.clear();
                this.centerArmed = false;
                int pouchcount = 0;
                Player player = mc.player;
                if (player != null) {
                    java.util.List<ItemStack> pouches = new java.util.ArrayList<>();
                    try {
                        CuriosApi.getCuriosInventory(player).ifPresent(handler -> handler.getCurios()
                                .forEach((slotId, slotHandler) -> {
                                    for (int i = 0; i < slotHandler.getStacks().getSlots(); i++) {
                                        ItemStack worn = slotHandler.getStacks().getStackInSlot(i);
                                        if (!worn.isEmpty() && worn.getItem() instanceof ItemFocusPouch) {
                                            pouches.add(worn);
                                        }
                                    }
                                }));
                    } catch (Exception ignored) {
                    }
                    for (ItemStack pouchStack : pouches) {
                        pouchcount++;
                        int q = 0;
                        for (ItemStack item : ((ItemFocusPouch) pouchStack.getItem()).getInventory(pouchStack)) {
                            if (isValidFocus(item)) {
                                FocusItem basic = (FocusItem) item.getItem();
                                putFocus(basic.getSortingHelper(item), item, q + pouchcount * 1000);
                            }
                            q++;
                        }
                    }
                    for (int a = 0; a < player.getInventory().getNonEquipmentItems().size(); a++) {
                        ItemStack item = player.getInventory().getNonEquipmentItems().get(a);
                        if (isValidFocus(item)) {
                            FocusItem basic = (FocusItem) item.getItem();
                            putFocus(basic.getSortingHelper(item), item, a);
                        }
                        if (!item.isEmpty() && item.getItem() instanceof ItemFocusPouch) {
                            pouchcount++;
                            int q = 0;
                            for (ItemStack in : ((ItemFocusPouch) item.getItem()).getInventory(item)) {
                                if (isValidFocus(in)) {
                                    FocusItem basic = (FocusItem) in.getItem();
                                    putFocus(basic.getSortingHelper(in), in, q + pouchcount * 1000);
                                }
                                q++;
                            }
                        }
                    }
                    if (!this.foci.isEmpty()) {
                        mc.mouseHandler.releaseMouse();
                    }
                }
            }
        } else if (mc.gui.screen() == null && this.lastState && mc.isWindowActive()) {
            mc.mouseHandler.grabMouse();
            this.lastState = false;
        }
        GuiGraphicsExtractor graphics = event.getGuiGraphics();
        int sw = event.getGuiGraphics().guiWidth();
        int sh = event.getGuiGraphics().guiHeight();
        renderFocusRadialHUD(mc, graphics, sw, sh, time, mc.getDeltaTracker().getGameTimeDeltaPartialTick(true));
        if (time > this.lastTime) {
            for (String key : this.fociHover.keySet()) {
                if (Boolean.TRUE.equals(this.fociHover.get(key))) {
                    if (!KeyHandler.radialActive && !KeyHandler.radialLock && mc.player != null) {
                        PacketHandler.sendToServer(new PacketWandFocusChangeToServer(mc.player, key));
                        KeyHandler.radialLock = true;
                    }
                    if (this.fociScale.get(key) < 1.3F) {
                        this.fociScale.put(key, this.fociScale.get(key) + 0.025F);
                    }
                    continue;
                }
                if (this.fociScale.get(key) > 1.0F) {
                    this.fociScale.put(key, this.fociScale.get(key) - 0.025F);
                }
            }
            if (this.centerRemoveHover && !KeyHandler.radialActive
                    && !KeyHandler.radialLock && mc.player != null) {
                this.centerRemoveHover = false;
                this.centerArmed = false;
                KeyHandler.radialLock = true;
                PacketHandler.sendToServer(new PacketWandFocusChangeToServer(mc.player, "REMOVE"));
            }
            if (!KeyHandler.radialActive) {
                for (String key : this.fociHover.keySet()) {
                    this.fociHover.put(key, false);
                }
            }
            if (!KeyHandler.radialActive) {
                radialHudScale -= 0.05F;
            } else if (radialHudScale < 1.0F) {
                radialHudScale += 0.05F;
            }
            if (radialHudScale > 1.0F) {
                radialHudScale = 1.0F;
            }
            if (radialHudScale < 0.0F) {
                radialHudScale = 0.0F;
                KeyHandler.radialLock = false;
            }
            this.lastTime = time + 5L;
            this.lastState = KeyHandler.radialActive;
        }
    }
    private void putFocus(String key, ItemStack item, int slot) {
        if (key == null || key.isEmpty()) {
            key = item.isEmpty() ? String.valueOf(slot) : item.getHoverName().getString() + "#" + slot;
        }
        this.foci.put(key, slot);
        this.fociItem.put(key, item.copy());
        this.fociScale.put(key, 1.0F);
        this.fociHover.put(key, false);
    }
    private void renderFocusRadialHUD(Minecraft mc, GuiGraphicsExtractor graphics, int sw, int sh,
                                      long time, float partialTicks) {
        ItemStack wandStack = mc.player == null ? ItemStack.EMPTY : heldWand(mc.player);
        if (mc.player == null || !(wandStack.getItem() instanceof IFocusHost wand)) {
            return;
        }
        FocusItem focus = wand.getFocus(wandStack);
        double mouseX = mc.mouseHandler.getScaledXPos(mc.getWindow());
        double mouseY = mc.mouseHandler.getScaledYPos(mc.getWindow());
        boolean clicked = leftMouseDown;
        if (this.fociItem.isEmpty() && focus == null) {
            return;
        }
        graphics.pose().pushMatrix();
        graphics.pose().translate(0.0F, 0.0F);
        int cx = sw / 2;
        int cy = sh / 2;
        float width = 16.0F + this.fociItem.size() * 2.5F;
        float spin = partialTicks + (mc.player.tickCount % 720) / 2.0F;
        drawSpinningRing(graphics, this.radialTex, cx, cy, width * 2.75F * radialHudScale, spin);
        drawSpinningRing(graphics, this.radial2Tex, cx, cy, width * 2.55F * radialHudScale, -spin);
        ItemStack tooltipStack = null;
        if (focus != null) {
            ItemStack item = wand.getFocusStack(wandStack).copy();
            graphics.item(item, cx - 8, cy - 8);
            int mx = (int) (mouseX - cx);
            int my = (int) (mouseY - cy);
            boolean centerHover = mx >= -10 && mx <= 10 && my >= -10 && my <= 10;
            if (centerHover) {
                tooltipStack = item;
            }
            if (!centerHover) {
                this.centerArmed = true;
            }
            this.centerRemoveHover = centerHover && this.centerArmed
                    && KeyHandler.radialActive && !KeyHandler.radialLock;
        } else {
            this.centerRemoveHover = false;
        }
        float currentRot = -90.0F * radialHudScale;
        if (!this.fociItem.isEmpty()) {
            float pieSlice = 360.0F / this.fociItem.size();
            String key = this.foci.firstKey();
            for (int a = 0; a < this.fociItem.size(); a++) {
                double xx = Mth.cos(currentRot / 180.0F * (float) Math.PI) * width * radialHudScale;
                double yy = Mth.sin(currentRot / 180.0F * (float) Math.PI) * width * radialHudScale;
                currentRot += pieSlice;
                float scale = this.fociScale.get(key);
                int ix = (int) (cx + xx) - 8;
                int iy = (int) (cy + yy) - 8;
                graphics.pose().pushMatrix();
                graphics.pose().translate((float) (cx + xx), (float) (cy + yy));
                graphics.pose().scale(scale, scale);
                graphics.pose().translate((float) -(cx + xx), (float) -(cy + yy));
                ItemStack item = this.fociItem.get(key).copy();
                graphics.item(item, ix, iy);
                graphics.pose().popMatrix();
                if (!KeyHandler.radialLock && KeyHandler.radialActive) {
                    int mx = (int) (mouseX - cx - xx);
                    int my = (int) (mouseY - cy - yy);
                    if (mx >= -10 && mx <= 10 && my >= -10 && my <= 10) {
                        this.fociHover.put(key, true);
                        tooltipStack = this.fociItem.get(key);
                        if (clicked && mc.player != null) {
                            KeyHandler.radialActive = false;
                            KeyHandler.radialLock = true;
                            PacketHandler.sendToServer(new PacketWandFocusChangeToServer(mc.player, key));
                            break;
                        }
                    } else {
                        this.fociHover.put(key, false);
                    }
                }
                key = this.foci.higherKey(key);
                if (key == null) {
                    break;
                }
            }
        }
        if (tooltipStack != null) {
            graphics.setTooltipForNextFrame(mc.font, tooltipStack, (int) mouseX, (int) mouseY);
        }
        graphics.pose().popMatrix();
    }
    public boolean handleArchitectOverlay(com.mojang.blaze3d.vertex.PoseStack poseStack,
                                          Player player, ItemStack stack, BlockHitResult fallback, float partialTicks,
                                          net.minecraft.client.renderer.SubmitNodeCollector collector) {
        return ArchitectOverlayRenderer.renderArchitect(poseStack, player, stack, partialTicks, collector);
    }
}
