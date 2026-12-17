package arcaneresearch.client.renderers.item;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.Arcaneresearch;
public class HungryChestItemRenderer implements net.minecraft.client.renderer.special.SpecialModelRenderer<ItemSpecialArg> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/block/chesthungry.png");
    private ModelPart lid;
    private ModelPart bottom;
    private ModelPart lock;
    public HungryChestItemRenderer() {
    }
    private void ensureModel() {
        if (lid != null) {
            return;
        }
        ModelPart modelPart = Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.CHEST);
        this.bottom = modelPart.getChild("bottom");
        this.lid = modelPart.getChild("lid");
        this.lock = modelPart.getChild("lock");
    }
    @Override
    public void submit(@org.jetbrains.annotations.Nullable ItemSpecialArg argument, PoseStack poseStack,
                       net.minecraft.client.renderer.SubmitNodeCollector submitNodeCollector,
                       int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        ItemStack stack = argument == null ? ItemStack.EMPTY : argument.stack();
        ItemDisplayContext context = argument == null ? ItemDisplayContext.NONE : argument.context();
        this.renderByItem(stack, context, poseStack, buffer,
                lightCoords, overlayCoords);
        buffer.endBatch();
    }

    @Override
    public void getExtents(java.util.function.Consumer<org.joml.Vector3fc> output) {
    }

    @Override
    public ItemSpecialArg extractArgument(ItemStack stack) {
        return new ItemSpecialArg(stack, ItemDisplayContext.NONE);
    }
public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        ensureModel();
        poseStack.pushPose();
        lid.xRot = 0.0f;
        lock.xRot = 0.0f;
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderTypes.entityCutout(TEXTURE));
        lid.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        lock.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        bottom.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
