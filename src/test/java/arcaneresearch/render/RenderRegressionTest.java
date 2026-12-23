package arcaneresearch.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.client.gui.BlueprintProjection;
import arcaneresearch.client.lib.events.AspectTooltipEvents;
import arcaneresearch.client.lib.events.TooltipText;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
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

        // 1.20.1 mapping: bottom-left -> (u1, v1), top-left -> (u1, v0),
        // top-right -> (u0, v0), bottom-right -> (u0, v1). The node sprites
        // are authored mirrored, so the left vertices sample the frame's
        // right edge (u1), not u0.
        float step = 1.0F / 32.0F;
        assertEquals(4, recorder.vertices.size(), "a strip quad must emit exactly four vertices");
        assertEquals(step, recorder.vertices.get(0).u, 1.0E-6F);
        assertEquals(step, recorder.vertices.get(0).v, 1.0E-6F);
        assertEquals(step, recorder.vertices.get(1).u, 1.0E-6F);
        assertEquals(0.0F, recorder.vertices.get(1).v, 1.0E-6F);
        assertEquals(0.0F, recorder.vertices.get(2).u, 1.0E-6F);
        assertEquals(0.0F, recorder.vertices.get(2).v, 1.0E-6F);
        assertEquals(0.0F, recorder.vertices.get(3).u, 1.0E-6F);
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
        assertTrue(source.contains("BlueprintPipState.submit(graphics,state)"),
                "the preview must go through the GUI picture-in-picture pipeline");

        String pip = flat("arcaneresearch/client/renderers/gui/BlueprintPipRenderer.java");
        assertTrue(pip.contains("getBlockModelSet()"),
                "blocks must be rendered as real block models");
        assertTrue(pip.contains("blockModel.submit(poseStack,submitNodeCollector,"),
                "the block model render state must be submitted");
        assertTrue(pip.contains("rotateDegrees(Axis.XP,BlueprintProjection.ROT_X)"),
                "the original 25 degree tilt must be applied");
        assertTrue(pip.contains("rotateDegrees(Axis.YP,BlueprintProjection.ROT_Y)"),
                "the original -45 degree yaw must be applied");
        assertTrue(pip.contains("poseStack.scale(1.0f,-1.0f,-1.0f)"),
                "the PiP pose space needs the same Y/Z flip as the 26.3 port");
        assertTrue(pip.contains("BlueprintBlockAccess.renderNodeOverlay(poseStack,submitNodeCollector,"),
                "aura nodes must be drawn as an overlay like in 1.20.1");

        String access = flat("arcaneresearch/client/gui/BlueprintBlockAccess.java");
        assertTrue(access.contains("publicstaticvoidrenderNodeOverlay("),
                "BlueprintBlockAccess must expose the node overlay port");
        assertTrue(access.contains("publicstaticbooleanisBerRendered("),
                "invisible entity blocks must be routed through their BER");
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

        // Larger structures must stay on the page: the raw 1.20.1 formula
        // overflows for 8..11 blocks and turns negative past 19 blocks.
        float previousScale = Float.MAX_VALUE;
        for (int size : new int[]{10, 20, 50}) {
            float largeScale = BlueprintProjection.pageScale(size, size, size);
            assertTrue(largeScale > 0.0F, size + "-block structure must keep a positive scale");
            assertTrue(largeScale < previousScale,
                    "a larger structure must not get a larger scale (" + size + ")");
            previousScale = largeScale;
            if (size == 10) {
                assertTrue(largeScale < 18.0F,
                        "a 10-block structure must shrink below the raw 1.20.1 scale");
            }
            float[] largeBounds = BlueprintProjection.bounds(
                    BlueprintProjection.page(size, size, size), size, size, size);
            // The preview is centred on the visible sheet, so its bounding box
            // must fit the measured page size (paper.png opaque rectangle).
            float halfWidth = (largeBounds[2] - largeBounds[0]) / 2.0F;
            float halfHeight = (largeBounds[3] - largeBounds[1]) / 2.0F;
            assertTrue(halfWidth <= BlueprintProjection.PAGE_WIDTH / 2.0F + 0.01F,
                    size + "-block preview leaves the page horizontally");
            assertTrue(halfHeight <= BlueprintProjection.PAGE_HEIGHT / 2.0F + 0.01F,
                    size + "-block preview leaves the Thaumonomicon page vertically");
        }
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
    @DisplayName("aspect tooltip: строка аспектов добавляется из GatherComponents без кеша")
    void aspectTooltipRowComesFromGatherEvent() {
        String tooltip = flat("arcaneresearch/client/lib/events/AspectTooltipEvents.java");
        assertFalse(tooltip.contains("resolveTooltipAspects("));
        assertFalse(tooltip.contains("rememberTooltip"));
        assertFalse(tooltip.contains("lastTooltipAspects"));

        int start = tooltip.indexOf("onGatherTooltipComponents(");
        assertTrue(start >= 0);
        int end = tooltip.indexOf("publicstaticvoidregisterFactory(", start);
        assertTrue(end > start);
        String method = tooltip.substring(start, end);
        assertTrue(method.contains("ItemStackstack=event.getItemStack();"),
                "the gather handler must use the event stack");
        assertTrue(method.contains("if(stack==null||stack.isEmpty()){return;}"),
                "an empty stack must not produce an aspect row");
        assertTrue(method.contains("AspectIconRow.class::isInstance"),
                "an already gathered aspect row must not be added twice");
        assertTrue(method.contains("AspectListtags=tooltipAspects(stack);"),
                "the gather handler must resolve through the memoized tooltip aspects");
        assertTrue(tooltip.contains("ArcaneresearchCraftingManager::getObjectTags"),
                "the memoized path must still use the capped aspect lookup");
        assertTrue(method.contains("event.getTooltipElements().add(Either.right(newAspectIconRow(tags)));"));
    }

    @Test
    @DisplayName("aspect tooltip: строки тултипа конвертируются в FormattedText с сохранением стилей")
    void tooltipLinesKeepStyles() {
        FormattedCharSequence sequence = FormattedCharSequence.composite(
                FormattedCharSequence.forward("Aer ", Style.EMPTY.withColor(TextColor.fromRgb(0xFFAA00))),
                FormattedCharSequence.forward("x5", Style.EMPTY.withColor(TextColor.fromRgb(0x00AAFF))));
        FormattedText text = TooltipText.of(sequence);
        assertEquals("Aer x5", text.getString(256));

        List<Integer> colors = new ArrayList<>();
        text.visitWithoutResult((style, contents) -> {
            colors.add(style.getColor().getValue());
            return Optional.empty();
        }, Style.EMPTY);
        assertEquals(List.of(0xFFAA00, 0x00AAFF), colors);
    }

    @Test
    @DisplayName("aspect tooltip: gather-миксин зарегистрирован и идёт через ClientHooks")
    void aspectTooltipMixinRestoresGatherComponents() {
        JsonObject config = RenderSources.json("arcaneresearch.mixins.json");
        List<String> clientMixins = new ArrayList<>();
        config.getAsJsonArray("client").forEach(element -> clientMixins.add(element.getAsString()));
        assertTrue(clientMixins.contains("GuiGraphicsExtractorTooltipMixin"),
                "the tooltip mixin must be registered in the client list");

        String mixin = flat("arcaneresearch/invscan/mixin/GuiGraphicsExtractorTooltipMixin.java");
        assertTrue(mixin.contains("method=\"setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;"
                        + "Ljava/util/Optional;Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;"
                        + "IIZLnet/minecraft/resources/Identifier;I)V\""),
                "the injection must target the tooltip overload that lost GatherComponents");
        assertTrue(mixin.contains("TooltipStackContext.current()"),
                "the handler must use the explicit context, not the leaked tooltipStack field");
        assertTrue(mixin.contains("ClientHooks.gatherTooltipComponentsFromElements(stack,elements,xo"),
                "the handler must rebuild the tooltip through the NeoForge gather hook");
        assertTrue(mixin.contains("this.setTooltipForNextFrameInternal(font,components,xo,yo,positioner,style,"
                + "replaceExisting,linesBeforeExtraSpace);"));
        assertTrue(mixin.contains("ci.cancel();"));
    }

    @Test
    @DisplayName("blueprint: матрица совпадает с буквальной последовательностью 1.20.1")
    void blueprintProjectionEqualsLiteral1201Sequence() {
        for (int[] dims : new int[][]{{1, 1, 1}, {3, 2, 5}, {5, 5, 5}}) {
            int xSize = dims[0];
            int ySize = dims[1];
            int zSize = dims[2];
            float scale = 38.0F - Math.max(ySize, Math.max(xSize, zSize)) * 2.0F;
            PoseStack reference = new PoseStack();
            reference.scale(scale, -scale, scale);
            reference.rotate(com.mojang.math.Axis.XP.rotationDegrees(25.0F));
            reference.rotate(com.mojang.math.Axis.YP.rotationDegrees(-45.0F));
            reference.translate(-xSize / 2.0F, -ySize / 2.0F, -zSize / 2.0F);
            Matrix4f expected = reference.last().pose();
            Matrix4f actual = BlueprintProjection.page(xSize, ySize, zSize);
            for (int x = 0; x <= xSize; x++) {
                for (int y = 0; y <= ySize; y++) {
                    for (int z = 0; z <= zSize; z++) {
                        Vector3f e = expected.transformPosition(new Vector3f(x, y, z), new Vector3f());
                        Vector3f a = actual.transformPosition(new Vector3f(x, y, z), new Vector3f());
                        String corner = dims[0] + "x" + dims[1] + "x" + dims[2]
                                + " corner(" + x + "," + y + "," + z + ")";
                        assertEquals(e.x, a.x, 1.0E-4F, corner + " x");
                        assertEquals(e.y, a.y, 1.0E-4F, corner + " y");
                        assertEquals(e.z, a.z, 1.0E-4F, corner + " z");
                    }
                }
            }
        }

        Matrix4f unit = BlueprintProjection.page(1, 1, 1);
        Vector3f center = unit.transformPosition(new Vector3f(0.5F, 0.5F, 0.5F), new Vector3f());
        assertEquals(0.0F, center.x, 1.0E-4F);
        assertEquals(0.0F, center.y, 1.0E-4F);
        Vector3f corner = unit.transformPosition(new Vector3f(0.0F, 0.0F, 0.0F), new Vector3f());
        assertEquals(0.0F, corner.x, 1.0E-3F);
        assertEquals(5.5555F, corner.y, 1.0E-3F);
        Vector3f right = unit.transformPosition(new Vector3f(1.5F, 0.5F, 0.5F), new Vector3f());
        assertEquals(25.4558F, right.x, 1.0E-3F);
        assertEquals(10.7581F, right.y, 1.0E-3F);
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
