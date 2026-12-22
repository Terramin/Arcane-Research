package arcaneresearch.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Outer Lands: измерение закрепляет небо и не имеет мёртвых атрибутов")
class OuterLandsDimensionResourcesTest {

    private static JsonObject dimensionType() {
        return ResourceFiles.readJson(
                ResourceFiles.file("data/arcaneresearch/dimension_type/outer_lands.json")).getAsJsonObject();
    }

    @Test
    @DisplayName("нет таймлайнов: небо закреплено статическими атрибутами")
    void skyIsPinned() {
        JsonObject type = dimensionType();
        assertFalse(type.has("timelines"), "a timeline would animate the static sky attributes");
        assertEquals("minecraft:overworld", type.get("default_clock").getAsString(),
                "the gameplay clock keeps following the overworld, like 1.20.1's day counter");
        assertTrue(type.get("has_fixed_time").getAsBoolean());
    }

    @Test
    @DisplayName("статические атрибуты неба заданы и не перетираются таймлайном")
    void skyAttributesAreStatic() {
        JsonObject attributes = dimensionType().getAsJsonObject("attributes");
        assertEquals(180.0f, attributes.get("minecraft:visual/sun_angle").getAsFloat());
        assertEquals(0.0f, attributes.get("minecraft:visual/moon_angle").getAsFloat());
        assertEquals(180.0f, attributes.get("minecraft:visual/star_angle").getAsFloat());
        assertEquals("full_moon", attributes.get("minecraft:visual/moon_phase").getAsString());
    }
}
