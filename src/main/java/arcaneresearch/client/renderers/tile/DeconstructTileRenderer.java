package arcaneresearch.client.renderers.tile;
import arcaneresearch.client.renderers.compat.ARItemRenderHelper;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.client.renderers.DeconstructionTablePlacement;
import arcaneresearch.client.lib.GhostItem;
import arcaneresearch.common.tiles.crafting.DeconstructTile;
import arcaneresearch.init.ModItems;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

public class DeconstructTileRenderer implements BlockEntityRenderer<DeconstructTile, ARBlockEntityRenderState<DeconstructTile>> {
    private static final float TAG_SCALE = 0.024F;
    private static final float GHOST_ALPHA = 0.75F;

    private ItemStack thaumometerStack;

    public DeconstructTileRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<DeconstructTile> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(DeconstructTile blockEntity, ARBlockEntityRenderState<DeconstructTile> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<DeconstructTile> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(DeconstructTile tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = tile.getLevel();
        if (level == null) return;

        LocalPlayer player = Minecraft.getInstance().player;
        float ticks = (player != null ? player.tickCount : level.getGameTime()) + partialTicks;

        Item thaumometer = ModItems.THAUMOMETER.get();

        if (thaumometerStack == null) {
            thaumometerStack = new ItemStack(thaumometer);
        }

        poseStack.pushPose();
        poseStack.translate(DeconstructionTablePlacement.X, DeconstructionTablePlacement.Y,
                DeconstructionTablePlacement.Z);
        poseStack.scale(DeconstructionTablePlacement.SCALE, DeconstructionTablePlacement.SCALE,
                DeconstructionTablePlacement.SCALE);
        ARItemRenderHelper.submitItem(buffer, poseStack, thaumometerStack, ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY, level, 0);
        poseStack.popPose();

        ItemStack stack = tile.getItem(0);

        if (!stack.isEmpty()) {
            ItemStack renderStack = stack.copyWithCount(1);

            poseStack.pushPose();
            poseStack.translate(0.5F, 1.15F + Mth.sin(ticks / 14.0F) * 0.1F + 0.1F, 0.5F);
            poseStack.rotate(Axis.YP.rotationDegrees(ticks % 360.0F));
            GhostItem.render(renderStack, ItemDisplayContext.GROUND, GHOST_ALPHA,
                    poseStack, ((MultiBufferSource.BufferSource) buffer).collector(), level, packedLight);
            poseStack.popPose();
        }

        Aspect aspect = tile.currentAspect();
        if (aspect == null) return;

        Identifier image = aspect.getImage();
        if (image == null) return;

        int rgb = aspect.getColor();
        float r = ((rgb >> 16) & 0xFF) / 255.0F;
        float g = ((rgb >> 8) & 0xFF) / 255.0F;
        float b = (rgb & 0xFF) / 255.0F;

        float rotation = ticks % 360.0F;

        poseStack.pushPose();
        poseStack.translate(0.5F, 1.081F, 0.5F);
        poseStack.rotate(Axis.XP.rotationDegrees(90.0F));
        poseStack.rotate(Axis.ZP.rotationDegrees(rotation));
        poseStack.scale(TAG_SCALE, TAG_SCALE, TAG_SCALE);

        VertexConsumer consumer = buffer.getBuffer(
                RenderTypes.entityTranslucent(image));
        Matrix4f matrix = poseStack.last().pose();

        consumer.addVertex(matrix, -8.0F, -8.0F, 0.0F).setColor(r, g, b, 0.8F).setUv(0.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 0.0F, 1.0F);
        consumer.addVertex(matrix, -8.0F, 8.0F, 0.0F).setColor(r, g, b, 0.8F).setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 0.0F, 1.0F);
        consumer.addVertex(matrix, 8.0F, 8.0F, 0.0F).setColor(r, g, b, 0.8F).setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 0.0F, 1.0F);
        consumer.addVertex(matrix, 8.0F, -8.0F, 0.0F).setColor(r, g, b, 0.8F).setUv(1.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 0.0F, 1.0F);

        poseStack.popPose();
    }
}