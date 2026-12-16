package arcaneresearch.common.items.wands;

import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.wands.WandCap;
import arcaneresearch.api.wands.WandRod;
import arcaneresearch.common.items.wands.ItemWandCap;
import arcaneresearch.common.items.wands.ItemWandRod;
import arcaneresearch.common.items.wands.WandItems;
import arcaneresearch.common.lib.wands.WandRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;








public final class IchorWand {
    public static final String CAP_TAG = "ichor";
    public static final String ROD_TAG = "ichorcloth";

    public static WandCap ichorCap;
    public static WandRod ichorclothRod;

    private static final Identifier MAIN_TAB =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");

    private IchorWand() {
    }

     
    public static synchronized void init() {
        if (ichorCap != null && ichorclothRod != null) {
            return;
        }

        WandRegistry.initWands();

        if (ichorCap == null) {
            ItemStack capStack = new ItemStack(WandItems.WAND_CAP.get());
            CustomData.update(DataComponents.CUSTOM_DATA, capStack, tag -> tag.putString(ItemWandCap.TAG, CAP_TAG));
            ichorCap = new WandCap(CAP_TAG, 0.7F, 4, capStack, 10,
                    Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "item/wand/cap_ichor_mat"));
            ichorCap.setRechargeMultiplier(3.5F);
        }
        if (ichorclothRod == null) {
            ichorclothRod = new WandRod(ROD_TAG, 1000, ItemWandRod.createStack(ROD_TAG), 10,
                    Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "item/wand/rod_ichorcloth_mat"));
        }
    }

    private static boolean rodItemPresent() {
        return WandItems.WAND_ROD.isPresent();
    }

}
