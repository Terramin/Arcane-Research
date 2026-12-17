package arcaneresearch.client.renderers.tile;
import arcaneresearch.client.renderers.compat.ARItemRenderHelper;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.AABB;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import arcaneresearch.common.tiles.devices.TileRechargePedestal;
import org.jetbrains.annotations.NotNull;

public class RechargePedestalRenderer implements BlockEntityRenderer<TileRechargePedestal, ARBlockEntityRenderState<TileRechargePedestal>> {

    public RechargePedestalRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public ARBlockEntityRenderState<TileRechargePedestal> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TileRechargePedestal blockEntity, ARBlockEntityRenderState<TileRechargePedestal> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TileRechargePedestal> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
    public void render(TileRechargePedestal tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = tile.getLevel();
        if (level == null) return;
        ItemStack stack = tile.getSyncedStackInSlot(0);
        if (stack.isEmpty()) return;
        float ticks;
        if (Minecraft.getInstance().player != null) {
            ticks = Minecraft.getInstance().player.tickCount + partialTicks;
        } else {
            ticks = level.getGameTime() + partialTicks;
        }
        ItemStack renderStack = stack.copy();
        renderStack.setCount(1);
        float bob = Mth.sin(ticks / 10.0f) * 0.1f + 0.1f;
        float groundScaleY = 0.5f;
        float lift = bob + 0.25f * groundScaleY + 0.05f;
        poseStack.pushPose();
        poseStack.translate(0.5, 0.75, 0.5);
        poseStack.scale(1.5f, 1.5f, 1.5f);
        poseStack.rotate(Axis.YP.rotationDegrees(ticks % 360.0f));
        poseStack.translate(0.0, lift, 0.0);
        ARItemRenderHelper.submitItem(buffer, poseStack, renderStack, ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY, level, 0);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(TileRechargePedestal blockEntity) {
        return new AABB(blockEntity.getBlockPos()).inflate(2.0);
    }
}
