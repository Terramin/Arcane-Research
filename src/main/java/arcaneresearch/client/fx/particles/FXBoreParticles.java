package arcaneresearch.client.fx.particles;

import arcaneresearch.client.fx.LegacyVertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import arcaneresearch.client.fx.ParticleRenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class FXBoreParticles extends ArcaneresearchParticle {
    private static final float GRAVITY = 0.01f;
    private static final double MIN_DIST = 1.0e-6;

    private final BlockState blockState;
    private final ItemStack itemStack;
    private int side;
    private Entity target;
    private double targetX;
    private double targetY;
    private double targetZ;

    private final Vector3f renderScratch = new Vector3f();

    public FXBoreParticles(ClientLevel level, double x, double y, double z,
                           double tx, double ty, double tz,
                           BlockState state, int side) {
        super(level, x, y, z);
        this.blockState = state;
        this.itemStack = null;
        this.side = side;
        this.setSprite(Minecraft.getInstance().getModelManager().getBlockStateModelSet()
                .getParticleMaterial(state).sprite());

        this.rCol = 0.6f;
        this.gCol = 0.6f;
        this.bCol = 0.6f;
        this.quadSize = this.random.nextFloat() * 0.3f + 0.4f;

        this.targetX = tx;
        this.targetY = ty;
        this.targetZ = tz;

        double dx = tx - x;
        double dy = ty - y;
        double dz = tz - z;

        int base = (int) (Mth.sqrt((float) (dx * dx + dy * dy + dz * dz)) * 10.0f);
        if (base < 1) base = 1;
        this.lifetime = base / 2 + this.random.nextInt(base);

        float f3 = 0.01f;
        this.xd = this.random.nextGaussian() * f3;
        this.yd = this.random.nextGaussian() * f3;
        this.zd = this.random.nextGaussian() * f3;

        this.gravity = GRAVITY;
    }

    public FXBoreParticles(ClientLevel level, double x, double y, double z,
                           double tx, double ty, double tz,
                           double sx, double sy, double sz,
                           ItemStack item) {
        super(level, x, y, z, sx, sy, sz);
        this.blockState = null;
        this.itemStack = item;
        net.minecraft.client.renderer.item.ItemStackRenderState renderState =
                new net.minecraft.client.renderer.item.ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(renderState, item,
                net.minecraft.world.item.ItemDisplayContext.GROUND, level, null, 0);
        net.minecraft.client.resources.model.sprite.Material.Baked material =
                renderState.pickParticleMaterial(this.random);
        this.setSprite(material != null
                ? material.sprite()
                : Minecraft.getInstance().getAtlasManager()
                        .getAtlasOrThrow(net.minecraft.data.AtlasIds.ITEMS).missingSprite());

        this.rCol = 0.6f;
        this.gCol = 0.6f;
        this.bCol = 0.6f;
        this.quadSize = this.random.nextFloat() * 0.3f + 0.4f;

        this.targetX = tx;
        this.targetY = ty;
        this.targetZ = tz;

        double dx = tx - x;
        double dy = ty - y;
        double dz = tz - z;

        int base = (int) (Mth.sqrt((float) (dx * dx + dy * dy + dz * dz)) * 10.0f);
        if (base < 1) base = 1;
        this.lifetime = base / 2 + this.random.nextInt(base);

        this.xd = sx + this.random.nextGaussian() * 0.01f;
        this.yd = sy + this.random.nextGaussian() * 0.01f;
        this.zd = sz + this.random.nextGaussian() * 0.01f;

        this.gravity = GRAVITY;

        Minecraft mc = Minecraft.getInstance();
        Entity renderEntity = mc.getCameraEntity();
        int visibleDistance = mc.options.graphicsPreset().get() != net.minecraft.client.GraphicsPreset.FAST ? 64 : 32;

        if (renderEntity != null && renderEntity.distanceToSqr(x, y, z) > (double) visibleDistance * visibleDistance) {
            this.lifetime = 0;
        }
    }

    public FXBoreParticles setTarget(Entity target) {
        this.target = target;
        return this;
    }

    public FXBoreParticles getObjectColor(BlockPos pos) {
        if (pos == null) return this;

        if (this.blockState == null || this.level.getBlockState(pos) != this.blockState) {
            if (this.itemStack != null) {
                int color = ItemParticleTint.resolve(this.itemStack);
                if (color != -1) {
                    this.rCol = ParticleTint.red(this.rCol, color);
                    this.gCol = ParticleTint.green(this.gCol, color);
                    this.bCol = ParticleTint.blue(this.bCol, color);
                }
            }
            return this;
        }

        if (this.blockState.getBlock() == Blocks.GRASS_BLOCK && this.side != 1) {
            return this;
        }

        try {
            net.minecraft.client.color.block.BlockTintSource tint =
                    Minecraft.getInstance().getBlockColors().getTintSource(this.blockState, 0);
            if (tint != null) {
                int color = tint.colorInWorld(this.blockState, this.level, pos);
                this.rCol *= (color >> 16 & 0xFF) / 255.0f;
                this.gCol *= (color >> 8 & 0xFF) / 255.0f;
                this.bCol *= (color & 0xFF) / 255.0f;
            }
        } catch (Exception ignored) {
        }

        return this;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.target != null) {
            this.targetX = this.target.getX();
            this.targetY = this.target.getY() + this.target.getEyeHeight();
            this.targetZ = this.target.getZ();
        }

        if (this.age++ >= this.lifetime
                || (Mth.floor(this.x) == Mth.floor(this.targetX)
                && Mth.floor(this.y) == Mth.floor(this.targetY)
                && Mth.floor(this.z) == Mth.floor(this.targetZ))) {
            this.remove();
            return;
        }

        this.move(this.xd, this.yd, this.zd);

        this.xd *= 0.985;
        this.yd *= 0.95;
        this.zd *= 0.985;

        double dx = this.targetX - this.x;
        double dy = this.targetY - this.y;
        double dz = this.targetZ - this.z;

        double dist = Mth.sqrt((float) (dx * dx + dy * dy + dz * dz));

        if (dist > MIN_DIST) {
            double clamp = Math.min(0.25, dist / 15.0);

            if (dist < 2.0) {
                this.quadSize *= 0.9f;
            }

            double invDist = 1.0 / dist;
            dx *= invDist;
            dy *= invDist;
            dz *= invDist;

            this.xd += dx * clamp;
            this.yd += dy * clamp;
            this.zd += dz * clamp;

            this.xd = Math.clamp(this.xd, -clamp, clamp);
            this.yd = Math.clamp(this.yd, -clamp, clamp);
            this.zd = Math.clamp(this.zd, -clamp, clamp);
        }

        this.xd += this.random.nextGaussian() * 0.005;
        this.yd += this.random.nextGaussian() * 0.005;
        this.zd += this.random.nextGaussian() * 0.005;
    }

    @Override
    public void render(LegacyVertexConsumer buffer, Camera camera, float partialTicks) {
        Vec3 cameraPos = camera.position();

        float x = (float) (Mth.lerp(partialTicks, this.xo, this.x) - cameraPos.x());
        float y = (float) (Mth.lerp(partialTicks, this.yo, this.y) - cameraPos.y());
        float z = (float) (Mth.lerp(partialTicks, this.zo, this.z) - cameraPos.z());

        Quaternionf quaternion = camera.rotation();

        float size = 0.1f * this.quadSize;

        float u0 = this.getU0();
        float u1 = this.getU1();
        float v0 = this.getV0();
        float v1 = this.getV1();

        int light = this.getLightColor(partialTicks);

        float cr = this.rCol;
        float cg = this.gCol;
        float cb = this.bCol;

        Vector3f v = renderScratch;

        v.set(-1.0F, -1.0F, 0.0F).rotate(quaternion).mul(size).add(x, y, z);
        buffer.vertex(v.x(), v.y(), v.z()).uv(u0, v1).color(cr, cg, cb, 1.0f).uv2(light).endVertex();

        v.set(-1.0F, 1.0F, 0.0F).rotate(quaternion).mul(size).add(x, y, z);
        buffer.vertex(v.x(), v.y(), v.z()).uv(u0, v0).color(cr, cg, cb, 1.0f).uv2(light).endVertex();

        v.set(1.0F, 1.0F, 0.0F).rotate(quaternion).mul(size).add(x, y, z);
        buffer.vertex(v.x(), v.y(), v.z()).uv(u1, v0).color(cr, cg, cb, 1.0f).uv2(light).endVertex();

        v.set(1.0F, -1.0F, 0.0F).rotate(quaternion).mul(size).add(x, y, z);
        buffer.vertex(v.x(), v.y(), v.z()).uv(u1, v1).color(cr, cg, cb, 1.0f).uv2(light).endVertex();
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.TERRAIN_SHEET;
    }
}