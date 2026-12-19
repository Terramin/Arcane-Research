package arcaneresearch.client.renderers.gui;

import arcaneresearch.api.crafting.Part;
import arcaneresearch.client.gui.BlueprintBlockAccess;
import arcaneresearch.client.gui.BlueprintProjection;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class BlueprintPipState implements PictureInPictureRenderState {
    public enum Kind {
        PAGE,
        BOOKMARK,
        JEI
    }

    private final BlueprintBlockAccess access;
    private final Part[][][] parts;
    private final Kind kind;
    private final int xSize;
    private final int ySize;
    private final int zSize;
    private final int x0;
    private final int y0;
    private final int x1;
    private final int y1;

    private BlueprintPipState(BlueprintBlockAccess access, Part[][][] parts, Kind kind,
                              int xSize, int ySize, int zSize, int x0, int y0, int x1, int y1) {
        this.access = access;
        this.parts = parts;
        this.kind = kind;
        this.xSize = xSize;
        this.ySize = ySize;
        this.zSize = zSize;
        this.x0 = x0;
        this.y0 = y0;
        this.x1 = x1;
        this.y1 = y1;
    }

    public static @Nullable BlueprintPipState create(BlueprintBlockAccess access, Part[][][] parts,
                                                     int cx, int cy, boolean bookmark) {
        return create(access, parts, cx, cy, bookmark ? Kind.BOOKMARK : Kind.PAGE);
    }

    public static @Nullable BlueprintPipState createJei(BlueprintBlockAccess access, Part[][][] parts,
                                                        int cx, int cy) {
        return create(access, parts, cx, cy, Kind.JEI);
    }

    private static @Nullable BlueprintPipState create(BlueprintBlockAccess access, Part[][][] parts,
                                                      int cx, int cy, Kind kind) {
        if (access == null) {
            return null;
        }
        int xSize = access.getXSize();
        int ySize = access.getHeight();
        int zSize = access.getZSize();
        if (xSize <= 0 || ySize <= 0 || zSize <= 0) {
            return null;
        }
        Matrix4f transform = switch (kind) {
            case BOOKMARK -> BlueprintProjection.bookmark(xSize, ySize, zSize);
            case JEI -> BlueprintProjection.jei(xSize, ySize, zSize);
            case PAGE -> BlueprintProjection.page(xSize, ySize, zSize);
        };
        float[] bounds = BlueprintProjection.bounds(transform, xSize, ySize, zSize);
        float extent = Math.max(Math.max(Math.abs(bounds[0]), Math.abs(bounds[2])),
                Math.max(Math.abs(bounds[1]), Math.abs(bounds[3])));
        int half = Math.max(kind == Kind.BOOKMARK ? 8 : 24, (int) Math.ceil(extent) + 4);
        return new BlueprintPipState(access, parts, kind, xSize, ySize, zSize,
                cx - half, cy - half, cx + half, cy + half);
    }

    public BlueprintBlockAccess access() {
        return this.access;
    }

    public Part[][][] parts() {
        return this.parts;
    }

    public Kind kind() {
        return this.kind;
    }

    public boolean bookmark() {
        return this.kind == Kind.BOOKMARK;
    }

    public int xSize() {
        return this.xSize;
    }

    public int ySize() {
        return this.ySize;
    }

    public int zSize() {
        return this.zSize;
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
        return 1.0f;
    }

    @Override
    public @Nullable ScreenRectangle scissorArea() {
        return null;
    }

    @Override
    public @Nullable ScreenRectangle bounds() {
        return PictureInPictureRenderState.getBounds(this.x0, this.y0, this.x1, this.y1, this.scissorArea());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof BlueprintPipState other)) {
            return false;
        }
        return this.access == other.access
                && this.parts == other.parts
                && this.kind == other.kind
                && this.xSize == other.xSize
                && this.ySize == other.ySize
                && this.zSize == other.zSize
                && this.x0 == other.x0
                && this.y0 == other.y0
                && this.x1 == other.x1
                && this.y1 == other.y1;
    }

    @Override
    public int hashCode() {
        int hash = System.identityHashCode(this.access);
        hash = 31 * hash + (this.parts != null ? System.identityHashCode(this.parts) : 0);
        hash = 31 * hash + this.kind.hashCode();
        hash = 31 * hash + this.xSize;
        hash = 31 * hash + this.ySize;
        hash = 31 * hash + this.zSize;
        hash = 31 * hash + this.x0;
        hash = 31 * hash + this.y0;
        hash = 31 * hash + this.x1;
        hash = 31 * hash + this.y1;
        return hash;
    }

    /**
     * Queues this state for the picture-in-picture pass. The extractor's own
     * render state is private in 26.4, but it is the exact same instance the
     * game renderer owns ({@code Minecraft} constructs {@code Gui} with
     * {@code gameRenderer.gameRenderState().guiRenderState}), so submitting
     * through the renderer is equivalent and needs no accessor.
     */
    public static void submit(GuiGraphicsExtractor graphics, @Nullable BlueprintPipState state) {
        if (graphics == null || state == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.gameRenderer == null) {
            return;
        }
        minecraft.gameRenderer.gameRenderState().guiRenderState.addPicturesInPictureState(state);
    }
}
