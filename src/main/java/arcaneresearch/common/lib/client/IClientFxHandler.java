package arcaneresearch.common.lib.client;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;















public interface IClientFxHandler {

    default void sparkle(Level level, float x, float y, float z, float size, int color, float gravity) {
    }

    default void arcBolt(Level level, double x, double y, double z,
                         double tx, double ty, double tz) {
    }

    default Object beamCont(Level level, LivingEntity caster, double tx, double ty, double tz,
                            int type, int color, boolean reverse, float endMod,
                            Object previous, int impact) {
        return previous;
    }

    default void excavate(Level level, BlockPos pos, LivingEntity player, int progress) {
    }

    default Vec3 tipStart(LivingEntity caster) {
        return caster == null ? Vec3.ZERO : caster.getEyePosition();
    }

    default void spark(double x, double y, double z, float size,
                       float r, float g, float b, float a) {
    }

    default void fluxGoo(double x, double y, double z) {
    }

    default void essentiaTrail(BlockPos from, BlockPos to, int count, int color,
                               float scale, int ext) {
    }

    default void smokeSpiral(double x, double y, double z, float radius,
                             int start, int minY, int color) {
    }

    default Object beamPower(double sx, double sy, double sz, double tx, double ty, double tz,
                             float r, float g, float b, boolean pulse, Object previous) {
        return previous;
    }

    default void sanitySoapTick(Level level, LivingEntity entity) {
    }

    default void sanitySoapRelease(Level level, Player player) {
    }

    default void slimeJumpFX(Entity entity, int size) {
    }

    default void burst(double x, double y, double z, float size) {
    }

    default void drawGenericParticles(double x, double y, double z,
                                      double motionX, double motionY, double motionZ,
                                      GenericParticleData data) {
    }

    default void drawGenericParticles(double x, double y, double z,
                                      double mx, double my, double mz,
                                      float r, float g, float b, float alpha, boolean loop,
                                      int start, int num, int inc, int age, int delay,
                                      float scale, float rot, int layer) {
    }
}
