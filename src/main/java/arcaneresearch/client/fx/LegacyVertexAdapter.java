package arcaneresearch.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.ARGB;

 





public class LegacyVertexAdapter implements VertexConsumer {
    private final LegacyVertexConsumer delegate;
    private LegacyVertexConsumer.LegacyVertex current;

    public LegacyVertexAdapter(LegacyVertexConsumer delegate) {
        this.delegate = delegate;
    }

    public void finish() {
        if (this.current != null) {
            this.current.endVertex();
            this.current = null;
        }
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        if (this.current != null) {
            this.current.endVertex();
        }
        this.current = this.delegate.vertex(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        if (this.current != null) {
            this.current.color(r, g, b, a);
        }
        return this;
    }

    @Override
    public VertexConsumer setColor(int color) {
        if (this.current != null) {
            this.current.color(ARGB.red(color), ARGB.green(color), ARGB.blue(color), ARGB.alpha(color));
        }
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        if (this.current != null) {
            this.current.uv(u, v);
        }
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        if (this.current != null) {
            this.current.overlayCoords(u | (v << 16));
        }
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        if (this.current != null) {
            this.current.uv2(u | (v << 16));
        }
        return this;
    }

    @Override
    public VertexConsumer setUv3(float u, float v) {
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        if (this.current != null) {
            this.current.normal(x, y, z);
        }
        return this;
    }

    @Override
    public VertexConsumer setLineWidth(float width) {
        return this;
    }
}
