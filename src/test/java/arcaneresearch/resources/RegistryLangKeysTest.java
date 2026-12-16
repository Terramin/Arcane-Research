package arcaneresearch.resources;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Локализация: ключи для зарегистрированных id")
class RegistryLangKeysTest {

    private static final String LANG = "assets/arcaneresearch/lang/en_us.json";
    private static final Pattern ITEM_REGISTRATION = Pattern.compile(
            "RegistrationId\\.register\\(\\s*(?:ModItems\\.)?ITEMS\\s*,\\s*\"([^\"]+)\""
                    + "|\\bITEMS\\.register\\(\\s*\"([^\"]+)\""
                    + "|\\breg\\(\\s*items\\s*,\\s*\"([^\"]+)\"");
    private static final Pattern BLOCK_REGISTRATION = Pattern.compile(
            "registerBlock(?:CustomItem)?\\(\\s*\"([^\"]+)\"|registerBlockNoItem\\(\\s*\"([^\"]+)\"");
    private static final Pattern ENTITY_REGISTRATION = Pattern.compile(
            "ENTITY_TYPES\\.register\\(\\s*\"([^\"]+)\"");
    private static final Pattern MOD_KEY_LITERAL = Pattern.compile(
            "\"((?:item|block|entity)\\.arcaneresearch\\.[^\"]*)\"");

    @Test
    void everyRegisteredItemHasATranslationKey() throws IOException {
        Set<String> ids = scanAllSources(ITEM_REGISTRATION);
        assertTrue(ids.size() > 250, "only " + ids.size() + " item ids found");
        JsonObject lang = lang();
        for (String id : ids) {
            assertTrue(lang.has("item.arcaneresearch." + id), "missing item.arcaneresearch." + id);
        }
    }

    @Test
    void everyRegisteredBlockHasATranslationKey() throws IOException {
        Set<String> ids = scan(BLOCK_REGISTRATION, "arcaneresearch/init/ModBlocks.java");
        assertTrue(ids.size() > 250, "only " + ids.size() + " block ids found");
        JsonObject lang = lang();
        for (String id : ids) {
            assertTrue(lang.has("block.arcaneresearch." + id), "missing block.arcaneresearch." + id);
        }
    }

    @Test
    void everyRegisteredEntityHasALowercaseTranslationKey() throws IOException {
        Set<String> ids = scan(ENTITY_REGISTRATION, "arcaneresearch/init/ModEntities.java");
        ids.addAll(scan(ENTITY_REGISTRATION, "arcaneresearch/common/entities/WandEntities.java"));
        assertTrue(ids.size() > 50, "only " + ids.size() + " entity ids found");
        JsonObject lang = lang();
        for (String id : ids) {
            assertTrue(lang.has("entity.arcaneresearch." + id), "missing entity.arcaneresearch." + id);
        }
    }

    @Test
    void translationLiteralsUsedByCodeExist() throws IOException {
        JsonObject lang = lang();
        for (String key : scanAllSources(MOD_KEY_LITERAL)) {
            if (key.endsWith(".")) {
                assertTrue(lang.keySet().stream().anyMatch(entry -> entry.startsWith(key)),
                        "no translation starts with " + key);
            } else {
                assertTrue(lang.has(key), "missing " + key);
            }
        }
    }

    @Test
    void entityTranslationKeysUseRegistryCase() {
        for (String key : lang().keySet()) {
            if (key.startsWith("entity.arcaneresearch.")) {
                String path = key.substring("entity.arcaneresearch.".length());
                assertFalse(path.chars().anyMatch(Character::isUpperCase), key);
            }
        }
    }

    private static JsonObject lang() {
        return ResourceFiles.readJson(LANG).getAsJsonObject();
    }

    private static Set<String> scanAllSources(Pattern pattern) throws IOException {
        Set<String> ids = new LinkedHashSet<>();
        try (Stream<Path> files = Files.walk(ResourceFiles.javaRoot())) {
            for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList()) {
                collect(pattern, Files.readString(file, StandardCharsets.UTF_8), ids);
            }
        }
        return ids;
    }

    private static Set<String> scan(Pattern pattern, String relativePath) throws IOException {
        Set<String> ids = new LinkedHashSet<>();
        collect(pattern, Files.readString(ResourceFiles.javaRoot().resolve(relativePath), StandardCharsets.UTF_8), ids);
        return ids;
    }

    private static void collect(Pattern pattern, String source, Set<String> ids) {
        Matcher matcher = pattern.matcher(source);
        while (matcher.find()) {
            for (int group = 1; group <= matcher.groupCount(); group++) {
                if (matcher.group(group) != null) {
                    ids.add(matcher.group(group));
                }
            }
        }
    }
}
