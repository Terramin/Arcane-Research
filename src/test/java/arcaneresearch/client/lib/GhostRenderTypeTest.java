package arcaneresearch.client.lib;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arcaneresearch.testutil.TestGame;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.ItemRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Ghost item: additive render pipeline and fade colour")
class GhostRenderTypeTest {

    @Test
    @DisplayName("every ghost item variant blends with SRC_ALPHA/ONE (lightning)")
    void ghostVariantsUseLightningBlend() {
        TestGame.ensureBootstrapped();
        for (ItemRenderPipelineVariant variant : new ItemRenderPipelineVariant[]{
                ItemRenderPipelineVariant.TRANSLUCENT,
                ItemRenderPipelineVariant.TRANSLUCENT_GLINT,
                ItemRenderPipelineVariant.TRANSLUCENT_GLINT_SPECIAL}) {
            ColorTargetState target = GhostRenderTypes.pipeline(variant).getColorTargetStates().get(0);
            BlendFunction blend = target.blendFunction().orElseThrow();
            assertEquals(BlendFunction.LIGHTNING, blend, variant.name());
            assertEquals(BlendFactor.SRC_ALPHA, blend.color().sourceFactor(), variant.name());
            assertEquals(BlendFactor.ONE, blend.color().destFactor(), variant.name());
        }
    }

    @Test
    @DisplayName("the ghost pipeline keeps the vanilla item vertex format")
    void ghostPipelineKeepsItemFormat() {
        TestGame.ensureBootstrapped();
        assertEquals(
                RenderPipelines.item(new RenderPipelines.ItemParameters(
                        ItemRenderPipelineVariant.TRANSLUCENT, null)).getVertexFormatBinding(0),
                GhostRenderTypes.pipeline(ItemRenderPipelineVariant.TRANSLUCENT)
                        .getVertexFormatBinding(0));
        assertNotSame(
                RenderPipelines.item(new RenderPipelines.ItemParameters(
                        ItemRenderPipelineVariant.TRANSLUCENT, null)),
                GhostRenderTypes.pipeline(ItemRenderPipelineVariant.TRANSLUCENT));
    }

    @Test
    @DisplayName("the ghost render type is blended and cached per atlas")
    void ghostRenderTypeIsBlendedAndCached() {
        TestGame.ensureBootstrapped();
        RenderType items = GhostRenderTypes.of(TextureAtlas.LOCATION_ITEMS,
                ItemStackRenderState.FoilType.NONE);
        assertTrue(items.hasBlending());
        assertEquals(items, GhostRenderTypes.of(TextureAtlas.LOCATION_ITEMS,
                ItemStackRenderState.FoilType.NONE));
    }

    @Test
    @DisplayName("fade colour keeps RGB and scales alpha into an explicit ARGB value")
    void fadeColorScalesAlpha() {
        assertEquals(0xFFFFFFFF, GhostTint.fade(-1, 1.0F));
        assertEquals(0x80FF0000, GhostTint.fade(0x80FF0000, 1.0F));
        assertEquals(0x7FFF0000, GhostTint.fade(0xFFFF0000, 0.5F));
        assertEquals(0x00000000, GhostTint.fade(0x00000000, 0.5F));
        assertEquals(0x00FFFFFF, GhostTint.fade(-1, 0.0F));
    }
}
