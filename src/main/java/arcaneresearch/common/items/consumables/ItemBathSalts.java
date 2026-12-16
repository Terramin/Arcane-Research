package arcaneresearch.common.items.consumables;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;






public class ItemBathSalts extends Item {

     
    public static final int ENTITY_LIFESPAN = 200;

    public ItemBathSalts() {
        super(RegistrationId.item(new Item.Properties()));
    }

    @Override
    public int getEntityLifespan(ItemStack itemStack, Level level) {
        return ENTITY_LIFESPAN;
    }
}
