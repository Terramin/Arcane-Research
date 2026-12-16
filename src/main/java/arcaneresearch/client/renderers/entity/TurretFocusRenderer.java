package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.AREntityRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.entities.construct.EntityTurretFocus;
import org.jetbrains.annotations.NotNull;

public class TurretFocusRenderer extends EntityRenderer<EntityTurretFocus, AREntityRenderState> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/focus_turret.png");

    public TurretFocusRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
    }

    
    public @NotNull Identifier getTextureLocation(@NotNull EntityTurretFocus entity) {
        return TEXTURE;
    }

    
        @Override
    public AREntityRenderState createRenderState() {
        return new AREntityRenderState();
    }

    @Override
    public void extractRenderState(EntityTurretFocus entity, AREntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(AREntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityTurretFocus) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(@NotNull EntityTurretFocus turret, float entityYaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        TurretFocusRender.render(turret, partialTicks, poseStack, buffer, packedLight, TEXTURE);
    }

    @Override
    protected boolean shouldShowName(@NotNull EntityTurretFocus entity, double distanceToCameraSq) {
        return false;
    }
}
