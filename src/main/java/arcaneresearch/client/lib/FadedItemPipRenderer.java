package arcaneresearch.client.lib;

import arcaneresearch.Arcaneresearch;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;

/**
 * Renders {@link FadedItemPipState}: the icon is drawn into an off-screen
 * texture with per-vertex alpha and then blitted, because the regular GUI item
 * atlas path has no colour parameter.
 */
@EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
public final class FadedItemPipRenderer extends net.minecraft.client.gui.render.pip.PictureInPictureRenderer<FadedItemPipState> {
    private static final int LIGHT_FULLBRIGHT = 15728880;

    @SubscribeEvent
    public static void onRegisterPipRenderers(RegisterPictureInPictureRenderersEvent event) {
        event.register(FadedItemPipState.class, FadedItemPipRenderer::new);
    }

    @Override
    public Class<FadedItemPipState> getRenderStateClass() {
        return FadedItemPipState.class;
    }

    @Override
    protected float getTranslateY(int height, int guiScale) {
        return height / 2.0f;
    }

    @Override
    protected String getTextureLabel() {
        return "arcaneresearch_faded_item";
    }

    @Override
    protected void renderToTexture(FadedItemPipState state, PoseStack poseStack,
                                   SubmitNodeCollector submitNodeCollector) {
        Minecraft minecraft = Minecraft.getInstance();
        setupLighting(minecraft, state);
        poseStack.scale(1.0F, -1.0F, -1.0F);
        GhostItem.renderFaded(state.stack(), ItemDisplayContext.GUI, state.alpha(), poseStack,
                submitNodeCollector, minecraft.level, LIGHT_FULLBRIGHT);
    }

    private static void setupLighting(Minecraft minecraft, FadedItemPipState state) {
        ItemStackRenderState probe = new ItemStackRenderState();
        minecraft.getItemModelResolver().updateForTopItem(probe, state.stack(),
                ItemDisplayContext.GUI, minecraft.level, null, 0);
        minecraft.gameRenderer.lighting().setupFor(probe.usesBlockLight()
                ? Lighting.Entry.ITEMS_3D : Lighting.Entry.ITEMS_FLAT);
    }
}
