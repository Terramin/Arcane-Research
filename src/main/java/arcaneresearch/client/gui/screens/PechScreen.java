package arcaneresearch.client.gui.screens;
import net.minecraft.client.gui.GuiPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.menu.PechMenu;
import arcaneresearch.init.ModSounds;
public class PechScreen extends AbstractContainerScreen<PechMenu> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/gui/gui_pech.png");
    private static final int TRADE_X = 67;
    private static final int TRADE_Y = 24;
    private static final int TRADE_SIZE = 25;
    public PechScreen(PechMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 175, 232);
    }
    private boolean canTrade() {
        ItemStack input = this.menu.getSlot(0).getItem();
        if (input.isEmpty() || !this.menu.getPech().isValued(input)) {
            return false;
        }
        for (int i = 1; i <= 4; i++) {
            if (!this.menu.getSlot(i).getItem().isEmpty()) {
                return false;
            }
        }
        return true;
    }
    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        boolean result = super.mouseClicked(event, doubleClick);
        int dx = (int) event.x() - (this.leftPos + TRADE_X);
        int dy = (int) event.y() - (this.topPos + TRADE_Y);
        if (dx >= 0 && dy >= 0 && dx < TRADE_SIZE && dy < TRADE_SIZE && canTrade()) {
            if (this.minecraft != null && this.minecraft.gameMode != null) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0);
            }
            playTradeSound();
        }
        return result;
    }
    private void playTradeSound() {
        if (this.minecraft != null && this.minecraft.player != null) {
            ModSounds.PECH_DICE.get();
            this.minecraft.player.playSound(ModSounds.PECH_DICE.get(), 0.5f,
                    0.95f + this.minecraft.player.getRandom().nextFloat() * 0.1f);
        }
    }
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
        if (canTrade()) {
            graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x + TRADE_X, y + TRADE_Y, 176, 0, TRADE_SIZE, TRADE_SIZE, 256, 256);
        }
    }
    @Override
    protected void extractLabels(@NotNull GuiGraphicsExtractor graphics) {
    }
}
