package arcaneresearch.client.renderers.tile;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.client.renderers.entity.TurretObjModel;
import arcaneresearch.common.blocks.aura.BlockVisRelay;
import arcaneresearch.common.tiles.aura.VisRelayTile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

 
public class VisRelayRenderer implements BlockEntityRenderer<VisRelayTile, ARBlockEntityRenderState<VisRelayTile>> {
    private static final Identifier MODEL = Identifier.fromNamespaceAndPath(
            Arcaneresearch.MODID, "models/block/vis_relay.obj");
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            Arcaneresearch.MODID, "textures/models/vis_relay.png");
    private static final Vector3f UP = new Vector3f(0.0F, 1.0F, 0.0F);

    public VisRelayRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<VisRelayTile> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(VisRelayTile blockEntity, ARBlockEntityRenderState<VisRelayTile> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<VisRelayTile> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(@NotNull VisRelayTile tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = tile.getLevel();
        if (level == null) return;

        Direction facing = tile.getBlockState().getValue(BlockVisRelay.FACING);
        Vec3i normal = facing.getUnitVec3i();
        int color = VisRelayTile.colorFor(tile.getAttunement());
        
        
        boolean linked = tile.getClientParentPos() != null;
        float ticks = (Minecraft.getInstance().player == null
                ? level.getGameTime() : Minecraft.getInstance().player.tickCount) + partialTicks;

        poseStack.pushPose();
        try {
            
            
            
            
            
            
            poseStack.translate(
                    0.5F - normal.getX() * 0.46875F,
                    0.5F - normal.getY() * 0.46875F,
                    0.5F - normal.getZ() * 0.46875F);
            poseStack.rotate(new Quaternionf().rotateTo(UP,
                    new Vector3f(normal.getX(), normal.getY(), normal.getZ())));
            poseStack.rotate(Axis.YP.rotation(ticks / 24.0F));
            poseStack.scale(0.56F, 0.56F, 0.56F);
            renderDevice(poseStack, buffer, color, linked, tile.getPulse() > 0,
                    packedLight, packedOverlay);
        } finally {
            poseStack.popPose();
        }

        
        
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

     
    public static void renderDevice(PoseStack poseStack, MultiBufferSource buffer,
                                    int color, int packedLight, int packedOverlay) {
        renderDevice(poseStack, buffer, color, true, false, packedLight, packedOverlay);
    }

    private static void renderDevice(PoseStack poseStack, MultiBufferSource buffer, int color,
                                     boolean linked, boolean pulsing,
                                     int packedLight, int packedOverlay) {
        TurretObjModel model = TurretObjModel.load(MODEL);
        if (model == null) return;

        VertexConsumer consumer = buffer.getBuffer(ArcaneRenderTypes.objSolidCulled(TEXTURE));
        model.renderGroup(poseStack, consumer, "RingBase", packedLight, packedOverlay,
                1.0F, 1.0F, 1.0F, 1.0F);
        model.renderGroup(poseStack, consumer, "RingFloat", packedLight, packedOverlay,
                1.0F, 1.0F, 1.0F, 1.0F);

        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;
        float pulse = pulsing ? 1.25F : 1.0F;
        if (!linked) pulse *= 0.75F;
        int crystalLight = linked || pulsing ? LightCoordsUtil.pack(15, 15) : packedLight;
        model.renderGroup(poseStack, consumer, "Crystal", crystalLight, packedOverlay,
                Math.min(1.0F, r * pulse), Math.min(1.0F, g * pulse),
                Math.min(1.0F, b * pulse), 1.0F);
    }
}
