package arcaneresearch.resources;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Undead entity type tag")
class UndeadEntityTagTest {

    private static final String TAG_PATH = "data/minecraft/tags/entity_type/undead.json";

    private static final List<String> EXPECTED_MOD_UNDEAD = List.of(
            "arcaneresearch:brainy_zombie",
            "arcaneresearch:giant_brainy_zombie",
            "arcaneresearch:inhabited_zombie",
            "arcaneresearch:eldritch_guardian",
            "arcaneresearch:turret_eldritch",
            "arcaneresearch:cultist",
            "arcaneresearch:cultist_knight",
            "arcaneresearch:cultist_cleric",
            "arcaneresearch:cultist_leader",
            "arcaneresearch:cultist_portal_lesser",
            "arcaneresearch:cultist_portal_greater",
            "arcaneresearch:pech",
            "arcaneresearch:taint_seed",
            "arcaneresearch:taint_seed_prime",
            "arcaneresearch:taint_swarm",
            "arcaneresearch:taintacle",
            "arcaneresearch:taintacle_small",
            "arcaneresearch:taintacle_giant",
            "arcaneresearch:eldritch_warden",
            "arcaneresearch:eldritch_golem",
            "arcaneresearch:fire_bat",
            "arcaneresearch:spell_bat");

    private static final List<String> NON_UNDEAD = List.of(
            "arcaneresearch:taint_crawler",
            "arcaneresearch:eldritch_crab",
            "arcaneresearch:mind_spider");

    @Test
    @DisplayName("every expected mod entity is tagged undead")
    void containsEveryExpectedModEntity() {
        Set<String> values = tagValues();
        for (String id : EXPECTED_MOD_UNDEAD) {
            assertTrue(values.contains(id), "missing " + id + " in " + TAG_PATH);
        }
    }

    @Test
    @DisplayName("arthropods stay out of the undead tag")
    void excludesNonUndeadModEntities() {
        Set<String> values = tagValues();
        for (String id : NON_UNDEAD) {
            assertFalse(values.contains(id), id + " must not be in " + TAG_PATH);
        }
    }

    @Test
    @DisplayName("every mod id in the tag is a registered entity type")
    void everyModIdIsRegistered() {
        Set<String> registered = registeredEntityIds();
        for (String id : tagValues()) {
            if (!id.startsWith("arcaneresearch:")) {
                continue;
            }
            String path = id.substring("arcaneresearch:".length());
            assertTrue(registered.contains(path), id + " is not registered in ModEntities");
        }
    }

    private static Set<String> tagValues() {
        JsonObject json = ResourceFiles.readJson(TAG_PATH).getAsJsonObject();
        JsonArray values = json.getAsJsonArray("values");
        Set<String> ids = new LinkedHashSet<>();
        for (JsonElement value : values) {
            ids.add(value.getAsString());
        }
        return ids;
    }

    private static Set<String> registeredEntityIds() {
        try {
            String source = Files.readString(
                    ResourceFiles.javaRoot().resolve("arcaneresearch/init/ModEntities.java"),
                    StandardCharsets.UTF_8);
            Matcher matcher = Pattern.compile("register\\(\"([a-z_]+)\"").matcher(source);
            Set<String> ids = new LinkedHashSet<>();
            while (matcher.find()) {
                ids.add(matcher.group(1));
            }
            return ids;
        } catch (IOException e) {
            throw new AssertionError("Cannot read ModEntities.java", e);
        }
    }
}
