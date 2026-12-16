package arcaneresearch.invscan;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

public final class ScreenAccess {
    private ScreenAccess() {
    }
    public static Slot hoveredSlot(AbstractContainerScreen<?> screen) {
        if (screen == null) {
            return null;
        }
        try {
            return screen.getRawHoveredSlot();
        } catch (Exception e) {
            return null;
        }
    }
    public static int imageWidth(AbstractContainerScreen<?> screen) {
        try {
            return screen.getImageWidth();
        } catch (Exception e) {
            return -1;
        }
    }
    public static int imageHeight(AbstractContainerScreen<?> screen) {
        try {
            return screen.getImageHeight();
        } catch (Exception e) {
            return -1;
        }
    }
    public static int leftPos(AbstractContainerScreen<?> screen) {
        try {
            return screen.getLeftPos();
        } catch (Exception ignored) {
        }
        int image = imageWidth(screen);
        if (image > 0) {
            return (screen.width - image) / 2;
        }
        return 0;
    }
    public static int topPos(AbstractContainerScreen<?> screen) {
        try {
            return screen.getTopPos();
        } catch (Exception ignored) {
        }
        int image = imageHeight(screen);
        if (image > 0) {
            return (screen.height - image) / 2;
        }
        return 0;
    }
}
