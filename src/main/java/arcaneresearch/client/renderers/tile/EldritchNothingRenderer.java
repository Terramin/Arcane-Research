package arcaneresearch.client.renderers.tile;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import arcaneresearch.common.tiles.aura.EldritchNothingTile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

 



public class EldritchNothingRenderer implements BlockEntityRenderer<EldritchNothingTile, ARBlockEntityRenderState<EldritchNothingTile>> {

    public EldritchNothingRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<EldritchNothingTile> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(EldritchNothingTile blockEntity, ARBlockEntityRenderState<EldritchNothingTile> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<EldritchNothingTile> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(@NotNull EldritchNothingTile te, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (te.getLevel() == null) return;

        VertexConsumer vc = buffer.getBuffer(RenderTypes.endPortal());
        Matrix4f m = poseStack.last().pose();
        BlockPos pos = te.getBlockPos();

        for (Direction dir : Direction.values()) {
            BlockPos np = pos.relative(dir);
            BlockState ns = te.getLevel().getBlockState(np);
            
            if (ns.getBlock() == te.getBlockState().getBlock()) continue;
            if (ns.isSolidRender()) continue;
            renderFace(m, vc, dir);
        }
    }

    private static void renderFace(Matrix4f m, VertexConsumer vc, Direction dir) {
        
        final float o = 0.001F;
        switch (dir) {
            case DOWN -> quad(m, vc, 0, o, 0, 1, o, 0, 1, o, 1, 0, o, 1); 
            case UP -> quad(m, vc, 0, 1 - o, 1, 1, 1 - o, 1, 1, 1 - o, 0, 0, 1 - o, 0); 
            case NORTH -> quad(m, vc, 1, 1, o, 1, 0, o, 0, 0, o, 0, 1, o);
            case SOUTH -> quad(m, vc, 0, 1, 1 - o, 0, 0, 1 - o, 1, 0, 1 - o, 1, 1, 1 - o);
            case WEST -> quad(m, vc, o, 1, 0, o, 0, 0, o, 0, 1, o, 1, 1);
            case EAST -> quad(m, vc, 1 - o, 1, 1, 1 - o, 0, 1, 1 - o, 0, 0, 1 - o, 1, 0);
        }
    }

    private static void quad(Matrix4f m, VertexConsumer vc,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             float x4, float y4, float z4) {
        vc.addVertex(m, x1, y1, z1);
        vc.addVertex(m, x2, y2, z2);
        vc.addVertex(m, x3, y3, z3);
        vc.addVertex(m, x4, y4, z4);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
