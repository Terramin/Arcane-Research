package arcaneresearch.client.fx.particles;

import arcaneresearch.client.fx.LegacyVertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import arcaneresearch.client.fx.ParticleRenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class FXBoreSparkle extends ArcaneresearchParticle {
    private static final int FULLBRIGHT = 0xF000F0;
    private static final double MIN_DIST = 1.0e-6;

    private Entity target;
    private double targetX;
    private double targetY;
    private double targetZ;

    private final Vector3f renderScratch = new Vector3f();

    public FXBoreSparkle(ClientLevel level, double x, double y, double z,
                         double tx, double ty, double tz) {
        super(level, x, y, z, 0, 0, 0);

        this.rCol = 0.2f;
        this.gCol = 0.6f + random.nextFloat() * 0.3f;
        this.bCol = 0.2f;
        this.quadSize = random.nextFloat() * 0.5f + 0.5f;

        this.targetX = tx;
        this.targetY = ty;
        this.targetZ = tz;

        double dx = tx - x;
        double dy = ty - y;
        double dz = tz - z;

        int base = (int) (Mth.sqrt((float) (dx * dx + dy * dy + dz * dz)) * 10.0f);
        if (base < 1) base = 1;
        this.lifetime = base / 2 + random.nextInt(base);

        float f3 = 0.01f;
        this.xd = random.nextGaussian() * f3;
        this.yd = random.nextGaussian() * f3;
        this.zd = random.nextGaussian() * f3;

        this.gravity = 0.2f;

        Minecraft mc = Minecraft.getInstance();
        int visibleDistance = mc.options.graphicsPreset().get() != net.minecraft.client.GraphicsPreset.FAST ? 64 : 32;

        if (mc.getCameraEntity() != null
                && mc.getCameraEntity().distanceToSqr(x, y, z) > (double) visibleDistance * visibleDistance) {
            this.lifetime = 0;
        }
    }

    public FXBoreSparkle(ClientLevel level, double x, double y, double z, Entity target) {
        this(level, x, y, z,
                target.getX(),
                target.getY() + target.getEyeHeight(),
                target.getZ());
        this.target = target;
    }

    @Override
    public void tick() {
        this.xo = x;
        this.yo = y;
        this.zo = z;

        if (target != null) {
            targetX = target.getX();
            targetY = target.getY() + target.getEyeHeight();
            targetZ = target.getZ();
        }

        if (this.age++ >= this.lifetime
                || (Mth.floor(x) == Mth.floor(targetX)
                && Mth.floor(y) == Mth.floor(targetY)
                && Mth.floor(z) == Mth.floor(targetZ))) {
            this.remove();
            return;
        }

        move(xd, yd, zd);

        xd *= 0.985;
        yd *= 0.95;
        zd *= 0.985;

        double dx = targetX - x;
        double dy = targetY - y;
        double dz = targetZ - z;
        double dist = Mth.sqrt((float) (dx * dx + dy * dy + dz * dz));

        if (dist > MIN_DIST) {
            double clamp = Math.min(0.25, dist / 15.0);

            if (dist < 2.0) {
                quadSize *= 0.9f;
            }

            double invDist = 1.0 / dist;
            dx *= invDist;
            dy *= invDist;
            dz *= invDist;

            xd += dx * clamp;
            yd += dy * clamp;
            zd += dz * clamp;

            xd = Math.clamp(xd, -clamp, clamp);
            yd = Math.clamp(yd, -clamp, clamp);
            zd = Math.clamp(zd, -clamp, clamp);
        }

        xd += random.nextGaussian() * 0.01;
        yd += random.nextGaussian() * 0.01;
        zd += random.nextGaussian() * 0.01;
    }

    @Override
    public void render(LegacyVertexConsumer buffer, Camera camera, float partialTicks) {
        Vec3 camPos = camera.position();

        float px = (float) (Mth.lerp(partialTicks, xo, x) - camPos.x());
        float py = (float) (Mth.lerp(partialTicks, yo, y) - camPos.y());
        float pz = (float) (Mth.lerp(partialTicks, zo, z) - camPos.z());

        float bob = Mth.sin(age / 3.0f) * 0.5f + 1.0f;
        float size = 0.1f * quadSize * bob;

        Quaternionf rotation = camera.rotation();

        int frame = age % 4;
        float u0 = frame / 64.0f;
        float u1 = u0 + 0.015625f;
        float v0 = 0.0625f;
        float v1 = v0 + 0.015625f;

        float cr = this.rCol;
        float cg = this.gCol;
        float cb = this.bCol;

        Vector3f v = renderScratch;

        v.set(-1.0f, -1.0f, 0.0f).rotate(rotation).mul(size).add(px, py, pz);
        buffer.vertex(v.x(), v.y(), v.z()).uv(u1, v1).color(cr, cg, cb, 1.0f).uv2(FULLBRIGHT).endVertex();

        v.set(-1.0f, 1.0f, 0.0f).rotate(rotation).mul(size).add(px, py, pz);
        buffer.vertex(v.x(), v.y(), v.z()).uv(u1, v0).color(cr, cg, cb, 1.0f).uv2(FULLBRIGHT).endVertex();

        v.set(1.0f, 1.0f, 0.0f).rotate(rotation).mul(size).add(px, py, pz);
        buffer.vertex(v.x(), v.y(), v.z()).uv(u0, v0).color(cr, cg, cb, 1.0f).uv2(FULLBRIGHT).endVertex();

        v.set(1.0f, -1.0f, 0.0f).rotate(rotation).mul(size).add(px, py, pz);
        buffer.vertex(v.x(), v.y(), v.z()).uv(u0, v1).color(cr, cg, cb, 1.0f).uv2(FULLBRIGHT).endVertex();
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return FXGeneric.ADDITIVE_LAYER;
    }

    public void setGravity(float value) {
        this.gravity = value;
    }
}