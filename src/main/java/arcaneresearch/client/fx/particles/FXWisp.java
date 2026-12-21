package arcaneresearch.client.fx.particles;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class FXWisp extends TextureSheetParticle {
    protected static final int GRID_SIZE = 64;

    private static final int FULLBRIGHT = 0xF000F0;
    private static final float UV_STEP = 0.015625f;
    private static final float SIZE_FACTOR = 0.5f;
    private static final float RENDER_ALPHA = 0.2f;
    private static final float MAX_DIST_SQ = 1024.0f;
    private static final float V_START = 0.046875f;
    private static final float INITIAL_QUAD_SIZE_FACTOR = 0.4f;

    private final Vector3f renderScratch = new Vector3f();

    protected Entity target;
    protected int blendMode = 1;
    protected int spriteIndexX = 0;
    protected int spriteIndexY = 0;
    public boolean shrink = false;
    public float particleGravity = 0.0F;
    public float moteParticleScale = 1.0F;
    public int moteHalfLife = 0;

    public FXWisp(ClientLevel level, double x, double y, double z, Entity target) {
        super(level, x, y, z, 0, 0, 0);

        this.target = target;
        this.xd = this.random.nextGaussian() * 0.03;
        this.yd = -0.05;
        this.zd = this.random.nextGaussian() * 0.03;

        this.quadSize *= INITIAL_QUAD_SIZE_FACTOR;
        this.lifetime = (int) (40.0 / (Math.random() * 0.3 + 0.7));
        this.moteParticleScale = this.quadSize;
        this.moteHalfLife = this.lifetime / 2;
        this.setSize(0.01f, 0.01f);
        this.blendMode = 771;

        this.rCol = this.random.nextFloat() * 0.05f;
        this.gCol = this.random.nextFloat() * 0.05f;
        this.bCol = this.random.nextFloat() * 0.05f;
    }

    public void setParticleTextureIndex(int index) {
        if (index < 0) index = 0;
        this.spriteIndexX = index % GRID_SIZE;
        this.spriteIndexY = index / GRID_SIZE;
    }

    @Override
    protected float getU0() {
        return (float) spriteIndexX / (float) GRID_SIZE;
    }

    @Override
    protected float getU1() {
        return ((float) spriteIndexX + 1.0f) / (float) GRID_SIZE;
    }

    @Override
    protected float getV0() {
        return (float) spriteIndexY / (float) GRID_SIZE;
    }

    @Override
    protected float getV1() {
        return ((float) spriteIndexY + 1.0f) / (float) GRID_SIZE;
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

        this.yd -= 0.04D * this.particleGravity;
        this.move(this.xd, this.yd, this.zd);

        if (this.target != null) {
            this.xd *= 0.985D;
            this.yd *= 0.985D;
            this.zd *= 0.985D;
            double dx = this.target.getX() - this.x;
            double dy = this.target.getY() + this.target.getBbHeight() * 0.5D - this.y;
            double dz = this.target.getZ() - this.z;
            double d11 = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (d11 > 1.0E-4D) {
                double d13 = 0.2D;
                dx /= d11;
                dy /= d11;
                dz /= d11;
                this.xd += dx * d13;
                this.yd += dy * d13;
                this.zd += dz * d13;
                this.xd = Mth.clamp(this.xd, -0.2D, 0.2D);
                this.yd = Mth.clamp(this.yd, -0.2D, 0.2D);
                this.zd = Mth.clamp(this.zd, -0.2D, 0.2D);
            }
        } else {
            this.xd *= 0.9800000190734863D;
            this.yd *= 0.9800000190734863D;
            this.zd *= 0.9800000190734863D;
            if (this.onGround) {
                this.xd *= 0.699999988079071D;
                this.zd *= 0.699999988079071D;
            }
        }
    }

    @Override
    public void render(@NotNull VertexConsumer buffer, @NotNull Camera camera, float partialTicks) {
        Entity viewEntity = Minecraft.getInstance().getCameraEntity();
        if (viewEntity == null) return;

        float agescale;
        if (this.shrink) {
            agescale = (this.lifetime - this.age) / (float) this.lifetime;
        } else {
            agescale = this.age / (float) Math.max(1, this.moteHalfLife);
            if (agescale > 1.0F) agescale = 2.0F - agescale;
        }
        double dist = viewEntity.distanceToSqr(this.x, this.y, this.z);
        float distFade = (float) (1.0 - Math.min(MAX_DIST_SQ, dist) / MAX_DIST_SQ);
        float finalAlpha = 0.75F * Mth.clamp(agescale, 0.0F, 1.0F) * distFade;

        if (finalAlpha <= 0) return;

        Vec3 cameraPos = camera.getPosition();

        float x = (float) (Mth.lerp(partialTicks, this.xo, this.x) - cameraPos.x());
        float y = (float) (Mth.lerp(partialTicks, this.yo, this.y) - cameraPos.y());
        float z = (float) (Mth.lerp(partialTicks, this.zo, this.z) - cameraPos.z());

        float size = 0.5F * this.moteParticleScale * Mth.clamp(agescale, 0.0F, 1.0F);

        int frame = this.age % 13;
        float u0 = frame / 64.0f;
        float u1 = u0 + UV_STEP;
        float v0 = V_START;
        float v1 = v0 + UV_STEP;

        Quaternionf quaternion = camera.rotation();

        float cr = this.rCol;
        float cg = this.gCol;
        float cb = this.bCol;

        Vector3f v = renderScratch;

        v.set(-1.0F, -1.0F, 0.0F).rotate(quaternion).mul(size).add(x, y, z);
        buffer.vertex(v.x(), v.y(), v.z()).uv(u1, v1).color(cr, cg, cb, finalAlpha).uv2(FULLBRIGHT).endVertex();

        v.set(-1.0F, 1.0F, 0.0F).rotate(quaternion).mul(size).add(x, y, z);
        buffer.vertex(v.x(), v.y(), v.z()).uv(u1, v0).color(cr, cg, cb, finalAlpha).uv2(FULLBRIGHT).endVertex();

        v.set(1.0F, 1.0F, 0.0F).rotate(quaternion).mul(size).add(x, y, z);
        buffer.vertex(v.x(), v.y(), v.z()).uv(u0, v0).color(cr, cg, cb, finalAlpha).uv2(FULLBRIGHT).endVertex();

        v.set(1.0F, -1.0F, 0.0F).rotate(quaternion).mul(size).add(x, y, z);
        buffer.vertex(v.x(), v.y(), v.z()).uv(u0, v1).color(cr, cg, cb, finalAlpha).uv2(FULLBRIGHT).endVertex();
    }

    @Override
    public int getLightColor(float partialTick) {
        return FULLBRIGHT;
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return blendMode == 1 ? FXGeneric.ADDITIVE_LAYER : FXGeneric.NORMAL_LAYER;
    }

    public int getFXLayer() {
        return (blendMode != 1) ? 1 : 0;
    }

    @Override
    public void setColor(float r, float g, float b) {
        this.rCol = r;
        this.gCol = g;
        this.bCol = b;
    }

    public void setScale(float scale) {
        this.quadSize = scale;
    }

    public void setMaxAge(int maxAge) {
        this.lifetime = maxAge;
    }

    public void setBlendMode(int mode) {
        this.blendMode = mode;
    }
}