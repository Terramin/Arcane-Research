package arcaneresearch.client.gui.screens;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.crafting.IArcaneRecipe;
import arcaneresearch.common.items.wands.FocusManager;
import arcaneresearch.common.lib.crafting.ArcaneresearchCraftingManager;
import arcaneresearch.common.menu.ArcaneWorkbenchMenu;
public class ArcaneWorkbenchScreen extends AbstractContainerScreen<ArcaneWorkbenchMenu> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/gui/arcaneworkbench.png");
    private static final int[] ASPECT_COLORS = {
            Aspect.AIR.getColor(),
            Aspect.FIRE.getColor(),
            Aspect.WATER.getColor(),
            Aspect.EARTH.getColor(),
            Aspect.ORDER.getColor(),
            Aspect.ENTROPY.getColor()
    };
    public ArcaneWorkbenchScreen(ArcaneWorkbenchMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 190, 234);
        this.titleLabelY = 6;
        this.inventoryLabelX = 16;
        this.inventoryLabelY = 140;
    }
    @Override
    public void extractBackground(@NotNull GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
        assert this.minecraft != null;
        IArcaneRecipe recipe = ArcaneresearchCraftingManager.findMatchingArcaneRecipe(
                menu.getCraftMatrix(), this.minecraft.player);
        AspectList crystals = null;
        if (recipe != null) {
            crystals = recipe.getCrystals();
        }
        if (crystals != null && crystals.size() > 0 && this.minecraft.player != null) {
            float ticks = (this.minecraft.player.tickCount % 360) + graphics.partialTicks();
            for (Aspect aspect : crystals.getAspects()) {
                int slotIndex = getAspectSlotIndex(aspect);
                if (slotIndex >= 0) {
                    float centerX = x + ArcaneWorkbenchMenu.CRYSTAL_X[slotIndex] + 7.5f;
                    float centerY = y + ArcaneWorkbenchMenu.CRYSTAL_Y[slotIndex] + 8.0f;
                    int color = aspect.getColor();
                    int tint = ARGB.colorFromFloat(0.33f,
                            ((color >> 16) & 0xFF) / 255.0f,
                            ((color >> 8) & 0xFF) / 255.0f,
                            (color & 0xFF) / 255.0f);
                    graphics.pose().pushMatrix();
                    graphics.pose().translate(centerX, centerY);
                    graphics.pose().rotate((float) Math.toRadians(slotIndex * 60 + ticks));
                    graphics.pose().scale(0.5f, 0.5f);
                    graphics.blit(GuiPipeline.TEXTURED, TEXTURE, -32, -32, 192, 0, 64, 64, 256, 256, tint);
                    graphics.pose().popMatrix();
                }
            }
        }
    }
    @Override
    protected void extractLabels(@NotNull GuiGraphicsExtractor graphics) {
        int auraVis = menu.getAuraVis();
        assert this.minecraft != null;
        IArcaneRecipe recipe = ArcaneresearchCraftingManager.findMatchingArcaneRecipe(
                menu.getCraftMatrix(), this.minecraft.player);
        int visCost = 0;
        int discount = 0;
        if (recipe != null) {
            float discountPct = FocusManager.getTotalVisDiscount(this.minecraft.player);
            discount = (int) (discountPct * 100);
            visCost = ArcaneWorkbenchMenu.getDiscountedVisCost(recipe, this.minecraft.player);
        }
        graphics.pose().pushMatrix();
        graphics.pose().translate(168, 46);
        graphics.pose().scale(0.5f, 0.5f);
        String availText = auraVis + " " + Component.translatable("gui.arcaneresearch.workbench.available").getString();
        int textWidth = this.font.width(availText);
        int textColor = 0xFF000000 | ((auraVis < visCost) ? 0xEE6E6E : 0x6E6EEE);
        graphics.text(this.font, availText, -textWidth / 2, 0, textColor, true);
        graphics.pose().popMatrix();
        if (visCost > 0) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(168, 38);
            graphics.pose().scale(0.5f, 0.5f);
            String costText = visCost + " " + Component.translatable("gui.arcaneresearch.workbench.cost").getString();
            if (discount > 0) {
                costText += " (" + discount + "% " + Component.translatable("gui.arcaneresearch.workbench.discount").getString() + ")";
            }
            textWidth = this.font.width(costText);
            graphics.text(this.font, costText, -textWidth / 2, 0, 0xFFC0FFFF, true);
            graphics.pose().popMatrix();
            if (auraVis < visCost) {
                graphics.fill(159, 63, 177, 81, 0x80000000);
            }
        }
    }
    private int getAspectSlotIndex(Aspect aspect) {
        for (int i = 0; i < ArcaneWorkbenchMenu.PRIMAL_ASPECTS.length; i++) {
            if (ArcaneWorkbenchMenu.PRIMAL_ASPECTS[i] == aspect) {
                return i;
            }
        }
        return -1;
    }
}
