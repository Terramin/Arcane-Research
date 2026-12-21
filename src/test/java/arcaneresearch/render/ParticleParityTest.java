package arcaneresearch.render;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Частицы: полный набор 1.20.1 и мост рендера 26.4")
class ParticleParityTest {

    private static final String PARTICLES = "arcaneresearch/client/fx/particles/";

    private static final List<String> EXPECTED = List.of(
            "ArcaneresearchParticle",
            "FXBlockRunes",
            "FXBlockWard",
            "FXBoreParticles",
            "FXBoreSparkle",
            "FXBreakingFade",
            "FXCrucibleBubble",
            "FXDigging",
            "FXEssentiaTrail",
            "FXFireMote",
            "FXGeneric",
            "FXGenericGui",
            "FXGenericP2E",
            "FXGenericP2P",
            "FXPlane",
            "FXSlimyBubble",
            "FXSmokeSpiral",
            "FXSwarm",
            "FXSwarmRunes",
            "FXTaintParticle",
            "FXVent",
            "FXVent2",
            "FXVisSparkle",
            "FXWisp");

    @Test
    @DisplayName("every 1.20.1 particle class has a 26.4 counterpart")
    void everyParticleClassExists() {
        for (String name : EXPECTED) {
            assertTrue(javaSourceExists(PARTICLES + name + ".java"), "missing particle " + name);
        }
    }

    private static boolean javaSourceExists(String relativePath) {
        try {
            return java.nio.file.Files.isRegularFile(java.nio.file.Path.of(
                    System.getProperty("arcaneresearch.resources.dir", "src/main/resources"))
                    .getParent().resolve("java").resolve(relativePath));
        } catch (RuntimeException e) {
            return false;
        }
    }

    @Test
    @DisplayName("particles render through the legacy consumer instead of removed GL state")
    void noLegacyRenderingCalls() {
        for (String name : EXPECTED) {
            String source = RenderSources.source(PARTICLES + name + ".java");
            assertFalse(source.contains("com.mojang.blaze3d.systems.RenderSystem"), name + " still uses RenderSystem");
            assertFalse(source.contains("RenderSystem."), name + " still calls RenderSystem");
            assertFalse(source.contains("Tesselator"), name + " still uses Tesselator");
            assertFalse(source.contains("buffer.begin("), name + " still begins a raw buffer");
        }
    }

    @Test
    @DisplayName("all world particles use the registered legacy particle group")
    void legacyGroupIsRegistered() {
        String types = RenderSources.source(PARTICLES + "LegacyParticleTypes.java");
        assertTrue(types.contains("RegisterParticleGroupsEvent"));
        assertTrue(types.contains("event.register(GROUP, LegacyParticleGroup::new)"));

        String base = RenderSources.source(PARTICLES + "ArcaneresearchParticle.java");
        assertTrue(base.contains("return LegacyParticleTypes.GROUP"));
    }

    @Test
    @DisplayName("nitor particle types keep additive blending and depth testing")
    void nitorRenderTypesKeepBlendAndDepth() {
        String fx = RenderSources.source(PARTICLES + "FXGeneric.java");
        assertTrue(fx.contains("new ParticleRenderType(\"ADDITIVE_LAYER\", ParticleRenderType.layer(ARCANE_TEXTURE, true), true, true)"));
        assertTrue(fx.contains("new ParticleRenderType(\"NORMAL_LAYER\", ParticleRenderType.layer(ARCANE_TEXTURE, true), false, true)"));
        assertTrue(fx.contains("new ParticleRenderType(\"ADDITIVE_NO_DEPTH_LAYER\", ParticleRenderType.layer(ARCANE_TEXTURE, true), true, false)"));
        assertTrue(fx.contains("new ParticleRenderType(\"NORMAL_NO_DEPTH_LAYER\", ParticleRenderType.layer(ARCANE_TEXTURE, true), false, false)"));

        String dispatcher = RenderSources.source("arcaneresearch/client/fx/FXDispatcher.java");
        assertTrue(dispatcher.contains("particle.setParticles(264, 8, 1)"));
        assertTrue(dispatcher.contains("particle.setGridSize(64)"));
        assertTrue(dispatcher.contains("particle.setLayer(0)"));
        assertTrue(dispatcher.contains("particle.setParticles(457, 1, 1)"));
    }

    @Test
    @DisplayName("the render bridge keeps every vertex instead of approximating a quad")
    void renderBridgeKeepsAllVertices() {
        String state = RenderSources.source(PARTICLES + "LegacyParticleRenderState.java");
        assertTrue(state.contains("for (int i = 0; i < quad.count; i++)"));
        assertTrue(state.contains("setUv(quad.u[i], quad.v[i])"));
        assertTrue(state.contains("setColor(quad.color[i])"));
        assertTrue(state.contains("setLight(quad.light[i])"));
        assertFalse(state.contains("edge / 8.0F"));

        String consumer = RenderSources.source("arcaneresearch/client/fx/LegacyVertexConsumer.java");
        assertTrue(consumer.contains("setTexture"));
        assertTrue(consumer.contains("setBlend"));
        assertTrue(consumer.contains("setDepthTest"));
        assertTrue(consumer.contains("setTriangles"));
    }

    @Test
    @DisplayName("the nitor model exposes the particle texture")
    void nitorModelProvidesParticleTexture() {
        com.google.gson.JsonObject model = RenderSources.json(
                "assets/arcaneresearch/models/block/nitor_white.json");
        assertTrue(model.get("parent").getAsString().equals("minecraft:block/cube_all"));
        assertTrue(model.getAsJsonObject("textures").get("all").getAsString()
                .equals("arcaneresearch:block/nitor_core"));
    }

    @Test
    @DisplayName("particle and portal textures are present")
    void particleTexturesExist() {
        assertTrue(RenderSources.resourceExists("assets/arcaneresearch/textures/misc/base_particles.png"));
        assertTrue(RenderSources.resourceExists("assets/arcaneresearch/textures/misc/base_particles.png.mcmeta"));
        assertTrue(RenderSources.resourceExists("assets/arcaneresearch/textures/entity/portal.png"));
        assertTrue(RenderSources.resourceExists("assets/arcaneresearch/textures/entity/glowportal.png"));
        assertTrue(RenderSources.resourceExists("assets/arcaneresearch/textures/item/scanscreen.png"));
    }

    @Test
    @DisplayName("triangle based effects declare their topology")
    void triangleEffectsDeclareTopology() {
        assertTrue(RenderSources.source("arcaneresearch/client/fx/other/FXShieldRunes.java")
                .contains("builder.setTriangles(true)"));
        assertTrue(RenderSources.source("arcaneresearch/client/fx/other/FXSonic.java")
                .contains("builder.setTriangles(true)"));
    }
}
