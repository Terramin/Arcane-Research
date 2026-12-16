package arcaneresearch.client.renderers.tile;
import arcaneresearch.client.renderers.compat.ARItemRenderHelper;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import arcaneresearch.common.tiles.aura.EldritchAltarTile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import arcaneresearch.init.ModItems;

public class EldritchAltarRenderer implements BlockEntityRenderer<EldritchAltarTile, ARBlockEntityRenderState<EldritchAltarTile>> {
    private static final Identifier CAP_ALTAR =
            Identifier.fromNamespaceAndPath("arcaneresearch", "textures/block/obelisk_cap_altar.png");
    private static final Identifier CAP_OUTER =
            Identifier.fromNamespaceAndPath("arcaneresearch", "textures/models/obelisk_cap_2.png");

    private static final Quaternionf ROT_YP_90 = Axis.YP.rotationDegrees(90.0F);
    private static final Quaternionf ROT_XP_NEG_18 = Axis.XP.rotationDegrees(-18.0F);
    private static final Quaternionf[] EYE_ROTATIONS = new Quaternionf[4];

    static {
        EYE_ROTATIONS[0] = new Quaternionf();
        EYE_ROTATIONS[1] = Axis.YP.rotationDegrees(90.0F);
        EYE_ROTATIONS[2] = Axis.YP.rotationDegrees(180.0F);
        EYE_ROTATIONS[3] = Axis.YP.rotationDegrees(270.0F);
    }

    public EldritchAltarRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<EldritchAltarTile> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(EldritchAltarTile blockEntity, ARBlockEntityRenderState<EldritchAltarTile> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<EldritchAltarTile> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(@NotNull EldritchAltarTile tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = tile.getLevel();

        Identifier capTexture = CAP_ALTAR;
        if (level != null) {
            try {
                Identifier dimLoc = level.dimension().identifier();
                if (dimLoc.getPath().contains("outer")) {
                    capTexture = CAP_OUTER;
                }
            } catch (Exception ignored) {
            }
        }
        ObeliskCapModels.renderCap(poseStack, buffer, capTexture, packedLight, packedOverlay);

        if (level == null) return;

        int eyes;
        try {
            eyes = tile.getEyes();
        } catch (Exception ignored) {
            return;
        }
        if (eyes <= 0) return;

        if (ModItems.ELDRITCH_EYE == null) return;
        Item eyeItem;
        try {
            eyeItem = ModItems.ELDRITCH_EYE.get();
        } catch (Exception ignored) {
            return;
        }
        ItemStack eye = new ItemStack(eyeItem);
        if (eye.isEmpty()) return;

        Minecraft mc = Minecraft.getInstance();

        int count = Math.min(eyes, 4);
        for (int a = 0; a < count; a++) {
            poseStack.pushPose();
            try {
                poseStack.translate(0.5D, 0.0D, 0.5D);
                Quaternionf rot = EYE_ROTATIONS[a];
                if (a != 0) {
                    poseStack.rotate(rot);
                }
                poseStack.translate(0.46D, 0.2D, 0.0D);
                poseStack.rotate(ROT_YP_90);
                poseStack.rotate(ROT_XP_NEG_18);
                poseStack.scale(0.5F, 0.5F, 0.5F);
                ARItemRenderHelper.submitItem(buffer, poseStack, eye, ItemDisplayContext.FIXED, packedLight, packedOverlay, level, 0);
            } catch (Throwable ignored) {
            } finally {
                poseStack.popPose();
            }
        }
    }
}