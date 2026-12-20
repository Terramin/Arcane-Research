package arcaneresearch.client.fx.beams;

import arcaneresearch.Arcaneresearch;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import arcaneresearch.client.fx.LegacyVertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import arcaneresearch.client.fx.ParticleRenderType;
import arcaneresearch.client.fx.particles.ArcaneresearchParticle;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

 




public class FXBeamPower extends ArcaneresearchParticle {
    private static final Identifier BEAM = Identifier.fromNamespaceAndPath(
            Arcaneresearch.MODID, "textures/misc/beam1.png");

    private double targetX, targetY, targetZ;
    private double prevTargetX, prevTargetY, prevTargetZ;
    private float length;
    private float rotYaw, rotPitch, prevYaw, prevPitch;
    private float opacity = 0.3F;

    public FXBeamPower(ClientLevel level, double sx, double sy, double sz,
                       double tx, double ty, double tz, float r, float g, float b, int duration) {
        super(level, sx, sy, sz, 0, 0, 0);
        this.rCol = r;
        this.gCol = g;
        this.bCol = b;
        this.setSize(0.02F, 0.02F);
        this.xd = this.yd = this.zd = 0;
        this.targetX = tx;
        this.targetY = ty;
        this.targetZ = tz;
        this.prevTargetX = tx;
        this.prevTargetY = ty;
        this.prevTargetZ = tz;
        this.calculateGeometry();
        this.prevYaw = rotYaw;
        this.prevPitch = rotPitch;
        this.lifetime = duration;
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        Minecraft mc = Minecraft.getInstance();
        if (mc.getCameraEntity() != null) {
            int visible = mc.options.graphicsPreset().get() != net.minecraft.client.GraphicsPreset.FAST ? 50 : 25;
            if (mc.getCameraEntity().distanceToSqr(sx, sy, sz) > visible * visible) {
                this.lifetime = 0;
            }
        }
    }

    public void updateBeam(double sx, double sy, double sz, double tx, double ty, double tz) {
        this.x = sx;
        this.y = sy;
        this.z = sz;
        this.targetX = tx;
        this.targetY = ty;
        this.targetZ = tz;
        while (this.lifetime - this.age < 4) {
            this.lifetime++;
        }
    }

    public void setPulse(boolean pulse, float r, float g, float b) {
        this.rCol = r;
        this.gCol = g;
        this.bCol = b;
        if (pulse) {
            this.opacity = 0.8F;
        }
    }

    private void calculateGeometry() {
        float dx = (float) (this.x - targetX);
        float dy = (float) (this.y - targetY);
        float dz = (float) (this.z - targetZ);
        this.length = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        float horizontal = Mth.sqrt(dx * dx + dz * dz);
        this.rotYaw = (float) (Math.atan2(dx, dz) * 180.0 / Math.PI);
        this.rotPitch = (float) (Math.atan2(dy, horizontal) * 180.0 / Math.PI);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.prevTargetX = targetX;
        this.prevTargetY = targetY;
        this.prevTargetZ = targetZ;
        this.prevYaw = rotYaw;
        this.prevPitch = rotPitch;
        this.calculateGeometry();

        if (this.opacity > 0.3F) this.opacity -= 0.025F;
        if (this.opacity < 0.3F) this.opacity = 0.3F;

        if (this.age++ >= this.lifetime) {
            this.remove();
        }
    }

    @Override
    public void render(@NotNull LegacyVertexConsumer buffer, @NotNull Camera camera, float partialTicks) {
        if (this.length <= 0.0F) return;
        Vec3 camPos = camera.position();
        float sx = (float) (Mth.lerp(partialTicks, this.xo, this.x) - camPos.x);
        float sy = (float) (Mth.lerp(partialTicks, this.yo, this.y) - camPos.y);
        float sz = (float) (Mth.lerp(partialTicks, this.zo, this.z) - camPos.z);
        float tx = (float) (Mth.lerp(partialTicks, prevTargetX, targetX) - camPos.x);
        float ty = (float) (Mth.lerp(partialTicks, prevTargetY, targetY) - camPos.y);
        float tz = (float) (Mth.lerp(partialTicks, prevTargetZ, targetZ) - camPos.z);

        float dx = sx - tx;
        float dy = sy - ty;
        float dz = sz - tz;
        float beamLen = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        float yaw = Mth.lerp(partialTicks, prevYaw, rotYaw);
        float pitch = Mth.lerp(partialTicks, prevPitch, rotPitch);

        Minecraft mc = Minecraft.getInstance();
        float slide = mc.player != null ? mc.player.tickCount + partialTicks : 0.0F;
        float uvOffset = -slide * 0.2F - Mth.floor(-slide * 0.1F);

        PoseStack pose = new PoseStack();
        pose.pushPose();
        pose.translate(sx, sy, sz);
        pose.rotate(Axis.XP.rotationDegrees(90.0F));
        pose.rotate(Axis.ZN.rotationDegrees(180.0F + yaw));
        pose.rotate(Axis.XP.rotationDegrees(pitch));

        LegacyVertexConsumer builder = buffer;
        builder.setTexture(BEAM);
        builder.setBlend(true);
        builder.setTriangles(false);
        builder.setDepthWrite(false);
        float halfWidth = 0.15F * 0.7F;
        for (int t = 0; t < 2; t++) {
            float v0 = uvOffset + t / 3.0F;
            float v1 = beamLen + v0;
            Matrix4f m = pose.last().pose();
            emit(builder, m, -halfWidth, beamLen, 1.0F, v1, opacity);
            emit(builder, m, -halfWidth, 0.0F, 1.0F, v0, opacity);
            emit(builder, m, halfWidth, 0.0F, 0.0F, v0, opacity);
            emit(builder, m, halfWidth, beamLen, 0.0F, v1, opacity);
            pose.rotate(Axis.YP.rotationDegrees(90.0F));
        }
        pose.popPose();
    }

    private void emit(LegacyVertexConsumer builder, Matrix4f m, float x, float y, float u, float v, float a) {
        builder.vertex(m, x, y, 0.0F).uv(u, v).color(rCol, gCol, bCol, a).endVertex();
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.CUSTOM;
    }

    public boolean shouldCull() {
        return false;
    }
}
