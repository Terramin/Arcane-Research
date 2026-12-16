package arcaneresearch.common.lib.client;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.fx.FXDispatcher;
import arcaneresearch.client.fx.SanitySoapFx;
import arcaneresearch.client.fx.WandFX;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;









@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class ClientFxHandler implements IClientFxHandler {

    private static final ClientFxHandler INSTANCE = new ClientFxHandler();

    private ClientFxHandler() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        ClientFx.install(INSTANCE);
    }

    @Override
    public void sparkle(Level level, float x, float y, float z, float size, int color, float gravity) {
        WandFX.sparkle(level, x, y, z, size, color, gravity);
    }

    @Override
    public void arcBolt(Level level, double x, double y, double z, double tx, double ty, double tz) {
        WandFX.arcBolt(level, x, y, z, tx, ty, tz);
    }

    @Override
    public Object beamCont(Level level, LivingEntity caster, double tx, double ty, double tz,
                           int type, int color, boolean reverse, float endMod,
                           Object previous, int impact) {
        return WandFX.beamCont(level, caster, tx, ty, tz, type, color, reverse, endMod, previous, impact);
    }

    @Override
    public void excavate(Level level, BlockPos pos, LivingEntity player, int progress) {
        WandFX.excavateFX(level, pos, player, progress);
    }

    @Override
    public Vec3 tipStart(LivingEntity caster) {
        return WandFX.tipStart(caster);
    }

    @Override
    public void spark(double x, double y, double z, float size, float r, float g, float b, float a) {
        FXDispatcher.INSTANCE.spark(x, y, z, size, r, g, b, a);
    }

    @Override
    public void fluxGoo(double x, double y, double z) {
        FXDispatcher.INSTANCE.fluxGooFX(x, y, z);
    }

    @Override
    public void essentiaTrail(BlockPos from, BlockPos to, int count, int color, float scale, int ext) {
        FXDispatcher.INSTANCE.essentiaTrailFx(from, to, count, color, scale, ext);
    }

    @Override
    public void smokeSpiral(double x, double y, double z, float radius, int start, int minY, int color) {
        FXDispatcher.INSTANCE.smokeSpiral(x, y, z, radius, start, minY, color);
    }

    @Override
    public Object beamPower(double sx, double sy, double sz, double tx, double ty, double tz,
                            float r, float g, float b, boolean pulse, Object previous) {
        return FXDispatcher.INSTANCE.beamPower(sx, sy, sz, tx, ty, tz, r, g, b, pulse, previous);
    }

    @Override
    public void sanitySoapTick(Level level, LivingEntity entity) {
        SanitySoapFx.onUseTick(level, entity);
    }

    @Override
    public void sanitySoapRelease(Level level, Player player) {
        SanitySoapFx.onRelease(level, player);
    }

    @Override
    public void slimeJumpFX(Entity entity, int size) {
        FXDispatcher.INSTANCE.slimeJumpFX(entity, size);
    }

    @Override
    public void burst(double x, double y, double z, float size) {
        FXDispatcher.INSTANCE.burst(x, y, z, size);
    }

    @Override
    public void drawGenericParticles(double x, double y, double z,
                                     double motionX, double motionY, double motionZ,
                                     GenericParticleData data) {
        FXDispatcher.GenPart part = new FXDispatcher.GenPart();
        part.grid = data.grid;
        part.age = data.age;
        part.redStart = data.redStart;
        part.greenStart = data.greenStart;
        part.blueStart = data.blueStart;
        part.redEnd = data.redEnd;
        part.greenEnd = data.greenEnd;
        part.blueEnd = data.blueEnd;
        part.alpha = data.alpha;
        part.scale = data.scale;
        part.rot = data.rot;
        part.rotstart = data.rotstart;
        part.loop = data.loop;
        part.partStart = data.partStart;
        part.partNum = data.partNum;
        part.partInc = data.partInc;
        part.layer = data.layer;
        part.slowDown = data.slowDown;
        part.grav = data.grav;
        part.randX = data.randX;
        part.randY = data.randY;
        part.randZ = data.randZ;
        part.delay = data.delay;
        FXDispatcher.INSTANCE.drawGenericParticles(x, y, z, motionX, motionY, motionZ, part);
    }

    @Override
    public void drawGenericParticles(double x, double y, double z,
                                     double mx, double my, double mz,
                                     float r, float g, float b, float alpha, boolean loop,
                                     int start, int num, int inc, int age, int delay,
                                     float scale, float rot, int layer) {
        FXDispatcher.INSTANCE.drawGenericParticles(x, y, z, mx, my, mz, r, g, b, alpha, loop,
                start, num, inc, age, delay, scale, rot, layer);
    }
}
