package arcaneresearch.client.lib;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Ghost item: tint and alpha")
class GhostTintTest {

    @Test
    @DisplayName("no tint uses the ghost palette and keeps 75% alpha")
    void whiteTintUsesGhostPalette() {
        assertEquals(0xBFD8B7FF, GhostTint.color(-1, 0.75F));
        assertEquals(0xFFD8B7FF, GhostTint.color(-1, 1.0F));
        assertEquals(0x00D8B7FF, GhostTint.color(-1, 0.0F));
    }

    @Test
    @DisplayName("item tint channels are multiplied, alpha is scaled")
    void tintChannelsAreScaled() {
        assertEquals(0xFF00B700, GhostTint.color(0xFF00FF00, 1.0F));
        assertEquals(0xFF0F2556, GhostTint.color(0xFF123456, 1.0F));
        assertEquals(0x40D8B7FF, GhostTint.color(0x80FFFFFF, 0.5F));
    }

    @Test
    @DisplayName("existing alpha is scaled, not replaced")
    void existingAlphaIsScaled() {
        assertEquals(0x406C5C80, GhostTint.color(0x80808080, 0.5F));
    }
}
