package arcaneresearch.common.items.resources;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.item.Item;
public class ItemMirroredGlass extends Item {
    public ItemMirroredGlass() {
        super(RegistrationId.item(RegistrationId.item(new Properties())).stacksTo(1));
    }
}