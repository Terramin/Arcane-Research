package arcaneresearch.client.lib;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * A {@link MultiBufferSource} that multiplies the alpha channel of every
 * written vertex by a constant factor.
 *
 * <p>Used for entities that should fade out, such as the nearly transparent
 * mind spiders. Colors and all other vertex data are forwarded unchanged.</p>
 */
@OnlyIn(Dist.CLIENT)
public final class AlphaBufferSource implements MultiBufferSource {

    private final MultiBufferSource delegate;
    private final float alphaScale;

    /**
     * Creates a new buffer source.
     *
     * @param delegate   source the render types are requested from
     * @param alphaScale factor applied to every alpha value, usually 0 to 1
     */
    public AlphaBufferSource(MultiBufferSource delegate, float alphaScale) {
        this.delegate = delegate;
        this.alphaScale = alphaScale;
    }

    /**
     * Opens a buffer for a render type.
     *
     * @param type render type to draw with
     * @return a vertex consumer that scales alpha
     */
    @Override
    public VertexConsumer getBuffer(RenderType type) {
        return new AlphaVertexConsumer(this.delegate.getBuffer(type), this.alphaScale);
    }

    /** Forwards all vertex data while scaling the alpha channel. */
    private static final class AlphaVertexConsumer implements VertexConsumer {

        private final VertexConsumer delegate;
        private final float alphaScale;

        AlphaVertexConsumer(VertexConsumer delegate, float alphaScale) {
            this.delegate = delegate;
            this.alphaScale = alphaScale;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            this.delegate.vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int r, int g, int b, int a) {
            this.delegate.color(r, g, b, (int) (a * this.alphaScale));
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            this.delegate.uv(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            this.delegate.overlayCoords(u, v);
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            this.delegate.uv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            this.delegate.normal(x, y, z);
            return this;
        }

        @Override
        public void endVertex() {
            this.delegate.endVertex();
        }

        @Override
        public void defaultColor(int r, int g, int b, int a) {
            this.delegate.defaultColor(r, g, b, (int) (a * this.alphaScale));
        }

        @Override
        public void unsetDefaultColor() {
            this.delegate.unsetDefaultColor();
        }

        @Override
        public void vertex(float x, float y, float z, float r, float g, float b, float a,
                           float u, float v, int overlay, int light, float nx, float ny, float nz) {
            this.delegate.vertex(x, y, z, r, g, b, a * this.alphaScale,
                    u, v, overlay, light, nx, ny, nz);
        }
    }
}
