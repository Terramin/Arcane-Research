package arcaneresearch.common.items.wands;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.wands.WandCap;
import arcaneresearch.api.wands.WandRod;
import arcaneresearch.common.items.wands.ItemWandCap;
import arcaneresearch.common.items.wands.ItemWandRod;
import arcaneresearch.common.items.wands.WandItems;
import arcaneresearch.common.lib.wands.WandRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Ported from KamiFeature.ichorCap()/ichorclothRod(), adapted to Arcaneresearch's
 * single wand_cap / wand_rod items with NBT-selected variants.
 *
 * <p>Tags are lowercased to match the destination mod's wand conventions
 * ({@code ichor} and {@code ichorcloth}).</p>
 */
public final class IchorWand {
    public static final String CAP_TAG = "ichor";
    public static final String ROD_TAG = "ichorcloth";

    public static WandCap ichorCap;
    public static WandRod ichorclothRod;

    private static final ResourceLocation MAIN_TAB =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");

    private IchorWand() {
    }

    /** Idempotent; also called directly if another part ports the research first. */
    public static synchronized void init() {
        if (ichorCap != null && ichorclothRod != null) {
            return;
        }
        // Base caps/rods must exist first so the ichor variants get the next model indices.
        WandRegistry.initWands();

        if (ichorCap == null) {
            ItemStack capStack = new ItemStack(WandItems.WAND_CAP.get());
            capStack.getOrCreateTag().putString(ItemWandCap.TAG, CAP_TAG);
            ichorCap = new WandCap(CAP_TAG, 0.7F, 4, capStack, 10,
                    ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "item/wand/cap_ichor_mat"));
            ichorCap.setRechargeMultiplier(3.5F);
        }
        if (ichorclothRod == null) {
            ichorclothRod = new WandRod(ROD_TAG, 1000, ItemWandRod.createStack(ROD_TAG), 10,
                    ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "item/wand/rod_ichorcloth_mat"));
        }
    }

    private static boolean rodItemPresent() {
        return WandItems.WAND_ROD.isPresent();
    }

}
