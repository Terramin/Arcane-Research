package arcaneresearch.client.lib;

import static org.junit.jupiter.api.Assertions.assertEquals;

import arcaneresearch.testutil.TestGame;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("GUI pipelines: additive glow")
class GuiPipelinesTest {

    @Test
    @DisplayName("the additive GUI pipeline blends with SRC_ALPHA/ONE")
    void additivePipelineUsesLightning() {
        TestGame.ensureBootstrapped();
        BlendFunction blend = GuiPipelines.ADDITIVE_TEXTURED.pipeline()
                .getColorTargetStates().get(0).blendFunction().orElseThrow();
        assertEquals(BlendFunction.LIGHTNING, blend);
    }
}
