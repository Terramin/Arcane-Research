package arcaneresearch.client.renderers;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import arcaneresearch.compat.LayerClass;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public final class ArcaneRenderTypes {
    private static final Map<Identifier, RenderType> ADDITIVE = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> PORTAL = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> PORTAL_DEPTH = new ConcurrentHashMap<>();
    private static final Map<String, RenderType> MIRROR = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> GHOST = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> OBJ_SOLID = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> OBJ_SOLID_CULLED = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> OBJ_OPAQUE = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> OBJ_TRANSLUCENT = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> GOLEM_GHOST = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> ADDITIVE_NO_CULL = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> ADDITIVE_NO_CULL_NO_DEPTH = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> TRANSLUCENT_NO_CULL = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> TRANSLUCENT_NO_CULL_DEPTH = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> TRANSLUCENT_CULL_NO_DEPTH = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> ALPHA_NO_DEPTH = new ConcurrentHashMap<>();
    // ==== begin shared parity entry: aspect tag ====
    private static final Map<Identifier, RenderType> ASPECT_TAG = new ConcurrentHashMap<>();
    // ==== end shared parity entry ====
    private static final Map<Identifier, RenderType> HOLOGRAM = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> CUTOUT = new ConcurrentHashMap<>();
    private static final Map<Identifier, RenderType> CUTOUT_NO_CULL = new ConcurrentHashMap<>();
    private static final Map<String, RenderType> ITEM_TRANSLUCENT_NO_DEPTH = new ConcurrentHashMap<>();
    private static volatile RenderType ORB_TENDRILS = null;

    private ArcaneRenderTypes() {
    }

    private static RenderType track(RenderType type, LayerClass layerClass) {
        LayerClass.register(type, layerClass);
        return type;
    }

    private static Function<OitStage, RenderPipeline> entity(EntityRenderPipelineVariant variant) {
        return stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(variant, stage));
    }

    private static Function<OitStage, RenderPipeline> additiveVisual(@Nullable RenderPipeline nonOit) {
        return stage -> stage == null ? nonOit
                : RenderPipelines.additiveVisualEffect(new RenderPipelines.AdditiveVisualEffectParameters(
                        com.mojang.renderpearl.api.pipeline.PrimitiveTopology.TRIANGLES, stage));
    }

    private static RenderType create(String name, Function<OitStage, RenderPipeline> pipeline,
                                     @Nullable Identifier texture, boolean lightmap, boolean overlay,
                                     boolean outline) {
        RenderSetup.RenderSetupBuilder builder = RenderSetup.builder(pipeline);
        if (texture != null) {
            builder.withTexture("Sampler0", texture);
        }
        if (lightmap) {
            builder.useLightmap();
        }
        if (overlay) {
            builder.useOverlay();
        }
        if (outline) {
            builder.affectsCrumbling().setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE);
        }
        return RenderType.create(name, builder.createRenderSetup());
    }

    private static RenderType entityType(String name, Identifier texture, EntityRenderPipelineVariant variant) {
        return create(name, entity(variant), texture, true, true, true);
    }

    public static RenderType additiveTextured(Identifier texture) {
        return ADDITIVE.computeIfAbsent(texture,
                tex -> track(entityType("arcaneresearch_additive", tex,
                        ArcaneRenderPipelines.ADDITIVE_CULL_VARIANT), LayerClass.ADDITIVE));
    }

    public static RenderType additiveTexturedNoCull(Identifier texture) {
        return ADDITIVE_NO_CULL.computeIfAbsent(texture,
                tex -> track(entityType("arcaneresearch_additive_nocull", tex,
                        ArcaneRenderPipelines.ADDITIVE_NO_CULL_VARIANT), LayerClass.ADDITIVE));
    }

    public static RenderType additiveTexturedNoCullNoDepth(Identifier texture) {
        return ADDITIVE_NO_CULL_NO_DEPTH.computeIfAbsent(texture,
                tex -> track(entityType("arcaneresearch_additive_nocull_nodepth", tex,
                        ArcaneRenderPipelines.ADDITIVE_NO_DEPTH_NO_CULL_VARIANT), LayerClass.XRAY));
    }

    public static RenderType translucentTexturedNoCull(Identifier texture) {
        return TRANSLUCENT_NO_CULL.computeIfAbsent(texture,
                tex -> entityType("arcaneresearch_translucent_nocull", tex,
                        ArcaneRenderPipelines.TRANSLUCENT_NO_DEPTH_NO_CULL_VARIANT));
    }

    /**
     * Alpha-blended, no depth test and no depth write. This is the 26.4 equivalent of a
     * 1.20.1 {@code RenderSystem.disableDepthTest()} block with blending enabled, used for
     * flat overlays (aspect tags) that must always be visible.
     */
    public static RenderType alphaNoDepth(Identifier texture) {
        return ALPHA_NO_DEPTH.computeIfAbsent(texture,
                tex -> track(entityType("arcaneresearch_alpha_no_depth", tex,
                        ArcaneRenderPipelines.ALPHA_NO_DEPTH_NO_CULL_VARIANT), LayerClass.ALPHA));
    }

    // ==== begin shared parity entry: aspect tag ====
    /**
     * Aspect tag billboard: alpha blended, no depth test/write, no cull and - like the
     * 1.20.1 {@code position_tex_color} shard - no cardinal lighting.
     */
    public static RenderType aspectTag(Identifier texture) {
        return ASPECT_TAG.computeIfAbsent(texture,
                tex -> track(entityType("arcaneresearch_aspect_tag", tex,
                        ArcaneRenderPipelines.UNLIT_ALPHA_NO_DEPTH_NO_CULL_VARIANT), LayerClass.ALPHA));
    }
    // ==== end shared parity entry ====

    public static RenderType translucentTexturedNoCullDepth(Identifier texture) {
        return TRANSLUCENT_NO_CULL_DEPTH.computeIfAbsent(texture,
                tex -> entityType("arcaneresearch_translucent_nocull_depth", tex,
                        EntityRenderPipelineVariant.TRANSLUCENT));
    }

    public static RenderType translucentTexturedCulled(Identifier texture) {
        return TRANSLUCENT_CULL_NO_DEPTH.computeIfAbsent(texture,
                tex -> entityType("arcaneresearch_translucent_culled", tex,
                        ArcaneRenderPipelines.TRANSLUCENT_NO_DEPTH_CULL_VARIANT));
    }

    public static RenderType hologramTextured(Identifier texture) {
        return HOLOGRAM.computeIfAbsent(texture,
                tex -> entityType("arcaneresearch_hologram", tex,
                        EntityRenderPipelineVariant.TRANSLUCENT_EMISSIVE));
    }

    public static RenderType itemTranslucentNoDepthWrite() {
        return ITEM_TRANSLUCENT_NO_DEPTH.computeIfAbsent("item_translucent_no_depth",
                key -> entityType("arcaneresearch_item_translucent_no_depth",
                        TextureAtlas.LOCATION_BLOCKS,
                        ArcaneRenderPipelines.TRANSLUCENT_NO_DEPTH_CULL_VARIANT));
    }

    public static RenderType cutoutTextured(Identifier texture) {
        return CUTOUT.computeIfAbsent(texture,
                tex -> entityType("arcaneresearch_cutout_textured", tex,
                        EntityRenderPipelineVariant.CUTOUT_CULL));
    }

    public static RenderType cutoutTexturedNoCull(Identifier texture) {
        return CUTOUT_NO_CULL.computeIfAbsent(texture,
                tex -> entityType("arcaneresearch_cutout_textured_nocull", tex,
                        EntityRenderPipelineVariant.CUTOUT));
    }

    public static RenderType orbTendrils() {
        RenderType type = ORB_TENDRILS;
        if (type == null) {
            synchronized (ArcaneRenderTypes.class) {
                type = ORB_TENDRILS;
                if (type == null) {
                    type = track(create("arcaneresearch_orb_tendrils",
                            additiveVisual(ArcaneRenderPipelines.ORB_TENDRILS), null, false, false, false),
                            LayerClass.ADDITIVE);
                    ORB_TENDRILS = type;
                }
            }
        }
        return type;
    }

    public static RenderType translucentPortal(Identifier texture) {
        return PORTAL.computeIfAbsent(texture,
                tex -> entityType("arcaneresearch_portal", tex,
                        ArcaneRenderPipelines.TRANSLUCENT_NO_DEPTH_NO_CULL_VARIANT));
    }

    public static RenderType translucentPortalDepthWrite(Identifier texture) {
        return PORTAL_DEPTH.computeIfAbsent(texture,
                tex -> entityType("arcaneresearch_portal_depth", tex,
                        EntityRenderPipelineVariant.TRANSLUCENT));
    }

    public static RenderType objSolid(Identifier texture) {
        return OBJ_SOLID.computeIfAbsent(texture,
                tex -> entityType("arcaneresearch_obj_solid", tex,
                        EntityRenderPipelineVariant.CUTOUT));
    }

    public static RenderType objSolidCulled(Identifier texture) {
        return OBJ_SOLID_CULLED.computeIfAbsent(texture,
                tex -> entityType("arcaneresearch_obj_solid_culled", tex,
                        EntityRenderPipelineVariant.CUTOUT_CULL));
    }

    public static RenderType objSolidOpaque(Identifier texture) {
        return OBJ_OPAQUE.computeIfAbsent(texture,
                tex -> entityType("arcaneresearch_obj_opaque", tex,
                        EntityRenderPipelineVariant.SOLID));
    }

    public static RenderType objTranslucent(Identifier texture) {
        return OBJ_TRANSLUCENT.computeIfAbsent(texture,
                tex -> entityType("arcaneresearch_obj_translucent", tex,
                        EntityRenderPipelineVariant.TRANSLUCENT));
    }

    public static RenderType golemGhost(Identifier texture) {
        return GOLEM_GHOST.computeIfAbsent(texture,
                tex -> entityType("arcaneresearch_golem_ghost", tex,
                        EntityRenderPipelineVariant.TRANSLUCENT));
    }

    public static RenderType ghostXray(Identifier texture) {
        return GHOST.computeIfAbsent(texture,
                tex -> track(entityType("arcaneresearch_ghost", tex,
                        ArcaneRenderPipelines.GHOST_XRAY_VARIANT), LayerClass.XRAY));
    }

    public static RenderType mirrorLayer(Identifier texture, boolean additive) {
        String name = (additive ? "arcaneresearch_mirror_add" : "arcaneresearch_mirror_alpha")
                + texture.getPath();
        return MIRROR.computeIfAbsent(name, key -> {
            RenderPipeline pipeline = additive
                    ? ArcaneRenderPipelines.MIRROR_ADDITIVE : ArcaneRenderPipelines.MIRROR_ALPHA;
            RenderSetup setup = RenderSetup.nonOitBuilder(pipeline)
                    .withTexture("Sampler0", texture)
                    .createRenderSetup();
            return track(RenderType.create(key, setup),
                    additive ? LayerClass.ADDITIVE : LayerClass.ALPHA);
        });
    }
}
