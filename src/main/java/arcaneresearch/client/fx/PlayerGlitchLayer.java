package arcaneresearch.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.ARGB;
import arcaneresearch.compat.RenderOrder;

 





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
        if (Minecraft.getInstance().gameRenderer.useImprovedTransparency()) {
            return;
        }
        float time = (net.minecraft.util.Util.getMillis() % 3600000L) / 1000.0F;
        long timeFixed = ((long) (time * 1000.0F)) & 0xFFFFFFFFL;
        int light = (int) (timeFixed & 0xFFFFL) | ((int) ((timeFixed >>> 16) & 0xFFFFL) << 16);
        int overlay = Math.round(Math.clamp(amount, 0.0F, 1.0F) * 65535.0F);
        int order = RenderOrder.next(submitNodeCollector, RenderOrder.WORLD);
        submitNodeCollector.order(order).submitModel(
                this.getParentModel(), state, poseStack,
                FxWaveShaders.playerGlitchType(),
                light, overlay, ARGB.white(1.0F), null, state.outlineColor);
    }
}
