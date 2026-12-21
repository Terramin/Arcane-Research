package arcaneresearch.client.renderers.tile;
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
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.client.renderers.entity.TurretObjModel;
import arcaneresearch.common.blocks.BlockTCDevice;
import arcaneresearch.common.tiles.crafting.TileGolemBuilder;

public class GolemBuilderRenderer implements BlockEntityRenderer<TileGolemBuilder, ARBlockEntityRenderState<TileGolemBuilder>> {
    private static final Identifier MODEL =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "models/block/golembuilder.obj");
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/block/golembuilder.png");

    private static final RenderType OBJ_TYPE = ArcaneRenderTypes.objSolid(TEXTURE);
    private static final RenderType LAVA_TYPE = RenderTypes.entitySolid(TextureAtlas.LOCATION_BLOCKS);

    private static final Quaternionf ROT_YP_270 = Axis.YP.rotationDegrees(270.0f);
    private static final Quaternionf ROT_YP_90 = Axis.YP.rotationDegrees(90.0f);
    private static final Quaternionf ROT_YP_180 = Axis.YP.rotationDegrees(180.0f);
    private static final Quaternionf ROT_XN_90 = Axis.XN.rotationDegrees(90.0f);

    private static final int LAVA_LIGHT = 200;
    private static final float LAVA_SIZE = 0.625f;

    public GolemBuilderRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<TileGolemBuilder> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TileGolemBuilder blockEntity, ARBlockEntityRenderState<TileGolemBuilder> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TileGolemBuilder> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }

    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(TileGolemBuilder blockEntity) {
        BlockPos pos = blockEntity.getBlockPos();
        return new net.minecraft.world.phys.AABB(
                pos.getX() - 1, pos.getY(), pos.getZ() - 1,
                pos.getX() + 2, pos.getY() + 2, pos.getZ() + 2);
    }
public void render(@NotNull TileGolemBuilder tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = tile.getLevel();
        if (level == null) return;
        TurretObjModel model = TurretObjModel.load(MODEL);
        if (model == null) return;

        BlockState state = tile.getBlockState();
        Direction facing = Direction.SOUTH;
        if (state.hasProperty(BlockTCDevice.FACING)) {
            Direction d = state.getValue(BlockTCDevice.FACING);
            facing = d;
        }

        poseStack.pushPose();
        try {
            poseStack.translate(0.5, 0, 0.5);
            switch (facing) {
                case EAST -> poseStack.rotate(ROT_YP_270);
                case WEST -> poseStack.rotate(ROT_YP_90);
                case SOUTH -> poseStack.rotate(ROT_YP_180);
                default -> {}
            }

            VertexConsumer consumer = buffer.getBuffer(OBJ_TYPE);
            model.renderGroup(poseStack, consumer, "table", packedLight, packedOverlay, 1, 1, 1, 1);
            model.renderGroup(poseStack, consumer, "box", packedLight, packedOverlay, 1, 1, 1, 1);
            model.renderGroup(poseStack, consumer, "anvil", packedLight, packedOverlay, 1, 1, 1, 1);

            poseStack.pushPose();
            try {
                float h = (float) tile.pressAnimation;
                poseStack.translate(0.0, -Math.sin(Math.toRadians(h)) * 0.625, 0.0);
                model.renderGroup(poseStack, consumer, "press", packedLight, packedOverlay, 1, 1, 1, 1);
            } finally {
                poseStack.popPose();
            }

            renderLavaPool(level, tile.getBlockPos(), poseStack, buffer);
        } finally {
            poseStack.popPose();
        }
    }

    private static void renderLavaPool(Level level, BlockPos pos, PoseStack poseStack, MultiBufferSource buffer) {
        if (level == null || pos == null) return;
        Minecraft mc = Minecraft.getInstance();
        TextureAtlasSprite lavaSprite = Minecraft.getInstance().getAtlasManager()
                .getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS)
                .getSprite(Identifier.withDefaultNamespace("block/lava_still"));

        poseStack.pushPose();
        try {
            poseStack.translate(-0.3125, 0.625, 0.3125 + 1.0);
            poseStack.rotate(ROT_XN_90);
            VertexConsumer vertexConsumer = buffer.getBuffer(LAVA_TYPE);
            Matrix4f matrix = poseStack.last().pose();
            float size = LAVA_SIZE;
            float u0 = lavaSprite.getU0();
            float u1 = lavaSprite.getU1();
            float v0 = lavaSprite.getV0();
            float v1 = lavaSprite.getV1();
            vertexConsumer.addVertex(matrix, 0, 0, 0).setColor(255, 255, 255, 255)
                    .setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LAVA_LIGHT).setNormal(0, 0, 1);
            vertexConsumer.addVertex(matrix, size, 0, 0).setColor(255, 255, 255, 255)
                    .setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LAVA_LIGHT).setNormal(0, 0, 1);
            vertexConsumer.addVertex(matrix, size, size, 0).setColor(255, 255, 255, 255)
                    .setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LAVA_LIGHT).setNormal(0, 0, 1);
            vertexConsumer.addVertex(matrix, 0, size, 0).setColor(255, 255, 255, 255)
                    .setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LAVA_LIGHT).setNormal(0, 0, 1);
        } finally {
            poseStack.popPose();
        }
    }
}