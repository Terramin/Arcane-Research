package arcaneresearch.client.gui.screens;
import net.minecraft.client.gui.GuiPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.menu.FocusPouchMenu;
public class FocusPouchScreen extends AbstractContainerScreen<FocusPouchMenu> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/gui/gui_focuspouch.png");
    private final int blockSlot;
    public FocusPouchScreen(FocusPouchMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 175, 232);
        this.inventoryLabelY = this.imageHeight - 94;
        // Only a main-hand pouch occupies a blocked hotbar slot; an off-hand pouch has none.
        this.blockSlot = menu.getHand() == InteractionHand.MAIN_HAND ? playerInventory.getSelectedSlot() : -1;
    }
    @Override
    protected void containerTick() {
        super.containerTick();
        if (this.minecraft == null || this.minecraft.player == null) {
            return;
        }
        if (!this.menu.stillValid(this.minecraft.player)
                || (this.blockSlot >= 0 && this.minecraft.player.getInventory().getItem(this.blockSlot).isEmpty())) {
            this.minecraft.player.closeContainer();
        }
    }
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
        if (blockSlot >= 0) {
            graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x + 8 + blockSlot * 18, y + 209, 240, 0, 16, 16, 256, 256);
        }
    }
    @Override
    protected void extractLabels(@NotNull GuiGraphicsExtractor graphics) {
    }
    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (this.blockSlot >= 0 && this.minecraft != null) {
            for (KeyMapping hotbarKey : this.minecraft.options.keyHotbarSlots) {
                if (hotbarKey.matches(event)) {
                    return true;
                }
            }
        }
        return super.keyPressed(event);
    }
}
