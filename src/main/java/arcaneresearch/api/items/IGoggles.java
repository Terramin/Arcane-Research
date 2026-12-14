package arcaneresearch.api.items;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface IGoggles {
    /**
     * Whether the goggles overlays (aspect tooltips, flux rift info, ...) should be shown.
     *
     * <p>Queried only for equipped items; an item without attached goggles may return false.</p>
     */
    boolean showIngamePopups(ItemStack itemstack, LivingEntity player);
}
