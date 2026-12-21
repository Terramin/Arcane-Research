package arcaneresearch.client.renderers;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@OnlyIn(Dist.CLIENT)
public final class ArcaneRenderTypes extends RenderStateShard {
    private static final Map<ResourceLocation, RenderType> ADDITIVE = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> PORTAL = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> PORTAL_DEPTH = new ConcurrentHashMap<>();
    private static final Map<String, RenderType> MIRROR = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> GHOST = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> OBJ_SOLID = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> OBJ_SOLID_CULLED = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> OBJ_OPAQUE = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> OBJ_TRANSLUCENT = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> GOLEM_GHOST = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> ADDITIVE_NO_CULL = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> TRANSLUCENT_NO_CULL = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> TRANSLUCENT_NO_CULL_DEPTH = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> CUTOUT = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, RenderType> CUTOUT_NO_CULL = new ConcurrentHashMap<>();
    private static final Map<String, RenderType> ITEM_TRANSLUCENT_NO_DEPTH = new ConcurrentHashMap<>();
    private static volatile RenderType ORB_TENDRILS = null;

    private ArcaneRenderTypes() {
        super("arcaneresearch", () -> {
        }, () -> {
        });
    }

    private static RenderType.CompositeState state(ResourceLocation texture,
                                                   RenderStateShard.TransparencyStateShard transparency,
                                                   RenderStateShard.WriteMaskStateShard writeMask) {
        return RenderType.CompositeState.builder()
                .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                .setTransparencyState(transparency)
                .setCullState(RenderStateShard.CULL)
                .setLightmapState(RenderStateShard.LIGHTMAP)
                .setOverlayState(RenderStateShard.OVERLAY)
                .setWriteMaskState(writeMask)
                .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                .createCompositeState(true);
    }

    public static RenderType additiveTextured(ResourceLocation texture) {
        return ADDITIVE.computeIfAbsent(texture, tex -> RenderType.create(
                "arcaneresearch_additive", DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS, 256, true, false,
                state(tex, RenderStateShard.LIGHTNING_TRANSPARENCY,
                        RenderStateShard.COLOR_WRITE)));
    }

    public static RenderType additiveTexturedNoCull(ResourceLocation texture) {
        return ADDITIVE_NO_CULL.computeIfAbsent(texture, tex -> RenderType.create(
                "arcaneresearch_additive_nocull", DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS, 256, true, false,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(tex, false, false))
                        .setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.OVERLAY)
                        .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                        .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                        .createCompositeState(true)));
    }

    public static RenderType translucentTexturedNoCull(ResourceLocation texture) {
        return TRANSLUCENT_NO_CULL.computeIfAbsent(texture, tex -> RenderType.create(
                "arcaneresearch_translucent_nocull", DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS, 256, true, false,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(tex, false, false))
                        .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.OVERLAY)
                        .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                        .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                        .createCompositeState(true)));
    }

    public static RenderType translucentTexturedNoCullDepth(ResourceLocation texture) {
        return TRANSLUCENT_NO_CULL_DEPTH.computeIfAbsent(texture, tex -> RenderType.create(
                "arcaneresearch_translucent_nocull_depth", DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS, 256, true, false,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(tex, false, false))
                        .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.OVERLAY)
                        .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
                        .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                        .createCompositeState(true)));
    }

    /**
     * Item render type for the block atlas that tests depth but does not write
     * it. Used for models which must not occlude geometry drawn afterwards
     * (the rift monitor meter under its hologram).
     */
    public static RenderType itemTranslucentNoDepthWrite() {
        return ITEM_TRANSLUCENT_NO_DEPTH.computeIfAbsent("item_translucent_no_depth", key -> RenderType.create(
                "arcaneresearch_item_translucent_no_depth", DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS, 256, true, true,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_CULL_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(
                                TextureAtlas.LOCATION_BLOCKS, false, false))
                        .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                        .setCullState(RenderStateShard.CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.OVERLAY)
                        .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                        .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                        .createCompositeState(true)));
    }

    public static RenderType cutoutTextured(ResourceLocation texture) {
        return CUTOUT.computeIfAbsent(texture, tex -> RenderType.create(
                "arcaneresearch_cutout_textured", DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS, 256, true, false,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_CUTOUT_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(tex, false, false))
                        .setTransparencyState(RenderStateShard.NO_TRANSPARENCY)
                        .setCullState(RenderStateShard.CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.OVERLAY)
                        .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
                        .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                        .createCompositeState(true)));
    }

    /** Matches Thaumaturge's ENTITY_CUTOUT_FLAT pipeline, which is rendered with culling disabled. */
    public static RenderType cutoutTexturedNoCull(ResourceLocation texture) {
        return CUTOUT_NO_CULL.computeIfAbsent(texture, tex -> RenderType.create(
                "arcaneresearch_cutout_textured_nocull", DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS, 256, true, false,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_CUTOUT_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(tex, false, false))
                        .setTransparencyState(RenderStateShard.NO_TRANSPARENCY)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.OVERLAY)
                        .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
                        .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                        .createCompositeState(true)));
    }

    public static RenderType orbTendrils() {
        RenderType type = ORB_TENDRILS;
        if (type == null) {
            synchronized (ArcaneRenderTypes.class) {
                type = ORB_TENDRILS;
                if (type == null) {
                    type = RenderType.create(
                            "arcaneresearch_orb_tendrils", DefaultVertexFormat.POSITION_COLOR,
                            VertexFormat.Mode.TRIANGLE_FAN, 256, false, false,
                            RenderType.CompositeState.builder()
                                    .setShaderState(RenderStateShard.POSITION_COLOR_SHADER)
                                    .setTextureState(RenderStateShard.NO_TEXTURE)
                                    .setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY)
                                    .setCullState(RenderStateShard.CULL)
                                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                                    .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                                    .createCompositeState(false));
                    ORB_TENDRILS = type;
                }
            }
        }
        return type;
    }

    public static RenderType translucentPortal(ResourceLocation texture) {
        return PORTAL.computeIfAbsent(texture, tex -> RenderType.create(
                "arcaneresearch_portal", DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS, 256, true, false,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(tex, false, false))
                        .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.OVERLAY)
                        .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                        .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                        .createCompositeState(true)));
    }

    public static RenderType translucentPortalDepthWrite(ResourceLocation texture) {
        return PORTAL_DEPTH.computeIfAbsent(texture, tex -> RenderType.create(
                "arcaneresearch_portal_depth", DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS, 256, true, false,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(tex, false, false))
                        .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.OVERLAY)
                        .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
                        .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                        .createCompositeState(true)));
    }

    public static RenderType objSolid(ResourceLocation texture) {
        return OBJ_SOLID.computeIfAbsent(texture, tex -> RenderType.create(
                "arcaneresearch_obj_solid", DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.TRIANGLES, 256, true, false,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_CUTOUT_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(tex, false, false))
                        .setTransparencyState(RenderStateShard.NO_TRANSPARENCY)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.OVERLAY)
                        .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
                        .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                        .createCompositeState(true)));
    }

    public static RenderType objSolidCulled(ResourceLocation texture) {
        return OBJ_SOLID_CULLED.computeIfAbsent(texture, tex -> RenderType.create(
                "arcaneresearch_obj_solid_culled", DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.TRIANGLES, 256, true, false,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_CUTOUT_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(tex, false, false))
                        .setTransparencyState(RenderStateShard.NO_TRANSPARENCY)
                        .setCullState(RenderStateShard.CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.OVERLAY)
                        .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
                        .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                        .createCompositeState(true)));
    }

    public static RenderType objSolidOpaque(ResourceLocation texture) {
        return OBJ_OPAQUE.computeIfAbsent(texture, tex -> RenderType.create(
                "arcaneresearch_obj_opaque", DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.TRIANGLES, 256, true, false,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_SOLID_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(tex, false, false))
                        .setTransparencyState(RenderStateShard.NO_TRANSPARENCY)
                        .setCullState(RenderStateShard.CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.OVERLAY)
                        .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
                        .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                        .createCompositeState(true)));
    }

    public static RenderType objTranslucent(ResourceLocation texture) {
        return OBJ_TRANSLUCENT.computeIfAbsent(texture, tex -> RenderType.create(
                "arcaneresearch_obj_translucent", DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.TRIANGLES, 256, true, false,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(tex, false, false))
                        .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.OVERLAY)
                        .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
                        .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                        .createCompositeState(true)));
    }

    public static RenderType golemGhost(ResourceLocation texture) {
        return GOLEM_GHOST.computeIfAbsent(texture, tex -> RenderType.create(
                "arcaneresearch_golem_ghost", DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.TRIANGLES, 256, true, false,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(tex, false, false))
                        .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.OVERLAY)
                        .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
                        .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                        .createCompositeState(true)));
    }

    public static RenderType ghostXray(ResourceLocation texture) {
        return GHOST.computeIfAbsent(texture, tex -> RenderType.create(
                "arcaneresearch_ghost", DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.TRIANGLES, 256, true, false,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(tex, false, false))
                        .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setOverlayState(RenderStateShard.OVERLAY)
                        .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                        .setDepthTestState(RenderStateShard.NO_DEPTH_TEST)
                        .createCompositeState(false)));
    }

    public static RenderType mirrorLayer(ResourceLocation texture, boolean additive) {
        String name = (additive ? "arcaneresearch_mirror_add" : "arcaneresearch_mirror_alpha")
                + texture.getPath();
        return MIRROR.computeIfAbsent(name, key -> RenderType.create(
                key, DefaultVertexFormat.POSITION_TEX_COLOR,
                VertexFormat.Mode.QUADS, 256, false, false,
                RenderType.CompositeState.builder()
                        .setShaderState(RenderStateShard.POSITION_COLOR_TEX_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(
                                texture, false, false))
                        .setTransparencyState(additive
                                ? RenderStateShard.LIGHTNING_TRANSPARENCY
                                : RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                        .setCullState(RenderStateShard.CULL)
                        .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
                        .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                        .createCompositeState(false)));
    }
}
