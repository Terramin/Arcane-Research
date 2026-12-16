package arcaneresearch.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

 





public class PlayerGlitchLayer extends RenderLayer<AvatarRenderState, PlayerModel> {

    public PlayerGlitchLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords,
                       AvatarRenderState state, float yRot, float xRot) {
        float amount = PortalChargeFx.getAmountById(state.id);
        if (amount <= 0.01F) {
            return;
        }
        float time = (net.minecraft.util.Util.getMillis() % 3600000L) / 1000.0F;
        float pulse = 0.5F + 0.5F * Mth.sin(time * 6.0F);
        int color = ARGB.colorFromFloat(0.2F + 0.4F * amount, 1.0F, 0.3F + 0.4F * pulse, 1.0F);
        submitNodeCollector.order(1).submitModel(
                this.getParentModel(), state, poseStack,
                RenderTypes.entityTranslucent(state.skin.body().texturePath(), true),
                lightCoords, OverlayTexture.NO_OVERLAY, color, null, state.outlineColor);
    }
}
