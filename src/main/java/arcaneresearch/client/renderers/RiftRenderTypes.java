package arcaneresearch.client.renderers;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.TheEndPortalRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.opengl.GL11;

/**
 * Render types for the multi-layer flux rift drawing (three additive halo
 * layers plus one translucent core layer), shared by the Rift in a Jar
 * renderers.
 */
@OnlyIn(Dist.CLIENT)
public final class RiftRenderTypes {
    private static RenderType halo;
    private static RenderType core;

    private RiftRenderTypes() {
    }

    public static RenderType halo() {
        if (halo == null) {
            halo = make("arcaneresearch_rift_halo", true, false);
        }
        return halo;
    }

    public static RenderType core() {
        if (core == null) {
            core = make("arcaneresearch_rift_core", false, true);
        }
        return core;
    }

    private static RenderType make(String name, boolean additive, boolean writeDepth) {
        RenderStateShard.TransparencyStateShard transparency;
        if (additive) {
            transparency = new RenderStateShard.TransparencyStateShard("rift_additive",
                    () -> {
                        RenderSystem.enableBlend();
                        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA,
                                GlStateManager.DestFactor.ONE);
                    },
                    () -> {
                        RenderSystem.disableBlend();
                        RenderSystem.defaultBlendFunc();
                    });
        } else {
            transparency = new RenderStateShard.TransparencyStateShard("rift_translucent",
                    () -> {
                        RenderSystem.enableBlend();
                        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA,
                                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                    },
                    () -> {
                        RenderSystem.disableBlend();
                        RenderSystem.defaultBlendFunc();
                    });
        }
        return RenderType.create(name,
                DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS,
                256, false, false,
                RenderType.CompositeState.builder()
                        .setShaderState(new RenderStateShard.ShaderStateShard(
                                net.minecraft.client.renderer.GameRenderer::getRendertypeEndPortalShader))
                        .setTextureState(RenderStateShard.MultiTextureStateShard.builder()
                                .add(TheEndPortalRenderer.END_SKY_LOCATION, false, false)
                                .add(TheEndPortalRenderer.END_PORTAL_LOCATION, false, false)
                                .build())
                        .setTransparencyState(transparency)
                        .setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, writeDepth))
                        .setCullState(new RenderStateShard.CullStateShard(false))
                        .setDepthTestState(new RenderStateShard.DepthTestStateShard(
                                "rift_depth", GL11.GL_LEQUAL))
                        .createCompositeState(false));
    }
}
