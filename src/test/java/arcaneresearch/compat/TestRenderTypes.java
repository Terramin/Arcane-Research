package arcaneresearch.compat;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

/**
 * Builds real {@link RenderType} instances without a running game, so layer
 * classification and buffer ordering can be tested against the actual types.
 */
public final class TestRenderTypes {

    private static final AtomicInteger IDS = new AtomicInteger();

    private TestRenderTypes() {
    }

    /** An opaque type (no blend state), not registered with {@link LayerClass}. */
    public static RenderType opaque() {
        return create(false);
    }

    /** A blended type (translucent blend state), not registered with {@link LayerClass}. */
    public static RenderType blended() {
        return create(true);
    }

    /** A type registered as {@code layerClass}; its blend state follows the class. */
    public static RenderType of(LayerClass layerClass) {
        RenderType type = create(layerClass.blended());
        LayerClass.register(type, layerClass);
        return type;
    }

    private static RenderType create(boolean blended) {
        int id = IDS.incrementAndGet();
        RenderPipeline.Builder builder = RenderPipeline.builder()
                .withLocation(Identifier.fromNamespaceAndPath("arcaneresearch", "test/layer_" + id))
                .withVertexShader(Identifier.fromNamespaceAndPath("arcaneresearch", "test/vertex"))
                .withFragmentShader(Identifier.fromNamespaceAndPath("arcaneresearch", "test/fragment"))
                .withPrimitiveTopology(PrimitiveTopology.QUADS);
        if (blended) {
            builder.withColorTargetState(new ColorTargetState(
                    Optional.of(BlendFunction.TRANSLUCENT), ColorTargetState.WRITE_ALL));
        }
        return RenderType.create("test_layer_" + id,
                RenderSetup.nonOitBuilder(builder.build()).createRenderSetup());
    }
}
