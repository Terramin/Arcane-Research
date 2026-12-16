package arcaneresearch.common.items.tools.elemental;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.api.ArcaneresearchMaterials;
import arcaneresearch.init.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;

public interface ElementalTool {

     
    ToolMaterial MATERIAL = ArcaneresearchMaterials.TOOLMAT_ELEMENTAL;

    static Item.Properties createProperties() {
        return RegistrationId.item(new Item.Properties()).rarity(Rarity.RARE);
    }

    static boolean canRepair(ItemStack repair) {
        return repair.is(ModItems.THAUMIUM_INGOT.get());
    }
}
