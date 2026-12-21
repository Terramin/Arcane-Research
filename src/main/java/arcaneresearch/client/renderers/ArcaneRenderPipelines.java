package arcaneresearch.client.renderers;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import arcaneresearch.Arcaneresearch;

@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class ArcaneRenderPipelines {
    public static final EntityRenderPipelineVariant ADDITIVE_CULL_VARIANT = entityVariant(
            "arcaneresearch_additive_cull", BlendFunction.LIGHTNING, false, null, true, true);
    public static final EntityRenderPipelineVariant ADDITIVE_NO_CULL_VARIANT = entityVariant(
            "arcaneresearch_additive_no_cull", BlendFunction.LIGHTNING, false, null, false, true);
    public static final EntityRenderPipelineVariant ADDITIVE_NO_DEPTH_NO_CULL_VARIANT = entityVariant(
            "arcaneresearch_additive_no_depth_no_cull", BlendFunction.LIGHTNING, false, CompareOp.ALWAYS_PASS, false, true);
    public static final EntityRenderPipelineVariant TRANSLUCENT_NO_DEPTH_NO_CULL_VARIANT = entityVariant(
            "arcaneresearch_translucent_no_depth_no_cull", BlendFunction.TRANSLUCENT, false, null, false, false);
    public static final EntityRenderPipelineVariant TRANSLUCENT_NO_DEPTH_CULL_VARIANT = entityVariant(
            "arcaneresearch_translucent_no_depth_cull", BlendFunction.TRANSLUCENT, false, null, true, false);
    public static final EntityRenderPipelineVariant GHOST_XRAY_VARIANT = entityVariant(
            "arcaneresearch_ghost_xray", BlendFunction.TRANSLUCENT, false, CompareOp.ALWAYS_PASS, false, false);
    public static final EntityRenderPipelineVariant ALPHA_NO_DEPTH_NO_CULL_VARIANT = entityVariant(
            "arcaneresearch_alpha_no_depth_no_cull", BlendFunction.TRANSLUCENT, false, CompareOp.ALWAYS_PASS, false, false);

    // ==== begin shared parity variants: obelisk / aspect tag ====
    // 1.20.1 entity_translucent wrote depth (COLOR_DEPTH_WRITE) and had no alpha cutout.
    public static final EntityRenderPipelineVariant TRANSLUCENT_DEPTH_NO_CULL_VARIANT = entityVariant(
            "arcaneresearch_translucent_depth_no_cull", BlendFunction.TRANSLUCENT, true, null, false, false);
    // 1.20.1 aspect tags used the unlit position_tex_color shader: no cardinal lighting.
    public static final EntityRenderPipelineVariant UNLIT_ALPHA_NO_DEPTH_NO_CULL_VARIANT = new EntityRenderPipelineVariant(
            "arcaneresearch_unlit_alpha_no_depth_no_cull",
            new ColorTargetState(BlendFunction.TRANSLUCENT),
            new DepthStencilState(CompareOp.ALWAYS_PASS, false),
            EntityRenderPipelineVariant.Lighting.NONE,
            true,
            true,
            false,
            false,
            false,
            false,
            false,
            false,
            false);
    // Original far-LOD obelisk quad: opaque (no blending), depth-tested and depth-writing.
    public static final EntityRenderPipelineVariant SOLID_NO_CULL_VARIANT = new EntityRenderPipelineVariant(
            "arcaneresearch_solid_no_cull",
            ColorTargetState.DEFAULT,
            DepthStencilState.DEFAULT,
            EntityRenderPipelineVariant.Lighting.NONE,
            false,
            true,
            false,
            false,
            false,
            false,
            false,
            false,
            false);
    // Original obelisk plane layers: rendered with lighting disabled (glDisable(GL_LIGHTING)),
    // the tunnel alpha blended and the star layers additive, all depth-testing and writing.
    public static final EntityRenderPipelineVariant UNLIT_ALPHA_DEPTH_NO_CULL_VARIANT = new EntityRenderPipelineVariant(
            "arcaneresearch_unlit_alpha_depth_no_cull",
            new ColorTargetState(BlendFunction.TRANSLUCENT),
            new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true),
            EntityRenderPipelineVariant.Lighting.NONE,
            true,
            true,
            false,
            false,
            false,
            false,
            false,
            false,
            false);
    // ==== end shared parity variants ====

    public static final RenderPipeline ORB_TENDRILS;
    public static final RenderPipeline MIRROR_ALPHA;
    public static final RenderPipeline MIRROR_ADDITIVE;
    public static final RenderPipeline RIFT_HALO;
    public static final RenderPipeline RIFT_HALO_NO_DEPTH;
    public static final RenderPipeline RIFT_CORE;
    public static final RenderPipeline RIFT_CORE_NO_DEPTH;
    public static final RenderPipeline VOID_SIPHON_TOP;
    public static final RenderPipeline VOID_SIPHON_BOTTOM;
    public static final RenderPipeline STARFIELD;
    public static final RenderPipeline PORTAL_WAVE;
    public static final RenderPipeline SCAN_RIPPLE;
    public static final RenderPipeline PLAYER_GLITCH;

    public static final RenderPipeline HALO;

    private static final Map<ParticleKey, RenderPipeline> PARTICLE_PIPELINES = new HashMap<>();
    private static final Map<OitKey, RenderPipeline> OIT_CACHE = new HashMap<>();
    private static final Map<OitStage, RenderPipeline> HALO_OIT = new HashMap<>();

    static {
        ORB_TENDRILS = RenderPipelines.additiveVisualEffect(
                        new RenderPipelines.AdditiveVisualEffectParameters(PrimitiveTopology.TRIANGLES, null))
                .toBuilder()
                .withLocation(id("orb_tendrils"))
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
                .build();
        MIRROR_ALPHA = RenderPipelines.SCREEN_EFFECT.toBuilder()
                .withLocation(id("mirror_alpha"))
                .withDepthStencilState(DepthStencilState.DEFAULT)
                .build();
        MIRROR_ADDITIVE = RenderPipelines.SCREEN_EFFECT.toBuilder()
                .withLocation(id("mirror_additive"))
                .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.LIGHTNING),
                        ColorTargetState.WRITE_ALL))
                .withDepthStencilState(DepthStencilState.DEFAULT)
                .build();
        RenderPipeline endPortal = RenderPipelines.endPortal(
                new RenderPipelines.EndPortalParameters(false, false));
        RIFT_HALO = endPortal.toBuilder()
                .withLocation(id("rift_halo"))
                .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.LIGHTNING),
                        ColorTargetState.WRITE_ALL))
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
                .withCull(false)
                .build();
        RIFT_HALO_NO_DEPTH = endPortal.toBuilder()
                .withLocation(id("rift_halo_no_depth"))
                .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.LIGHTNING),
                        ColorTargetState.WRITE_ALL))
                .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
                .withCull(false)
                .build();
        RIFT_CORE = endPortal.toBuilder()
                .withLocation(id("rift_core"))
                .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.TRANSLUCENT),
                        ColorTargetState.WRITE_ALL))
                .withCull(false)
                .build();
        RIFT_CORE_NO_DEPTH = endPortal.toBuilder()
                .withLocation(id("rift_core_no_depth"))
                .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.TRANSLUCENT),
                        ColorTargetState.WRITE_ALL))
                .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
                .withCull(false)
                .build();
        VOID_SIPHON_TOP = endPortal.toBuilder()
                .withLocation(id("void_siphon_top"))
                .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.LIGHTNING),
                        ColorTargetState.WRITE_ALL))
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
                .withCull(true)
                .build();
        VOID_SIPHON_BOTTOM = endPortal.toBuilder()
                .withLocation(id("void_siphon_bottom"))
                .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.TRANSLUCENT),
                        ColorTargetState.WRITE_ALL))
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
                .withCull(true)
                .build();
        STARFIELD = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                .withLocation(id("starfield"))
                .withVertexShader(Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "core/starfield"))
                .withFragmentShader(Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "core/starfield"))
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                .withDepthStencilState(DepthStencilState.DEFAULT)
                .withCull(false)
                .build();
        PORTAL_WAVE = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                .withLocation(id("portal_wave"))
                .withVertexShader(Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "core/portal_wave"))
                .withFragmentShader(Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "core/portal_wave"))
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
                .withCull(false)
                .build();
        SCAN_RIPPLE = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                .withLocation(id("scan_ripple"))
                .withVertexShader(Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "core/scan_ripple"))
                .withFragmentShader(Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "core/scan_ripple"))
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER1)
                .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
                .withCull(false)
                .build();
        PLAYER_GLITCH = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                .withLocation(id("player_glitch"))
                .withVertexShader(Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "core/player_glitch"))
                .withFragmentShader(Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "core/player_glitch"))
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
                .withCull(false)
                .build();
        HALO = createHalo(null);

        for (boolean additive : new boolean[]{true, false}) {
            for (boolean depthTest : new boolean[]{true, false}) {
                for (boolean depthWrite : new boolean[]{true, false}) {
                    for (boolean triangles : new boolean[]{true, false}) {
                        ParticleKey key = new ParticleKey(additive, depthTest, depthTest && depthWrite, triangles);
                        PARTICLE_PIPELINES.computeIfAbsent(key, k -> createLegacyParticle(k, null));
                    }
                }
            }
        }
    }

    private ArcaneRenderPipelines() {
    }

    public static RenderPipeline legacyParticle(boolean additive, boolean depthTest, boolean depthWrite,
                                                boolean triangles, OitStage stage) {
        ParticleKey key = new ParticleKey(additive, depthTest, depthTest && depthWrite, triangles);

        if (stage == null) {
            return PARTICLE_PIPELINES.get(key);
        }

        OitKey oitKey = new OitKey(key, stage);
        RenderPipeline cached = OIT_CACHE.get(oitKey);

        if (cached != null) {
            return cached;
        }

        RenderPipeline created = createLegacyParticle(key, stage);
        OIT_CACHE.put(oitKey, created);
        return created;
    }

    private static RenderPipeline createLegacyParticle(ParticleKey key, OitStage stage) {
        BlendFunction blend = key.additive() ? BlendFunction.LIGHTNING : BlendFunction.TRANSLUCENT;
        RenderPipeline.Builder builder = RenderPipeline.builder()
                .withBindGroupLayout(BindGroupLayouts.GLOBALS)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withBindGroupLayout(BindGroupLayouts.FOG)
                .withVertexShader("core/particle")
                .withFragmentShader("core/particle")
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withVertexBinding(0, DefaultVertexFormat.PARTICLE)
                .withPrimitiveTopology(key.triangles() ? PrimitiveTopology.TRIANGLES : PrimitiveTopology.QUADS)
                .withCull(false);
        String suffix = (key.additive() ? "additive" : "normal")
                + (key.depthTest() ? "_depth" : "_no_depth")
                + (key.depthWrite() ? "_write" : "")
                + (key.triangles() ? "_triangles" : "_quads");
        return RenderPipelines.finishDynamicPipeline(
                builder,
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "particles_legacy"),
                true,
                stage,
                nonOit -> nonOit
                        .withColorTargetState(new ColorTargetState(blend))
                        .withDepthStencilState(key.depthTest()
                                ? new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, key.depthWrite())
                                : new DepthStencilState(CompareOp.ALWAYS_PASS, false))
                        .withBindGroupLayout(BindGroupLayouts.SAMPLER2),
                null,
                oitAccumulate -> oitAccumulate.withBindGroupLayout(BindGroupLayouts.SAMPLER2),
                null,
                suffix);
    }

    public static RenderPipeline halo(OitStage stage) {
        if (stage == null) {
            return HALO;
        }

        RenderPipeline cached = HALO_OIT.get(stage);

        if (cached != null) {
            return cached;
        }

        RenderPipeline created = createHalo(stage);
        HALO_OIT.put(stage, created);
        return created;
    }

    private static RenderPipeline createHalo(OitStage stage) {
        return RenderPipelines.additiveVisualEffect(
                        new RenderPipelines.AdditiveVisualEffectParameters(PrimitiveTopology.TRIANGLES, stage))
                .toBuilder()
                .withLocation(id("halo" + (stage == null ? "" : "_" + stage.name().toLowerCase(java.util.Locale.ROOT))))
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
                .withCull(false)
                .build();
    }

    private record ParticleKey(boolean additive, boolean depthTest, boolean depthWrite, boolean triangles) {
    }

    private record OitKey(ParticleKey particle, OitStage stage) {
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "pipeline/" + path);
    }

    private static EntityRenderPipelineVariant entityVariant(String name, BlendFunction blend, boolean depthWrite,
                                                             CompareOp depthTest, boolean cull, boolean additive) {
        return new EntityRenderPipelineVariant(
                name,
                new ColorTargetState(blend),
                new DepthStencilState(
                        depthTest == null ? CompareOp.GREATER_THAN_OR_EQUAL : depthTest, depthWrite),
                EntityRenderPipelineVariant.Lighting.DEFAULT,
                true,
                true,
                false,
                cull,
                false,
                false,
                false,
                false,
                additive);
    }

    @SubscribeEvent
    public static void onRegisterRenderPipelines(RegisterRenderPipelinesEvent event) {
        event.registerDynamicPipelines((registrar, context) -> {
            registerEntity(registrar, ADDITIVE_CULL_VARIANT);
            registerEntity(registrar, ADDITIVE_NO_CULL_VARIANT);
            registerEntity(registrar, ADDITIVE_NO_DEPTH_NO_CULL_VARIANT);
            registerEntity(registrar, TRANSLUCENT_NO_DEPTH_NO_CULL_VARIANT);
            registerEntity(registrar, TRANSLUCENT_NO_DEPTH_CULL_VARIANT);
            registerEntity(registrar, GHOST_XRAY_VARIANT);
            registerEntity(registrar, ALPHA_NO_DEPTH_NO_CULL_VARIANT);
            // ==== begin shared parity variants: obelisk / aspect tag ====
            registerEntity(registrar, TRANSLUCENT_DEPTH_NO_CULL_VARIANT);
            registerEntity(registrar, UNLIT_ALPHA_NO_DEPTH_NO_CULL_VARIANT);
            registerEntity(registrar, SOLID_NO_CULL_VARIANT);
            registerEntity(registrar, UNLIT_ALPHA_DEPTH_NO_CULL_VARIANT);
            // ==== end shared parity variants ====
            registrar.registerOit(stage -> halo(stage));

            for (ParticleKey key : PARTICLE_PIPELINES.keySet()) {
                registrar.registerOit(stage -> legacyParticle(key.additive(), key.depthTest(),
                        key.depthWrite(), key.triangles(), stage));
            }
        });
        event.registerStaticPipeline(ORB_TENDRILS, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(MIRROR_ALPHA, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(MIRROR_ADDITIVE, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(RIFT_HALO, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(RIFT_HALO_NO_DEPTH, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(RIFT_CORE, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(RIFT_CORE_NO_DEPTH, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(VOID_SIPHON_TOP, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(VOID_SIPHON_BOTTOM, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(STARFIELD, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(PORTAL_WAVE, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(SCAN_RIPPLE, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(PLAYER_GLITCH, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(HALO, RenderPassLayouts.COLOR_DEPTH);

        for (RenderPipeline pipeline : PARTICLE_PIPELINES.values()) {
            event.registerStaticPipeline(pipeline, RenderPassLayouts.COLOR_DEPTH);
        }
    }

    private static void registerEntity(RegisterRenderPipelinesEvent.DynamicPipelineRegistrar registrar,
                                       EntityRenderPipelineVariant variant) {
        registrar.registerVariant(variant,
                stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(variant, stage)));
    }
}
