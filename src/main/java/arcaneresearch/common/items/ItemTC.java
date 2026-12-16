package arcaneresearch.common.items;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public class ItemTC extends Item {
    public ItemTC(Properties properties) {
        super(properties);
    }

    public ItemTC() {
        super(RegistrationId.item(RegistrationId.item(new Properties())));
    }

    public static Properties basicProps() {
        return RegistrationId.item(RegistrationId.item(new Properties()));
    }

    public static Properties unstackable() {
        return RegistrationId.item(RegistrationId.item(new Properties())).stacksTo(1);
    }

    public static Properties toolProps() {
        return RegistrationId.item(RegistrationId.item(new Properties())).stacksTo(1);
    }

    public static Properties uncommonProps() {
        return RegistrationId.item(RegistrationId.item(new Properties())).rarity(Rarity.UNCOMMON);
    }

    public static Properties rareProps() {
        return RegistrationId.item(RegistrationId.item(new Properties())).rarity(Rarity.RARE);
    }

    public static Properties epicProps() {
        return RegistrationId.item(RegistrationId.item(new Properties())).rarity(Rarity.EPIC);
    }
}
