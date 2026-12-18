package arcaneresearch.client.renderers.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import org.joml.Matrix4f;
import arcaneresearch.client.gui.BlueprintBlockAccess;
import arcaneresearch.client.gui.BlueprintProjection;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import arcaneresearch.common.entities.EntityBlueprintPreview;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class BlueprintPreviewRenderer
        extends EntityRenderer<EntityBlueprintPreview, BlueprintPreviewRenderState> {
    private static final int FULLBRIGHT = 0xF000F0;
    private static final int[] NO_TINTS = new int[0];

    public BlueprintPreviewRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public BlueprintPreviewRenderState createRenderState() {
        return new BlueprintPreviewRenderState();
    }

    @Override
    public void submit(BlueprintPreviewRenderState state, PoseStack poseStack,
                       SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (state.entries.isEmpty() || state.access == null) {
            return;
        }
        float poseScale = poseStack.last().pose().m00();
        if (poseScale <= 0.0001F) {
            return;
        }
        float unit = 1.0F / poseScale;
        Matrix4f transform = state.bookmark
                ? BlueprintProjection.bookmark(state.xSize, state.ySize, state.zSize)
                : BlueprintProjection.page(state.xSize, state.ySize, state.zSize);
        transform = new Matrix4f().scale(unit).mul(transform);
        poseStack.pushPose();
        try {
            poseStack.mulPose(transform);
            renderEntries(state, poseStack, submitNodeCollector, camera);
        } finally {
            poseStack.popPose();
        }
    }

    private static void renderEntries(BlueprintPreviewRenderState state, PoseStack poseStack,
                                      SubmitNodeCollector collector, CameraRenderState camera) {
        RandomSource random = RandomSource.create(42L);
        List<BlockStateModelPart> parts = new ArrayList<>();
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, collector);
        for (BlueprintPreviewRenderState.Entry entry : state.entries) {
            poseStack.pushPose();
            try {
                poseStack.translate(entry.x(), entry.y(), entry.z());
                renderBlock(state, entry, poseStack, collector, camera, random, parts, buffer);
            } catch (Exception ignored) {
            } finally {
                poseStack.popPose();
            }
        }
        buffer.endBatch();
    }

    private static void renderBlock(BlueprintPreviewRenderState state,
                                    BlueprintPreviewRenderState.Entry entry, PoseStack poseStack,
                                    SubmitNodeCollector collector, CameraRenderState camera,
                                    RandomSource random, List<BlockStateModelPart> parts,
                                    MultiBufferSource.BufferSource buffer) {
        BlockState blockState = entry.state();
        BlockPos pos = new BlockPos(entry.x(), entry.y(), entry.z());
        if (!blockState.isAir()) {
            if (blockState.getBlock() instanceof EntityBlock entityBlock) {
                BlockEntity blockEntity = null;
                try {
                    blockEntity = entityBlock.newBlockEntity(BlockPos.ZERO, blockState);
                } catch (Exception ignored) {
                }
                if (blockEntity != null) {
                    submitBlockEntity(blockEntity, poseStack, collector, camera);
                }
            }
            parts.clear();
            BlockStateModel model = Minecraft.getInstance().getModelManager()
                    .getBlockStateModelSet().get(blockState);
            model.collectParts(state.access, pos, blockState, random, parts);
            if (!parts.isEmpty()) {
                RenderType type = model.hasMaterialFlag(BakedQuad.FLAG_TRANSLUCENT)
                        ? Sheets.translucentBlockItemSheet()
                        : Sheets.cutoutBlockItemSheet();
                collector.submitBlockModel(poseStack, type, List.copyOf(parts), NO_TINTS,
                        FULLBRIGHT, OverlayTexture.NO_OVERLAY, 0);
            }
        }
        if (!state.bookmark && entry.part() != null) {
            BlueprintBlockAccess.renderNodeOverlay(poseStack, buffer, entry.part());
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static boolean submitBlockEntity(BlockEntity blockEntity, PoseStack poseStack,
                                             SubmitNodeCollector collector, CameraRenderState camera) {
        BlockEntityRenderer renderer = Minecraft.getInstance()
                .getBlockEntityRenderDispatcher().getRenderer(blockEntity);
        if (renderer == null) {
            return false;
        }
        try {
            BlockEntityRenderState renderState = renderer.createRenderState();
            renderer.extractRenderState(blockEntity, renderState, 0.0F, Vec3.ZERO, null);
            renderer.submit(renderState, poseStack, collector, camera);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }
}
