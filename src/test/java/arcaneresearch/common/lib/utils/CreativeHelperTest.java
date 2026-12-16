package arcaneresearch.common.lib.utils;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Креатив: единая точка проверки режима")
class CreativeHelperTest {

    private static final Path JAVA = Path.of(System.getProperty(
            "arcaneresearch.resources.dir", Path.of("src", "main", "resources").toString()))
            .getParent().resolve("java");

    @Test
    @DisplayName("доступ к instabuild идёт только через CreativeHelper")
    void instabuildOnlyInCreativeHelper() throws IOException {
        List<String> offenders;
        try (Stream<Path> files = Files.walk(JAVA)) {
            offenders = files
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .filter(path -> !path.getFileName().toString().equals("CreativeHelper.java"))
                    .filter(path -> read(path).contains("instabuild"))
                    .map(path -> JAVA.relativize(path).toString())
                    .sorted()
                    .toList();
        }
        assertTrue(offenders.isEmpty(),
                "Use CreativeHelper instead of poking abilities directly: " + offenders);
    }

    private static String read(Path path) {
        try {
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new AssertionError("Cannot read " + path, e);
        }
    }
}
