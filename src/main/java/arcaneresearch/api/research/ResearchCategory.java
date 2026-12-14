package arcaneresearch.api.research;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class ResearchCategory {
    // TODO: these bounds are only ever written (ResearchManager.addResearchToCategory),
    // never read, and the 0 defaults make min tracking wrong for positive coordinates;
    // remove them or compute the bounds on demand.
    public int minDisplayColumn;
    public int minDisplayRow;
    public int maxDisplayColumn;
    public int maxDisplayRow;
    public ResourceLocation icon;
    /**
     * Optional item icon. When present it takes precedence over the flat
     * texture {@link #icon}; client code draws it through
     * {@code GuiRenderHelper.renderCategoryIcon}.
     */
    public Supplier<ItemStack> iconItem;
    public ResourceLocation background;
    public ResourceLocation background2;
    public String researchKey;
    public String key;
    public AspectList formula;
    // TODO: HashMap iteration order is unspecified, yet values() drives UI lists and
    // tie-breaking in DiscoveredTableResearch.findMatchingResearch; use LinkedHashMap.
    public Map<String, ResearchEntry> research = new HashMap<>();

    public ResearchCategory(String key, String researchKey, AspectList formula,
                            ResourceLocation icon, ResourceLocation background) {
        this(key, researchKey, formula, icon, background, null);
    }

    public ResearchCategory(String key, String researchKey, AspectList formula,
                            ResourceLocation icon, ResourceLocation background,
                            ResourceLocation background2) {
        this(key, researchKey, formula, icon, background, background2, null);
    }

    public ResearchCategory(String key, String researchKey, AspectList formula,
                            ResourceLocation icon, ResourceLocation background,
                            ResourceLocation background2, Supplier<ItemStack> iconItem) {
        this.key = key;
        this.researchKey = researchKey;
        this.icon = icon;
        this.iconItem = iconItem;
        this.background = background;
        this.background2 = background2;
        this.formula = formula;
    }

    public boolean hasIcon() {
        return !getIconItem().isEmpty() || icon != null;
    }

    public ItemStack getIconItem() {
        ItemStack stack = iconItem != null ? iconItem.get() : ItemStack.EMPTY;
        return stack == null ? ItemStack.EMPTY : stack;
    }

    public int applyFormula(AspectList aspects) {
        return applyFormula(aspects, 1.0D);
    }

    public int applyFormula(AspectList aspects, double mod) {
        if (formula == null) return 0;
        double total = 0.0D;
        for (Aspect aspect : formula.getAspects()) {
            total += mod * mod * aspects.getAmount(aspect) * formula.getAmount(aspect) / 10.0D;
        }
        if (total > 0.0D) {
            total = Math.sqrt(total);
        }
        return Mth.ceil(total);
    }
}
