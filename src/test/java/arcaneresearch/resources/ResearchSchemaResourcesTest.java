package arcaneresearch.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Research schema: structure/required_discovery documented and data valid")
class ResearchSchemaResourcesTest {

    private static final String RESEARCH = "assets/arcaneresearch/research";

    @Test
    @DisplayName("the stage schema documents structure and required_discovery")
    void schemaDocumentsStructureAndDiscovery() {
        JsonObject stage = stageDefinition().getAsJsonObject("properties");

        JsonObject structure = stage.getAsJsonObject("structure");
        assertNotNull(structure, "structure must be documented");
        assertEquals("array", structure.get("type").getAsString());
        assertEquals("string", structure.getAsJsonObject("items").get("type").getAsString());

        JsonObject discovery = stage.getAsJsonObject("required_discovery");
        assertNotNull(discovery, "required_discovery must be documented");
        JsonArray variants = discovery.getAsJsonArray("oneOf");
        assertEquals(2, variants.size(), "array and {keys, hex} forms");

        JsonObject arrayForm = variants.get(0).getAsJsonObject();
        assertEquals("array", arrayForm.get("type").getAsString());
        JsonElement itemType = arrayForm.getAsJsonObject("items").get("type");
        assertTrue(itemType.isJsonArray(), "array entries are strings or booleans");
        List<String> types = new ArrayList<>();
        itemType.getAsJsonArray().forEach(type -> types.add(type.getAsString()));
        assertTrue(types.contains("string"));
        assertTrue(types.contains("boolean"));

        JsonObject objectForm = variants.get(1).getAsJsonObject();
        assertEquals("object", objectForm.get("type").getAsString());
        assertEquals("array", objectForm.getAsJsonObject("properties")
                .getAsJsonObject("keys").get("type").getAsString());
        assertEquals("boolean", objectForm.getAsJsonObject("properties")
                .getAsJsonObject("hex").get("type").getAsString());
        assertTrue(objectForm.getAsJsonArray("required").toString().contains("keys"));
    }

    @Test
    @DisplayName("every shipped research file validates against the schema")
    void shippedResearchValidates() {
        JsonObject schema = schema();
        List<String> errors = new ArrayList<>();
        int entries = 0;

        for (Path file : ResourceFiles.jsonFilesIn(RESEARCH)) {
            JsonObject root = ResourceFiles.readJson(file).getAsJsonObject();
            if (!root.has("entries")) {
                continue;
            }
            JsonElement entriesElement = root.get("entries");
            errors.addAll(validate(schema.getAsJsonObject("properties").get("entries"),
                    entriesElement, schema, ResourceFiles.relative(file)));
            entries += entriesElement.getAsJsonArray().size();
        }

        assertTrue(entries > 150, "unexpectedly few entries: " + entries);
        assertTrue(errors.isEmpty(), "schema violations: " + errors);
    }

    @Test
    @DisplayName("structure and required_discovery are used with documented values")
    void shippedStructureAndDiscoveryUseDocumentedShapes() {
        int structures = 0;
        int discoveries = 0;
        List<String> problems = new ArrayList<>();

        for (JsonObject entry : entries()) {
            for (String field : List.of("stages", "addenda")) {
                JsonElement pages = entry.get(field);
                if (pages == null || !pages.isJsonArray()) {
                    continue;
                }
                for (JsonElement pageElement : pages.getAsJsonArray()) {
                    JsonObject page = pageElement.getAsJsonObject();
                    if (page.has("structure")) {
                        structures++;
                        for (JsonElement element : page.getAsJsonArray("structure")) {
                            if (!element.getAsString().matches("-?\\d+,-?\\d+,-?\\d+:[a-z0-9_.-]+:[a-z0-9_./-]+")) {
                                problems.add("structure " + element);
                            }
                        }
                    }
                    if (page.has("required_discovery")) {
                        discoveries++;
                        checkDiscovery(page.get("required_discovery"), problems);
                    }
                }
            }
        }

        assertTrue(structures > 0, "shipped data no longer uses structure");
        assertTrue(discoveries > 0, "shipped data no longer uses required_discovery");
        assertTrue(problems.isEmpty(), "invalid structure/discovery values: " + problems);
    }

    private static void checkDiscovery(JsonElement discovery, List<String> problems) {
        if (discovery.isJsonArray()) {
            for (JsonElement element : discovery.getAsJsonArray()) {
                if (!(element.isJsonPrimitive()
                        && (element.getAsJsonPrimitive().isString()
                        || element.getAsJsonPrimitive().isBoolean()))) {
                    problems.add("required_discovery entry " + element);
                }
            }
        } else if (discovery.isJsonObject()) {
            JsonObject object = discovery.getAsJsonObject();
            if (object.has("keys")) {
                if (!object.get("keys").isJsonArray()) {
                    problems.add("required_discovery keys is not an array");
                }
            } else {
                problems.add("required_discovery object without keys");
            }
            if (object.has("hex") && !object.get("hex").getAsJsonPrimitive().isBoolean()) {
                problems.add("required_discovery hex is not a boolean");
            }
        } else {
            problems.add("required_discovery " + discovery);
        }
    }

    private static JsonObject stageDefinition() {
        return schema().getAsJsonObject("definitions").getAsJsonObject("researchStage");
    }

    private static JsonObject schema() {
        return ResourceFiles.readJson(RESEARCH + "/research_schema.json").getAsJsonObject();
    }

    private static List<JsonObject> entries() {
        List<JsonObject> result = new ArrayList<>();
        for (Path file : ResourceFiles.jsonFilesIn(RESEARCH)) {
            JsonElement root = ResourceFiles.readJson(file);
            if (!root.isJsonObject() || !root.getAsJsonObject().has("entries")) {
                continue;
            }
            for (JsonElement entry : root.getAsJsonObject().getAsJsonArray("entries")) {
                result.add(entry.getAsJsonObject());
            }
        }
        return result;
    }

    // ---- minimal draft-07 validator, limited to the keywords the schema uses ----

    private static List<String> validate(JsonElement schemaElement, JsonElement value,
                                        JsonObject root, String path) {
        List<String> errors = new ArrayList<>();
        if (schemaElement == null || schemaElement.isJsonNull()) {
            return errors;
        }
        JsonObject schema = schemaElement.getAsJsonObject();
        if (schema.has("$ref")) {
            String ref = schema.get("$ref").getAsString();
            String name = ref.substring(ref.lastIndexOf('/') + 1);
            return validate(root.getAsJsonObject("definitions").get(name), value, root, path);
        }
        if (schema.has("type") && !matchesType(schema.get("type"), value)) {
            errors.add(path + ": expected " + schema.get("type") + " but was " + value);
            return errors;
        }
        if (schema.has("enum")) {
            if (!schema.getAsJsonArray("enum").contains(value)) {
                errors.add(path + ": " + value + " is not one of " + schema.get("enum"));
            }
        }
        if (schema.has("oneOf")) {
            int matches = 0;
            List<String> branchErrors = new ArrayList<>();
            for (JsonElement branch : schema.getAsJsonArray("oneOf")) {
                List<String> branchResult = validate(branch, value, root, path);
                if (branchResult.isEmpty()) {
                    matches++;
                } else {
                    branchErrors.addAll(branchResult);
                }
            }
            if (matches != 1) {
                errors.add(path + ": " + matches + " oneOf branches match (" + branchErrors + ")");
            }
        }
        if (value.isJsonObject()) {
            JsonObject object = value.getAsJsonObject();
            if (schema.has("required")) {
                for (JsonElement required : schema.getAsJsonArray("required")) {
                    if (!object.has(required.getAsString())) {
                        errors.add(path + ": missing required " + required.getAsString());
                    }
                }
            }
            if (schema.has("properties")) {
                for (var property : schema.getAsJsonObject("properties").entrySet()) {
                    JsonElement child = object.get(property.getKey());
                    if (child != null) {
                        errors.addAll(validate(property.getValue(), child, root,
                                path + "." + property.getKey()));
                    }
                }
            }
        }
        if (value.isJsonArray()) {
            JsonArray array = value.getAsJsonArray();
            if (schema.has("minItems") && array.size() < schema.get("minItems").getAsInt()) {
                errors.add(path + ": fewer than " + schema.get("minItems") + " items");
            }
            if (schema.has("maxItems") && array.size() > schema.get("maxItems").getAsInt()) {
                errors.add(path + ": more than " + schema.get("maxItems") + " items");
            }
            if (schema.has("items")) {
                for (int i = 0; i < array.size(); i++) {
                    errors.addAll(validate(schema.get("items"), array.get(i), root,
                            path + "[" + i + "]"));
                }
            }
        }
        if (schema.has("minimum") && value.isJsonPrimitive()
                && value.getAsJsonPrimitive().isNumber()
                && value.getAsDouble() < schema.get("minimum").getAsDouble()) {
            errors.add(path + ": " + value + " is below " + schema.get("minimum"));
        }
        return errors;
    }

    private static boolean matchesType(JsonElement type, JsonElement value) {
        if (type.isJsonArray()) {
            for (JsonElement single : type.getAsJsonArray()) {
                if (matchesType(single, value)) {
                    return true;
                }
            }
            return false;
        }
        return switch (type.getAsString()) {
            case "object" -> value.isJsonObject();
            case "array" -> value.isJsonArray();
            case "string" -> value.isJsonPrimitive() && value.getAsJsonPrimitive().isString();
            case "boolean" -> value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean();
            case "number" -> value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber();
            case "integer" -> value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()
                    && new BigDecimal(value.getAsString()).stripTrailingZeros().scale() <= 0;
            case "null" -> value.isJsonNull();
            default -> true;
        };
    }
}
