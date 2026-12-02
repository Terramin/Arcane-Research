package arcaneresearch.common.items.wands.foci.tainted;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.wands.FocusUpgradeType;
import net.minecraft.resources.ResourceLocation;

public final class TaintedFocusUpgrades {
    public static final FocusUpgradeType antibody = new FocusUpgradeType(
            icon("antibody.png"), "focus.upgrade.antibody.name", "focus.upgrade.antibody.text",
            new AspectList().add(Aspect.FLUX, 1).add(Aspect.LIFE, 1));

    public static final FocusUpgradeType persistent = new FocusUpgradeType(
            icon("persistent.png"), "focus.upgrade.persistent.name", "focus.upgrade.persistent.text",
            new AspectList().add(Aspect.PROTECT, 1).add(Aspect.MOTION, 1).add(Aspect.ENERGY, 1));

    private static ResourceLocation icon(String name) {
        return ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "foci/" + name);
    }

    private TaintedFocusUpgrades() {
    }
}
