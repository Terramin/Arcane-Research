package arcaneresearch.common.items.wands;

import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.capabilities.IPlayerWarp;
import arcaneresearch.api.wands.IWandRodOnUpdate;
import arcaneresearch.api.wands.IFocusHost;
import arcaneresearch.api.wands.WandCap;
import arcaneresearch.api.wands.WandRod;
import arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.common.lib.wands.WandRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class TaintedWands {
    public static final String ROD_WARPWOOD = "warpwood";
    public static final String ROD_WARPWOOD_STAFF = "warpwood_staff";
    public static final String CAP_SHADOWMETAL = "shadowmetal";
    public static final String CAP_CLOTH = "cloth";
    public static final String CAP_CRIMSONCLOTH = "crimsoncloth";
    public static final String CAP_SHADOWCLOTH = "shadowcloth";

    public static WandRod warpwoodRod;
    public static WandRod warpwoodStaffRod;
    public static WandCap shadowmetalCap;
    public static WandCap clothCap;
    public static WandCap crimsonclothCap;
    public static WandCap shadowclothCap;

    private static Identifier rl(String path) {
        return Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    public static synchronized void init() {
        if (warpwoodRod != null) {
            return;
        }
        WandRegistry.initWands();

        IWandRodOnUpdate onUpdate = (stack, player) -> {
            if (player == null || player.tickCount % 200 != 0 || !(stack.getItem() instanceof IFocusHost host)) {
                return;
            }
            IPlayerWarp warpCap = ArcaneresearchCapabilities.getWarp(player);
            int warp = warpCap == null ? 0 : warpCap.get(IPlayerWarp.EnumWarpType.PERMANENT);
            if (warp <= 0) {
                return;
            }
            for (Aspect aspect : new Aspect[]{Aspect.AIR, Aspect.FIRE, Aspect.WATER,
                    Aspect.EARTH, Aspect.ORDER, Aspect.ENTROPY}) {
                host.addVis(stack, aspect, 1, false);
            }
        };

        warpwoodRod = new WandRod(ROD_WARPWOOD, 250, ItemWandRod.createStack(ROD_WARPWOOD), 16, onUpdate,
                rl("item/wand/rod_warpwood_mat"));
        warpwoodStaffRod = new WandRod(ROD_WARPWOOD_STAFF, 500, ItemWandRod.createStack(ROD_WARPWOOD_STAFF), 20,
                onUpdate, rl("item/wand/rod_warpwood_mat"));
        warpwoodStaffRod.setStaff(true);

        shadowmetalCap = cap(CAP_SHADOWMETAL, 0.65F, 0, 12, "cap_shadowmetal_mat", 3.0F);
        clothCap = cap(CAP_CLOTH, 0.97F, 2, 4, "cap_cloth_mat", 1.0F);
        crimsonclothCap = cap(CAP_CRIMSONCLOTH, 0.93F, 3, 5, "cap_crimsoncloth_mat", 1.0F);
        shadowclothCap = cap(CAP_SHADOWCLOTH, 0.93F, 4, 5, "cap_shadowcloth_mat", 1.0F);
    }

    private static WandCap cap(String tag, float discount, int charge, int craftCost,
                               String texture, float rechargeMultiplier) {
        ItemStack stack = new ItemStack(WandItems.WAND_CAP.get());
        CustomData.update(DataComponents.CUSTOM_DATA, stack, nbt -> nbt.putString(ItemWandCap.TAG, tag));
        WandCap cap = new WandCap(tag, discount, charge, stack, craftCost, rl("item/wand/" + texture));
        cap.setRechargeMultiplier(rechargeMultiplier);
        return cap;
    }

    private TaintedWands() {
    }
}
