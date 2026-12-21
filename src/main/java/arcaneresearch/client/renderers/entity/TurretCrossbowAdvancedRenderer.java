package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.AREntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.debug.ArcaneLogger;
import arcaneresearch.debug.LogLevel;
import arcaneresearch.debug.ProfileCategory;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.common.entities.construct.EntityTurretCrossbowAdvanced;
import org.jetbrains.annotations.NotNull;

public class TurretCrossbowAdvancedRenderer extends EntityRenderer<EntityTurretCrossbowAdvanced, AREntityRenderState> {
    private static final ArcaneLogger LOGGER = ArcaneLogger.forCategory(ProfileCategory.RENDER);
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/crossbow_advanced.png");
    private static final Identifier MODEL =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "models/obj/crossbow_advanced.obj");
    public TurretCrossbowAdvancedRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }
    
    public @NotNull Identifier getTextureLocation(@NotNull EntityTurretCrossbowAdvanced entity) {
        return TEXTURE;
    }
    
        @Override
    public AREntityRenderState createRenderState() {
        return new AREntityRenderState();
    }

    @Override
    public void extractRenderState(EntityTurretCrossbowAdvanced entity, AREntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(AREntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityTurretCrossbowAdvanced) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(@NotNull EntityTurretCrossbowAdvanced turret, float entityYaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        TurretObjModel model = TurretObjModel.load(MODEL);
        if (model == null) {
            LOGGER.once("render.turret.advanced.model", LogLevel.DEBUG,
                    "Advanced turret {} model {} is unavailable", turret.getId(), MODEL);
            return;
        }
        turret.loadProgressForRender = turret.getLoadProgress(partialTicks);
        float loadProgress = turret.loadProgressForRender;
        float swing = turret.getShootSwingPhase(partialTicks);
        LOGGER.once("render.turret.advanced", LogLevel.DEBUG,
                "Rendering advanced turret {} (load={}, swing={}, groups={})",
                turret.getId(), loadProgress, swing, model.getGroupNames());
        VertexConsumer consumer = buffer.getBuffer(ArcaneRenderTypes.objSolid(TEXTURE));
        float r = 1.0f, g = 1.0f, b = 1.0f;
        if (turret.hurtTime > 0) {
            r = 1.0f;
            g = 0.5f;
            b = 0.5f;
        }
        poseStack.pushPose();
        poseStack.translate(0.0, 0.75, 0.0);
        poseStack.pushPose();
        if (turret.isPassenger() && turret.getVehicle() instanceof AbstractMinecart) {
            poseStack.scale(0.66f, 0.75f, 0.66f);
        }
        model.renderGroup(poseStack, consumer, "legs", packedLight, OverlayTexture.NO_OVERLAY, 1.0f, 1.0f, 1.0f, 1.0f);
        poseStack.popPose();
        if (turret.hurtTime > 0) {
            float jiggle = turret.hurtTime / 500.0f;
            poseStack.translate(turret.getRandom().nextGaussian() * jiggle,
                    turret.getRandom().nextGaussian() * jiggle,
                    turret.getRandom().nextGaussian() * jiggle);
        }
        float yawHead = Mth.lerp(partialTicks, turret.yHeadRotO, turret.yHeadRot);
        float pitch = Mth.lerp(partialTicks, turret.xRotO, turret.getXRot());
        poseStack.rotate(Axis.YP.rotationDegrees(-yawHead));
        poseStack.rotate(Axis.XP.rotationDegrees(pitch));
        model.renderGroup(poseStack, consumer, "mech", packedLight, OverlayTexture.NO_OVERLAY, r, g, b, 1.0f);
        model.renderGroup(poseStack, consumer, "box", packedLight, OverlayTexture.NO_OVERLAY, r, g, b, 1.0f);
        model.renderGroup(poseStack, consumer, "shield", packedLight, OverlayTexture.NO_OVERLAY, r, g, b, 1.0f);
        model.renderGroup(poseStack, consumer, "brain", packedLight, OverlayTexture.NO_OVERLAY, r, g, b, 1.0f);
        poseStack.pushPose();
        poseStack.translate(0.0, 0.0,
                Mth.sin(Mth.sqrt(loadProgress) * (float) Math.PI * 2.0f) / 12.0f);
        model.renderGroup(poseStack, consumer, "loader", packedLight, OverlayTexture.NO_OVERLAY, r, g, b, 1.0f);
        poseStack.popPose();
        float sp = 0.0f;
        if (swing > 0.0f) {
            sp = Mth.sin(Mth.sqrt(swing) * (float) Math.PI * 2.0f) * 20.0f;
        }
        poseStack.translate(0.0, 0.0, 0.375);
        poseStack.pushPose();
        poseStack.rotate(Axis.YP.rotationDegrees(sp));
        model.renderGroup(poseStack, consumer, "bow1", packedLight, OverlayTexture.NO_OVERLAY, r, g, b, 1.0f);
        poseStack.popPose();
        poseStack.pushPose();
        poseStack.rotate(Axis.YP.rotationDegrees(-sp));
        model.renderGroup(poseStack, consumer, "bow2", packedLight, OverlayTexture.NO_OVERLAY, r, g, b, 1.0f);
        poseStack.popPose();
        poseStack.popPose();
    }
    @Override
    protected boolean shouldShowName(@NotNull EntityTurretCrossbowAdvanced entity, double distanceToCameraSq) {
        return false;
    }
}
