package arcaneresearch.render;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Rift in a Jar renderers: the real instability reaches the geometry")
class RiftJarRendererStabilityTest {

    @Test
    @DisplayName("the block entity renderer passes the stored stability")
    void blockEntityRendererPassesStoredStability() {
        String source = RenderSources.compact(RenderSources.source(
                "arcaneresearch/client/renderers/tile/RiftJarRenderer.java"));

        assertTrue(source.matches("(?s).*geometry\\.render\\([^;]*tile\\.getStability\\(\\).*"),
                "RiftJarRenderer must pass tile.getStability(), not the 0.0f placeholder");
    }

    @Test
    @DisplayName("the item renderer passes the stability stored in the stack")
    void itemRendererPassesStackStability() {
        String source = RenderSources.compact(RenderSources.source(
                "arcaneresearch/client/renderers/item/RiftJarItemRenderer.java"));

        assertTrue(source.matches("(?s).*geometry\\.render\\([^;]*BlockRiftJarItem\\.getStability\\(stack\\).*"),
                "RiftJarItemRenderer must pass the stack's stored stability");
    }
}
