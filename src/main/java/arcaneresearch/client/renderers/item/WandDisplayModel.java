package arcaneresearch.client.renderers.item;

import arcaneresearch.api.wands.IFocusHostWand;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

 
public final class WandDisplayModel implements ItemModel {
    private final ItemModel base;
    private final ItemModel staff;

    public WandDisplayModel(ItemModel base, ItemModel staff) {
        this.base = base;
        this.staff = staff;
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver,
                       ItemDisplayContext displayContext, @Nullable ClientLevel level,
                       @Nullable ItemOwner owner, int seed) {
        ItemModel model = item.getItem() instanceof IFocusHostWand wand && wand.isStaff(item)
                ? this.staff : this.base;
        model.update(output, item, resolver, displayContext, level, owner, seed);
    }
}
