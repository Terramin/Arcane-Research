package arcaneresearch.client.renderers.tile;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

 
public class RiftMoverOutputRenderer extends RiftMoverRenderer {
    public RiftMoverOutputRenderer(BlockEntityRendererProvider.Context context) {
        super(context, RiftMoverModels.Kind.OUTPUT);
    }
}
