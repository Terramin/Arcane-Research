package arcaneresearch.client.renderers.entity.mob;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.client.renderers.compat.ARLivingEntityRenderState;
import arcaneresearch.common.entities.monster.mods.ChampionModifier;

public class LayerTainted<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    private static final Identifier TAINT_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "textures/models/taint_fibres.png");

    public LayerTainted(RenderLayerParent<S, M> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight, S state,
                       float yRot, float xRot) {
        if (!(state instanceof ARLivingEntityRenderState arState) || arState.entity == null) {
            return;
        }
        if (ChampionModifier.getChampionId(arState.entity) != 13) {
            return;
        }
        boolean invisible = state.isInvisible;
        submitNodeCollector.submitModel(getParentModel(), state, poseStack,
                RenderTypes.entityTranslucent(TAINT_TEXTURE), invisible ? 0 : packedLight,
                OverlayTexture.NO_OVERLAY, ARGB.colorFromFloat(invisible ? 0.0F : 0.66F, 1.0F, 1.0F, 1.0F),
                null, state.outlineColor);
    }

    @EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
    public static class Setup {
        @SuppressWarnings({"rawtypes", "unchecked"})
        @SubscribeEvent
        public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
            for (net.minecraft.world.entity.player.PlayerModelType skin : event.getSkins()) {
                net.minecraft.client.renderer.entity.LivingEntityRenderer renderer = event.getPlayerRenderer(skin);
                if (renderer != null) {
                    renderer.addLayer(new LayerTainted(renderer));
                }
            }
            for (net.minecraft.world.entity.EntityType<?> type : event.getEntityTypes()) {
                net.minecraft.client.renderer.entity.EntityRenderer<?, ?> r = event.getRenderer(type);
                if (r instanceof net.minecraft.client.renderer.entity.LivingEntityRenderer living) {
                    living.addLayer(new LayerTainted(living));
                }
            }
        }
    }
}
