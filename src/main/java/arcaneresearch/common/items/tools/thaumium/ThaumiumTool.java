package arcaneresearch.common.items.tools.thaumium;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.api.ArcaneresearchMaterials;
import arcaneresearch.init.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;

public interface ThaumiumTool {

     
    ToolMaterial MATERIAL = ArcaneresearchMaterials.TOOLMAT_THAUMIUM;

    static Item.Properties createProperties() {
        return RegistrationId.item(new Item.Properties());
    }

    static boolean canRepair(ItemStack repair) {
        return repair.is(ModItems.THAUMIUM_INGOT.get());
    }
}
