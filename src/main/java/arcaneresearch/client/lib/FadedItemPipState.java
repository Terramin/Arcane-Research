package arcaneresearch.client.lib;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.jspecify.annotations.Nullable;

/**
 * A 16x16 HUD item icon drawn with an alpha fade. 26.4 batches GUI items into a
 * shared atlas and blits them with a fixed colour, so the 1.20.1 shader-colour
 * fade has to go through a picture-in-picture pass that can submit the item with
 * per-vertex alpha instead.
 */
public final class FadedItemPipState implements PictureInPictureRenderState {
    public static final int SIZE = 16;

    private final ItemStack stack;
    private final float alpha;
    private final int x0;
    private final int y0;
    private final int x1;
    private final int y1;
    private final Matrix3x2f pose;
    private final ScreenRectangle scissorArea;

    private FadedItemPipState(ItemStack stack, float alpha, int x, int y,
                              Matrix3x2fc pose, @Nullable ScreenRectangle scissorArea) {
        this.stack = stack;
        this.alpha = alpha;
        this.x0 = x;
        this.y0 = y;
        this.x1 = x + SIZE;
        this.y1 = y + SIZE;
        this.pose = new Matrix3x2f(pose);
        this.scissorArea = scissorArea;
    }

    /** Queues the faded icon for the picture-in-picture pass. */
    public static void submit(GuiGraphicsExtractor graphics, ItemStack stack, float alpha,
                              int x, int y) {
        if (graphics == null || stack == null || stack.isEmpty() || alpha <= 0.0F) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.gameRenderer == null) {
            return;
        }
        ScreenRectangle scissor = graphics.peekScissorStack();
        if (scissor != null) {
            scissor = scissor.intersection(new ScreenRectangle(0, 0,
                    minecraft.getWindow().getGuiScaledWidth(),
                    minecraft.getWindow().getGuiScaledHeight()));
            if (scissor == null) {
                return;
            }
        }
        minecraft.gameRenderer.gameRenderState().guiRenderState.addPicturesInPictureState(
                new FadedItemPipState(stack, Math.min(1.0F, alpha), x, y,
                        graphics.pose(), scissor));
    }

    public ItemStack stack() {
        return this.stack;
    }

    public float alpha() {
        return this.alpha;
    }

    @Override
    public int x0() {
        return this.x0;
    }

    @Override
    public int x1() {
        return this.x1;
    }

    @Override
    public int y0() {
        return this.y0;
    }

    @Override
    public int y1() {
        return this.y1;
    }

    @Override
    public float scale() {
        return SIZE;
    }

    @Override
    public Matrix3x2fc pose() {
        return this.pose;
    }

    @Override
    public @Nullable ScreenRectangle scissorArea() {
        return this.scissorArea;
    }

    @Override
    public @Nullable ScreenRectangle bounds() {
        return PictureInPictureRenderState.getBounds(
                this.x0, this.y0, this.x1, this.y1, this.pose, this.scissorArea);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof FadedItemPipState other)) {
            return false;
        }
        return ItemStack.matches(this.stack, other.stack)
                && Float.compare(this.alpha, other.alpha) == 0
                && this.x0 == other.x0 && this.y0 == other.y0
                && this.x1 == other.x1 && this.y1 == other.y1
                && this.pose.equals(other.pose)
                && java.util.Objects.equals(this.scissorArea, other.scissorArea);
    }

    @Override
    public int hashCode() {
        int hash = ItemStack.hashItemAndComponents(this.stack);
        hash = 31 * hash + Float.hashCode(this.alpha);
        hash = 31 * hash + this.x0;
        hash = 31 * hash + this.y0;
        hash = 31 * hash + this.pose.hashCode();
        hash = 31 * hash + java.util.Objects.hashCode(this.scissorArea);
        return hash;
    }
}
