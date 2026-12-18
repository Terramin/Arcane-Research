package arcaneresearch.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.datafixers.util.Either;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.client.gui.BlueprintProjection;
import arcaneresearch.client.lib.events.AspectTooltipEvents;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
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
    @DisplayName("билборд node-предмета учитывает камеру в мире и не доворачивается в GUI")
    void nodeItemBillboardAppliesCameraInWorld() {
        String source = flat("arcaneresearch/client/renderers/item/NodeItemRenderer.java");
        assertTrue(source.contains("if(context!=ItemDisplayContext.GUI){inv.rotate(Minecraft.getInstance().gameRenderer.mainCamera().rotation());}"),
                "world item poses are not camera-aligned, so the camera must be applied");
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
    @DisplayName("blueprint: страница и закладка рендерятся через 3D-PiP с block-моделями")
    void blueprintPreviewDrawsBlocks() {
        String source = flat("arcaneresearch/client/gui/RecipeRenderer.java");
        assertTrue(source.contains("renderBlueprintPreview(graphics,blueprintAccess,blueprint.getParts(),x,y,false)"),
                "the blueprint page must draw the multiblock");
        assertTrue(source.contains("renderBlueprintPreview(graphics,ba,parts,x,y,true)"),
                "the blueprint bookmark must draw a miniature");
        assertTrue(source.contains("graphics.entity(state,1.0f,"),
                "the preview must go through the GUI picture-in-picture pipeline");

        String renderer = flat("arcaneresearch/client/renderers/gui/BlueprintPreviewRenderer.java");
        assertTrue(renderer.contains("collector.submitBlockModel("),
                "the preview must submit real block model quads");
        assertTrue(renderer.contains("model.collectParts(state.access,pos,blockState,random,parts)"),
                "block parts must be collected with the blueprint level context");
        assertTrue(renderer.contains("BlueprintBlockAccess.renderNodeOverlay("),
                "aura nodes must be drawn as an overlay like in 1.20.1");

        String access = flat("arcaneresearch/client/gui/BlueprintBlockAccess.java");
        assertTrue(access.contains("publicstaticvoidrenderNodeOverlay("),
                "BlueprintBlockAccess must expose the node overlay port");
    }

    @Test
    @DisplayName("blueprint: изометрия совпадает с 1.20.1 (центр, знаки осей, порядок)")
    void blueprintProjectionMatchesOriginal() {
        int xSize = 5;
        int ySize = 3;
        int zSize = 4;
        Matrix4f page = BlueprintProjection.page(xSize, ySize, zSize);

        Vector3f center = page.transformPosition(
                new Vector3f(xSize / 2.0F, ySize / 2.0F, zSize / 2.0F), new Vector3f());
        assertEquals(0.0F, center.x, 1.0E-4F);
        assertEquals(0.0F, center.y, 1.0E-4F);
        assertEquals(0.0F, center.z, 1.0E-4F);

        Vector3f right = page.transformPosition(
                new Vector3f(xSize / 2.0F + 1.0F, ySize / 2.0F, zSize / 2.0F), new Vector3f());
        assertTrue(right.x > 0.0F, "+X must go to the right");
        assertTrue(right.y > 0.0F, "+X must go down in GUI space");

        Vector3f up = page.transformPosition(
                new Vector3f(xSize / 2.0F, ySize / 2.0F + 1.0F, zSize / 2.0F), new Vector3f());
        assertTrue(up.y < 0.0F, "+Y must go up in GUI space");

        Vector3f back = page.transformPosition(
                new Vector3f(xSize / 2.0F, ySize / 2.0F, zSize / 2.0F + 1.0F), new Vector3f());
        assertTrue(back.x < 0.0F, "+Z must go to the left");
        assertTrue(back.y > 0.0F, "+Z must go down in GUI space");

        assertEquals(38.0F - 5.0F * 2.0F, BlueprintProjection.pageScale(xSize, ySize, zSize), 1.0E-4F);
        assertEquals(36.0F, BlueprintProjection.pageScale(1, 1, 1), 1.0E-4F);

        float[] bounds = BlueprintProjection.bounds(page, xSize, ySize, zSize);
        assertTrue(bounds[2] - bounds[0] > 0.0F, "projected width must be positive");
        assertTrue(bounds[3] - bounds[1] > 0.0F, "projected height must be positive");
        assertTrue(bounds[0] < 0.0F && bounds[2] > 0.0F, "structure must be centered horizontally");
        assertTrue(bounds[1] < 0.0F && bounds[3] > 0.0F, "structure must be centered vertically");

        float[] unitBounds = BlueprintProjection.bounds(BlueprintProjection.page(1, 1, 1), 1, 1, 1);
        assertEquals((1 + 1) * 0.70710678F * 36.0F, unitBounds[2] - unitBounds[0], 0.01F);
        assertEquals((float) (((1 + 1) * 0.70710678F * Math.sin(Math.toRadians(25.0)))
                + Math.cos(Math.toRadians(25.0))) * 36.0F, unitBounds[3] - unitBounds[1], 0.01F);

        Matrix4f bookmark = BlueprintProjection.bookmark(xSize, ySize, zSize);
        float[] bookmarkBounds = BlueprintProjection.bounds(bookmark, xSize, ySize, zSize);
        assertTrue(bookmarkBounds[3] - bookmarkBounds[1] > 0.0F);
    }

    @Test
    @DisplayName("aspect tooltip: список реально заполняется строками аспектов")
    void aspectTooltipLinesAreFilled() {
        AspectList aspects = new AspectList();
        aspects.add(Aspect.AIR, 5);
        aspects.add(Aspect.FIRE, 2);
        List<Component> lines = new ArrayList<>();

        AspectTooltipEvents.appendAspectLines(aspects, lines);

        assertEquals(2, lines.size(), "one line per aspect");
        for (Component line : lines) {
            assertNotNull(line.getStyle().getColor(), "aspect line must keep its color");
        }
        assertEquals("Aer x5", lines.get(0).getString());
        assertEquals(0xFFFF7E, lines.get(0).getStyle().getColor().getValue());
        assertEquals("Ignis x2", lines.get(1).getString());
        assertEquals(0xFF5A01, lines.get(1).getStyle().getColor().getValue());

        List<Component> empty = new ArrayList<>();
        AspectTooltipEvents.appendAspectLines(new AspectList(), empty);
        assertTrue(empty.isEmpty());
        AspectTooltipEvents.appendAspectLines(null, empty);
        assertTrue(empty.isEmpty());
    }

    @Test
    @DisplayName("aspect tooltip: аспекты восстанавливаются, когда GatherComponents пришёл без предмета")
    void aspectTooltipRecoversItemStack() {
        AspectList aspects = new AspectList();
        aspects.add(Aspect.AIR, 5);
        Component title = Component.literal("Aspect Jar");
        AspectTooltipEvents.rememberTooltipAspects(aspects, title.getString());

        List<Either<FormattedText, TooltipComponent>> elements = new ArrayList<>();
        elements.add(Either.left(title));
        AspectList resolved = AspectTooltipEvents.resolveTooltipAspects(ItemStack.EMPTY, elements);
        assertNotNull(resolved, "aspects of the hovered item must be recovered");
        assertEquals(5, resolved.getAmount(Aspect.AIR));

        List<Either<FormattedText, TooltipComponent>> other = new ArrayList<>();
        other.add(Either.left(Component.literal("Something else")));
        assertNull(AspectTooltipEvents.resolveTooltipAspects(ItemStack.EMPTY, other),
                "a stale aspect list must not leak onto another tooltip");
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
