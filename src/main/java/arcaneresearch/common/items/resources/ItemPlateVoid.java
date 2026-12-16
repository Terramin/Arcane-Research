package arcaneresearch.common.items.resources;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
public class ItemPlateVoid extends Item {
    public ItemPlateVoid() {
        super(RegistrationId.item(RegistrationId.item(new Properties())).rarity(Rarity.RARE));
    }
}