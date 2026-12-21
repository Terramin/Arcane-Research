package arcaneresearch.client.renderers.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.client.renderers.entity.TurretObjModel;

/** Shared OBJ drawing for the two rift mover devices and their items. */
@OnlyIn(Dist.CLIENT)
public final class RiftMoverModels {
    public enum Kind {
        INPUT,
        OUTPUT
    }

    private static final ResourceLocation INPUT_MODEL = rl("models/block/rift_mover_input.obj");
    private static final ResourceLocation OUTPUT_MODEL = rl("models/block/rift_mover_output.obj");
    private static final ResourceLocation CONNECTOR_MODEL = rl("models/block/rift_mover_connector.obj");
    private static final ResourceLocation INPUT_TEXTURE = rl("textures/block/rift_mover_input.png");
    private static final ResourceLocation OUTPUT_TEXTURE = rl("textures/block/rift_mover_output.png");
    private static final ResourceLocation CONNECTOR_TEXTURE = rl("textures/block/rift_mover_connector.png");

    private RiftMoverModels() {
    }

    private static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    private static ResourceLocation model(Kind kind) {
        return kind == Kind.INPUT ? INPUT_MODEL : OUTPUT_MODEL;
    }

    private static ResourceLocation texture(Kind kind) {
        return kind == Kind.INPUT ? INPUT_TEXTURE : OUTPUT_TEXTURE;
    }

    public static void render(PoseStack poseStack, MultiBufferSource buffer, Kind kind,
                              boolean connector, int packedLight, int packedOverlay) {
        TurretObjModel model = TurretObjModel.load(model(kind));
        if (model != null) {
            VertexConsumer consumer = buffer.getBuffer(ArcaneRenderTypes.objSolid(texture(kind)));
            for (String group : model.getGroupNames()) {
                model.renderGroup(poseStack, consumer, group, packedLight, packedOverlay,
                        1.0f, 1.0f, 1.0f, 1.0f);
            }
        }
        if (connector) {
            TurretObjModel link = TurretObjModel.load(CONNECTOR_MODEL);
            if (link != null) {
                VertexConsumer consumer = buffer.getBuffer(ArcaneRenderTypes.objSolid(CONNECTOR_TEXTURE));
                for (String group : link.getGroupNames()) {
                    link.renderGroup(poseStack, consumer, group, packedLight, packedOverlay,
                            1.0f, 1.0f, 1.0f, 1.0f);
                }
            }
        }
    }
}
