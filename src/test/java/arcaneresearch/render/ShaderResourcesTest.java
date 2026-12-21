package arcaneresearch.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Шейдеры: GLSL 26.4, пайплайны и ресурсы")
class ShaderResourcesTest {

    private static final String CORE = "assets/arcaneresearch/shaders/core";
    private static final String POST_EFFECT = "assets/arcaneresearch/post_effect";

    @Test
    @DisplayName("core GLSL is written for the 26.4 shaderc include pipeline")
    void coreShaderSourcesAreShaderCCompatible() {
        for (Path file : RenderSources.allFiles(CORE)) {
            String name = file.getFileName().toString();
            if (!name.endsWith(".vsh") && !name.endsWith(".fsh")) {
                continue;
            }
            String source = RenderSources.text(CORE + "/" + name);
            assertTrue(source.startsWith("#version 330"), name + " must target GLSL 330");
            assertTrue(source.contains("#extension GL_ARB_separate_shader_objects : require"),
                    name + " must require separate shader objects");
            assertFalse(source.contains("uniform mat4 ModelViewMat"), name + " must use the dynamictransforms include");
            assertFalse(source.contains("uniform mat4 ProjMat"), name + " must use the projection include");
            if (source.contains("ModelViewMat")) {
                assertTrue(source.contains("#include <minecraft:dynamictransforms.glsl>"),
                        name + " uses ModelViewMat without including dynamictransforms");
            }
            if (source.contains("ProjMat")) {
                assertTrue(source.contains("#include <minecraft:projection.glsl>"),
                        name + " uses ProjMat without including projection");
            }
        }
    }

    @Test
    @DisplayName("legacy shader program json files are gone")
    void noLegacyShaderProgramJson() {
        assertEquals(List.of(), RenderSources.jsonFiles(CORE));
    }

    @Test
    @DisplayName("every custom shader referenced from java has both stages")
    void referencedShadersExist() {
        Set<String> names = new HashSet<>();
        Pattern modShader = Pattern.compile(
                "Identifier\\.fromNamespaceAndPath\\([^,]+,\\s*\"core/(\\w+)\"\\)");
        for (String file : List.of("arcaneresearch/client/renderers/ArcaneRenderPipelines.java",
                "arcaneresearch/client/fx/FxWaveShaders.java")) {
            Matcher matcher = modShader.matcher(RenderSources.source(file));
            while (matcher.find()) {
                names.add(matcher.group(1));
            }
        }
        assertFalse(names.isEmpty());
        for (String name : names) {
            assertTrue(RenderSources.resourceExists(CORE + "/" + name + ".vsh"), name + " lacks .vsh");
            assertTrue(RenderSources.resourceExists(CORE + "/" + name + ".fsh"), name + " lacks .fsh");
        }
    }

    @Test
    @DisplayName("vertex attribute locations match the pipeline vertex formats")
    void attributeLocationsMatchFormats() {
        assertAttributes("portal_wave", "vec3 Position", "vec2 UV0", "vec4 Color");
        assertAttributes("scan_ripple", "vec3 Position", "vec2 UV0", "vec4 Color");
        assertAttributes("starfield", "vec3 Position", "vec4 Color");
        assertAttributes("player_glitch", "vec3 Position", "vec4 Color", "vec2 UV0", "ivec2 UV1", "ivec2 UV2", "vec3 Normal");
    }

    @Test
    @DisplayName("player glitch uses its dedicated shader and carries its parameters in vertex data")
    void playerGlitchUsesDedicatedShader() {
        assertTrue(RenderSources.resourceExists(CORE + "/player_glitch.vsh"));
        assertTrue(RenderSources.resourceExists(CORE + "/player_glitch.fsh"));
        String vsh = RenderSources.text(CORE + "/player_glitch.vsh");
        assertTrue(vsh.contains("UV1.x"));
        assertTrue(vsh.contains("UV2.x"));
        assertTrue(vsh.contains("UV2.y"));
        String layer = RenderSources.source("arcaneresearch/client/fx/PlayerGlitchLayer.java");
        assertTrue(layer.contains("FxWaveShaders.playerGlitchType()"));
        assertFalse(layer.contains("entityTranslucent"));
        String pipelines = RenderSources.source("arcaneresearch/client/renderers/ArcaneRenderPipelines.java");
        assertTrue(pipelines.contains("core/player_glitch"));
    }

    @Test
    @DisplayName("teleport warp uniforms are declared in json and written from java")
    void teleportWarpReceivesJavaUniforms() {
        JsonObject json = RenderSources.json(POST_EFFECT + "/teleport_warp.json");
        JsonElement uniforms = json.getAsJsonArray("passes").get(0).getAsJsonObject()
                .getAsJsonObject("uniforms").getAsJsonArray("WarpConfig");
        assertEquals(4, uniforms.getAsJsonArray().size());
        assertEquals("WarpTime", uniforms.getAsJsonArray().get(0).getAsJsonObject().get("name").getAsString());
        assertEquals("WarpStrength", uniforms.getAsJsonArray().get(1).getAsJsonObject().get("name").getAsString());
        assertEquals("WarpCenter", uniforms.getAsJsonArray().get(2).getAsJsonObject().get("name").getAsString());
        assertEquals("WarpAspect", uniforms.getAsJsonArray().get(3).getAsJsonObject().get("name").getAsString());

        String fsh = RenderSources.text("assets/arcaneresearch/shaders/post/teleport_warp.fsh");
        assertTrue(fsh.contains("uniform WarpConfig"));
        assertTrue(fsh.contains("WarpTime"));
        assertTrue(fsh.contains("WarpStrength"));
        assertTrue(fsh.contains("WarpCenter"));
        assertTrue(fsh.contains("WarpAspect"));
        assertFalse(fsh.contains("GameTime * 1200000.0"));
        assertTrue(fsh.contains("vec2 centered = texCoord - center"));
        assertTrue(fsh.contains("centered.x *= aspect"));
        assertTrue(fsh.contains("warped.x /= aspect"));
        assertTrue(fsh.contains("clamp(warped + center"));
        assertTrue(fsh.contains("0.05 * warpStrength * pulse"));
        assertTrue(fsh.contains("0.045 * warpStrength"));

        String portal = RenderSources.source("arcaneresearch/client/lib/events/PortalWarpFx.java");
        assertTrue(portal.contains("WarpConfig"));
        assertTrue(portal.contains("writeToBuffer"));
        assertTrue(portal.contains("strengthAt("));
        assertTrue(portal.contains(".putVec2(0.5F, 0.5F)"));
        assertTrue(portal.contains("mainRenderTarget().width"));
    }

    private static void assertAttributes(String shader, String... attributes) {
        String source = RenderSources.text(CORE + "/" + shader + ".vsh");
        for (int i = 0; i < attributes.length; i++) {
            assertTrue(source.contains("layout(location = " + i + ") in " + attributes[i] + ";"),
                    shader + " attribute " + i + " must be " + attributes[i]);
        }
    }

    @Test
    @DisplayName("animated shaders receive time through the texture transform")
    void animatedShadersUseTextureTransform() {
        for (String shader : List.of("starfield", "portal_wave", "scan_ripple")) {
            String source = RenderSources.text(CORE + "/" + shader + ".fsh");
            assertTrue(source.contains("TextureMat[3].y"), shader + " must read time from the texture transform");
        }
    }

    @Test
    @DisplayName("post effect passes resolve targets and shaders")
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
    @DisplayName("every post effect file is referenced from client code")
    void everyPostEffectFileIsReferencedFromClientCode() {
        Set<String> referenced = new HashSet<>();
        Pattern postEffect = Pattern.compile(
                "Identifier\\.fromNamespaceAndPath\\(\\s*[\\w.]+\\.MODID\\s*,\\s*\"([\\w.]+)\"");
        for (String file : List.of("arcaneresearch/client/lib/events/ArcaneShaderHandler.java",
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
}
