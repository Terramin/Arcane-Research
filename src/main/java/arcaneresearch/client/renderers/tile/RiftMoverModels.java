package arcaneresearch.client.renderers.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.resources.Identifier;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.client.renderers.entity.TurretObjModel;

 
public final class RiftMoverModels {
    public enum Kind {
        INPUT,
        OUTPUT
    }

    private static final Identifier INPUT_MODEL = rl("models/block/rift_mover_input.obj");
    private static final Identifier OUTPUT_MODEL = rl("models/block/rift_mover_output.obj");
    private static final Identifier CONNECTOR_MODEL = rl("models/block/rift_mover_connector.obj");
    private static final Identifier INPUT_TEXTURE = rl("textures/block/rift_mover_input.png");
    private static final Identifier OUTPUT_TEXTURE = rl("textures/block/rift_mover_output.png");
    private static final Identifier CONNECTOR_TEXTURE = rl("textures/block/rift_mover_connector.png");

    private RiftMoverModels() {
    }

    private static Identifier rl(String path) {
        return Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    private static Identifier model(Kind kind) {
        return kind == Kind.INPUT ? INPUT_MODEL : OUTPUT_MODEL;
    }

    private static Identifier texture(Kind kind) {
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
