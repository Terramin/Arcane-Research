package arcaneresearch.client.renderers.entity;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import arcaneresearch.client.renderers.compat.AREntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import arcaneresearch.client.renderers.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import arcaneresearch.client.renderers.ArcaneRenderTypes;
import arcaneresearch.common.entities.projectile.EntityRiftBlast;
import java.util.*;
public class RiftBlastRenderer extends EntityRenderer<EntityRiftBlast, AREntityRenderState> {
    private static final Identifier TEXTURE =
            Identifier.parse("textures/entity/end_portal/end_portal.png");
    private final arcaneresearch.lib.CoreGLE gle =
            new arcaneresearch.lib.CoreGLE();
    public RiftBlastRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }
    
    public Identifier getTextureLocation(EntityRiftBlast entity) {
        return TEXTURE;
    }
    
        @Override
    public AREntityRenderState createRenderState() {
        return new AREntityRenderState();
    }

    @Override
    public void extractRenderState(EntityRiftBlast entity, AREntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.partialTick = partialTicks;
    }

    @Override
    public void submit(AREntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        MultiBufferSource.BufferSource buffer = new MultiBufferSource.BufferSource(poseStack, submitNodeCollector);
        this.render((EntityRiftBlast) state.entity, state.entity.getYRot(), state.partialTick, poseStack, buffer, state.lightCoords);
        buffer.endBatch();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
public void render(EntityRiftBlast entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        List<Vec3> trail = entity.getTrail();
        if (trail.size() > 2) {
            Vec3 current = new Vec3(
                    Mth.lerp(partialTicks, entity.xo, entity.getX()),
                    Mth.lerp(partialTicks, entity.yo, entity.getY()),
                    Mth.lerp(partialTicks, entity.zo, entity.getZ()));
            renderBeam(entity, current, new ArrayList<>(trail), poseStack, buffer);
        }
    }
    private void renderBeam(EntityRiftBlast entity, Vec3 current, List<Vec3> trail,
                            PoseStack poseStack, MultiBufferSource buffer) {
        int size = trail.size();
        float vv = (float) (Math.PI / (size - 1));
        double[][] pp = new double[size][3];
        float[][] colours = new float[size][4];
        double[] radii = new double[size];
        for (int c = 0; c < size; c++) {
            Vec3 v = trail.get(c);
            float variance = 1.0F + Mth.sin((c + entity.tickCount) / 3.0F) * 0.2F;
            float xx = Mth.sin((c + entity.tickCount) / 6.0F) * 0.01F;
            float yy = Mth.sin((c + entity.tickCount) / 7.0F) * 0.01F;
            float zz = Mth.sin((c + entity.tickCount) / 8.0F) * 0.01F;
            pp[c][0] = v.x + xx - current.x;
            pp[c][1] = v.y + yy - current.y;
            pp[c][2] = v.z + zz - current.z;
            radii[c] = 0.1 * variance * Mth.sin(c * vv);
            colours[c][0] = 1.0F;
            colours[c][1] = 0.0F;
            colours[c][2] = 0.0F;
            colours[c][3] = 1.0F;
        }
        poseStack.pushPose();
        double[] scaled = new double[size];
        for (int q = 0; q <= 1; q++) {
            float m = 1.5F - q;
            for (int c = 0; c < size; c++) {
                scaled[c] = radii[c] * m;
            }
            VertexConsumer builder = q < 1
                    ? buffer.getBuffer(ArcaneRenderTypes.additiveTextured(TEXTURE))
                    : buffer.getBuffer(RenderTypes.entityTranslucent(TEXTURE));
            gle.set_POLYCYL_TESS(3);
            gle.gleSetJoinStyle(1042);
            gle.setEmitter(new arcaneresearch.lib.GLEEmitter(poseStack, builder, 0xF000F0));
            gle.glePolyCone(pp.length, pp, colours, scaled, 1.0F / pp.length, 0.0F);
        }
        poseStack.popPose();
    }
}
