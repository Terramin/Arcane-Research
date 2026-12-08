package arcaneresearch.client.gui.screens;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.wands.FocusItem;
import arcaneresearch.client.gui.widgets.ToggleButton;
import arcaneresearch.common.menu.TurretFocusMenu;

@OnlyIn(Dist.CLIENT)
public class TurretFocusScreen extends AbstractContainerScreen<TurretFocusMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/gui/gui_turret_focus.png");

    public TurretFocusScreen(TurretFocusMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 175;
        this.imageHeight = 232;
    }

    @Override
    protected void init() {
        super.init();
        final ToggleButton[] holders = new ToggleButton[4];
        holders[0] = new ToggleButton(
                this.leftPos + 90, this.topPos + 13, "button.turretfocus.1", TEXTURE,
                () -> holders[0].setToggled(menu.getTurret().getTargetAnimal()),
                btn -> sendButtonClick(1));
        addRenderableWidget(holders[0]);
        holders[1] = new ToggleButton(
                this.leftPos + 90, this.topPos + 27, "button.turretfocus.2", TEXTURE,
                () -> holders[1].setToggled(menu.getTurret().getTargetMob()),
                btn -> sendButtonClick(2));
        addRenderableWidget(holders[1]);
        holders[2] = new ToggleButton(
                this.leftPos + 90, this.topPos + 41, "button.turretfocus.3", TEXTURE,
                () -> holders[2].setToggled(menu.getTurret().getTargetPlayer()),
                btn -> sendButtonClick(3));
        addRenderableWidget(holders[2]);
        holders[3] = new ToggleButton(
                this.leftPos + 90, this.topPos + 55, "button.turretfocus.4", TEXTURE,
                () -> holders[3].setToggled(menu.getTurret().getTargetFriendly()),
                btn -> sendButtonClick(4));
        addRenderableWidget(holders[3]);
    }

    private void sendButtonClick(int buttonId) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);
        float maxHp = menu.getTurret().getMaxHealth();
        int h = (int) (39.0f * (maxHp > 0 ? menu.getTurret().getHealth() / maxHp : 0));
        if (h > 0) {
            graphics.blit(TEXTURE, x + 24, y + 59, 192, 48, h, 6);
        }
        ItemStack focusStack = menu.getTurret().getMainHandItem();
        if (focusStack.getItem() instanceof FocusItem focus) {
            String text = Component.translatable("turretfocus.range").getString()
                    .replaceFirst("%t", Integer.toString((int) focus.getTurretRange(focusStack)));
            graphics.pose().pushPose();
            graphics.pose().scale(0.5f, 0.5f, 0.5f);
            graphics.drawCenteredString(this.font, text, (x + 44) * 2, (y + 9) * 2, 16777215);
            graphics.pose().popPose();
        }
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
    }
}
