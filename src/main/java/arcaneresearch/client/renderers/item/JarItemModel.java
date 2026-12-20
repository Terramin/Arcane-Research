package arcaneresearch.client.renderers.item;

import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.geometry.ItemQuads;

public final class JarItemModel extends CustomRendererItemModel {
    public JarItemModel(ItemModel base, SpecialModelRenderer<ItemSpecialArg> specialRenderer) {
        super(base, specialRenderer);
    }

    @Override
    protected ItemQuads processQuads(ItemQuads quads) {
        return JarItemQuads.withLiquidRenderType(quads);
    }
}
