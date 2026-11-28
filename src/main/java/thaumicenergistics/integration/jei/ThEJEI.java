package thaumicenergistics.integration.jei;

// EN: JEI plugin stub. The old plugin registered the arcane terminal as a transfer handler/catalyst.
// RU: Заглушка JEI-плагина. Старый плагин регистрировал арканый терминал как transfer handler/catalyst.
// EN: JEI plugin: essentia cell category and arcane matrix recipe transfer.
// RU: Плагин JEI: категория ячеек эссенции и перенос рецепта в арканую матрицу.
// EN: TODO(JEI-DEV-01): JEI's dev classloader does not discover @JeiPlugin in ForgeGradle source sets.
// RU: TODO(JEI-DEV-01): в dev JEI не находит @JeiPlugin в source-set'ах ForgeGradle (в production-jar работает).

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.resources.ResourceLocation;

import thaumicenergistics.ThaumicEnergistics;

@JeiPlugin
public final class ThEJEI implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(ThaumicEnergistics.MOD_ID, "jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new EssentiaCellCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(EssentiaCellCategory.TYPE, EssentiaCellCategory.recipes());
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(new ACTRecipeTransferHandler(), ACTRecipeTransferHandler.recipeType());
    }
}
