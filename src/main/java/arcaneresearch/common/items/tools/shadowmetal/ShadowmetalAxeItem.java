package arcaneresearch.common.items.tools.shadowmetal;

import arcaneresearch.common.items.tainted.TaintedItems;
import arcaneresearch.common.items.tainted.TaintedMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ShadowmetalAxeItem extends Item implements ShadowmetalTool {
    public ShadowmetalAxeItem() {
        super(ShadowmetalTool.createProperties()
                .axe(TaintedMaterials.TOOL_SHADOW, 6.0F, -3.1F)
                .repairable(TaintedItems.SHADOWMETAL_INGOT.get()));
    }

    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return ShadowmetalTool.canRepair(repair);
    }
}
