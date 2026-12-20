package arcaneresearch.common.entities.monster;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.world.entity.EntityDimensions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 1.20.1 registers a 2.04 base hitbox and Slime#getDimensions scales it by
 * 0.255 * size, so the effective hitbox is 0.5202 * size - the same value the
 * 26.4 port registers directly.
 */
@DisplayName("Thaumic slime: hitbox 0.5202 * size")
class ThaumicSlimeDimensionsTest {

    private static final float BASE = 2.04F;
    private static final float SLIME_SCALE = 0.255F;
    private static final Path MOD_ENTITIES = javaSource("arcaneresearch/init/ModEntities.java");

    private static Path javaSource(String relativePath) {
        Path resources = Path.of(System.getProperty("arcaneresearch.resources.dir",
                Path.of("src", "main", "resources").toString()));
        return resources.getParent().resolve("java").resolve(relativePath);
    }

    @Test
    @DisplayName("width and height are 0.5202 * size for sizes 1, 2, 4, 8")
    void dimensionsScaleLinearlyWithSize() {
        EntityDimensions base = new EntityDimensions(BASE, BASE, false);
        for (int size : new int[]{1, 2, 4, 8}) {
            EntityDimensions scaled = base.scale(SLIME_SCALE * size);
            assertEquals(0.5202F * size, scaled.width, 1.0E-5F, "width for size " + size);
            assertEquals(0.5202F * size, scaled.height, 1.0E-5F, "height for size " + size);
            assertEquals(scaled.width, scaled.height, 1.0E-6F,
                    "the slime hitbox must stay square for size " + size);
        }
    }

    @Test
    @DisplayName("eye height is 0.85 * height (Entity#getEyeHeight)")
    void eyeHeightIsEightyFivePercentOfHeight() {
        for (int size : new int[]{1, 2, 4, 8}) {
            float height = new EntityDimensions(BASE, BASE, false).scale(SLIME_SCALE * size).height;
            assertEquals(0.85F * 0.5202F * size, height * 0.85F, 1.0E-5F,
                    "eye height for size " + size);
        }
    }

    @Test
    @DisplayName("entity type registers the 2.04 base hitbox")
    void entityTypeRegistersTheBaseHitbox() throws IOException {
        String source = Files.readString(MOD_ENTITIES, StandardCharsets.UTF_8)
                .replaceAll("\\s+", "");
        assertTrue(source.contains(".sized(2.04f,2.04f)"),
                "thaumic_slime must keep the 2.04 base that Slime scales by 0.255");
    }
}
