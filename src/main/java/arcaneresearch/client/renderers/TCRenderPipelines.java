package arcaneresearch.client.renderers;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import java.util.Optional;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPassLayouts;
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
    public static final RenderPipeline STARFIELD;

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
    }

    private TCRenderPipelines() {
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
        });
        event.registerStaticPipeline(ORB_TENDRILS, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(MIRROR_ALPHA, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(MIRROR_ADDITIVE, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(RIFT_HALO, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(RIFT_HALO_NO_DEPTH, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(RIFT_CORE, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(RIFT_CORE_NO_DEPTH, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(STARFIELD, RenderPassLayouts.COLOR_DEPTH);
    }

    private static void registerEntity(RegisterRenderPipelinesEvent.DynamicPipelineRegistrar registrar,
                                       EntityRenderPipelineVariant variant) {
        registrar.registerVariant(variant,
                stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(variant, stage)));
    }
}
