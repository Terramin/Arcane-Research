package arcaneresearch.common.items.resources;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
public class ItemVoidMetalIngot extends Item {
    public ItemVoidMetalIngot() {
        super(RegistrationId.item(RegistrationId.item(new Properties())).rarity(Rarity.RARE));
    }
}