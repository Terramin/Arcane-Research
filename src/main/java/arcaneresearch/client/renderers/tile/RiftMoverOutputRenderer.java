package arcaneresearch.client.renderers.tile;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Block entity renderer of the Metaspatial Extruder. */
@OnlyIn(Dist.CLIENT)
public class RiftMoverOutputRenderer extends RiftMoverRenderer {
    public RiftMoverOutputRenderer(BlockEntityRendererProvider.Context context) {
        super(context, RiftMoverModels.Kind.OUTPUT);
    }
}
