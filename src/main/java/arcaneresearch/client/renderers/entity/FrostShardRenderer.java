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
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.common.entities.projectile.EntityFrostShard;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class FrostShardRenderer extends EntityRenderer<EntityFrostShard, AREntityRenderState> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/frostshard.png");
    private static final Identifier MODEL =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "models/obj/orb.obj");

    public FrostShardRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    
    public @NotNull Identifier getTextureLocation(@NotNull EntityFrostShard entity) {
        return TEXTURE;
    }

    
        @Override
    public AREntityRenderState createRenderState() {
        return new AREntityRenderState();
    }

    @Override
    public void extractRenderState(EntityFrostShard entity, AREntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(AREntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityFrostShard) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(@NotNull EntityFrostShard shard, float entityYaw, float partialTicks,
                       @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        TurretObjModel model = TurretObjModel.load(MODEL);
        if (model == null) {
            return;
        }
        VertexConsumer consumer = buffer.getBuffer(ArcaneRenderTypes.objTranslucent(TEXTURE));
        Random rnd = new Random(shard.getId());
        poseStack.pushPose();
        poseStack.rotate(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, shard.yRotO, shard.getYRot())));
        poseStack.rotate(Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, shard.xRotO, shard.getXRot())));
        float base = shard.getDamage() * 0.1F;
        poseStack.scale(base + rnd.nextFloat() * 0.1F,
                base + rnd.nextFloat() * 0.1F,
                base + rnd.nextFloat() * 0.1F);
        model.renderGroup(poseStack, consumer, "orb", packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }
}
