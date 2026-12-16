package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.AREntityRenderState;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.TheEndPortalRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL11;
import arcaneresearch.common.entities.EntityFluxRift;
import arcaneresearch.common.lib.utils.EntityUtils;
import arcaneresearch.lib.CoreGLE;
import arcaneresearch.lib.GLEEmitter;
import java.util.List;
public class FluxRiftRenderer extends EntityRenderer<EntityFluxRift, AREntityRenderState> {
    private static final Identifier RIFT_TEXTURE =
            Identifier.parse("textures/entity/end_portal.png");
    private static final RenderType RIFT_HALO = makeRiftType("tc_rift_halo", true, false, false);
    private static final RenderType RIFT_HALO_NOFOG = makeRiftType("tc_rift_halo_nodepth", true, true, false);
    private static final RenderType RIFT_CORE = makeRiftType("tc_rift_core", false, false, true);
    private static final RenderType RIFT_CORE_NOFOG = makeRiftType("tc_rift_core_nodepth", false, true, false);
    private final CoreGLE gle = new CoreGLE();
    public FluxRiftRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
        this.shadowStrength = 0.0F;
    }
    private static RenderType makeRiftType(String name, boolean additive, boolean noDepthTest,
                                           boolean writeDepth) {
        return RenderTypes.endPortal();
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
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityFluxRift) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(EntityFluxRift entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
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
        double[][] pp = new double[n][3];
        float[][] colours = new float[n][4];
        double[] radii = new double[n];
        for (int q = 0; q <= 3; q++) {
            float widthScale = (q < 3) ? (1.25f + 0.5f * q) : 1.0f;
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
            VertexConsumer builder = buffer.getBuffer(type);
            gle.set_POLYCYL_TESS(6);
            gle.gleSetJoinStyle(1026);
            gle.setEmitter(new GLEEmitter(poseStack, builder, 0xF000F0, true));
            gle.glePolyCone(n, pp, colours, radii, 1.0F, 0.0F);
        }
        poseStack.popPose();
    }
}
