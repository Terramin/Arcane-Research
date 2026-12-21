package arcaneresearch.client.fx;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.ArcaneRenderPipelines;
import arcaneresearch.common.blocks.basic.BlockStarfieldGlass;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.resources.Identifier;

import java.util.EnumMap;
import java.util.Map;

public final class StarfieldShaders {
    private static final Map<BlockStarfieldGlass.Type, RenderType> TYPES =
            new EnumMap<>(BlockStarfieldGlass.Type.class);
    private static final Map<BlockStarfieldGlass.Type, Identifier> TEXTURES =
            new EnumMap<>(BlockStarfieldGlass.Type.class);
    private static volatile float time;
    private static final TextureTransform TIME_TEXTURING = new TextureTransform(
            "arcaneresearch_starfield",
            () -> new org.joml.Matrix4f().translation(0.0F, time * 0.0001F, 0.0F));

    static {
        TEXTURES.put(BlockStarfieldGlass.Type.RIFT,
                Identifier.withDefaultNamespace("textures/entity/end_portal/end_portal.png"));
        TEXTURES.put(BlockStarfieldGlass.Type.FRACTURE,
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/emptiness_sky.png"));
        TEXTURES.put(BlockStarfieldGlass.Type.MIRROR,
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/mirror_field.png"));
    }

    private StarfieldShaders() {
    }

    public static boolean isReady() {
        return true;
    }

    public static void setTime(float ticks) {
        time = ticks;
    }

    public static RenderType renderType(BlockStarfieldGlass.Type type) {
        return TYPES.computeIfAbsent(type, t -> {
            RenderSetup setup = RenderSetup.nonOitBuilder(ArcaneRenderPipelines.STARFIELD)
                    .withTexture("Sampler0", TEXTURES.get(t))
                    .setTextureTransform(TIME_TEXTURING)
                    .sortOnUpload()
                    .createRenderSetup();
            return RenderType.create("arcaneresearch_starfield_" + t.getName(), setup);
        });
    }
}
