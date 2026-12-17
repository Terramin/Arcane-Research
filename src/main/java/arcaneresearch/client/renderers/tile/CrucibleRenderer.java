package arcaneresearch.client.renderers.tile;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.tiles.crafting.TileCrucible;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.LogLevel;
import arcaneresearch.debug.ProfileCategory;

 




public class CrucibleRenderer implements BlockEntityRenderer<TileCrucible, ARBlockEntityRenderState<TileCrucible>> {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.RENDER);
    private static final float MIN_X = 0.0f;
    private static final float MAX_X = 1.0f;
    private static final float MIN_Z = 0.0f;
    private static final float MAX_Z = 1.0f;

    private static TextureAtlasSprite waterSprite;

    public CrucibleRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static TextureAtlasSprite waterSprite() {
        if (waterSprite == null) {
            waterSprite = Minecraft.getInstance().getAtlasManager()
                    .getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS)
                    .getSprite(Identifier.withDefaultNamespace("block/water_still"));
        }
        return waterSprite;
    }

    
        @Override
    public ARBlockEntityRenderState<TileCrucible> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TileCrucible blockEntity, ARBlockEntityRenderState<TileCrucible> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TileCrucible> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(TileCrucible tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (tile.getTank().getFluidAmount() <= 0) return;

        float fluidHeight = tile.getFluidHeight();

        AspectList aspects = tile.getAspects();
        int total = aspects.visSize();
        LOGGER.once("render.crucible", LogLevel.DEBUG,
                "Rendering crucible {} (heat={}, water={}, aspects={}, height={})",
                tile.getBlockPos(), tile.heat, tile.getTank().getFluidAmount(), total, fluidHeight);

        int waterColor = arcaneresearch.common.tiles.crafting.CrucibleRenderRules.DEFAULT_WATER_COLOR;
        if (tile.getLevel() != null) {
            waterColor = tile.getLevel().getBiome(tile.getBlockPos()).value().getWaterColor();
        }
        arcaneresearch.common.tiles.crafting.CrucibleRenderRules.FluidColor fluidColor =
                arcaneresearch.common.tiles.crafting.CrucibleRenderRules.fluidColor(aspects, waterColor);
        float r = fluidColor.r();
        float g = fluidColor.g();
        float b = fluidColor.b();
        float alpha = fluidColor.alpha();

        poseStack.pushPose();

        TextureAtlasSprite sprite = waterSprite();
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS));
        Matrix4f matrix = poseStack.last().pose();

        float y = fluidHeight;

        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();

        vertexConsumer.addVertex(matrix, MIN_X, y, MIN_Z).setColor(r, g, b, alpha)
                .setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight).setNormal(0, 1, 0);
        vertexConsumer.addVertex(matrix, MIN_X, y, MAX_Z).setColor(r, g, b, alpha)
                .setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight).setNormal(0, 1, 0);
        vertexConsumer.addVertex(matrix, MAX_X, y, MAX_Z).setColor(r, g, b, alpha)
                .setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight).setNormal(0, 1, 0);
        vertexConsumer.addVertex(matrix, MAX_X, y, MIN_Z).setColor(r, g, b, alpha)
                .setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight).setNormal(0, 1, 0);

        poseStack.popPose();
    }
}