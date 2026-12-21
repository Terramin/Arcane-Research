package arcaneresearch.client.renderers.item;

import arcaneresearch.client.renderers.ArcaneRenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;

import java.util.ArrayList;
import java.util.List;

public final class JarItemQuads {
    public static final int LIQUID_TINT = 1;

    /**
     * Same state as the 1.20.1 liquid pass: translucent, culled, depth tested
     * but not depth written, so the glass can never clip the liquid.
     */
    private static final RenderType LIQUID_TYPE =
            ArcaneRenderTypes.translucentTexturedCulled(TextureAtlas.LOCATION_BLOCKS);

    private JarItemQuads() {
    }

    public static boolean isLiquid(BakedQuad quad) {
        return quad.materialInfo().tintIndex() == LIQUID_TINT;
    }

    public static void partition(List<BakedQuad> quads, List<BakedQuad> liquid, List<BakedQuad> glass) {
        for (BakedQuad quad : quads) {
            (isLiquid(quad) ? liquid : glass).add(quad);
        }
    }

    /**
     * Moves the liquid quads to the front of the translucent list and swaps
     * their render type for one that does not write depth. The glass is then
     * drawn afterwards, exactly like the two-pass 1.20.1 jar item renderer.
     */
    public static ItemQuads withLiquidRenderType(ItemQuads quads) {
        if (quads == null || quads.isEmpty()) {
            return quads;
        }
        List<BakedQuad> liquid = new ArrayList<>();
        List<BakedQuad> all = new ArrayList<>();
        for (BakedQuad quad : quads.all()) {
            if (isLiquid(quad)) {
                BakedQuad converted = liquidQuad(quad);
                liquid.add(converted);
                all.add(converted);
            } else {
                all.add(quad);
            }
        }
        if (liquid.isEmpty()) {
            return quads;
        }
        List<BakedQuad> translucent = new ArrayList<>(liquid);
        for (BakedQuad quad : quads.translucent()) {
            if (!isLiquid(quad)) {
                translucent.add(quad);
            }
        }
        List<BakedQuad> solid = new ArrayList<>();
        for (BakedQuad quad : quads.solid()) {
            if (!isLiquid(quad)) {
                solid.add(quad);
            }
        }
        return new ItemQuads(List.copyOf(all), List.copyOf(solid), List.copyOf(translucent));
    }

    private static BakedQuad liquidQuad(BakedQuad quad) {
        BakedQuad.MaterialInfo material = quad.materialInfo();
        BakedQuad.MaterialInfo liquid = new BakedQuad.MaterialInfo(
                material.sprite(), material.layer(), LIQUID_TYPE,
                material.itemGlintRenderType(), material.itemGlintSpecialRenderType(),
                material.tintIndex(), material.shadeDirectionOverride(),
                material.lightEmission(), material.ambientOcclusion());
        return new BakedQuad(
                quad.position0(), quad.position1(), quad.position2(), quad.position3(),
                quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(),
                quad.direction(), liquid, quad.bakedNormals(), quad.bakedColors());
    }
}
