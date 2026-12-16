package arcaneresearch.client.gui.screens;
import net.minecraft.client.gui.GuiPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.menu.HandMirrorMenu;
public class HandMirrorScreen extends AbstractContainerScreen<HandMirrorMenu> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/gui/gui_handmirror.png");
    public HandMirrorScreen(HandMirrorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 166);
    }
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
        if (this.minecraft != null && this.minecraft.player != null) {
            int ci = this.minecraft.player.getInventory().getSelectedSlot();
            graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x + 8 + ci * 18, y + 142, 240, 0, 16, 16, 256, 256);
        }
    }
    @Override
    protected void extractLabels(@NotNull GuiGraphicsExtractor graphics) {
    }
    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (this.minecraft != null) {
            for (KeyMapping hotbarKey : this.minecraft.options.keyHotbarSlots) {
                if (hotbarKey.matches(event)) {
                    return true;
                }
            }
        }
        return super.keyPressed(event);
    }
}
