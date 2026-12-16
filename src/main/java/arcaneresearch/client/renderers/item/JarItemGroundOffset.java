package arcaneresearch.client.renderers.item;

import net.minecraft.world.item.ItemDisplayContext;

 




public final class JarItemGroundOffset {
     
    public static final float GROUND_LIFT = 0.12F;

    private JarItemGroundOffset() {
    }

    public static float lift(ItemDisplayContext transform) {
        return transform == ItemDisplayContext.GROUND ? GROUND_LIFT : 0.0F;
    }
}
