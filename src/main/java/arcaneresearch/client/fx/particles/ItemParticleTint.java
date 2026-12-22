package arcaneresearch.client.fx.particles;

import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Resolves the first item tint layer, the 26.4 replacement for 1.20.1's
 * {@code Minecraft.getItemColors().getColor(stack, 0)}. Item colours are no
 * longer a global registry: they are {@code ItemTintSource}s baked into the
 * item model, so the model is resolved into a capturing render state and the
 * tint layers it produced are read back.
 */
final class ItemParticleTint {
    private ItemParticleTint() {
    }

    /** {@return the ARGB tint for tint index 0, or -1 when the item has none} */
    static int resolve(ItemStack stack) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.level == null || stack == null || stack.isEmpty()) {
            return -1;
        }
        ProbeState probe = new ProbeState();
        minecraft.getItemModelResolver().updateForTopItem(probe, stack,
                ItemDisplayContext.GROUND, minecraft.level, null, 0);
        for (ProbeLayer layer : probe.layers()) {
            IntList tints = layer.tintLayers();
            if (!tints.isEmpty()) {
                return tints.getInt(0);
            }
        }
        return -1;
    }

    private static final class ProbeState extends ItemStackRenderState {
        private final List<ProbeLayer> layers = new ArrayList<>();

        private List<ProbeLayer> layers() {
            return this.layers;
        }

        @Override
        public LayerRenderState newLayer() {
            ProbeLayer layer = new ProbeLayer(this);
            this.layers.add(layer);
            return layer;
        }

        @Override
        public void ensureCapacity(int requestedCount) {
        }

        @Override
        public void setAnimated() {
        }

        @Override
        public void appendModelIdentityElement(Object element) {
        }

        @Override
        public void setOversizedInGui(boolean oversizedInGui) {
        }

        @Override
        public void clear() {
        }
    }

    private static final class ProbeLayer extends ItemStackRenderState.LayerRenderState {
        private ProbeLayer(ItemStackRenderState outer) {
            outer.super();
        }
    }
}
