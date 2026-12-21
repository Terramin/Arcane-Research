package arcaneresearch.client.renderers.entity;
import arcaneresearch.client.renderers.compat.ARItemRenderHelper;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.AREntityRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.entities.EntitySpecialItem;

import java.util.Random;

public class SpecialItemRenderer extends EntityRenderer<ItemEntity, AREntityRenderState> {
    private static final Identifier BLANK =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/blank.png");
    private final Random random = new Random(245L);

    public SpecialItemRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.15F;
        this.shadowStrength = 0.75F;
    }

    
    public Identifier getTextureLocation(ItemEntity entity) {
        return BLANK;
    }

    
        @Override
    public AREntityRenderState createRenderState() {
        return new AREntityRenderState();
    }

    @Override
    public void extractRenderState(ItemEntity entity, AREntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(AREntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((ItemEntity) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(ItemEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float bobOffs = entity instanceof EntitySpecialItem special ? special.bobOffs : 0.0F;
        float bob = Mth.sin((entity.getAge() + partialTicks) / 10.0F + bobOffs) * 0.1F + 0.1F;

        
        poseStack.pushPose();
        poseStack.translate(0.0D, bob + 0.15F, 0.0D);
        renderGlowingTendrils(entity, partialTicks, poseStack, buffer);
        poseStack.popPose();

        
        ItemStack itemStack = entity.getItem();
        if (!itemStack.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.0D, bob, 0.0D);
            poseStack.rotate(Axis.YP.rotation(ItemEntity.getSpin(entity.getAge() + partialTicks, bobOffs)));
            ARItemRenderHelper.submitItem(buffer, poseStack, itemStack, ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY, entity.level(), entity.getId());
            poseStack.popPose();
        }
    }

    private void renderGlowingTendrils(ItemEntity entity, float partialTicks,
                                       PoseStack poseStack, MultiBufferSource buffer) {
        random.setSeed(245L);
        int count = Minecraft.getInstance().options.graphicsPreset().get() == net.minecraft.client.GraphicsPreset.FAST ? 5 : 10;
        float age = entity.getAge() / 500.0F;
        VertexConsumer vertexConsumer =
                buffer.getBuffer(arcaneresearch.client.renderers.ArcaneRenderTypes.orbTendrils());
        for (int i = 0; i < count; i++) {
            poseStack.pushPose();
            poseStack.rotate(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.rotate(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.rotate(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.rotate(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.rotate(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.rotate(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F + age * 360.0F));
            float scale = Math.min(entity.getAge(), 10) / 10.0F;
            float length = (random.nextFloat() * 20.0F + 5.0F) / 30.0F * scale;
            float width = (random.nextFloat() * 2.0F + 1.0F) / 30.0F * scale;
            Matrix4f matrix = poseStack.last().pose();
            
            
            float ax = (float) (-0.866 * width);
            float bx = (float) (0.866 * width);
            float az = (float) (-0.5 * width);
            vertexConsumer.addVertex(matrix, 0.0F, 0.0F, 0.0F).setColor(255, 255, 255, 255);
            vertexConsumer.addVertex(matrix, ax, length, az).setColor(255, 0, 255, 0);
            vertexConsumer.addVertex(matrix, bx, length, az).setColor(255, 0, 255, 0);
            vertexConsumer.addVertex(matrix, 0.0F, 0.0F, 0.0F).setColor(255, 255, 255, 255);
            vertexConsumer.addVertex(matrix, bx, length, az).setColor(255, 0, 255, 0);
            vertexConsumer.addVertex(matrix, 0.0F, length, width).setColor(255, 0, 255, 0);
            vertexConsumer.addVertex(matrix, 0.0F, 0.0F, 0.0F).setColor(255, 255, 255, 255);
            vertexConsumer.addVertex(matrix, 0.0F, length, width).setColor(255, 0, 255, 0);
            vertexConsumer.addVertex(matrix, ax, length, az).setColor(255, 0, 255, 0);
            poseStack.popPose();
        }
    }
}
