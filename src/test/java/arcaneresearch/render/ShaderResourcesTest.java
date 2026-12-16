package arcaneresearch.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Шейдеры: json, GLSL и регистрация")
class ShaderResourcesTest {

    private static final String CORE = "assets/arcaneresearch/shaders/core";
    private static final String POST_EFFECT = "assets/arcaneresearch/post_effect";

    @Test
    void coreShadersHaveVertexAndFragmentSources() {
        List<Path> configs = RenderSources.jsonFiles(CORE);
        assertEquals(4, configs.size());

        for (Path config : configs) {
            String name = config.getFileName().toString().replace(".json", "");
            JsonObject json = RenderSources.json(CORE + "/" + config.getFileName());
            assertEquals("arcaneresearch:" + name, json.get("vertex").getAsString());
            assertEquals("arcaneresearch:" + name, json.get("fragment").getAsString());
            assertTrue(RenderSources.resourceExists(CORE + "/" + name + ".vsh"), name + " lacks .vsh");
            assertTrue(RenderSources.resourceExists(CORE + "/" + name + ".fsh"), name + " lacks .fsh");
        }
    }

    @Test
    void shaderUniformDeclarationsMatchTheirValueArrays() {
        for (Path config : allShaderConfigs()) {
            JsonObject json = RenderSources.json(relativeToResources(config));
            JsonArray uniforms = json.getAsJsonArray("uniforms");
            assertFalse(uniforms == null || uniforms.isEmpty());

            Set<String> names = new HashSet<>();
            for (JsonElement element : uniforms) {
                JsonObject uniform = element.getAsJsonObject();
                String name = uniform.get("name").getAsString();
                assertTrue(names.add(name), "duplicate uniform " + name);
                assertFalse(uniform.get("type").getAsString().isBlank());
                int count = uniform.get("count").getAsInt();
                JsonArray values = uniform.getAsJsonArray("values");
                assertEquals(count, values.size(), name + ": count/values mismatch");
            }
        }
    }

    
    

    @Test
    void postEffectPassesResolveTargetsAndShaders() {
        for (Path config : RenderSources.jsonFiles(POST_EFFECT)) {
            JsonObject json = RenderSources.json(POST_EFFECT + "/" + config.getFileName());
            JsonObject targets = json.getAsJsonObject("targets");
            assertFalse(targets == null || targets.size() == 0);

            for (JsonElement element : json.getAsJsonArray("passes")) {
                JsonObject pass = element.getAsJsonObject();
                for (String shaderField : List.of("vertex_shader", "fragment_shader")) {
                    String shader = pass.get(shaderField).getAsString();
                    assertFalse(shader.isBlank(), config.getFileName() + ": blank " + shaderField);
                    if (shader.startsWith("arcaneresearch:")) {
                        String path = shader.substring(shader.indexOf(':') + 1);
                        assertTrue(RenderSources.resourceExists("assets/arcaneresearch/shaders/" + path + ".fsh"),
                                config.getFileName() + ": missing shader " + shader);
                    }
                }
                String output = pass.get("output").getAsString();
                assertTrue(targets.has(output) || output.equals("minecraft:main"),
                        config.getFileName() + ": undeclared target " + output);
                for (JsonElement input : pass.getAsJsonArray("inputs")) {
                    String target = input.getAsJsonObject().get("target").getAsString();
                    assertTrue(targets.has(target) || target.equals("minecraft:main"),
                            config.getFileName() + ": undeclared input target " + target);
                }
            }
        }
    }

    @Test
    void everyPostEffectFileIsReferencedFromClientCode() {
        Set<String> referenced = new HashSet<>();
        Pattern postEffect = Pattern.compile(
                "Identifier\\.fromNamespaceAndPath\\(\\s*[\\w.]+\\.MODID\\s*,\\s*\"([\\w.]+)\"");
        for (String file : List.of("arcaneresearch/client/lib/events/TCShaderHandler.java",
                "arcaneresearch/client/lib/events/PortalWarpFx.java")) {
            Matcher matcher = postEffect.matcher(RenderSources.compact(RenderSources.source(file)));
            while (matcher.find()) {
                referenced.add(matcher.group(1));
            }
        }
        Set<String> existing = RenderSources.jsonFiles(POST_EFFECT).stream()
                .map(path -> path.getFileName().toString().replace(".json", ""))
                .collect(Collectors.toSet());

        assertEquals(existing, referenced);
    }

    
    

    private static List<Path> allShaderConfigs() {
        return new ArrayList<>(RenderSources.jsonFiles(CORE));
    }

    private static String relativeToResources(Path file) {
        String raw = file.toString().replace('\\', '/');
        int index = raw.indexOf("/assets/arcaneresearch/shaders/");
        return "assets/arcaneresearch/shaders/" + raw.substring(index + "/assets/arcaneresearch/shaders/".length());
    }

    private static String relativeToJava(Path file) {
        return file.toString().replace('\\', '/').substring(
                file.toString().replace('\\', '/').indexOf("/arcaneresearch/") + 1);
    }
}
