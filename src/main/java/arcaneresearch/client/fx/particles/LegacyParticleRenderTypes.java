package arcaneresearch.client.fx.particles;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.ArcaneRenderPipelines;
import arcaneresearch.compat.LayerClass;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

public final class LegacyParticleRenderTypes {
    public static final Identifier BASE_PARTICLES =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/base_particles.png");

    private static final Map<Key, RenderType> CACHE = new HashMap<>();

    private LegacyParticleRenderTypes() {
    }

    public static RenderType get(Identifier texture, boolean additive, boolean depthTest,
                                 boolean depthWrite, boolean triangles) {
        return CACHE.computeIfAbsent(new Key(texture, additive, depthTest, depthWrite, triangles),
                LegacyParticleRenderTypes::create);
    }

    private static RenderType create(Key key) {
        RenderSetup setup = RenderSetup.builder(stage ->
                        ArcaneRenderPipelines.legacyParticle(key.additive(), key.depthTest(), key.depthWrite(),
                                key.triangles(), stage))
                .withTexture("Sampler0", key.texture())
                .useLightmap()
                .createRenderSetup();
        RenderType type = RenderType.create("arcaneresearch_particle", setup);
        LayerClass.register(type, !key.depthTest()
                ? LayerClass.XRAY
                : key.additive() ? LayerClass.ADDITIVE : LayerClass.ALPHA);
        return type;
    }

    public record Key(Identifier texture, boolean additive, boolean depthTest, boolean depthWrite,
                      boolean triangles) {
    }
}
