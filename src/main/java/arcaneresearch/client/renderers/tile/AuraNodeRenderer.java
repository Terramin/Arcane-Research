package arcaneresearch.client.renderers.tile;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.tiles.aura.AuraNodeTile;

public class AuraNodeRenderer implements BlockEntityRenderer<AuraNodeTile, ARBlockEntityRenderState<AuraNodeTile>> {
    private static final Vector3f CENTER = new Vector3f(0.5F, 0.5F, 0.5F);

    public AuraNodeRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<AuraNodeTile> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(AuraNodeTile blockEntity, ARBlockEntityRenderState<AuraNodeTile> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<AuraNodeTile> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(AuraNodeTile tile, float partialTicks, PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Minecraft mc = Minecraft.getInstance();
        Entity camEntity = mc.getCameraEntity();

        LivingEntity viewer = camEntity instanceof LivingEntity le ? le : null;
        Player player = viewer instanceof Player p ? p : null;

        Level level = tile.getLevel();
        BlockPos pos = tile.getBlockPos();

        poseStack.pushPose();

        AuraNodeRenderHelper.renderNode(poseStack, buffer, tile, pos, viewer,
                CENTER, 1.0F,
                AuraNodeRenderHelper.resolve(player, false), partialTicks);

        if (level != null) {
            AuraNodeRenderHelper.drawDrainBeam(poseStack, buffer, pos, CENTER,
                    tile.getDrainTarget(), tile.getDrainAspect(),
                    level.getGameTime(), tile.getLastTapGameTime(), partialTicks);

            BlockPos flowFrom = tile.getHungryFlowFrom();

            if (flowFrom != null && level.getGameTime() - tile.getHungryFlowTime() < 12L) {
                Vector3f from = new Vector3f(
                        flowFrom.getX() - pos.getX() + 0.5F,
                        flowFrom.getY() - pos.getY() + 0.5F,
                        flowFrom.getZ() - pos.getZ() + 0.5F);

                int flowColor = 0xFFFFFF;

                AspectList aspects = tile.getAspects();

                if (aspects != null) {
                    Aspect[] flowAspects = aspects.getAspects();

                    if (flowAspects.length > 0 && flowAspects[0] != null) {
                        flowColor = flowAspects[0].getColor();
                    }
                }

                AuraNodeRenderHelper.drawFloatyLine(poseStack, buffer, from, CENTER,
                        flowColor, -0.05F, 1.0F, 0.12F);
            }
        }

        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }
}