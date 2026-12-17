package arcaneresearch.client.fx.particles;

import net.minecraft.client.Camera;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.world.phys.Vec3;

public final class LegacyParticleGroup extends ParticleGroup<ArcaneresearchParticle> {
    public LegacyParticleGroup(ParticleEngine engine) {
        super(engine);
    }

    @Override
    public ParticleGroupRenderState extractRenderState(Frustum frustum, Camera camera, float partialTickTime) {
        LegacyParticleRenderState state = new LegacyParticleRenderState();
        for (ArcaneresearchParticle particle : this.particles) {
            Vec3 pos = particle.getPos();
            if (frustum.pointInFrustum(pos.x, pos.y, pos.z)) {
                particle.render(state.capture(particle), camera, partialTickTime);
            }
        }
        return state;
    }
}
