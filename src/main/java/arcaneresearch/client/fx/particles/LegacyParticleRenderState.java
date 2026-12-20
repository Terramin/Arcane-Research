package arcaneresearch.client.fx.particles;

import arcaneresearch.client.fx.LegacyVertexConsumer;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public final class LegacyParticleRenderState implements ParticleGroupRenderState {
    private static final PoseStack IDENTITY = new PoseStack();

    private final Map<LegacyParticleRenderTypes.Key, List<Quad>> batches = new LinkedHashMap<>();

    LegacyVertexConsumer capture(ArcaneresearchParticle particle) {
        return new Capture(particle);
    }

    @Override
    public void submit(SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (this.batches.isEmpty()) {
            return;
        }
        // A BufferSource keeps the legacy "flush on type change" order: each batch is one
        // contiguous run, so blended batches get increasing submit orders instead of being
        // reordered by the per-RenderType hash batching.
        MultiBufferSource.BufferSource buffer =
                new MultiBufferSource.BufferSource(IDENTITY, submitNodeCollector);
        this.batches.forEach((key, quads) -> {
            VertexConsumer consumer = buffer.getBuffer(LegacyParticleRenderTypes.get(
                    key.texture(), key.additive(), key.depthTest(), key.depthWrite(), key.triangles()));
            for (Quad quad : quads) {
                for (int i = 0; i < quad.count; i++) {
                    consumer.addVertex(quad.x[i], quad.y[i], quad.z[i])
                            .setUv(quad.u[i], quad.v[i])
                            .setColor(quad.color[i])
                            .setLight(quad.light[i]);
                }
            }
        });
        buffer.endBatch();
    }

    @Override
    public void clear() {
        this.batches.clear();
    }

    private final class Capture implements LegacyVertexConsumer {
        private static final int FULL_BRIGHT = 15728880;

        private final float[] xs = new float[4];
        private final float[] ys = new float[4];
        private final float[] zs = new float[4];
        private final float[] us = new float[4];
        private final float[] vs = new float[4];
        private final int[] colors = new int[4];
        private final int[] lights = new int[4];

        private int index;
        private int primitiveSize = 4;
        private boolean triangles;

        private Identifier texture;
        private boolean additive;
        private boolean depthTest;
        private boolean depthWrite;

        private float vx;
        private float vy;
        private float vz;
        private float vu;
        private float vv;
        private int color = ARGB.white(1.0F);
        private int light = FULL_BRIGHT;

        private final LegacyVertex vertex = new LegacyVertex() {
            @Override
            public LegacyVertex uv(float u, float v) {
                vu = u;
                vv = v;
                return this;
            }

            @Override
            public LegacyVertex color(float r, float g, float b, float a) {
                color = ARGB.colorFromFloat(a, r, g, b);
                return this;
            }

            @Override
            public LegacyVertex color(int r, int g, int b, int a) {
                color = ARGB.color(a, r, g, b);
                return this;
            }

            @Override
            public LegacyVertex uv2(int packedLight) {
                light = packedLight;
                return this;
            }

            @Override
            public void endVertex() {
                xs[index] = vx;
                ys[index] = vy;
                zs[index] = vz;
                us[index] = vu;
                vs[index] = vv;
                colors[index] = color;
                lights[index] = light;
                index++;
                color = ARGB.white(1.0F);
                light = FULL_BRIGHT;
                if (index == primitiveSize) {
                    flush();
                }
            }
        };

        private Capture(ArcaneresearchParticle particle) {
            if (particle.particleSprite() != null) {
                this.texture = particle.particleSprite().atlasLocation();
            } else if (particle.getRenderType() == arcaneresearch.client.fx.ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT
                    || particle.getRenderType() == arcaneresearch.client.fx.ParticleRenderType.PARTICLE_SHEET_LIT) {
                this.texture = TextureAtlas.LOCATION_PARTICLES;
            } else {
                this.texture = LegacyParticleRenderTypes.BASE_PARTICLES;
            }
            this.additive = particle.getRenderType().additive();
            this.depthTest = particle.getRenderType().depthTest();
            this.depthWrite = particle.getRenderType().depthWrite();
        }

        @Override
        public void setTexture(Identifier texture) {
            this.texture = texture;
        }

        @Override
        public void setBlend(boolean additive) {
            this.additive = additive;
        }

        @Override
        public void setDepthTest(boolean depthTest) {
            this.depthTest = depthTest;
        }

        @Override
        public void setDepthWrite(boolean depthWrite) {
            this.depthWrite = depthWrite;
        }

        @Override
        public void setTriangles(boolean triangles) {
            this.triangles = triangles;
            this.primitiveSize = triangles ? 3 : 4;
        }

        @Override
        public LegacyVertex vertex(float x, float y, float z) {
            this.vx = x;
            this.vy = y;
            this.vz = z;
            return this.vertex;
        }

        private void flush() {
            Quad quad = new Quad(this.primitiveSize);
            for (int i = 0; i < this.primitiveSize; i++) {
                quad.x[i] = this.xs[i];
                quad.y[i] = this.ys[i];
                quad.z[i] = this.zs[i];
                quad.u[i] = this.us[i];
                quad.v[i] = this.vs[i];
                quad.color[i] = this.colors[i];
                quad.light[i] = this.lights[i];
            }
            LegacyParticleRenderState.this.batches.computeIfAbsent(
                    new LegacyParticleRenderTypes.Key(this.texture, this.additive, this.depthTest,
                            this.depthWrite, this.triangles),
                    key -> new ArrayList<>()).add(quad);
            this.index = 0;
        }
    }

    private static final class Quad {
        private final int count;
        private final float[] x;
        private final float[] y;
        private final float[] z;
        private final float[] u;
        private final float[] v;
        private final int[] color;
        private final int[] light;

        private Quad(int count) {
            this.count = count;
            this.x = new float[count];
            this.y = new float[count];
            this.z = new float[count];
            this.u = new float[count];
            this.v = new float[count];
            this.color = new int[count];
            this.light = new int[count];
        }
    }
}
