package arcaneresearch.client.renderers.tile;
import arcaneresearch.client.renderers.compat.ARItemRenderHelper;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.common.tiles.crafting.TilePedestal;
import org.jetbrains.annotations.NotNull;

public class PedestalRenderer implements BlockEntityRenderer<TilePedestal, ARBlockEntityRenderState<TilePedestal>> {

    public PedestalRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<TilePedestal> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TilePedestal blockEntity, ARBlockEntityRenderState<TilePedestal> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TilePedestal> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }

    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(TilePedestal blockEntity) {
        net.minecraft.core.BlockPos pos = blockEntity.getBlockPos();
        return new net.minecraft.world.phys.AABB(
                pos.getX(), pos.getY(), pos.getZ(),
                pos.getX() + 1, pos.getY() + 2, pos.getZ() + 1);
    }
public void render(TilePedestal tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        ItemStack stack = tile.getItem(0);
        if (stack.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        double itemHeight = 1.28;
        if (tile.getBlockState().getBlock()
                instanceof arcaneresearch.common.blocks.devices.BlockPedestal pedestalBlock) {
            itemHeight = pedestalBlock.getItemRenderHeight();
        }
        poseStack.translate(0.5, itemHeight, 0.5);
        long time = tile.getLevel() != null ? tile.getLevel().getGameTime() : 0;
        float rotation = (time + partialTicks) % 360.0F;
        poseStack.rotate(Axis.YP.rotationDegrees(rotation));
        poseStack.scale(0.5F, 0.5F, 0.5F);
        ARItemRenderHelper.submitItem(buffer, poseStack, stack, ItemDisplayContext.FIXED, packedLight, packedOverlay, tile.getLevel(), 0);
        poseStack.popPose();
    }
}
