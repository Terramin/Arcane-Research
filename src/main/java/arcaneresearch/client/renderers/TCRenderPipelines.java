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
public final class TCRenderPipelines {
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

    public static final RenderPipeline PARTICLE_ADDITIVE_QUADS;
    public static final RenderPipeline PARTICLE_ADDITIVE_TRIANGLES;
    public static final RenderPipeline PARTICLE_ADDITIVE_NO_DEPTH_QUADS;
    public static final RenderPipeline PARTICLE_ADDITIVE_NO_DEPTH_TRIANGLES;
    public static final RenderPipeline PARTICLE_NORMAL_QUADS;
    public static final RenderPipeline PARTICLE_NORMAL_TRIANGLES;
    public static final RenderPipeline PARTICLE_NORMAL_NO_DEPTH_QUADS;
    public static final RenderPipeline PARTICLE_NORMAL_NO_DEPTH_TRIANGLES;

    private static final Map<OitKey, RenderPipeline> OIT_CACHE = new HashMap<>();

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
        PARTICLE_ADDITIVE_QUADS = createLegacyParticle(true, true, false, null);
        PARTICLE_ADDITIVE_TRIANGLES = createLegacyParticle(true, true, true, null);
        PARTICLE_ADDITIVE_NO_DEPTH_QUADS = createLegacyParticle(true, false, false, null);
        PARTICLE_ADDITIVE_NO_DEPTH_TRIANGLES = createLegacyParticle(true, false, true, null);
        PARTICLE_NORMAL_QUADS = createLegacyParticle(false, true, false, null);
        PARTICLE_NORMAL_TRIANGLES = createLegacyParticle(false, true, true, null);
        PARTICLE_NORMAL_NO_DEPTH_QUADS = createLegacyParticle(false, false, false, null);
        PARTICLE_NORMAL_NO_DEPTH_TRIANGLES = createLegacyParticle(false, false, true, null);
    }

    private TCRenderPipelines() {
    }

    public static RenderPipeline legacyParticle(boolean additive, boolean depthTest, boolean triangles, OitStage stage) {
        if (stage == null) {
            if (additive) {
                if (depthTest) {
                    return triangles ? PARTICLE_ADDITIVE_TRIANGLES : PARTICLE_ADDITIVE_QUADS;
                }
                return triangles ? PARTICLE_ADDITIVE_NO_DEPTH_TRIANGLES : PARTICLE_ADDITIVE_NO_DEPTH_QUADS;
            }
            if (depthTest) {
                return triangles ? PARTICLE_NORMAL_TRIANGLES : PARTICLE_NORMAL_QUADS;
            }
            return triangles ? PARTICLE_NORMAL_NO_DEPTH_TRIANGLES : PARTICLE_NORMAL_NO_DEPTH_QUADS;
        }
        OitKey key = new OitKey(additive, depthTest, triangles, stage);
        RenderPipeline cached = OIT_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        RenderPipeline created = createLegacyParticle(additive, depthTest, triangles, stage);
        OIT_CACHE.put(key, created);
        return created;
    }

    private static RenderPipeline createLegacyParticle(boolean additive, boolean depthTest, boolean triangles, OitStage stage) {
        BlendFunction blend = additive ? BlendFunction.LIGHTNING : BlendFunction.TRANSLUCENT;
        RenderPipeline.Builder builder = RenderPipeline.builder()
                .withBindGroupLayout(BindGroupLayouts.GLOBALS)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withBindGroupLayout(BindGroupLayouts.FOG)
                .withVertexShader("core/particle")
                .withFragmentShader("core/particle")
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withVertexBinding(0, DefaultVertexFormat.PARTICLE)
                .withPrimitiveTopology(triangles ? PrimitiveTopology.TRIANGLES : PrimitiveTopology.QUADS)
                .withCull(false);
        String suffix = (additive ? "additive" : "normal")
                + (depthTest ? "_depth" : "_no_depth")
                + (triangles ? "_triangles" : "_quads");
        return RenderPipelines.finishDynamicPipeline(
                builder,
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "particles_legacy"),
                true,
                stage,
                nonOit -> nonOit
                        .withColorTargetState(new ColorTargetState(blend))
                        .withDepthStencilState(depthTest
                                ? new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false)
                                : new DepthStencilState(CompareOp.ALWAYS_PASS, false))
                        .withBindGroupLayout(BindGroupLayouts.SAMPLER2),
                null,
                oitAccumulate -> oitAccumulate.withBindGroupLayout(BindGroupLayouts.SAMPLER2),
                null,
                suffix);
    }

    private record OitKey(boolean additive, boolean depthTest, boolean triangles, OitStage stage) {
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
            registrar.registerOit(stage -> legacyParticle(true, true, false, stage));
            registrar.registerOit(stage -> legacyParticle(true, true, true, stage));
            registrar.registerOit(stage -> legacyParticle(true, false, false, stage));
            registrar.registerOit(stage -> legacyParticle(true, false, true, stage));
            registrar.registerOit(stage -> legacyParticle(false, true, false, stage));
            registrar.registerOit(stage -> legacyParticle(false, true, true, stage));
            registrar.registerOit(stage -> legacyParticle(false, false, false, stage));
            registrar.registerOit(stage -> legacyParticle(false, false, true, stage));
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
        event.registerStaticPipeline(PARTICLE_ADDITIVE_QUADS, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(PARTICLE_ADDITIVE_TRIANGLES, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(PARTICLE_ADDITIVE_NO_DEPTH_QUADS, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(PARTICLE_ADDITIVE_NO_DEPTH_TRIANGLES, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(PARTICLE_NORMAL_QUADS, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(PARTICLE_NORMAL_TRIANGLES, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(PARTICLE_NORMAL_NO_DEPTH_QUADS, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(PARTICLE_NORMAL_NO_DEPTH_TRIANGLES, RenderPassLayouts.COLOR_DEPTH);
    }

    private static void registerEntity(RegisterRenderPipelinesEvent.DynamicPipelineRegistrar registrar,
                                       EntityRenderPipelineVariant variant) {
        registrar.registerVariant(variant,
                stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(variant, stage)));
    }
}
