package arcaneresearch.client.lib;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.ARGB;

 







public final class AlphaBufferSource {

    private final float alphaScale;

     


    public AlphaBufferSource(float alphaScale) {
        this.alphaScale = alphaScale;
    }

     
    public VertexConsumer wrap(VertexConsumer delegate) {
        return new AlphaVertexConsumer(delegate, this.alphaScale);
    }

     
    private static final class AlphaVertexConsumer implements VertexConsumer {

        private final VertexConsumer delegate;
        private final float alphaScale;

        AlphaVertexConsumer(VertexConsumer delegate, float alphaScale) {
            this.delegate = delegate;
            this.alphaScale = alphaScale;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.delegate.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            this.delegate.setColor(r, g, b, (int) (a * this.alphaScale));
            return this;
        }

        @Override
        public VertexConsumer setColor(int color) {
            this.delegate.setColor(ARGB.multiplyAlpha(color, this.alphaScale));
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            this.delegate.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            this.delegate.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            this.delegate.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            this.delegate.setNormal(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setUv3(float u, float v) {
            this.delegate.setUv3(u, v);
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            return this.delegate.setLineWidth(width);
        }
    }
}
