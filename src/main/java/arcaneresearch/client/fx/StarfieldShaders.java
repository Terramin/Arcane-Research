package arcaneresearch.client.fx;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.blocks.basic.BlockStarfieldGlass;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.EnumMap;
import java.util.Map;

/**
 * Ported from Thaumic Augmentation's starfield shaders. All three variants
 * share the {@code starfield} core shader; the variant is written as vertex
 * red and the texture differs per render type. The textures are the same ones
 * the original used (the vanilla end portal sheet for the rift).
 */
@OnlyIn(Dist.CLIENT)
public final class StarfieldShaders extends RenderStateShard {
    private static final Map<BlockStarfieldGlass.Type, RenderType> TYPES =
            new EnumMap<>(BlockStarfieldGlass.Type.class);
    private static final Map<BlockStarfieldGlass.Type, ResourceLocation> TEXTURES =
            new EnumMap<>(BlockStarfieldGlass.Type.class);

    static {
        TEXTURES.put(BlockStarfieldGlass.Type.RIFT,
                ResourceLocation.withDefaultNamespace("textures/entity/end_portal.png"));
        TEXTURES.put(BlockStarfieldGlass.Type.FRACTURE,
                ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/emptiness_sky.png"));
        TEXTURES.put(BlockStarfieldGlass.Type.MIRROR,
                ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/misc/mirror_field.png"));
    }

    private StarfieldShaders() {
        super("arcaneresearch_starfield", () -> {
        }, () -> {
        });
    }

    public static boolean isReady() {
        return FxWaveShaders.starfield != null;
    }

    /** World ticks, matching the original shader's {@code time} uniform. */
    public static void setTime(float ticks) {
        if (FxWaveShaders.starfield != null) {
            FxWaveShaders.starfield.safeGetUniform("Time").set(ticks);
        }
    }

    public static RenderType renderType(BlockStarfieldGlass.Type type) {
        return TYPES.computeIfAbsent(type, t -> createType(t, true));
    }

    private static RenderType createType(BlockStarfieldGlass.Type type, boolean depthWrite) {
        return RenderType.create("arcaneresearch_starfield_" + type.getName() + (depthWrite ? "_item" : ""),
                DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS,
                256, false, false,
                RenderType.CompositeState.builder()
                        .setShaderState(new RenderStateShard.ShaderStateShard(() -> FxWaveShaders.starfield))
                        .setTextureState(new RenderStateShard.TextureStateShard(
                                TEXTURES.get(type), false, false))
                        .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                        .setCullState(RenderStateShard.NO_CULL)
                        .setWriteMaskState(depthWrite
                                ? RenderStateShard.COLOR_DEPTH_WRITE
                                : RenderStateShard.COLOR_WRITE)
                        .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                        .createCompositeState(false));
    }
}
