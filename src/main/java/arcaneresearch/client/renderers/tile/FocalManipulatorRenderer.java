package arcaneresearch.client.renderers.tile;
import arcaneresearch.client.renderers.compat.ARItemRenderHelper;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.ARBlockEntityRenderState;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.ArcaneresearchApiHelper;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.common.tiles.crafting.TileFocalManipulator;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

public class FocalManipulatorRenderer implements BlockEntityRenderer<TileFocalManipulator, ARBlockEntityRenderState<TileFocalManipulator>> {
    private static final Identifier PARTICLE_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/base_particles.png");
    private static final RenderType PARTICLE_TYPE = RenderTypes.entityTranslucentEmissive(PARTICLE_TEXTURE);
    
    
    // Additive lightning rays that write colour only: the vanilla lightning type writes depth,
    // which makes overlapping rays clip each other and the floating item.
    private static final RenderType RAY_TYPE = ArcaneRenderTypes.orbTendrils();

    private static final Quaternionf ROT_YP_180 = Axis.YP.rotationDegrees(180.0f);
    private static final Quaternionf ROT_XN_90 = Axis.XN.rotationDegrees(90.0f);

    private static final int FULL_LIGHT = 0x00F000F0;

    private static final ThreadLocal<Random> RAY_RANDOM = ThreadLocal.withInitial(() -> new Random(0L));
    private static final Map<Aspect, ItemStack> CRYSTAL_CACHE = new ConcurrentHashMap<>();
    private static final Map<Item, GroundTransform> GROUND_TRANSFORMS = new ConcurrentHashMap<>();

    /** The GROUND display transform of an item model, as scale.y and translation.y. */
    private record GroundTransform(float scaleY, float translationY) {
        // item/generated in 26.4: translation [0, 2, 0], scale [0.5, 0.5, 0.5].
        private static final GroundTransform DEFAULT = new GroundTransform(0.5F, 2.0F / 16.0F);
    }

    private static GroundTransform groundTransform(ItemStack stack, Level level) {
        if (stack == null || stack.isEmpty()) {
            return GroundTransform.DEFAULT;
        }
        GroundTransform cached = GROUND_TRANSFORMS.get(stack.getItem());
        if (cached != null) {
            return cached;
        }
        try {
            ProbeState probe = new ProbeState();
            Minecraft.getInstance().getItemModelResolver().updateForTopItem(
                    probe, stack.copyWithCount(1), ItemDisplayContext.GROUND, level, null, 0);
            ItemTransform transform = probe.captured;
            if (transform == null) {
                return GroundTransform.DEFAULT;
            }
            GroundTransform result = new GroundTransform(transform.scale().y(), transform.translation().y());
            GROUND_TRANSFORMS.put(stack.getItem(), result);
            return result;
        } catch (Exception e) {
            return GroundTransform.DEFAULT;
        }
    }

    /** Captures the item transform the item model applies for a display context. */
    private static final class ProbeState extends ItemStackRenderState {
        private ItemTransform captured;

        @Override
        public LayerRenderState newLayer() {
            return new LayerRenderState() {
                @Override
                public void setItemTransform(ItemTransform transform) {
                    ProbeState.this.captured = transform;
                }
            };
        }
    }

    public FocalManipulatorRenderer(BlockEntityRendererProvider.Context context) {
    }

    
        @Override
    public ARBlockEntityRenderState<TileFocalManipulator> createRenderState() {
        return new ARBlockEntityRenderState<>();
    }

    @Override
    public void extractRenderState(TileFocalManipulator blockEntity, ARBlockEntityRenderState<TileFocalManipulator> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(ARBlockEntityRenderState<TileFocalManipulator> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render(state.blockEntity, state.partialTick, poseStack, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffer.endBatch();
    }
public void render(@NotNull TileFocalManipulator tile, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = tile.getLevel();
        if (level == null) return;
        Minecraft mc = Minecraft.getInstance();
        var dispatcher = mc.getEntityRenderDispatcher();
        Quaternionf cameraRot = dispatcher.camera.rotation();
        Entity camera = mc.getCameraEntity();
        float ticks = (camera != null ? camera.tickCount : 0) + partialTicks;

        ItemStack focusStack = tile.getItem(0);
        if (!focusStack.isEmpty()) {
            float hoverStart = Mth.sin(ticks / 14.0f) * 0.2f + 0.2f;
            float groundScaleY = groundTransform(focusStack, level).scaleY();
            float bob = Mth.sin(ticks / 10.0f + hoverStart) * 0.1f + 0.1f;
            poseStack.pushPose();
            try {
                poseStack.translate(0.5, 1.075, 0.5);
                poseStack.rotate(Axis.YP.rotationDegrees(ticks % 360.0f));
                poseStack.translate(0.0f, bob + 0.25f * groundScaleY, 0.0f);
                poseStack.rotate(Axis.YP.rotation(ticks / 20.0f + hoverStart));
                ARItemRenderHelper.submitItem(buffer, poseStack, focusStack, ItemDisplayContext.GROUND, packedLight, packedOverlay, level, 0);
            } finally {
                poseStack.popPose();
            }
        }

        if (tile.crystalsSync == null) return;
        Aspect[] aspects = tile.crystalsSync.getAspects();
        if (aspects == null || aspects.length == 0) return;
        int count = aspects.length;
        float angleStep = 360.0f / count;
        for (int a = 0; a < count; a++) {
            Aspect aspect = aspects[a];
            if (aspect == null) continue;
            int colorInt = aspect.getColor();
            float r = ((colorInt >> 16) & 0xFF) / 255.0f;
            float g = ((colorInt >> 8) & 0xFF) / 255.0f;
            float b = (colorInt & 0xFF) / 255.0f;
            float angle = (ticks % 720.0f / 2.0f) + angleStep * a;
            
            float lift = Mth.sin((ticks + a * 10) / 12.0f) * 0.1f + 0.1f;

            ItemStack crystalStack = CRYSTAL_CACHE.computeIfAbsent(aspect, ArcaneresearchApiHelper::makeCrystal);
            GroundTransform crystalGround = groundTransform(crystalStack, level);
            float crystalOffset = 0.25f * crystalGround.scaleY();
            float crystalCenterY = crystalOffset + crystalGround.translationY();

            poseStack.pushPose();
            try {
                poseStack.translate(0.5, 1.175 + 0.5f * crystalCenterY, 0.5);
                poseStack.rotate(Axis.YP.rotationDegrees(angle));
                poseStack.translate(0, lift, 0.4);
                poseStack.rotate(Axis.YP.rotationDegrees(-angle));
                renderGlowingOrb(poseStack, buffer, r, g, b, ticks, cameraRot);
            } finally {
                poseStack.popPose();
            }

            poseStack.pushPose();
            try {
                poseStack.translate(0.5, 1.175, 0.5);
                poseStack.rotate(Axis.YP.rotationDegrees(angle));
                poseStack.translate(0, lift, 0.4);
                poseStack.scale(0.5f, 0.5f, 0.5f);
                renderRay(poseStack, buffer, angle, a, crystalCenterY, r, g, b, ticks);
                renderRay(poseStack, buffer, angle, (a + 1) * 5, crystalCenterY, r, g, b, ticks);

                if (crystalStack != null && !crystalStack.isEmpty()) {
                    poseStack.translate(0.0f, crystalOffset, 0.0f);
                    poseStack.rotate(Axis.YP.rotation(ticks / 20.0f));
                    ARItemRenderHelper.submitItem(buffer, poseStack, crystalStack, ItemDisplayContext.GROUND, packedLight, packedOverlay, level, 0);
                }
            } finally {
                poseStack.popPose();
            }
        }
    }

    private static void renderGlowingOrb(PoseStack poseStack, MultiBufferSource buffer,
                                         float r, float g, float b, float ticks,
                                         Quaternionf cameraRot) {
        poseStack.pushPose();
        try {
            if (cameraRot != null) {
                poseStack.rotate(cameraRot);
            }
            poseStack.rotate(ROT_YP_180);
            VertexConsumer vertexConsumer = buffer.getBuffer(PARTICLE_TYPE);
            Matrix4f matrix = poseStack.last().pose();
            float half = (float) 0.175 / 2.0f;
            float frame = ((int) ticks) % 16;
            float u0 = frame / 64.0f;
            float u1 = (frame + 1) / 64.0f;
            float v0 = 5.0f / 64.0f;
            float v1 = 6.0f / 64.0f;
            vertexConsumer.addVertex(matrix, -half, -half, 0).setColor(r, g, b, (float) 0.66)
                    .setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0, 0, 1);
            vertexConsumer.addVertex(matrix, half, -half, 0).setColor(r, g, b, (float) 0.66)
                    .setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0, 0, 1);
            vertexConsumer.addVertex(matrix, half, half, 0).setColor(r, g, b, (float) 0.66)
                    .setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0, 0, 1);
            vertexConsumer.addVertex(matrix, -half, half, 0).setColor(r, g, b, (float) 0.66)
                    .setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0, 0, 1);
        } finally {
            poseStack.popPose();
        }
    }

    private static void renderRay(PoseStack poseStack, MultiBufferSource buffer,
                                  float angle, int num, float crystalCenterY,
                                  float r, float g, float b, float ticks) {
        poseStack.pushPose();
        try {
            float pan = Mth.sin((ticks + num * 10) / 15.0f) * 15.0f;
            float aperture = Mth.sin((ticks + num * 10) / 14.0f) * 2.0f;
            
            poseStack.translate(0, crystalCenterY, 0);
            poseStack.rotate(ROT_XN_90);
            poseStack.rotate(Axis.YP.rotationDegrees(angle));
            Random random = RAY_RANDOM.get();
            random.setSeed(187L + (long) num * num);
            poseStack.rotate(Axis.YP.rotationDegrees(random.nextFloat() * 360.0f));
            poseStack.rotate(Axis.XP.rotationDegrees(pan));
            VertexConsumer vertexConsumer = buffer.getBuffer(RAY_TYPE);
            Matrix4f matrix = poseStack.last().pose();
            float fa = random.nextFloat() * 20.0f + 10.0f;
            float f4 = random.nextFloat() * 4.0f + 6.0f + aperture;
            float scale = Math.min(ticks, 10.0f) / 10.0f;
            fa /= 30.0f / scale;
            f4 /= 30.0f / scale;
            float ax = -0.8f * f4;
            float az = -0.5f * f4;
            float bx = 0.8f * f4;
            float cx = 0.0f;
            float cz = 1.0f * f4;
            
            vertexConsumer.addVertex(matrix, 0, 0, 0).setColor(r, g, b, 0.66f);
            vertexConsumer.addVertex(matrix, ax, fa, az).setColor(r, g, b, 0.0f);
            vertexConsumer.addVertex(matrix, bx, fa, az).setColor(r, g, b, 0.0f);
            vertexConsumer.addVertex(matrix, 0, 0, 0).setColor(r, g, b, 0.66f);
            vertexConsumer.addVertex(matrix, bx, fa, az).setColor(r, g, b, 0.0f);
            vertexConsumer.addVertex(matrix, cx, fa, cz).setColor(r, g, b, 0.0f);
            vertexConsumer.addVertex(matrix, 0, 0, 0).setColor(r, g, b, 0.66f);
            vertexConsumer.addVertex(matrix, cx, fa, cz).setColor(r, g, b, 0.0f);
            vertexConsumer.addVertex(matrix, ax, fa, az).setColor(r, g, b, 0.0f);
        } finally {
            poseStack.popPose();
        }
    }
}