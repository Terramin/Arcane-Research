package arcaneresearch.client.fx.particles;

import arcaneresearch.client.fx.LegacyVertexConsumer;
import arcaneresearch.client.fx.ParticleRenderType;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

 








public class ArcaneresearchParticle extends SingleQuadParticle {
    protected float startR, startG, startB;
    protected float endR, endG, endB;
    protected float startScale;
    protected float endScale;
    protected float rotationSpeed;
    protected float rotation;

    protected double slowDown = 0.98;
    protected float windX, windZ;
    protected boolean noClip = false;

    protected int spriteStart = 0;
    protected int spriteCount = 1;
    protected int spriteIncrement = 1;
    protected boolean spriteLoop = false;
    protected int gridSize = 64;
    protected int layer = 0;

    protected float startAlpha = 1.0f;
    protected float endAlpha = 1.0f;
    protected boolean fadeAlpha = false;

    private final Vector3f renderScratch = new Vector3f();
    private final Quaternionf renderQuat = new Quaternionf();

    public ArcaneresearchParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z, (TextureAtlasSprite) null);
        this.startR = this.rCol;
        this.startG = this.gCol;
        this.startB = this.bCol;
        this.endR = this.rCol;
        this.endG = this.gCol;
        this.endB = this.bCol;
        this.startScale = this.quadSize;
        this.endScale = this.quadSize;
        this.startAlpha = this.alpha;
        this.endAlpha = this.alpha;
    }

    public ArcaneresearchParticle(ClientLevel level, double x, double y, double z,
                                  double vx, double vy, double vz) {
        super(level, x, y, z, vx, vy, vz, (TextureAtlasSprite) null);
        this.startR = this.rCol;
        this.startG = this.gCol;
        this.startB = this.bCol;
        this.endR = this.rCol;
        this.endG = this.gCol;
        this.endB = this.bCol;
        this.startScale = this.quadSize;
        this.endScale = this.quadSize;
        this.startAlpha = this.alpha;
        this.endAlpha = this.alpha;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }

        this.oRoll = this.roll;
        this.roll += this.rotationSpeed;
        this.yd -= 0.04 * this.gravity;

        if (!noClip) {
            this.move(this.xd, this.yd, this.zd);
        } else {
            this.x += this.xd;
            this.y += this.yd;
            this.z += this.zd;
        }

        this.xd *= this.slowDown;
        this.yd *= this.slowDown;
        this.zd *= this.slowDown;
        this.xd += this.windX;
        this.zd += this.windZ;

        if (this.onGround && slowDown != 1.0) {
            this.xd *= 0.7;
            this.zd *= 0.7;
        }

        float progress = (float) this.age / (float) this.lifetime;

        this.rCol = Mth.lerp(progress, this.startR, this.endR);
        this.gCol = Mth.lerp(progress, this.startG, this.endG);
        this.bCol = Mth.lerp(progress, this.startB, this.endB);
        this.quadSize = Mth.lerp(progress, this.startScale, this.endScale);

        if (this.fadeAlpha) {
            this.alpha = Mth.lerp(progress, this.startAlpha, this.endAlpha);
        }
    }

     


    public void render(@NotNull LegacyVertexConsumer buffer, Camera camera, float partialTicks) {
        float x = (float) (Mth.lerp(partialTicks, this.xo, this.x) - camera.position().x());
        float y = (float) (Mth.lerp(partialTicks, this.yo, this.y) - camera.position().y());
        float z = (float) (Mth.lerp(partialTicks, this.zo, this.z) - camera.position().z());

        Quaternionf quaternion;

        if (this.roll == 0.0F) {
            quaternion = camera.rotation();
        } else {
            quaternion = renderQuat.set(camera.rotation());
            float rollAngle = Mth.lerp(partialTicks, this.oRoll, this.roll);
            quaternion.rotateZ(rollAngle);
        }

        float size = this.getQuadSize(partialTicks);

        float u0 = this.getU0();
        float u1 = this.getU1();
        float v0 = this.getV0();
        float v1 = this.getV1();

        int light = this.getLightColor(partialTicks);

        float cr = this.rCol;
        float cg = this.gCol;
        float cb = this.bCol;
        float ca = this.alpha;

        Vector3f v = renderScratch;

        v.set(-1.0F, -1.0F, 0.0F).rotate(quaternion).mul(size).add(x, y, z);
        buffer.vertex(v.x(), v.y(), v.z()).uv(u1, v1).color(cr, cg, cb, ca).uv2(light).endVertex();

        v.set(-1.0F, 1.0F, 0.0F).rotate(quaternion).mul(size).add(x, y, z);
        buffer.vertex(v.x(), v.y(), v.z()).uv(u1, v0).color(cr, cg, cb, ca).uv2(light).endVertex();

        v.set(1.0F, 1.0F, 0.0F).rotate(quaternion).mul(size).add(x, y, z);
        buffer.vertex(v.x(), v.y(), v.z()).uv(u0, v0).color(cr, cg, cb, ca).uv2(light).endVertex();

        v.set(1.0F, -1.0F, 0.0F).rotate(quaternion).mul(size).add(x, y, z);
        buffer.vertex(v.x(), v.y(), v.z()).uv(u0, v1).color(cr, cg, cb, ca).uv2(light).endVertex();
    }

    @Override
    public void extract(QuadParticleRenderState particleTypeRenderState, Camera camera, float partialTickTime) {
        this.render(new QuadCollector(particleTypeRenderState, this.getLayer(),
                new Quaternionf(camera.rotation())), camera, partialTickTime);
    }

    @Override
    protected SingleQuadParticle.@NotNull Layer getLayer() {
        return this.getRenderType().layer();
    }

     


    public @NotNull ParticleRenderType getRenderType() {
        return layer == 0 ? ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT : ParticleRenderType.PARTICLE_SHEET_LIT;
    }

     


    public int getLightColor(float partialTick) {
        return this.getLightCoords(partialTick);
    }

    

    @Override
    protected float getU0() {
        return this.sprite == null ? 0.0F : super.getU0();
    }

    @Override
    protected float getU1() {
        return this.sprite == null ? 1.0F : super.getU1();
    }

    @Override
    protected float getV0() {
        return this.sprite == null ? 0.0F : super.getV0();
    }

    @Override
    protected float getV1() {
        return this.sprite == null ? 1.0F : super.getV1();
    }

    public ArcaneresearchParticle setTCColor(float r, float g, float b) {
        this.rCol = r;
        this.gCol = g;
        this.bCol = b;
        this.startR = r;
        this.startG = g;
        this.startB = b;
        this.endR = r;
        this.endG = g;
        this.endB = b;
        return this;
    }

    public ArcaneresearchParticle setColor(float r1, float g1, float b1, float r2, float g2, float b2) {
        this.rCol = r1;
        this.gCol = g1;
        this.bCol = b1;
        this.startR = r1;
        this.startG = g1;
        this.startB = b1;
        this.endR = r2;
        this.endG = g2;
        this.endB = b2;
        return this;
    }

    public ArcaneresearchParticle setTCAlpha(float alpha) {
        this.alpha = alpha;
        this.startAlpha = alpha;
        this.endAlpha = alpha;
        this.fadeAlpha = false;
        return this;
    }

    public ArcaneresearchParticle setTCAlphaRange(float startAlpha, float endAlpha) {
        this.startAlpha = startAlpha;
        this.endAlpha = endAlpha;
        this.alpha = startAlpha;
        this.fadeAlpha = true;
        return this;
    }

    public ArcaneresearchParticle setTCScale(float scale) {
        this.quadSize = scale;
        this.startScale = scale;
        this.endScale = scale;
        return this;
    }

    public ArcaneresearchParticle setTCScaleRange(float startScale, float endScale) {
        this.quadSize = startScale;
        this.startScale = startScale;
        this.endScale = endScale;
        return this;
    }

    public ArcaneresearchParticle setTCLifetime(int lifetime) {
        this.lifetime = lifetime;
        return this;
    }

    public ArcaneresearchParticle setTCGravity(float gravity) {
        this.gravity = gravity;
        return this;
    }

    public ArcaneresearchParticle setTCRotationSpeed(float speed) {
        this.rotationSpeed = speed;
        return this;
    }

    public ArcaneresearchParticle setTCSlowDown(double slowDown) {
        this.slowDown = slowDown;
        return this;
    }

    public ArcaneresearchParticle setTCNoClip(boolean noClip) {
        this.noClip = noClip;
        return this;
    }

    public ArcaneresearchParticle setTCLayer(int layer) {
        this.layer = layer;
        return this;
    }

    public ArcaneresearchParticle setTCWind(float windX, float windZ) {
        this.windX = windX;
        this.windZ = windZ;
        return this;
    }

     



    private static final class QuadCollector implements LegacyVertexConsumer {
        private static final int FULL_BRIGHT = 15728880;

        private final QuadParticleRenderState state;
        private final SingleQuadParticle.Layer layer;
        private final Quaternionf rotation;

        private final float[] px = new float[4];
        private final float[] py = new float[4];
        private final float[] pz = new float[4];
        private final float[] pu = new float[4];
        private final float[] pv = new float[4];
        private final int[] pColor = new int[4];
        private final int[] pLight = new int[4];
        private int index;

        private float vx, vy, vz, vu, vv;
        private int vColor = ARGB.white(1.0F);
        private int vLight = FULL_BRIGHT;

        private final LegacyVertex vertex = new LegacyVertex() {
            @Override
            public LegacyVertex uv(float u, float v) {
                vu = u;
                vv = v;
                return this;
            }

            @Override
            public LegacyVertex color(float r, float g, float b, float a) {
                vColor = ARGB.colorFromFloat(a, r, g, b);
                return this;
            }

            @Override
            public LegacyVertex color(int r, int g, int b, int a) {
                vColor = ARGB.color(a, r, g, b);
                return this;
            }

            @Override
            public LegacyVertex uv2(int packedLight) {
                vLight = packedLight;
                return this;
            }

            @Override
            public void endVertex() {
                px[index] = vx;
                py[index] = vy;
                pz[index] = vz;
                pu[index] = vu;
                pv[index] = vv;
                pColor[index] = vColor;
                pLight[index] = vLight;
                index++;
                vColor = ARGB.white(1.0F);
                vLight = FULL_BRIGHT;
                if (index == 4) {
                    flush();
                }
            }
        };

        QuadCollector(QuadParticleRenderState state, SingleQuadParticle.Layer layer, Quaternionf rotation) {
            this.state = state;
            this.layer = layer;
            this.rotation = rotation;
        }

        @Override
        public LegacyVertex vertex(float x, float y, float z) {
            this.vx = x;
            this.vy = y;
            this.vz = z;
            return this.vertex;
        }

        private void flush() {
            float cx = 0.0F, cy = 0.0F, cz = 0.0F;
            float u0 = Float.MAX_VALUE, u1 = -Float.MAX_VALUE;
            float v0 = Float.MAX_VALUE, v1 = -Float.MAX_VALUE;
            for (int i = 0; i < 4; i++) {
                cx += px[i];
                cy += py[i];
                cz += pz[i];
                u0 = Math.min(u0, pu[i]);
                u1 = Math.max(u1, pu[i]);
                v0 = Math.min(v0, pv[i]);
                v1 = Math.max(v1, pv[i]);
            }
            cx *= 0.25F;
            cy *= 0.25F;
            cz *= 0.25F;

            float edge = 0.0F;
            for (int i = 0; i < 4; i++) {
                int j = (i + 1) & 3;
                edge += (float) Math.sqrt((px[j] - px[i]) * (px[j] - px[i])
                        + (py[j] - py[i]) * (py[j] - py[i])
                        + (pz[j] - pz[i]) * (pz[j] - pz[i]));
            }
            float scale = edge / 8.0F;

            this.state.add(this.layer, cx, cy, cz,
                    this.rotation.x, this.rotation.y, this.rotation.z, this.rotation.w,
                    scale, u0, u1, v0, v1, pColor[0], pLight[0]);
            this.index = 0;
        }
    }
}
