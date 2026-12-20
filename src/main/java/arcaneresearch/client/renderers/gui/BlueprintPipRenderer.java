package arcaneresearch.client.renderers.gui;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.gui.BlueprintBlockAccess;
import arcaneresearch.client.gui.BlueprintProjection;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelSet;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;

@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class BlueprintPipRenderer extends PictureInPictureRenderer<BlueprintPipState> {
    private static final BlockDisplayContext DISPLAY_CONTEXT = BlockDisplayContext.create();
    private static final int LIGHT_FULLBRIGHT = 15728880;
    private static final Quaternionf BILLBOARD =
            new Quaternionf(Axis.YP.rotationDegrees(45.0f))
                    .mul(new Quaternionf(Axis.XP.rotationDegrees(-25.0f)));
    // One cached render target per blueprint. The vanilla PiP base class keeps a
    // single texture for the renderer, but a page can show several blueprints at
    // once (bookmark miniatures and the opened recipe): the later prepare would
    // overwrite the earlier content or even close its texture mid-frame. Keeping
    // a texture per blueprint identity makes every blit in the frame valid.
    private static final int MAX_TEXTURES = 16;
    private static final long IDLE_NANOS = 200_000_000L;

    private final BlockModelRenderState blockModel = new BlockModelRenderState();
    private final Projection projection = new Projection();
    private final ProjectionMatrixBuffer projectionMatrixBuffer =
            new ProjectionMatrixBuffer("Arcaneresearch blueprint");
    private final SubmitNodeStorage submitNodeStorage = new SubmitNodeStorage();
    private final java.util.LinkedHashMap<SlotKey, TextureSlot> textures =
            new java.util.LinkedHashMap<>(16, 0.75f, true);

    public BlueprintPipRenderer() {
    }

    @SubscribeEvent
    public static void onRegisterPipRenderers(RegisterPictureInPictureRenderersEvent event) {
        event.register(BlueprintPipState.class, BlueprintPipRenderer::new);
    }

    @Override
    public Class<BlueprintPipState> getRenderStateClass() {
        return BlueprintPipState.class;
    }

    @Override
    protected float getTranslateY(int height, int guiScale) {
        return height / 2.0f;
    }

    @Override
    protected String getTextureLabel() {
        return "arcaneresearch_blueprint";
    }

    @Override
    public void prepare(BlueprintPipState renderState, GuiRenderState guiRenderState,
                        FeatureRenderDispatcher featureRenderDispatcher, int guiScale) {
        int width = (renderState.x1() - renderState.x0()) * guiScale;
        int height = (renderState.y1() - renderState.y0()) * guiScale;
        if (width <= 0 || height <= 0) {
            return;
        }
        // 26.4's FrontendRenderPass.enableScissor throws when the rectangle is
        // not fully inside the render area, so the page scissor is clipped to
        // the screen here. An empty intersection means the sheet is entirely
        // off-screen and nothing may be submitted.
        ScreenRectangle scissor = BlueprintPipState.clipToScreen(renderState.scissorArea(),
                Minecraft.getInstance().getWindow().getGuiScaledWidth(),
                Minecraft.getInstance().getWindow().getGuiScaledHeight());
        if (renderState.scissorArea() != null && scissor == null) {
            return;
        }
        long now = System.nanoTime();
        SlotKey key = new SlotKey(renderState.kind(), renderState.parts());
        TextureSlot slot = this.textures.get(key);
        if (slot != null && (slot.width != width || slot.height != height)) {
            this.textures.remove(key);
            slot.close();
            slot = null;
        }
        if (slot == null) {
            this.evict(now);
            slot = TextureSlot.create(width, height);
            this.textures.put(key, slot);
        }
        slot.lastUsed = now;

        RenderSystem.getDevice().createCommandEncoder()
                .clearColorAndDepthTextures(slot.texture, GuiRenderer.CLEAR_COLOR, slot.depthTexture, 0.0);
        this.projection.setupOrtho(-1000.0F, 1000.0F, width, height, true);
        RenderSystem.setProjectionMatrix(this.projectionMatrixBuffer.getBuffer(this.projection),
                ProjectionType.ORTHOGRAPHIC);

        Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushMatrix();
        try {
            PoseStack poseStack = new PoseStack();
            poseStack.translate(width / 2.0F, this.getTranslateY(height, guiScale), 0.0F);
            float scale = guiScale * renderState.scale();
            poseStack.scale(scale, scale, -scale);
            this.renderToTexture(renderState, poseStack, this.submitNodeStorage);
            try (FeatureRenderDispatcher.PreparedFrame frame =
                         featureRenderDispatcher.prepareFrame(this.submitNodeStorage);
                 RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                         () -> "Arcaneresearch blueprint", RenderPassLayouts.COLOR_DEPTH,
                         slot.textureView, slot.depthTextureView)) {
                RenderSystem.bindDefaultUniforms(renderPass);
                FeatureRenderDispatcher.renderAllFeatures(renderPass, frame);
            }
        } finally {
            modelViewStack.popMatrix();
        }

        guiRenderState.addBlitToCurrentLayer(new BlitRenderState(
                GuiPipeline.TEXTURED_PREMULTIPLIED_ALPHA,
                TextureSetup.singleTexture(slot.textureView,
                        RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST)),
                renderState.pose(),
                renderState.x0(), renderState.y0(), renderState.x1(), renderState.y1(),
                0.0F, 1.0F, 1.0F, 0.0F, -1, scissor, null));
    }

    private void evict(long now) {
        if (this.textures.size() < MAX_TEXTURES) {
            return;
        }
        java.util.Iterator<java.util.Map.Entry<SlotKey, TextureSlot>> iterator =
                this.textures.entrySet().iterator();
        while (iterator.hasNext() && this.textures.size() >= MAX_TEXTURES) {
            TextureSlot candidate = iterator.next().getValue();
            if (now - candidate.lastUsed > IDLE_NANOS) {
                iterator.remove();
                candidate.close();
            }
        }
    }

    @Override
    protected void renderToTexture(BlueprintPipState state, PoseStack poseStack,
                                   SubmitNodeCollector submitNodeCollector) {
        Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ENTITY_IN_UI);

        float pixelScale = switch (state.kind()) {
            case BOOKMARK -> BlueprintProjection.BOOKMARK_SCALE;
            case JEI -> BlueprintProjection.jeiScale(state.xSize(), state.ySize(), state.zSize());
            case PAGE -> BlueprintProjection.pageScale(state.xSize(), state.ySize(), state.zSize());
        };
        // 1.20.1 draws the blueprint with `pixelScale` GUI pixels per block.
        // The PiP pose is in physical pixels (the framework already multiplied
        // by the GUI scale), so scaling by pixelScale here gives exactly the
        // same on-screen size as the original book.
        // Bookmark in 1.20.1 used scale(4, -4, 1) (Z not scaled by block scale).
        float zScale = state.bookmark() ? 1.0f : pixelScale;
        poseStack.scale(pixelScale, pixelScale, zScale);
        poseStack.scale(1.0f, -1.0f, -1.0f);
        poseStack.rotateDegrees(Axis.XP, BlueprintProjection.ROT_X);
        poseStack.rotateDegrees(Axis.YP, BlueprintProjection.ROT_Y);
        poseStack.translate(-state.xSize() / 2.0f, -state.ySize() / 2.0f, -state.zSize() / 2.0f);

        BlockModelSet modelSet = Minecraft.getInstance().getModelManager().getBlockModelSet();
        for (int h = 0; h < state.ySize(); h++) {
            for (int l = 0; l < state.xSize(); l++) {
                for (int w = 0; w < state.zSize(); w++) {
                    BlockPos pos = new BlockPos(l, h, w);
                    BlockState blockState = state.access().getBlockState(pos);
                    // The bookmark access is rotated in the X/Z plane, so the raw
                    // part array cannot be indexed with its coordinates. 1.20.1
                    // shows the node surrogate glass there instead of an overlay.
                    arcaneresearch.api.crafting.Part part = !state.bookmark() && state.parts() != null
                            ? state.parts()[state.ySize() - 1 - h][l][w]
                            : null;
                    if (!blockState.isAir()) {
                        poseStack.pushPose();
                        try {
                            poseStack.translate(l, h, w);
                            if (BlueprintBlockAccess.isBerRendered(blockState)) {
                                submitBlockEntity(blockState, poseStack, submitNodeCollector);
                            } else {
                                this.blockModel.clear();
                                modelSet.get(blockState).update(this.blockModel, blockState,
                                        DISPLAY_CONTEXT, 42L);
                                this.blockModel.submit(poseStack, submitNodeCollector,
                                        LIGHT_FULLBRIGHT, OverlayTexture.NO_OVERLAY, 0);
                            }
                        } finally {
                            poseStack.popPose();
                        }
                    }
                    if (part != null && !state.access().isHiddenBySlice(h)) {
                        poseStack.pushPose();
                        try {
                            poseStack.translate(l, h, w);
                            BlueprintBlockAccess.renderNodeOverlay(poseStack, submitNodeCollector,
                                    part, BILLBOARD);
                        } finally {
                            poseStack.popPose();
                        }
                    }
                }
            }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void submitBlockEntity(BlockState blockState, PoseStack poseStack,
                                          SubmitNodeCollector submitNodeCollector) {
        if (!(blockState.getBlock() instanceof EntityBlock entityBlock)) {
            return;
        }
        try {
            BlockEntity blockEntity = entityBlock.newBlockEntity(BlockPos.ZERO, blockState);
            if (blockEntity == null) {
                return;
            }
            BlockEntityRenderer renderer = Minecraft.getInstance()
                    .getBlockEntityRenderDispatcher().getRenderer(blockEntity);
            if (renderer == null) {
                return;
            }
            BlockEntityRenderState renderState = renderer.createRenderState();
            renderer.extractRenderState(blockEntity, renderState, 0.0f, Vec3.ZERO, null);
            renderer.submit(renderState, poseStack, submitNodeCollector, new CameraRenderState());
        } catch (Exception ignored) {
        }
    }

    @Override
    public void close() {
        for (TextureSlot slot : this.textures.values()) {
            slot.close();
        }
        this.textures.clear();
        this.projectionMatrixBuffer.close();
        super.close();
    }

    private record SlotKey(BlueprintPipState.Kind kind, Object parts) {
    }

    private static final class TextureSlot {
        final int width;
        final int height;
        final GpuTexture texture;
        final GpuTextureView textureView;
        final GpuTexture depthTexture;
        final GpuTextureView depthTextureView;
        long lastUsed;

        private TextureSlot(int width, int height, GpuTexture texture, GpuTextureView textureView,
                            GpuTexture depthTexture, GpuTextureView depthTextureView) {
            this.width = width;
            this.height = height;
            this.texture = texture;
            this.textureView = textureView;
            this.depthTexture = depthTexture;
            this.depthTextureView = depthTextureView;
        }

        static TextureSlot create(int width, int height) {
            GpuDevice device = RenderSystem.getDevice();
            GpuTexture texture = device.createTexture(
                    () -> "Arcaneresearch blueprint texture",
                    GpuTexture.USAGE_TEXTURE_BINDING | GpuTexture.USAGE_RENDER_ATTACHMENT
                            | GpuTexture.USAGE_COPY_DST,
                    GpuFormat.RGBA8_UNORM, width, height, 1, 1);
            GpuTextureView textureView = device.createTextureView(texture);
            GpuTexture depthTexture = device.createTexture(
                    () -> "Arcaneresearch blueprint depth texture",
                    GpuTexture.USAGE_RENDER_ATTACHMENT | GpuTexture.USAGE_COPY_DST,
                    GpuFormat.D32_FLOAT, width, height, 1, 1);
            GpuTextureView depthTextureView = device.createTextureView(depthTexture);
            return new TextureSlot(width, height, texture, textureView,
                    depthTexture, depthTextureView);
        }

        void close() {
            this.texture.close();
            this.textureView.close();
            this.depthTexture.close();
            this.depthTextureView.close();
        }
    }
}
