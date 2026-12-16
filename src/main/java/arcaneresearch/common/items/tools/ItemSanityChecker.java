package arcaneresearch.common.items.tools;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public class ItemSanityChecker extends Item {
    public ItemSanityChecker() {
        super(RegistrationId.item(RegistrationId.item(new Properties())).stacksTo(1).rarity(Rarity.UNCOMMON));
    }
}