package arcaneresearch.common.items.tools.shadowmetal;

import arcaneresearch.common.items.tainted.TaintedItems;
import arcaneresearch.common.items.tainted.TaintedMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ShadowmetalHoeItem extends Item implements ShadowmetalTool {
    public ShadowmetalHoeItem() {
        super(ShadowmetalTool.createProperties()
                .hoe(TaintedMaterials.TOOL_SHADOW, -2.0F, -1.0F)
                .repairable(TaintedItems.SHADOWMETAL_INGOT.get()));
    }

    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return ShadowmetalTool.canRepair(repair);
    }
}
