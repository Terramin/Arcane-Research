package arcaneresearch.client.lib.events;
import net.minecraft.client.gui.GuiPipeline;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.wands.IFocusPicker;
import arcaneresearch.api.wands.IFocusHost;
import arcaneresearch.api.wands.FocusItem;
import arcaneresearch.common.config.ModConfig;
import arcaneresearch.common.items.wands.FocusManager;
import java.text.DecimalFormat;
import java.util.HashMap;
public class WandHudHandler {
    public static AspectList currentAura = new AspectList();
    final Identifier hudTex = Identifier.parse("arcaneresearch:textures/gui/base_hud.png");
    HashMap<Integer, AspectList> oldvals = new HashMap<>();
    long nextsync = 0L;
    DecimalFormat secondsFormatter = new DecimalFormat("#######.#");
    ItemStack lastItem = null;
    int lastCount = 0;
    long lastTradeSync = 0L;
    public void renderCastingWandHud(Minecraft mc, GuiGraphicsExtractor graphics, float partialTicks,
                                     Player player, long time, ItemStack wandstack) {
        if (!(wandstack.getItem() instanceof IFocusHost wand)) {
            return;
        }
        int selected = player.getInventory().getSelectedSlot();
        if (!this.oldvals.containsKey(selected)) {
            this.oldvals.put(selected, wand.getAllVis(wandstack));
        } else if (this.nextsync <= time) {
            this.oldvals.put(selected, wand.getAllVis(wandstack));
            this.nextsync = time + 1000L;
        }
        int h = mc.getWindow().getGuiScaledHeight();
        int dialY = ModConfig.CONFIG_GRAPHICS.dialBottom ? h - 32 : 0;
        graphics.pose().pushMatrix();
        graphics.pose().translate(0.0F, dialY);
        graphics.pose().pushMatrix();
        graphics.pose().scale(0.5F, 0.5F);
        graphics.blit(GuiPipeline.TEXTURED, this.hudTex, 0, 0, 0, 0, 64, 64, 192, 128);
        graphics.pose().popMatrix();
        graphics.pose().translate(16.0F, 16.0F);
        int max = wand.getMaxVis(wandstack);
        FocusItem focus = wand.getFocus(wandstack);
        ItemStack focusStack = wand.getFocusStack(wandstack);
        int count = 0;
        AspectList aspects = wand.getAllVis(wandstack);
        AspectList old = this.oldvals.get(selected);
        for (Aspect aspect : aspects.getAspects()) {
            int amt = aspects.getAmount(aspect);
            graphics.pose().pushMatrix();
            if (!ModConfig.CONFIG_GRAPHICS.dialBottom) {
                graphics.pose().rotate((float) Math.toRadians(90.0F));
            }
            graphics.pose().rotate((float) Math.toRadians(-15 + count * 24));
            graphics.pose().translate(0.0F, -32.0F);
            graphics.pose().scale(0.5F, 0.5F);
            int loc = max > 0 ? (int) (30.0F * amt / max) : 0;
            int color = aspect.getColor();
            int tint = net.minecraft.util.ARGB.colorFromFloat(0.8F,
                    (color >> 16 & 255) / 255.0F,
                    (color >> 8 & 255) / 255.0F,
                    (color & 255) / 255.0F);
            graphics.blit(GuiPipeline.TEXTURED, this.hudTex, -4, 35 - loc, 80, 42, 8, loc, 192, 128, tint);
            graphics.blit(GuiPipeline.TEXTURED, this.hudTex, -8, -3, 80, 0, 16, 42, 192, 128);
            int sh = 0;
            if (focus != null && !focusStack.isEmpty()
                    && focus.getVisCost(focusStack).getAmount(aspect) > 0) {
                graphics.blit(GuiPipeline.TEXTURED, this.hudTex, -4, -8, 96, 74, 8, 8, 192, 128);
                sh = 8;
            }
            if (old != null) {
                if (old.getAmount(aspect) > amt) {
                    graphics.blit(GuiPipeline.TEXTURED, this.hudTex, -4, -8 - sh, 88, 74, 8, 8, 192, 128);
                } else if (old.getAmount(aspect) < amt) {
                    graphics.blit(GuiPipeline.TEXTURED, this.hudTex, -4, -8 - sh, 80, 74, 8, 8, 192, 128);
                }
            }
            if (player.isCrouching()) {
                graphics.pose().rotate((float) Math.toRadians(-90.0F));
                graphics.pose().pushMatrix();
                graphics.pose().translate(0.0F, 0.0F);
                graphics.text(mc.font, String.valueOf(amt), -32, -4, 0xFFFFFFFF, true);
                if (focus != null && !focusStack.isEmpty()
                        && focus.getVisCost(focusStack).getAmount(aspect) > 0) {
                    float mod = wand.getConsumptionModifier(wandstack, player, aspect, false);
                    String msg = this.secondsFormatter.format(focus.getVisCost(focusStack)
                            .getAmount(aspect) * mod);
                    graphics.text(mc.font, msg, 8, -4, 0xFFFFFFFF, true);
                }
                graphics.pose().popMatrix();
            }
            graphics.pose().popMatrix();
            count++;
        }
        if (focus != null) {
            ItemStack picked = ItemStack.EMPTY;
            if (focus instanceof IFocusPicker picker) {
                picked = picker.getPickedBlock(wandstack);
                if (!picked.isEmpty()) {
                    renderWandTradeHud(mc, graphics, partialTicks, player, time, picked);
                }
            }
            if (picked.isEmpty()) {
                graphics.pose().pushMatrix();
                graphics.pose().translate(-24.0F, -24.0F);
                graphics.item(wand.getFocusStack(wandstack), 16, 16);
                graphics.pose().popMatrix();
                float cooldown = FocusManager.getCooldown(player);
                if (cooldown > 0.0F) {
                    String secs = this.secondsFormatter.format(cooldown) + "s";
                    int w = mc.font.width(secs) / 2;
                    graphics.pose().pushMatrix();
                    graphics.pose().scale(0.5F, 0.5F);
                    graphics.pose().translate(0.0F, 0.0F);
                    graphics.text(mc.font, secs, -w, -4, 0xFFFFFFFF, true);
                    graphics.pose().popMatrix();
                }
            }
        }
        graphics.pose().popMatrix();
    }
    public void renderWandTradeHud(Minecraft mc, GuiGraphicsExtractor graphics, float partialTicks,
                                   Player player, long time, ItemStack picked) {
        if (picked.isEmpty()) {
            return;
        }
        int amount = this.lastCount;
        if (this.lastItem == null || !ItemStack.isSameItem(picked, this.lastItem)
                || time - this.lastTradeSync > 1000L) {
            amount = 0;
            for (ItemStack is : player.getInventory().getNonEquipmentItems()) {
                if (!is.isEmpty() && ItemStack.isSameItem(is, picked)) {
                    amount += is.getCount();
                }
            }
            this.lastItem = picked.copy();
            this.lastTradeSync = time;
        }
        this.lastCount = amount;
        graphics.item(picked, -8, -8);
        String am = String.valueOf(amount);
        int sw = mc.font.width(am);
        graphics.pose().pushMatrix();
        graphics.pose().translate(0.0F, -mc.font.lineHeight);
        graphics.pose().scale(0.5F, 0.5F);
        graphics.text(mc.font, am, 16 - sw, 24, 0xFFFFFFFF, true);
        graphics.pose().popMatrix();
    }
    public void renderAspectsInGui(AbstractContainerScreen<?> gui, Player player) {
    }
}
