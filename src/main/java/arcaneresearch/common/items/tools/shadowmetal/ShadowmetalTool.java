package arcaneresearch.common.items.tools.shadowmetal;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.common.items.tainted.TaintedItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

public interface ShadowmetalTool {

    static Item.Properties createProperties() {
        return RegistrationId.item(new Item.Properties()).rarity(Rarity.EPIC).stacksTo(1);
    }

    static Item.Properties toolProperties() {
        return createProperties().repairable(TaintedItems.SHADOWMETAL_INGOT.get());
    }

    static boolean canRepair(ItemStack repair) {
        return !repair.isEmpty() && repair.is(TaintedItems.SHADOWMETAL_INGOT.get());
    }
}
