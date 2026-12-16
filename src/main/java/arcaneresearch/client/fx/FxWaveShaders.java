package arcaneresearch.client.fx;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

 






public final class FxWaveShaders {
    private FxWaveShaders() {
    }

     


    public static RenderType playerGlitchType(Identifier texture) {
        return RenderTypes.entityTranslucent(texture, true);
    }
}
