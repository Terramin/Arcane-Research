package arcaneresearch.client.lib;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("GUI tints: additive glow")
class GuiTintsTest {

    @Test
    @DisplayName("glow tint keeps RGB and uses 0.33 alpha as an explicit ARGB value")
    void glowTintIsExplicitArgb() {
        assertEquals(0x54123456, GuiTints.glowTint(0x123456));
        assertEquals(0x54123456, GuiTints.glowTint(0xFF123456));
        assertEquals(0x54FFFFFF, GuiTints.glowTint(-1));
        assertEquals(0x54000000, GuiTints.glowTint(0));
        assertEquals(0x5400ABCD, GuiTints.glowTint(0xFF00ABCD));
        assertEquals(0x54, GuiTints.GLOW_ALPHA);
    }
}
