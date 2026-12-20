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

@DisplayName("Таумический слизень: хитбокс 0.5202 * размер")
class ThaumicSlimeDimensionsTest {

    private static final float BASE = 0.5202F;
    private static final Path MOD_ENTITIES = javaSource("arcaneresearch/init/ModEntities.java");

    private static Path javaSource(String relativePath) {
        Path resources = Path.of(System.getProperty("arcaneresearch.resources.dir",
                Path.of("src", "main", "resources").toString()));
        return resources.getParent().resolve("java").resolve(relativePath);
    }

    @Test
    @DisplayName("ширина и высота равны 0.5202 * размер, глаз на 0.85 высоты")
    void dimensionsScaleLinearlyWithSize() {
        EntityDimensions base = EntityDimensions.scalable(BASE, BASE);
        for (int size : new int[]{1, 2, 4, 8}) {
            EntityDimensions scaled = base.scale(size);
            assertEquals(BASE * size, scaled.width(), 1.0E-5F, "width for size " + size);
            assertEquals(BASE * size, scaled.height(), 1.0E-5F, "height for size " + size);
            assertEquals(scaled.width(), scaled.height(), 1.0E-6F,
                    "the slime hitbox must stay square for size " + size);
            assertEquals(0.85F * scaled.height(), scaled.eyeHeight(), 1.0E-5F,
                    "eye height for size " + size);
        }
    }

    @Test
    @DisplayName("база 0.5202 совпадает с формулой 1.20.1: 2.04 * 0.255")
    void baseMatchesThe1201Formula() {
        assertEquals(0.5202F, 2.04F * 0.255F, 1.0E-6F);
    }

    @Test
    @DisplayName("entity type регистрирует квадратную базу 0.5202")
    void entityTypeUsesThePortedHitbox() throws IOException {
        String source = Files.readString(MOD_ENTITIES, StandardCharsets.UTF_8)
                .replaceAll("\\s+", "");
        assertTrue(source.contains(".sized(0.5202f,0.5202f)"),
                "thaumic_slime must be sized 0.5202 x 0.5202 so AbstractCubeMob scales it by size");
    }
}
