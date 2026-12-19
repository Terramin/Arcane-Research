package arcaneresearch.api.aspects;

import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("AspectHelper: generation counter for client-side caches")
class AspectGenerationTest {

    @Test
    @DisplayName("registering aspects bumps the generation")
    void registeringObjectAspectsBumpsGeneration() {
        long before = AspectHelper.aspectGeneration();
        AspectHelper.registerObjectTag(Identifier.parse("arcaneresearch:generation_test_item"),
                new AspectList().add(Aspect.AIR, 1));
        assertTrue(AspectHelper.aspectGeneration() > before,
                "tooltip cache would keep stale aspects if registration did not bump the generation");
    }
}
