package arcaneresearch.invscan.mixin;

import arcaneresearch.common.items.tools.ItemThaumometer;
import arcaneresearch.invscan.InvScanClient;
import arcaneresearch.invscan.client.ScanLensMotion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class InventoryScanLensMixin {

    @Unique private ScanLensMotion invscan$lensMotion;
    @Unique private boolean invscan$inFloating;

    @Inject(
            method = "extractFloatingItem(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/item/ItemStack;II)V",
            at = @At("HEAD")
    )
    private void invscan$beginFloating(GuiGraphicsExtractor g, ItemStack stack, int x, int y, CallbackInfo ci) {
        this.invscan$inFloating = true;
    }

    @Inject(
            method = "extractFloatingItem(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/item/ItemStack;II)V",
            at = @At("RETURN")
    )
    private void invscan$endFloating(GuiGraphicsExtractor g, ItemStack stack, int x, int y, CallbackInfo ci) {
        this.invscan$inFloating = false;
    }

    @Redirect(
            method = "extractFloatingItem(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/item/ItemStack;II)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;II)V")
    )
    private void invscan$animateLens(GuiGraphicsExtractor g, ItemStack stack, int x, int y) {
        if (!this.invscan$inFloating) {
            g.item(stack, x, y);
            return;
        }
        if (!(stack.getItem() instanceof ItemThaumometer)) {
            this.invscan$lensMotion = null;
            g.item(stack, x, y);
            return;
        }

        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
        Minecraft mc = Minecraft.getInstance();

        
        double mouseX = mc.mouseHandler.getScaledXPos(mc.getWindow());
        double mouseY = mc.mouseHandler.getScaledYPos(mc.getWindow());

        Slot slot = InvScanClient.scannableSlot(screen, mouseX, mouseY);
        int ticks = InvScanClient.activeTicks(screen, slot);

        if (ticks <= 0 && this.invscan$lensMotion == null) {
            g.item(stack, x, y);
            return;
        }
        if (this.invscan$lensMotion == null) {
            this.invscan$lensMotion = new ScanLensMotion();
        }

        double slotX = slot == null ? x + 8.0D : slot.x + 8.0D;
        double slotY = slot == null ? y + 8.0D : slot.y + 8.0D;
        double localMouseX = mouseX - screen.getLeftPos();
        double localMouseY = mouseY - screen.getTopPos();

        ScanLensMotion.Pose pose = this.invscan$lensMotion.update(
                slot, ticks, System.nanoTime(),
                x + 8.0D, y + 8.0D,
                slotX, slotY,
                localMouseX, localMouseY);

        Matrix3x2fStack poseStack = g.pose();
        poseStack.pushMatrix();
        try {
            poseStack.translate((float) pose.centerX(), (float) pose.centerY());
            poseStack.rotate((float) pose.angle());
            poseStack.translate(-x - 8.0F, -y - 8.0F);
            g.item(stack, x, y);
        } finally {
            poseStack.popMatrix();
        }

        if (this.invscan$lensMotion.isResting()) {
            this.invscan$lensMotion = null;
        }
    }
}
