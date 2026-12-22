package arcaneresearch.client.lib;

import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.ProfileCategory;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.MatrixUtil;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

public final class GhostItem {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.RENDER);

    private GhostItem() {
    }

    public static void render(ItemStack stack, ItemDisplayContext context, float alpha,
                              PoseStack poseStack, SubmitNodeCollector collector,
                              Level level, int packedLight) {
        render(stack, context, alpha, poseStack, collector, level, packedLight, true);
    }

    /**
     * Draws the item with a plain alpha fade (no ghost palette, standard
     * translucent blending), for HUD icons that 1.20.1 tinted with
     * {@code RenderSystem.setShaderColor(1, 1, 1, alpha)}.
     */
    public static void renderFaded(ItemStack stack, ItemDisplayContext context, float alpha,
                                   PoseStack poseStack, SubmitNodeCollector collector,
                                   Level level, int packedLight) {
        render(stack, context, alpha, poseStack, collector, level, packedLight, false);
    }

    private static void render(ItemStack stack, ItemDisplayContext context, float alpha,
                               PoseStack poseStack, SubmitNodeCollector collector,
                               Level level, int packedLight, boolean ghost) {
        if (stack.isEmpty()) {
            return;
        }
        try {
            ItemStackRenderState state = new ItemStackRenderState();
            Minecraft.getInstance().getItemModelResolver()
                    .updateForTopItem(state, stack, context, level, null, 0);
            // Ordered buffer: the ghost quads are recorded as contiguous runs and replayed
            // in submission order instead of the per-RenderType hash order.
            MultiBufferSource.BufferSource buffer =
                    new MultiBufferSource.BufferSource(poseStack, collector);
            state.submit(poseStack, new GhostCollector(buffer, alpha, ghost), packedLight,
                    OverlayTexture.NO_OVERLAY, 0);
            buffer.endBatch();
        } catch (Throwable t) {
            LOGGER.warn("arcaneresearch: ghost item render failed", t);
        }
    }

    private static final class GhostCollector implements SubmitNodeCollector {
        private final MultiBufferSource.BufferSource buffer;
        private final float alpha;
        private final boolean ghost;

        private GhostCollector(MultiBufferSource.BufferSource buffer, float alpha, boolean ghost) {
            this.buffer = buffer;
            this.alpha = alpha;
            this.ghost = ghost;
        }

        @Override
        public OrderedSubmitNodeCollector order(int order) {
            return this.buffer.collector().order(order);
        }

        private SubmitNodeCollector delegate() {
            return this.buffer.collector();
        }

        @Override
        public void submitItem(PoseStack poseStack, ItemDisplayContext displayContext, int lightCoords,
                               int overlayCoords, int outlineColor, int[] tintLayers,
                               ItemQuads quads, ItemStackRenderState.FoilType foilType) {
            if (quads.all().isEmpty()) {
                return;
            }
            Map<RenderType, List<GhostQuad>> grouped = new LinkedHashMap<>();
            for (BakedQuad quad : quads.all()) {
                BakedQuad.MaterialInfo material = quad.materialInfo();
                RenderType renderType = this.ghost
                        ? GhostRenderTypes.of(material.sprite().atlasLocation(), foilType)
                        : vanillaRenderType(material, foilType);
                int tint = material.isTinted() ? layerColor(tintLayers, material.tintIndex()) : -1;
                grouped.computeIfAbsent(renderType, ignored -> new ArrayList<>())
                        .add(new GhostQuad(quad, tint));
            }
            PoseStack.Pose pose = poseStack.last();
            PoseStack.Pose decalPose = foilType == ItemStackRenderState.FoilType.SPECIAL
                    ? foilDecalPose(displayContext, pose) : null;
            grouped.forEach((renderType, batch) -> {
                VertexConsumer buffer = this.buffer.getBuffer(renderType);
                QuadInstance instance = new QuadInstance();
                instance.setLightCoords(lightCoords);
                instance.setOverlayCoords(overlayCoords);
                for (GhostQuad ghostQuad : batch) {
                    instance.setColor(this.ghost
                            ? GhostTint.color(ghostQuad.tint(), this.alpha)
                            : GhostTint.fade(ghostQuad.tint(), this.alpha));
                    if (decalPose != null) {
                        buffer.putBakedQuadWithGlint(pose, ghostQuad.quad(), instance, decalPose);
                    } else {
                        buffer.putBakedQuad(pose, ghostQuad.quad(), instance);
                    }
                }
            });
        }

        private static RenderType vanillaRenderType(BakedQuad.MaterialInfo material,
                                                    ItemStackRenderState.FoilType foilType) {
            boolean blockAtlas = TextureAtlas.LOCATION_BLOCKS.equals(material.sprite().atlasLocation());
            return switch (foilType) {
                case STANDARD -> blockAtlas
                        ? Sheets.translucentBlockItemGlintSheet()
                        : Sheets.translucentItemGlintSheet();
                case SPECIAL -> blockAtlas
                        ? Sheets.translucentBlockItemGlintSpecialSheet()
                        : Sheets.translucentItemGlintSpecialSheet();
                case NONE -> blockAtlas
                        ? Sheets.translucentBlockItemSheet()
                        : Sheets.translucentItemSheet();
            };
        }

        private static int layerColor(int[] tintLayers, int index) {
            return index >= 0 && index < tintLayers.length ? tintLayers[index] : -1;
        }

        private static PoseStack.Pose foilDecalPose(ItemDisplayContext context, PoseStack.Pose pose) {
            PoseStack.Pose decalPose = pose.copy();
            if (context == ItemDisplayContext.GUI) {
                MatrixUtil.mulComponentWise(decalPose.pose(), 0.5F);
            } else if (context.firstPerson()) {
                MatrixUtil.mulComponentWise(decalPose.pose(), 0.75F);
            }
            return decalPose;
        }

        @Override
        public void submitShadow(PoseStack poseStack, float radius, List<EntityRenderState.ShadowPiece> pieces) {
            this.delegate().submitShadow(poseStack, radius, pieces);
        }

        @Override
        public void submitNameTag(PoseStack poseStack, @Nullable Vec3 nameTagAttachment, int offset,
                                  Component name, boolean seeThrough, int lightCoords,
                                  CameraRenderState camera) {
            this.delegate().submitNameTag(poseStack, nameTagAttachment, offset, name, seeThrough,
                    lightCoords, camera);
        }

        @Override
        public void submitText(PoseStack poseStack, float x, float y, FormattedCharSequence string,
                               boolean dropShadow, Font.DisplayMode displayMode, int lightCoords,
                               int color, int backgroundColor, int outlineColor) {
            this.delegate().submitText(poseStack, x, y, string, dropShadow, displayMode, lightCoords,
                    color, backgroundColor, outlineColor);
        }

        @Override
        public void submitTextBackground(PoseStack poseStack, float x0, float y0, float x1, float y1,
                                         int color, Font.DisplayMode displayMode, int lightCoords) {
            this.delegate().submitTextBackground(poseStack, x0, y0, x1, y1, color, displayMode,
                    lightCoords);
        }

        @Override
        public void submitFlame(PoseStack poseStack, EntityRenderState renderState,
                                Quaternionf rotation) {
            this.delegate().submitFlame(poseStack, renderState, rotation);
        }

        @Override
        public void submitLeash(PoseStack poseStack, EntityRenderState.LeashState leashState) {
            this.delegate().submitLeash(poseStack, leashState);
        }

        @Override
        public <S> void submitModel(Model<? super S> model, S state, PoseStack poseStack,
                                    RenderType renderType, int lightCoords, int overlayCoords,
                                    int tintedColor, @Nullable UvMapping uvMapping,
                                    int outlineColor) {
            this.delegate().submitModel(model, state, poseStack, renderType, lightCoords,
                    overlayCoords, tintedColor, uvMapping, outlineColor);
        }

        @Override
        public <S> void submitCrumblingOverlay(Model<? super S> model, S state, PoseStack poseStack,
                                               RenderType renderType, int lightCoords,
                                               int overlayCoords, int tintedColor,
                                               ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
            this.delegate().submitCrumblingOverlay(model, state, poseStack, renderType, lightCoords,
                    overlayCoords, tintedColor, crumblingOverlay);
        }

        @Override
        public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState movingBlockRenderState,
                                      int outlineColor) {
            this.delegate().submitMovingBlock(poseStack, movingBlockRenderState, outlineColor);
        }

        @Override
        public void submitBlockModel(PoseStack poseStack, RenderType renderType,
                                     List<BlockStateModelPart> modelParts, int[] tintLayers,
                                     int lightCoords, int overlayCoords, int outlineColor) {
            this.delegate().submitBlockModel(poseStack, renderType, modelParts, tintLayers, lightCoords,
                    overlayCoords, outlineColor);
        }

        @Override
        public void submitBreakingBlockModel(PoseStack poseStack, List<BlockStateModelPart> parts,
                                             int progress, boolean isBlockTranslucent) {
            this.delegate().submitBreakingBlockModel(poseStack, parts, progress, isBlockTranslucent);
        }

        @Override
        public void submitShapeOutline(PoseStack poseStack, VoxelShape shape, RenderType renderType,
                                       int color, float width, boolean afterTerrain) {
            this.delegate().submitShapeOutline(poseStack, shape, renderType, color, width, afterTerrain);
        }

        @Override
        public void submitCustomGeometry(PoseStack poseStack, RenderType renderType,
                                         CustomGeometryRenderer customGeometryRenderer) {
            this.delegate().submitCustomGeometry(poseStack, renderType, customGeometryRenderer);
        }

        @Override
        public void submitQuadParticleGroup(QuadParticleRenderState particles) {
            this.delegate().submitQuadParticleGroup(particles);
        }

        @Override
        public void submitGizmoPrimitives(DrawableGizmoPrimitives.Group group,
                                          CameraRenderState camera, boolean onTop) {
            this.delegate().submitGizmoPrimitives(group, camera, onTop);
        }
    }

    private record GhostQuad(BakedQuad quad, int tint) {
    }
}
