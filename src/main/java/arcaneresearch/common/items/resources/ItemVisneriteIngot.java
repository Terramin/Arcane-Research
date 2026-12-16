package arcaneresearch.common.items.resources;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
public class ItemVisneriteIngot extends Item {
    public ItemVisneriteIngot() {
        super(RegistrationId.item(new Item.Properties()).stacksTo(64).fireResistant().rarity(Rarity.COMMON));
    }
}
