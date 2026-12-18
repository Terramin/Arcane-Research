package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.items.IGoggles;
import arcaneresearch.client.lib.obj.MeshLoader;
import arcaneresearch.client.lib.obj.MeshModel;
import arcaneresearch.client.lib.obj.MeshPart;
import arcaneresearch.client.models.armor.GogglesHeadModel;
import arcaneresearch.common.items.armor.ItemFortressArmor;
import arcaneresearch.common.lib.compat.CuriosCompat;

import java.util.List;

public class GogglesCurioLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier GOGGLES_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/entity/armor/googles_obj.png");
    private static final Identifier GOGGLES_OBJ =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "models/obj/googles_head.obj");
    private static final String HEAD_BOX_GROUP = "goggles_head_cube";
    private static final float OBJ_SCALE_Y = 0.85F;
    private static final float OBJ_SCALE_XZ = 0.85F;
    private static final float OBJ_SHIFT_DOWN_PX = 1.0F;

    private static final float EXTRA_Z_OFFSET = 0.001F;

    private static RenderType renderType(Identifier tex) {
        return RenderTypes.entityCutout(tex);
    }

    private static volatile MeshModel cachedMesh;
    private final GogglesHeadModel fallbackModel;

    public GogglesCurioLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
        this.fallbackModel = new GogglesHeadModel(Minecraft.getInstance().getEntityModels()
                .bakeLayer(GogglesHeadModel.LAYER_LOCATION));
        String forgeVersion = net.neoforged.fml.ModList.get()
                .getModContainerById("forge")
                .map(c -> c.getModInfo().getVersion().toString())
                .orElse("unknown");
        if (!isForgeAtLeast(forgeVersion, 47, 1, 38)) {
            Arcaneresearch.LOGGER.warn(
                    "Forge {} is below 47.1.38 — 45°-normal flickering fix is missing. Update Forge to reduce goggles shimmering.",
                    forgeVersion);
        }
    }

    private static boolean isForgeAtLeast(String version, int major, int minor, int patch) {
        try {
            String[] parts = version.split("[.-]");
            int ma = Integer.parseInt(parts[0]);
            int mi = Integer.parseInt(parts[1]);
            int pa = Integer.parseInt(parts[2]);
            return ma > major || (ma == major && mi > minor) || (ma == major && mi == minor && pa >= patch);
        } catch (Exception e) {
            return true;
        }
    }

    private static MeshModel mesh() {
        MeshModel mesh = cachedMesh;
        if (mesh == null) {
            synchronized (GogglesCurioLayer.class) {
                mesh = cachedMesh;
                if (mesh == null) {
                    try {
                        mesh = new MeshLoader().loadFromResource(GOGGLES_OBJ);
                    } catch (Exception e) {
                        Arcaneresearch.LOGGER.error("Failed to load goggles OBJ model {}", GOGGLES_OBJ, e);
                        mesh = null;
                    }
                    cachedMesh = mesh;
                }
            }
        }
        return mesh;
    }

        @Override
    public void submit(PoseStack poseStack, net.minecraft.client.renderer.SubmitNodeCollector submitNodeCollector, int packedLight,
                       AvatarRenderState state, float yRot, float xRot) {
        Player player = Minecraft.getInstance().player;
        if (Minecraft.getInstance().level != null
                && Minecraft.getInstance().level.getEntity(state.id) instanceof Player rendered) {
            player = rendered;
        }
        if (player == null) {
            return;
        }
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.renderLayer(poseStack, buffer, packedLight, player,
                state.walkAnimationPos, state.walkAnimationSpeed, 0.0F, state.ageInTicks, yRot, xRot);
        buffer.endBatch();
    }
public void renderLayer(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, Player player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (player.isInvisible()) {
            return;
        }
        ItemStack helm = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!helm.isEmpty() && helm.getItem() instanceof ItemFortressArmor && ItemFortressArmor.hasGoggles(helm)) {
            return;
        }
        boolean helmetGoggles = !helm.isEmpty() && helm.getItem() instanceof IGoggles
                && !(helm.getItem() instanceof ItemFortressArmor);
        List<ItemStack> headCurios = CuriosCompat.findHeadSlotItems(player,
                s -> !s.isEmpty() && s.getItem() instanceof IGoggles);
        if (headCurios.isEmpty() && !helmetGoggles) {
            return;
        }

        VertexConsumer consumer = buffer.getBuffer(renderType(GOGGLES_TEXTURE));
        MeshModel mesh = mesh();
        if (mesh == null || mesh.positions == null || mesh.texCoords == null) {
            this.fallbackModel.copyHeadPose(getParentModel().head);
            this.fallbackModel.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                    1.0F, 1.0F, 1.0F, 1.0F);
            return;
        }

        poseStack.pushPose();
        try {
            getParentModel().head.translateAndRotate(poseStack);
            poseStack.translate(0.0F, 0.0F, -EXTRA_Z_OFFSET);
            poseStack.scale(OBJ_SCALE_XZ, -OBJ_SCALE_Y, OBJ_SCALE_XZ);
            poseStack.translate(0.0F, -OBJ_SHIFT_DOWN_PX / 16.0F / OBJ_SCALE_Y, 0.0F);

            Matrix4f pose = poseStack.last().pose();
            PoseStack.Pose normal = poseStack.last();
            for (MeshPart part : mesh.parts) {
                if (HEAD_BOX_GROUP.equals(part.name)) {
                    continue;
                }
                List<int[]> indices = part.indices;
                for (int i = 0; i + 3 < indices.size(); i += 4) {
                    emitVertex(consumer, pose, normal, mesh, indices.get(i + 3), packedLight);
                    emitVertex(consumer, pose, normal, mesh, indices.get(i + 2), packedLight);
                    emitVertex(consumer, pose, normal, mesh, indices.get(i + 1), packedLight);
                    emitVertex(consumer, pose, normal, mesh, indices.get(i), packedLight);
                }
            }
        } finally {
            poseStack.popPose();
        }
    }

    private static void emitVertex(VertexConsumer consumer, Matrix4f pose, PoseStack.Pose normal,
                                   MeshModel mesh, int[] idx, int packedLight) {
        Vector3f position = mesh.positions.get(idx[0]);
        float u = 0.0F, v = 0.0F;
        if (mesh.texCoords != null && idx.length >= 2) {
            Vector2f tex = mesh.texCoords.get(idx[1]);
            u = tex.x;
            v = 1.0F - tex.y;
        }
        consumer.addVertex(pose, position.x, position.y, position.z)
                .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight);

        Vector3f source;
        if (mesh.normals != null && idx.length >= 3) {
            source = mesh.normals.get(idx[2]);
        } else {
            source = new Vector3f(0.0F, 1.0F, 0.0F);
        }
        Vector3f n = transformedNormal(source, normal.normal());

        consumer.setNormal(n.x, n.y, n.z);
    }

    static Vector3f transformedNormal(Vector3f source, Matrix3f poseNormal) {
        return new Vector3f(source).mul(poseNormal).normalize();
    }

    @EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
    public static class Setup {
        @SuppressWarnings({"rawtypes", "unchecked"})
        @SubscribeEvent
        public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
            for (net.minecraft.world.entity.player.PlayerModelType skin : event.getSkins()) {
                net.minecraft.client.renderer.entity.LivingEntityRenderer renderer = event.getPlayerRenderer(skin);
                if (renderer != null) {
                    renderer.addLayer(new GogglesCurioLayer(renderer));
                }
            }
        }
    }
}