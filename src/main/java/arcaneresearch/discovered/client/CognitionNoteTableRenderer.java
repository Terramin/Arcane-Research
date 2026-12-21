package arcaneresearch.discovered.client;

import arcaneresearch.helper.IDsHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import arcaneresearch.client.lib.UtilsFX;
import arcaneresearch.client.models.block.ResearchTableModel;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import arcaneresearch.api.research.notes.NoteData;
import arcaneresearch.discovered.note.ItemDiscoveredResearchNote;
import arcaneresearch.discovered.table.CognitionNoteTableTile;
import arcaneresearch.helper.TintHelper;
import org.jetbrains.annotations.NotNull;

public class CognitionNoteTableRenderer implements BlockEntityRenderer<CognitionNoteTableTile, ARBlockEntityRenderState<CognitionNoteTableTile>> {
    private static final Identifier QUILL_TEXTURE =
            IDsHelper.mod("textures/research/quill.png");
    private static final Identifier INKWELL_TEXTURE =
            IDsHelper.mod("textures/block/restable_model.png");
    private static final Identifier PARCHMENT_TEXTURE =
            IDsHelper.mod("textures/misc/parchment.png");
    private static final Identifier SCROLL_TEXTURE =
            IDsHelper.mod("textures/block/research_table_model.png");

    private final ResearchTableModel scrollModel;

    public CognitionNoteTableRenderer(BlockEntityRendererProvider.Context context) {
        ResearchTableModel model = null;
        if (context != null) {
            try {
                var baked = context.bakeLayer(ResearchTableModel.LAYER_LOCATION);
                model = new ResearchTableModel(baked);
            } catch (Exception ignored) {
            }
        }
        this.scrollModel = model;
    }

    @Override
    public ARBlockEntityRenderState<CognitionNoteTableTile> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(CognitionNoteTableTile blockEntity, ARBlockEntityRenderState<CognitionNoteTableTile> state,
                                   float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(CognitionNoteTableTile blockEntity) {
        // The table model and the parchment/quill/note overlays span both
        // halves, so the default single-block box culls them too early.
        return new net.minecraft.world.phys.AABB(blockEntity.getBlockPos()).inflate(1.0D);
    }

    @Override
    public void submit(ARBlockEntityRenderState<CognitionNoteTableTile> state, PoseStack poseStack,
                       SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }

    public void render(@NotNull CognitionNoteTableTile tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Direction facing = Direction.NORTH;
        try {
            BlockState state = tile.getBlockState();
            if (state.hasProperty(HorizontalDirectionalBlock.FACING)) {
                facing = state.getValue(HorizontalDirectionalBlock.FACING);
            }
        } catch (Exception ignored) {
        }

        poseStack.pushPose();
        try {
            poseStack.translate(0.5, 1.0, 0.5);
            poseStack.rotate(Axis.XP.rotationDegrees(180));
            applyRotation(poseStack, facing);

            poseStack.pushPose();
            try {
                poseStack.rotate(Axis.XP.rotationDegrees(180));
                try {
                    drawInkwell(poseStack, buffer, packedLight);
                } catch (Exception ignored) {
                }
                poseStack.translate(-0.28, 0.05, -0.28);
                poseStack.rotate(Axis.YP.rotationDegrees(60));
                poseStack.translate(0.25f, 0.25f, 0.0f);
                poseStack.rotate(Axis.ZP.rotationDegrees(180));
                poseStack.translate(-0.25f, -0.25f, 0.0f);
                poseStack.scale(0.5f, 0.5f, 0.5f);
                try {
                    VertexConsumer quillBuffer =
                            buffer.getBuffer(RenderTypes.entityTranslucent(QUILL_TEXTURE));
                    UtilsFX.renderItemIn2D(QUILL_TEXTURE, 0.0625f, quillBuffer, poseStack, packedLight);
                } catch (Exception ignored) {
                }
            } finally {
                poseStack.popPose();
            }

            ItemStack paper = null;
            try {
                paper = tile.getItem(CognitionNoteTableTile.PAPER_SLOT);
            } catch (Exception ignored) {
            }
            if (paper != null && !paper.isEmpty()) {
                VertexConsumer parchmentBuffer =
                        buffer.getBuffer(arcaneresearch.client.renderers.ArcaneRenderTypes.translucentPortal(PARCHMENT_TEXTURE));
                for (int a = 0; a < 6; a++) {
                    poseStack.pushPose();
                    try {
                        poseStack.translate(1.0F, -0.01F - a * 0.015F, 0.0F);
                        poseStack.rotate(Axis.XP.rotationDegrees(-90.0F));
                        poseStack.rotate(Axis.ZP.rotationDegrees(15 + a % 3 * 2));
                        poseStack.scale(0.5F, 0.6F, 0.6F);
                        UtilsFX.renderQuadCentered(poseStack, parchmentBuffer,
                                1, 1, 0, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, packedLight);
                    } catch (Exception ignored) {
                    } finally {
                        poseStack.popPose();
                    }
                }
            }

            ItemStack note = null;
            try {
                note = tile.getItem(CognitionNoteTableTile.NOTE_SLOT);
            } catch (Exception ignored) {
            }
            if (note != null && !note.isEmpty()
                    && note.getItem() instanceof ItemDiscoveredResearchNote
                    && scrollModel != null) {
                int color = 0xFFFFFFFF;
                try {
                    NoteData data = NoteData.read(note);
                    color = TintHelper.researchNoteColor(note, 1, data);
                } catch (Exception ignored) {
                }
                float r = ((color >> 16) & 0xFF) / 255.0F;
                float g = ((color >> 8) & 0xFF) / 255.0F;
                float b = (color & 0xFF) / 255.0F;
                poseStack.pushPose();
                try {
                    poseStack.translate(0.125, 0.0, -0.125);
                    VertexConsumer scrollBuffer =
                            buffer.getBuffer(RenderTypes.entityCutout(SCROLL_TEXTURE));
                    scrollModel.renderScroll(poseStack, scrollBuffer, packedLight,
                            packedOverlay, r, g, b, 1.0f);
                } catch (Exception ignored) {
                } finally {
                    poseStack.popPose();
                }
            }
        } finally {
            poseStack.popPose();
        }
    }

    private static void drawInkwell(PoseStack pose, MultiBufferSource buffer, int light) {
        double cx = -0.28125, cy = 0.0625, cz = -0.28125;
        double x0 = cx - 0.09375, x1 = cx + 0.09375;
        double y0 = cy - 0.0625, y1 = cy + 0.0625;
        double z0 = cz - 0.09375, z1 = cz + 0.09375;
        VertexConsumer vc = buffer.getBuffer(RenderTypes.entityTranslucent(INKWELL_TEXTURE));
        face(vc, pose, light, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0,
                0.375, 11.0, 0.75, 0, 1, 0);
        face(vc, pose, light, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1,
                0.75, 11.0, 1.125, 0, -1, 0);
        face(vc, pose, light, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1,
                0.375, 12.25, 0.75, 0, 0, 1);
        face(vc, pose, light, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0,
                1.125, 12.25, 1.5, 0, 0, -1);
        face(vc, pose, light, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1,
                0.0, 12.25, 0.375, 1, 0, 0);
        face(vc, pose, light, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0,
                0.75, 12.25, 1.125, -1, 0, 0);
    }

    private static void face(VertexConsumer vc, PoseStack pose, int light,
                             double x1, double y1, double z1, double x2, double y2, double z2,
                             double x3, double y3, double z3, double x4, double y4, double z4,
                             double u1, double v1, double u2,
                             float nx, float ny, float nz) {
        PoseStack.Pose last = pose.last();
        float uu1 = (float) (u1 / 16.0);
        float vv1 = (float) (v1 / 16.0);
        float uu2 = (float) (u2 / 16.0);
        float vv2 = (float) (11.75 / 16.0);
        vertex(vc, last, light, x1, y1, z1, uu1, vv1, nx, ny, nz);
        vertex(vc, last, light, x2, y2, z2, uu2, vv1, nx, ny, nz);
        vertex(vc, last, light, x3, y3, z3, uu2, vv2, nx, ny, nz);
        vertex(vc, last, light, x4, y4, z4, uu1, vv2, nx, ny, nz);
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose pose, int light,
                               double x, double y, double z, float u, float v,
                               float nx, float ny, float nz) {
        vc.addVertex(pose, (float) x, (float) y, (float) z)
                .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }

    private static void applyRotation(PoseStack poseStack, Direction facing) {
        if (facing == null) {
            return;
        }
        switch (facing) {
            case SOUTH -> poseStack.rotate(Axis.YP.rotationDegrees(90));
            case WEST -> poseStack.rotate(Axis.YP.rotationDegrees(180));
            case NORTH -> poseStack.rotate(Axis.YP.rotationDegrees(270));
            default -> {
            }
        }
    }
}
