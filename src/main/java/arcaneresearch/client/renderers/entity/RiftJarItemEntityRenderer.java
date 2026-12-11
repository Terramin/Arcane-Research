package arcaneresearch.client.renderers.entity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Item entity renderer for the dropped Rift in a Jar. The vanilla renderer is
 * enough; this subclass exists so the renderer is a mod class like the rest of
 * the entity renderers.
 */
@OnlyIn(Dist.CLIENT)
public class RiftJarItemEntityRenderer extends ItemEntityRenderer {
    public RiftJarItemEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }
}
