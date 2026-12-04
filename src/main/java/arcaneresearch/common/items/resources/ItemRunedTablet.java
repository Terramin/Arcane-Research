package arcaneresearch.common.items.resources;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

/**
 * Runed Tablet / Рунная табличка - TC Eldritch Object type 2. Used to open Eldritch Locks.
 */
public class ItemRunedTablet extends Item {
    public ItemRunedTablet() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    }
}
