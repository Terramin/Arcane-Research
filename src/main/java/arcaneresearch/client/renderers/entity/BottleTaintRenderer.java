package arcaneresearch.client.renderers.entity;
import arcaneresearch.client.renderers.compat.ARItemRenderHelper;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.AREntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.common.entities.projectile.EntityBottleTaint;
import arcaneresearch.init.ModItems;
public class BottleTaintRenderer extends EntityRenderer<EntityBottleTaint, AREntityRenderState> {
    private volatile ItemStack cachedItem;
    public BottleTaintRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.15F;
        this.shadowStrength = 0.75F;
    }
    private ItemStack getItemStack() {
        if (cachedItem == null) {
            cachedItem = new ItemStack(ModItems.BOTTLE_TAINT.get());
        }
        return cachedItem;
    }
    
    public Identifier getTextureLocation(EntityBottleTaint entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
    
        @Override
    public AREntityRenderState createRenderState() {
        return new AREntityRenderState();
    }

    @Override
    public void extractRenderState(EntityBottleTaint entity, AREntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(AREntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityBottleTaint) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(EntityBottleTaint entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float yaw = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot());
        poseStack.rotate(Axis.YP.rotationDegrees(-90.0F - yaw));
        float spin = (entity.tickCount + partialTicks) * 20.0F;
        poseStack.rotate(Axis.ZP.rotationDegrees(spin));
        poseStack.scale(0.5F, 0.5F, 0.5F);
        ARItemRenderHelper.submitItem(
                buffer,
                poseStack,
                getItemStack(),
                ItemDisplayContext.GROUND,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                entity.level(),
                entity.getId()
        );
        poseStack.popPose();
    }
}
