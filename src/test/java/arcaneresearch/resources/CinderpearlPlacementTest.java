package arcaneresearch.resources;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Тлеющая жемчужина: установка только на песок")
class CinderpearlPlacementTest {

    private static final Path JAVA = ResourceFiles.javaRoot();
    private static final String BLOCK =
            "arcaneresearch/common/blocks/world/plants/BlockCinderpearl.java";
    private static final String FEATURE =
            "arcaneresearch/common/world/features/ArcaneresearchPlantFeature.java";

    @Test
    void mayPlaceOnAcceptsSandTagsOnly() {
        String body = body(source(BLOCK), "mayPlaceOn\\s*\\([^)]*\\)\\s*\\{([^}]*)\\}");
        assertTrue(body.contains("BlockTags.SAND"), body);
        assertTrue(body.contains("SANDS"), body);
        assertOnlySand(body);
    }

    @Test
    void worldgenSandBranchMatchesSandOnly() {
        String body = body(source(FEATURE),
                "if\\s*\\(\\s*type\\.requiresSand\\(\\)\\s*\\)\\s*\\{([^}]*)\\}");
        assertTrue(body.contains("BlockTags.SAND"), body);
        assertTrue(body.contains("SANDS"), body);
        assertOnlySand(body);
    }

    private static void assertOnlySand(String body) {
        for (String forbidden : List.of("BlockTags.DIRT", "BlockTags.TERRACOTTA",
                "BlockTags.SUBSTRATE_OVERWORLD", "SANDSTONE", "GRASS_BLOCK")) {
            assertFalse(body.contains(forbidden), forbidden + " in " + body);
        }
    }

    private static String source(String relativePath) {
        try {
            return Files.readString(JAVA.resolve(relativePath), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new AssertionError("Cannot read " + relativePath, e);
        }
    }

    private static String body(String source, String regex) {
        Matcher matcher = Pattern.compile(regex, Pattern.DOTALL).matcher(source);
        assertTrue(matcher.find(), "not found: " + regex);
        return matcher.group(1);
    }
}
