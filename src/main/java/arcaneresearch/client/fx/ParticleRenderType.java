package arcaneresearch.client.fx;

import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.ParticleRenderPipelineVariant;
import net.minecraft.resources.Identifier;

 








public class ParticleRenderType {
    public static final ParticleRenderType PARTICLE_SHEET_TRANSLUCENT =
            new ParticleRenderType("PARTICLE_SHEET_TRANSLUCENT", SingleQuadParticle.Layer.TRANSLUCENT);
    public static final ParticleRenderType PARTICLE_SHEET_LIT =
            new ParticleRenderType("PARTICLE_SHEET_LIT", SingleQuadParticle.Layer.OPAQUE);
    public static final ParticleRenderType TERRAIN_SHEET =
            new ParticleRenderType("TERRAIN_SHEET", SingleQuadParticle.Layer.TRANSLUCENT_TERRAIN);
    public static final ParticleRenderType CUSTOM =
            new ParticleRenderType("CUSTOM", SingleQuadParticle.Layer.TRANSLUCENT);
    public static final ParticleRenderType NO_RENDER =
            new ParticleRenderType("NO_RENDER", SingleQuadParticle.Layer.OPAQUE);

    private final String name;
    private final SingleQuadParticle.Layer layer;

    public ParticleRenderType(String name, SingleQuadParticle.Layer layer) {
        this.name = name;
        this.layer = layer;
    }

    public String getName() {
        return name;
    }

    public SingleQuadParticle.Layer layer() {
        return layer;
    }

    @Override
    public String toString() {
        return name;
    }

     


    public static SingleQuadParticle.Layer layer(Identifier texture, boolean translucent) {
        return new SingleQuadParticle.Layer(translucent, texture, stage -> {
            if (translucent) {
                return RenderPipelines.particle(
                        new RenderPipelines.ParticleParameters(ParticleRenderPipelineVariant.TRANSLUCENT, stage));
            }
            return stage == null
                    ? RenderPipelines.particle(
                            new RenderPipelines.ParticleParameters(ParticleRenderPipelineVariant.OPAQUE, stage))
                    : null;
        });
    }
}
