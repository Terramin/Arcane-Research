package arcaneresearch.client.renderers.tile;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.RiftGeometry;
import arcaneresearch.common.blocks.devices.BlockRiftMover;
import arcaneresearch.common.lib.utils.EntityUtils;
import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.common.tiles.devices.TileRiftMoverOutput;
import arcaneresearch.common.tiles.essentia.TileRiftJar;

 



public class RiftMoverRenderer implements BlockEntityRenderer<TileArcaneresearch, ARBlockEntityRenderState<TileArcaneresearch>> {
    private static final Identifier GRID =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/gridblock.png");

    private final RiftMoverModels.Kind kind;
    private final RiftGeometry geometry = new RiftGeometry();

    public RiftMoverRenderer(BlockEntityRendererProvider.Context context) {
        this(context, RiftMoverModels.Kind.INPUT);
    }

    protected RiftMoverRenderer(BlockEntityRendererProvider.Context context, RiftMoverModels.Kind kind) {
        this.kind = kind;
    }

    
        @Override
    public ARBlockEntityRenderState<TileArcaneresearch> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TileArcaneresearch blockEntity, ARBlockEntityRenderState<TileArcaneresearch> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TileArcaneresearch> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(@NotNull TileArcaneresearch tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        boolean connector = tile.getBlockState().hasProperty(BlockRiftMover.CONNECTED)
                && tile.getBlockState().getValue(BlockRiftMover.CONNECTED);
        RiftMoverModels.render(poseStack, buffer, kind, connector, packedLight, packedOverlay);

        if (kind != RiftMoverModels.Kind.OUTPUT || !(tile instanceof TileRiftMoverOutput output)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !EntityUtils.hasGoggles(mc.player)) {
            return;
        }
        Vec3 origin = output.findLocalRiftPos();
        if (origin == null || tile.getLevel() == null) {
            return;
        }
        BlockEntity below = tile.getLevel().getBlockEntity(tile.getBlockPos().below());
        if (below instanceof TileRiftJar jar && jar.hasRift()) {
            poseStack.pushPose();
            try {
                poseStack.translate(origin.x, origin.y, origin.z);
                geometry.renderSolidLayer(poseStack, buffer, jar.getRift(), 0.0f,
                        tile.getLevel().getGameTime() + partialTicks, 6,
                        0.75f, 0.75f, 0.75f, 1.0f, GRID);
            } finally {
                poseStack.popPose();
            }
        }
    }

    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(TileArcaneresearch blockEntity) {
        net.minecraft.core.BlockPos pos = blockEntity.getBlockPos();
        return new net.minecraft.world.phys.AABB(
                net.minecraft.world.phys.Vec3.atLowerCornerOf(pos.offset(-1, -1, -1)),
                net.minecraft.world.phys.Vec3.atLowerCornerOf(pos.offset(2, 7, 2)));
    }
}
