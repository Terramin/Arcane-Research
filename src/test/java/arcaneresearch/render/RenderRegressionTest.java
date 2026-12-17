package arcaneresearch.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import org.joml.Vector3f;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Рендер: регрессии отображения")
class RenderRegressionTest {

    private static String flat(String relativePath) {
        return RenderSources.source(relativePath).replaceAll("\\s+", "");
    }

    @Test
    @DisplayName("aspect-цвета в тултипе приводятся к непрозрачному ARGB")
    void aspectTooltipColorsAreOpaque() {
        String tooltip = flat("arcaneresearch/client/lib/events/AspectTooltipEvents.java");
        assertTrue(tooltip.contains("0xFF000000|tag.getColor()"),
                "aspect tooltip text must force an opaque alpha channel");

        String renderer = flat("arcaneresearch/client/lib/AspectRenderer.java");
        assertTrue(renderer.contains("0xFF000000|aspect.getColor()"),
                "aspect hover tooltip must force an opaque alpha channel");
    }

    @Test
    @DisplayName("иконки аспектов в мире не зеркалены, числа рисуются без отражения")
    void worldAspectQuadsAreNotMirrored() {
        String source = flat("arcaneresearch/client/renderers/WorldAspectRenderer.java");
        assertTrue(source.contains("buffer.addVertex(matrix,-0.5f,-0.5f,0).setUv(0,1)"),
                "bottom-left vertex must sample the bottom-left texture corner");
        assertTrue(source.contains("buffer.addVertex(matrix,0.5f,-0.5f,0).setUv(1,1)"),
                "bottom-right vertex must sample the bottom-right texture corner");
        assertTrue(source.contains("buffer.addVertex(matrix,0.5f,0.5f,0).setUv(1,0)"),
                "top-right vertex must sample the top-right texture corner");
        assertTrue(source.contains("buffer.addVertex(matrix,-0.5f,0.5f,0).setUv(0,0)"),
                "top-left vertex must sample the top-left texture corner");
        assertTrue(source.contains("poseStack.scale(0.04f,-0.04f,0.04f)"),
                "amount text must keep a positive X scale so glyph quads are not culled");
        assertTrue(source.contains("poseStack.scale(0.0125f,-0.0125f,0.0125f)"),
                "floating text must keep a positive X scale so glyph quads are not culled");
        assertFalse(source.contains("scale(-0.04f"));
        assertFalse(source.contains("scale(-0.0125f"));
    }

    @Test
    @DisplayName("билборд node-предмета не доворачивается камерой повторно")
    void nodeItemBillboardUsesPoseInverseOnly() {
        String source = flat("arcaneresearch/client/renderers/item/NodeItemRenderer.java");
        assertFalse(source.contains("inv.rotate("),
                "the inverse item pose already yields camera-facing axes");
    }

    @Test
    @DisplayName("node-квады: 4 вершины, UV рамки и alpha аспекта")
    void nodeItemQuadEmission() throws Exception {
        Class<?> type = Class.forName("arcaneresearch.client.renderers.item.NodeItemRenderer");
        Method emit = type.getDeclaredMethod("emitQuad", PoseStack.class, VertexConsumer.class,
                Vector3f.class, Vector3f.class, Vector3f.class, Vector3f.class,
                float.class, float.class, int.class, int.class, int.class);
        emit.setAccessible(true);

        RecordingVertexConsumer recorder = new RecordingVertexConsumer();
        PoseStack pose = new PoseStack();
        emit.invoke(null, pose, recorder, new Vector3f(0.0F, 0.0F, 0.0F),
                new Vector3f(1.0F, 0.0F, 0.0F), new Vector3f(0.0F, 1.0F, 0.0F),
                new Vector3f(0.0F, 0.0F, 1.0F), 1.0F, 0.85F, 0, 0, 0xFFFF0000);

        float step = 1.0F / 32.0F;
        assertEquals(4, recorder.vertices.size(), "a strip quad must emit exactly four vertices");
        assertEquals(0.0F, recorder.vertices.get(0).u, 1.0E-6F);
        assertEquals(step, recorder.vertices.get(0).v, 1.0E-6F);
        assertEquals(0.0F, recorder.vertices.get(1).u, 1.0E-6F);
        assertEquals(0.0F, recorder.vertices.get(1).v, 1.0E-6F);
        assertEquals(step, recorder.vertices.get(2).u, 1.0E-6F);
        assertEquals(0.0F, recorder.vertices.get(2).v, 1.0E-6F);
        assertEquals(step, recorder.vertices.get(3).u, 1.0E-6F);
        assertEquals(step, recorder.vertices.get(3).v, 1.0E-6F);
        for (RecordedVertex vertex : recorder.vertices) {
            assertEquals(255, vertex.r);
            assertEquals(0, vertex.g);
            assertEquals(0, vertex.b);
            assertEquals(216, vertex.a, "0.85 alpha keeps the aspect readable");
        }
    }

    @Test
    @DisplayName("sign-модели: все повороты и стенные варианты ссылаются на существующие модели")
    void signBlockstatesAreComplete() {
        for (String wood : List.of("greatwood", "silverwood", "warpwood")) {
            JsonObject standing = RenderSources.json("assets/arcaneresearch/blockstates/" + wood + "_sign.json");
            JsonObject standingVariants = standing.getAsJsonObject("variants");
            for (int rotation = 0; rotation < 16; rotation++) {
                assertTrue(standingVariants.has("rotation=" + rotation),
                        wood + " standing sign misses rotation=" + rotation);
            }
            JsonObject wall = RenderSources.json("assets/arcaneresearch/blockstates/" + wood + "_wall_sign.json");
            JsonObject wallVariants = wall.getAsJsonObject("variants");
            for (String facing : List.of("east", "north", "south", "west")) {
                assertTrue(wallVariants.has("facing=" + facing),
                        wood + " wall sign misses facing=" + facing);
            }
            for (int rot = 0; rot < 4; rot++) {
                assertTrue(RenderSources.resourceExists(
                                "assets/arcaneresearch/models/block/" + wood + "_sign_rot_" + rot + ".json"),
                        wood + " sign rotation model " + rot + " is missing");
            }
            assertTrue(RenderSources.resourceExists(
                    "assets/arcaneresearch/models/block/" + wood + "_wall_sign.json"));
        }
    }

    @Test
    @DisplayName("blueprint-превью реально рисует блоки, а не пустые циклы")
    void blueprintPreviewDrawsBlocks() {
        String source = flat("arcaneresearch/client/gui/RecipeRenderer.java");
        assertTrue(source.contains("renderBlueprintBlocks(graphics,blueprintAccess,0)"),
                "the blueprint page must draw the multiblock");
        assertTrue(source.contains("renderBlueprintBlocks(graphics,ba,12)"),
                "the blueprint bookmark must draw a miniature");
        assertTrue(source.contains("graphics.fakeItem(newItemStack(item),x,y)"),
                "each blueprint block must be drawn as its item icon");
        assertTrue(source.contains("defaultMapColor().col"),
                "blocks without an item need a map-color fallback");
    }

    private record RecordedVertex(float x, float y, float z, float u, float v,
                                  int r, int g, int b, int a) {
    }

    private static final class RecordingVertexConsumer implements VertexConsumer {
        private final List<RecordedVertex> vertices = new ArrayList<>();
        private float x;
        private float y;
        private float z;
        private float u;
        private float v;
        private int r;
        private int g;
        private int b;
        private int a;

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.x = x;
            this.y = y;
            this.z = z;
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            this.r = r;
            this.g = g;
            this.b = b;
            this.a = a;
            return this;
        }

        @Override
        public VertexConsumer setColor(int color) {
            return setColor((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, (color >>> 24));
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            this.u = u;
            this.v = v;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv3(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            this.vertices.add(new RecordedVertex(this.x, this.y, this.z, this.u, this.v,
                    this.r, this.g, this.b, this.a));
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            return this;
        }
    }
}
