package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.AREntityRenderState;
import arcaneresearch.compat.RenderOrder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import arcaneresearch.common.entities.EntityFluxRift;
import arcaneresearch.common.lib.utils.EntityUtils;
import arcaneresearch.lib.CoreGLE;
import arcaneresearch.lib.GLEEmitter;
import arcaneresearch.client.renderers.RiftGeometry;
import java.util.List;
public class FluxRiftRenderer extends EntityRenderer<EntityFluxRift, AREntityRenderState> {
    private static final Identifier RIFT_TEXTURE =
            Identifier.parse("textures/entity/end_portal/end_portal.png");
    private static final RenderType RIFT_HALO = arcaneresearch.client.renderers.RiftRenderTypes.halo();
    private static final RenderType RIFT_HALO_NOFOG = arcaneresearch.client.renderers.RiftRenderTypes.haloNoDepth();
    private static final RenderType RIFT_CORE = arcaneresearch.client.renderers.RiftRenderTypes.core();
    private static final RenderType RIFT_CORE_NOFOG = arcaneresearch.client.renderers.RiftRenderTypes.coreNoDepth();
    private final CoreGLE gle = new CoreGLE();
    public FluxRiftRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
        this.shadowStrength = 0.0F;
    }
    
    public Identifier getTextureLocation(EntityFluxRift entity) {
        return RIFT_TEXTURE;
    }
    
        @Override
    public AREntityRenderState createRenderState() {
        return new AREntityRenderState();
    }

    @Override
    public void extractRenderState(EntityFluxRift entity, AREntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(AREntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        this.render((EntityFluxRift) state.entity, state.entity.getYRot(), state.partialTick, poseStack, submitNodeCollector, state.lightCoords);
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(EntityFluxRift entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, SubmitNodeCollector collector, int packedLight) {
        List<Vec3> points = entity.getPoints();
        List<Float> widths = entity.getPointWidths();
        if (points == null || points.size() <= 2 || widths == null || widths.size() <= 2) {
            return;
        }
        poseStack.pushPose();
        float stability = entity.getRiftStability();
        float stab = Math.clamp(1.0F - stability / 50.0F, 0.0F, 1.5F);
        float time = entity.tickCount + partialTicks;
        boolean goggles = Minecraft.getInstance().player != null
                && EntityUtils.hasGoggles(Minecraft.getInstance().player);
        int n = points.size();
        int haloOrder = -1;
        int coreOrder = -1;
        for (int q = 0; q <= 3; q++) {
            float widthScale = (q < 3) ? (1.25f + 0.5f * q) : 1.0f;
            double[][] pp = new double[n][3];
            float[][] colours = new float[n][4];
            double[] radii = new double[n];
            for (int a = 0; a < n; a++) {
                float var = time;
                if (a > n / 2) {
                    var -= a * 10.0f;
                } else if (a < n / 2) {
                    var += a * 10.0f;
                }
                Vec3 p = points.get(a);
                pp[a][0] = p.x + Math.sin(var / 50.0f) * 0.1 * stab;
                pp[a][1] = p.y + Math.sin(var / 60.0f) * 0.1 * stab;
                pp[a][2] = p.z + Math.sin(var / 70.0f) * 0.1 * stab;
                colours[a][0] = 1.0f;
                colours[a][1] = 1.0f;
                colours[a][2] = 1.0f;
                colours[a][3] = 1.0f;
                double w = 1.0 - Math.sin(var / 8.0f) * 0.1 * stab;
                radii[a] = widths.get(a) * w * widthScale;
            }
            RenderType type = (q < 3)
                    ? (goggles ? RIFT_HALO_NOFOG : RIFT_HALO)
                    : (goggles ? RIFT_CORE_NOFOG : RIFT_CORE);
            // 1.20.1 drew the three additive halo layers before the core. In
            // 26.4 custom geometry is batched per render type into a hash map,
            // so source order is lost; the shared allocator hands out increasing
            // submit orders (Int2ObjectAVLTreeMap executes them ascending) to
            // keep the core composited over the halo exactly as before.
            // RiftGeometry.allocateOrder adds a lower bound so the core can
            // never share the halo's bucket when a band is saturated.
            int order;
            if (q < 3) {
                if (haloOrder < 0) {
                    haloOrder = RiftGeometry.allocateOrder(collector, RenderOrder.WORLD);
                }
                order = haloOrder;
            } else {
                if (coreOrder < 0) {
                    coreOrder = RiftGeometry.allocateOrder(collector, haloOrder + 1);
                }
                order = coreOrder;
            }
            collector.order(order).submitCustomGeometry(poseStack, type, (pose, builder) ->
                    drawLayer(pose, builder, pp, colours, radii));
        }
        poseStack.popPose();
    }

    private void drawLayer(PoseStack.Pose pose, VertexConsumer builder,
                           double[][] pp, float[][] colours, double[] radii) {
        PoseStack frozen = new PoseStack();
        frozen.last().pose().set(pose.pose());
        frozen.last().normal().set(pose.normal());
        gle.set_POLYCYL_TESS(6);
        gle.gleSetJoinStyle(1026);
        gle.setEmitter(new GLEEmitter(frozen, builder, 0xF000F0, true));
        gle.glePolyCone(radii.length, pp, colours, radii, 1.0F, 0.0F);
    }
}
