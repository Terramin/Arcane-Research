package arcaneresearch.common.items.resources;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;




public class ItemRunedTablet extends Item {
    public ItemRunedTablet() {
        super(RegistrationId.item(new Item.Properties()).stacksTo(1).rarity(Rarity.UNCOMMON));
    }
}
