package arcaneresearch.client.renderers.tile;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.tiles.devices.TileHungryChest;

public class HungryChestRenderer implements BlockEntityRenderer<TileHungryChest, ARBlockEntityRenderState<TileHungryChest>> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/block/chesthungry.png");
    private static final RenderType CHEST_TYPE = RenderTypes.entityCutout(TEXTURE);
    private static final Quaternionf[] FACING_ROTATIONS = new Quaternionf[6];

    static {
        for (Direction dir : Direction.values()) {
            FACING_ROTATIONS[dir.ordinal()] = Axis.YP.rotationDegrees(-dir.toYRot());
        }
    }

    private final ModelPart lid;
    private final ModelPart bottom;
    private final ModelPart lock;

    public HungryChestRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart modelPart = context.bakeLayer(ModelLayers.CHEST);
        this.bottom = modelPart.getChild("bottom");
        this.lid = modelPart.getChild("lid");
        this.lock = modelPart.getChild("lock");
    }

    
        @Override
    public ARBlockEntityRenderState<TileHungryChest> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TileHungryChest blockEntity, ARBlockEntityRenderState<TileHungryChest> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TileHungryChest> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(@NotNull TileHungryChest tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (lid == null || bottom == null || lock == null) return;

        Direction facing = Direction.SOUTH;
        Level level = tile.getLevel();
        if (level != null) {
            BlockState state = tile.getBlockState();
            if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                Direction d = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
                facing = d;
            }
        }

        float lidAngle = tile.prevLidAngle + (tile.lidAngle - tile.prevLidAngle) * partialTicks;
        lidAngle = 1.0f - lidAngle;
        lidAngle = 1.0f - lidAngle * lidAngle * lidAngle;
        lid.xRot = -(lidAngle * ((float) Math.PI / 2.0f));
        lock.xRot = lid.xRot;

        poseStack.pushPose();
        try {
            poseStack.translate(0.5, 0.5, 0.5);
            poseStack.rotate(FACING_ROTATIONS[facing.ordinal()]);
            poseStack.translate(-0.5, -0.5, -0.5);
            VertexConsumer vertexConsumer = buffer.getBuffer(CHEST_TYPE);
            lid.render(poseStack, vertexConsumer, packedLight, packedOverlay);
            lock.render(poseStack, vertexConsumer, packedLight, packedOverlay);
            bottom.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        } finally {
            poseStack.popPose();
        }
    }
}