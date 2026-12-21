package arcaneresearch.client.renderers.tile;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import arcaneresearch.common.tiles.aura.EldritchCrabTile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.client.renderers.entity.TurretObjModel;

public class EldritchCrabRenderer implements BlockEntityRenderer<EldritchCrabTile, ARBlockEntityRenderState<EldritchCrabTile>> {
    private static final Identifier VENT_MODEL =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "models/block/crabvent.obj");
    private static final Identifier VENT_TEX =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/block/crabvent.png");

    
    
    private static final Quaternionf[] FACING_ROTATIONS = new Quaternionf[6];

    static {
        FACING_ROTATIONS[0] = Axis.XP.rotationDegrees(90.0F);   
        FACING_ROTATIONS[1] = Axis.XP.rotationDegrees(-90.0F);  
        FACING_ROTATIONS[2] = Axis.YP.rotationDegrees(180.0F);  
        FACING_ROTATIONS[3] = new Quaternionf();                 
        FACING_ROTATIONS[4] = Axis.YP.rotationDegrees(-90.0F);  
        FACING_ROTATIONS[5] = Axis.YP.rotationDegrees(90.0F);   
    }

    private static final class Holder {
        static final TurretObjModel MODEL = load();
        static final RenderType TYPE = ArcaneRenderTypes.objSolid(VENT_TEX);

        private static TurretObjModel load() {
            try {
                return TurretObjModel.load(VENT_MODEL);
            } catch (Throwable ignored) {
                return null;
            }
        }
    }

    public EldritchCrabRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<EldritchCrabTile> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(EldritchCrabTile blockEntity, ARBlockEntityRenderState<EldritchCrabTile> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<EldritchCrabTile> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(@NotNull EldritchCrabTile tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = tile.getLevel();
        if (level == null) return;

        byte facing;
        try {
            facing = tile.getFacing();
        } catch (Exception e) {
            return;
        }

        TurretObjModel model = Holder.MODEL;
        if (model == null || !model.hasGroup("Vent")) return;

        Quaternionf facingRot;
        if (facing >= 0 && facing < FACING_ROTATIONS.length) {
            facingRot = FACING_ROTATIONS[facing];
        } else {
            facingRot = FACING_ROTATIONS[3];
        }

        try {
            VertexConsumer consumer = buffer.getBuffer(Holder.TYPE);
            poseStack.pushPose();
            try {
                poseStack.translate(0.5D, 0.5D, 0.5D);
                if (facingRot != null) {
                    poseStack.rotate(facingRot);
                }
                model.renderGroup(poseStack, consumer, "Vent", packedLight, packedOverlay,
                        1.0F, 1.0F, 1.0F, 1.0F);
            } finally {
                poseStack.popPose();
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }
}