package arcaneresearch.common.lib.crafting;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.crafting.CrucibleRecipe;

import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;











public record CrucibleMatch(Predicate<net.minecraft.world.item.ItemStack> catalyst,
                            AspectList aspects,
                            String research,
                            Supplier<net.minecraft.world.item.ItemStack> output,
                            UnaryOperator<AspectList> remover) {

     
    public CrucibleMatch {
        if (aspects == null) {
            aspects = new AspectList();
        }
    }

     
    public boolean matches(AspectList available, net.minecraft.world.item.ItemStack stack) {
        if (!catalyst.test(stack) || available == null) {
            return false;
        }
        for (Aspect aspect : aspects.getAspects()) {
            if (available.getAmount(aspect) < aspects.getAmount(aspect)) {
                return false;
            }
        }
        return true;
    }

     
    public int visSize() {
        return aspects.visSize();
    }

    public AspectList removeAspects(AspectList available) {
        return remover.apply(available);
    }

     
    public static CrucibleMatch of(CrucibleRecipeType recipe) {
        return new CrucibleMatch(recipe::catalystMatches, recipe.getAspects(), recipe.getResearch(),
                recipe::getResultItem, recipe::removeMatchingAspects);
    }

     
    public static CrucibleMatch of(CrucibleRecipe recipe) {
        return new CrucibleMatch(recipe::catalystMatches, recipe.getAspects(), recipe.getResearch(),
                recipe::getRecipeOutput, recipe::removeMatching);
    }
}
