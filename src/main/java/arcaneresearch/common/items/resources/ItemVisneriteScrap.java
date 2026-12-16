package arcaneresearch.common.items.resources;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
public class ItemVisneriteScrap extends Item {
    public ItemVisneriteScrap() {
        super(RegistrationId.item(new Item.Properties()).stacksTo(64).fireResistant().rarity(Rarity.COMMON));
    }
}
