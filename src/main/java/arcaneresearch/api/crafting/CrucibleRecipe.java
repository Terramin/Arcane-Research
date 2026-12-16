package arcaneresearch.api.crafting;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.Ingredient;
import arcaneresearch.api.ArcaneresearchApiHelper;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;

public class CrucibleRecipe implements IArcaneresearchRecipe {
    private final ItemStack recipeOutput;
    private Ingredient catalyst;
    private AspectList aspects;
    private final String research;
    private String group = "";


    public int hash;

    public CrucibleRecipe(String researchKey, ItemStack result, Object catalyst, AspectList aspects) {
        this.recipeOutput = result;
        this.aspects = aspects;
        this.research = researchKey;
        this.catalyst = ArcaneresearchApiHelper.getIngredient(catalyst);
        if (this.catalyst == null) {
            throw new RuntimeException("Invalid crucible recipe catalyst: " + catalyst);
        }
        generateHash();
    }



    private void generateHash() {
        StringBuilder hc = new StringBuilder(research);
        hc.append(recipeOutput.toString());
        if (recipeOutput.has(DataComponents.CUSTOM_DATA)) {
            hc.append(recipeOutput.get(DataComponents.CUSTOM_DATA).copyTag().toString());
        }
        for (Holder<Item> holder : catalyst.items().toList()) {
            ItemStack is = new ItemStack(holder);
            hc.append(is.toString());
            if (is.has(DataComponents.CUSTOM_DATA)) {
                hc.append(is.get(DataComponents.CUSTOM_DATA).copyTag().toString());
            }
        }
        hash = hc.toString().hashCode();
    }

    public boolean matches(AspectList crucibleAspects, ItemStack catalystStack) {
        if (!catalyst.test(catalystStack)) return false;
        if (crucibleAspects == null) return false;
        for (Aspect aspect : aspects.getAspects()) {
            if (crucibleAspects.getAmount(aspect) < aspects.getAmount(aspect)) {
                return false;
            }
        }
        return true;
    }

    public boolean catalystMatches(ItemStack catalystStack) {
        return catalyst.test(catalystStack);
    }

    public AspectList removeMatching(AspectList crucibleAspects) {
        AspectList result = crucibleAspects.copy();
        for (Aspect aspect : aspects.getAspects()) {
            result.remove(aspect, aspects.getAmount(aspect));
        }
        return result;
    }

    public ItemStack getRecipeOutput() {
        return recipeOutput.copy();
    }

    @Override
    public String getResearch() {
        return research;
    }

    public Ingredient getCatalyst() {
        return catalyst;
    }

    public void setCatalyst(Ingredient catalyst) {
        this.catalyst = catalyst;
    }

    public AspectList getAspects() {
        return aspects;
    }

    public void setAspects(AspectList aspects) {
        this.aspects = aspects;
    }

    public String getGroup() {
        return group;
    }

    public CrucibleRecipe setGroup(Identifier location) {
        this.group = location.toString();
        return this;
    }

    public CrucibleRecipe setGroup(String group) {
        this.group = group;
        return this;
    }
}
