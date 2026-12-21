package arcaneresearch.client.renderers.tile;
import arcaneresearch.client.renderers.compat.ARItemRenderHelper;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import arcaneresearch.client.renderers.ArcaneRenderPipelines;
import arcaneresearch.init.ModItems;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;

 



public final class RiftMonitorMeter {
    private static final Map<Identifier, RenderType> METER_TYPES = new ConcurrentHashMap<>();
    private static ItemStack thaumometer;

    private RiftMonitorMeter() {
    }

     
    public static final float X = 0.5f;
    public static final float Y = 0.875f;
    public static final float Z = 0.5f;
    public static final float SCALE = 0.25f;

    private static ItemStack thaumometer() {
        if (thaumometer == null) {
            thaumometer = new ItemStack(ModItems.THAUMOMETER.get());
        }
        return thaumometer;
    }

     
    public static void renderAtRest(PoseStack poseStack, MultiBufferSource buffer,
                                    int packedLight, int packedOverlay, Level level) {
        poseStack.pushPose();
        poseStack.translate(X, Y, Z);
        poseStack.scale(SCALE, SCALE, SCALE);
        render(poseStack, buffer, packedLight, packedOverlay, level);
        poseStack.popPose();
    }

     
    public static void render(PoseStack poseStack, MultiBufferSource buffer,
                              int packedLight, int packedOverlay, Level level) {
        poseStack.translate(0.5, 0.5, 0.5);
        ARItemRenderHelper.submitItem(buffer, poseStack, thaumometer(), ItemDisplayContext.NONE,
                packedLight, packedOverlay, level, 0);
    }

     
    public static void renderAtRestNoDepth(PoseStack poseStack, MultiBufferSource buffer,
                                           int packedLight, int packedOverlay, Level level) {
        poseStack.pushPose();
        poseStack.translate(X, Y, Z);
        poseStack.scale(SCALE, SCALE, SCALE);
        renderNoDepth(poseStack, buffer, packedLight, packedOverlay, level);
        poseStack.popPose();
    }

     
    public static void renderNoDepth(PoseStack poseStack, MultiBufferSource buffer,
                                     int packedLight, int packedOverlay, Level level) {
        poseStack.translate(0.5, 0.5, 0.5);
        if (!(buffer instanceof MultiBufferSource.BufferSource source)) {
            render(poseStack, buffer, packedLight, packedOverlay, level);
            return;
        }
        CapturingState probe = new CapturingState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(
                probe, thaumometer(), ItemDisplayContext.NONE, level, null, 0);
        if (probe.capturedLayers().isEmpty()) {
            return;
        }
        ItemStackRenderState out = new ItemStackRenderState();
        for (CapturingLayer captured : probe.capturedLayers()) {
            ItemStackRenderState.LayerRenderState layer = out.newLayer();
            captured.copyTo(layer);
            layer.setQuads(noDepth(captured.capturedQuads()));
        }
        out.submit(poseStack, source.collector(), packedLight, packedOverlay, 0);
    }

    /**
     * Same geometry as the Thaumometer model, but every quad is rewritten to a
     * render type that tests depth without writing it, so the hologram drawn
     * afterwards always blends over the meter instead of being rejected where
     * the meter (e.g. its golden rim) sticks out in front of it.
     */
    private static ItemQuads noDepth(ItemQuads quads) {
        if (quads.isEmpty()) {
            return quads;
        }
        return new ItemQuads(noDepth(quads.all()), noDepth(quads.solid()), noDepth(quads.translucent()));
    }

    private static List<BakedQuad> noDepth(List<BakedQuad> quads) {
        if (quads.isEmpty()) {
            return quads;
        }
        List<BakedQuad> out = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            out.add(noDepth(quad));
        }
        return List.copyOf(out);
    }

    private static BakedQuad noDepth(BakedQuad quad) {
        BakedQuad.MaterialInfo material = quad.materialInfo();
        BakedQuad.MaterialInfo copy = new BakedQuad.MaterialInfo(
                material.sprite(), material.layer(), meterRenderType(material.sprite().atlasLocation()),
                material.itemGlintRenderType(), material.itemGlintSpecialRenderType(),
                material.tintIndex(), material.shadeDirectionOverride(), material.lightEmission(),
                material.ambientOcclusion());
        return new BakedQuad(quad.position0(), quad.position1(), quad.position2(), quad.position3(),
                quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(),
                quad.direction(), copy, quad.bakedNormals(), quad.bakedColors());
    }

    /**
     * Translucent entity render type for the given item atlas that keeps depth
     * testing but not depth writes (the 1.20.1 sheet equivalent).
     */
    private static RenderType meterRenderType(Identifier atlas) {
        return METER_TYPES.computeIfAbsent(atlas, location -> {
            RenderSetup setup = RenderSetup.builder(stage -> RenderPipelines.entity(
                            new RenderPipelines.EntityParameters(
                                    ArcaneRenderPipelines.TRANSLUCENT_NO_DEPTH_CULL_VARIANT, stage)))
                    .withTexture("Sampler0", location)
                    .useLightmap()
                    .useOverlay()
                    .createRenderSetup();
            return RenderType.create("arcaneresearch_rift_monitor_meter", setup);
        });
    }

    private static final class CapturingState extends ItemStackRenderState {
        private final List<CapturingLayer> layers = new ArrayList<>();

        @Override
        public LayerRenderState newLayer() {
            CapturingLayer layer = new CapturingLayer(this);
            this.layers.add(layer);
            return layer;
        }

        private List<CapturingLayer> capturedLayers() {
            return this.layers;
        }

        @Override
        public void ensureCapacity(int requestedCount) {
        }

        @Override
        public void setAnimated() {
        }

        @Override
        public void appendModelIdentityElement(Object element) {
        }

        @Override
        public void setOversizedInGui(boolean oversizedInGui) {
        }

        @Override
        public void clear() {
        }
    }

    private static final class CapturingLayer extends ItemStackRenderState.LayerRenderState {
        private ItemQuads quads = ItemQuads.EMPTY;
        private ItemTransform itemTransform = ItemTransform.NO_TRANSFORM;
        private Matrix4fc localTransform;
        private Supplier<Vector3fc[]> extents = NO_EXTENTS_SUPPLIER;
        private boolean usesBlockLight;
        private Material.Baked particleMaterial;
        private ItemStackRenderState.FoilType foilType = ItemStackRenderState.FoilType.NONE;

        private CapturingLayer(ItemStackRenderState outer) {
            outer.super();
        }

        private ItemQuads capturedQuads() {
            return this.quads;
        }

        private void copyTo(ItemStackRenderState.LayerRenderState layer) {
            layer.setItemTransform(this.itemTransform);
            if (this.localTransform != null) {
                layer.setLocalTransform(this.localTransform);
            }
            layer.setExtents(this.extents);
            layer.setUsesBlockLight(this.usesBlockLight);
            if (this.particleMaterial != null) {
                layer.setParticleMaterial(this.particleMaterial);
            }
            layer.setFoilType(this.foilType);
            layer.tintLayers().addAll(this.tintLayers());
        }

        @Override
        public void setQuads(ItemQuads quads) {
            this.quads = quads;
        }

        @Override
        public void setUsesBlockLight(boolean usesBlockLight) {
            this.usesBlockLight = usesBlockLight;
        }

        @Override
        public void setExtents(Supplier<Vector3fc[]> extents) {
            this.extents = extents;
        }

        @Override
        public void setParticleMaterial(Material.Baked particleMaterial) {
            this.particleMaterial = particleMaterial;
        }

        @Override
        public void setItemTransform(ItemTransform transform) {
            this.itemTransform = transform;
        }

        @Override
        public void setLocalTransform(Matrix4fc transform) {
            this.localTransform = transform;
        }

        @Override
        public <T> void setupSpecialModel(SpecialModelRenderer<T> renderer, T argument) {
        }

        @Override
        public void setFoilType(ItemStackRenderState.FoilType foilType) {
            this.foilType = foilType;
        }

        @Override
        public void clear() {
        }
    }
}
