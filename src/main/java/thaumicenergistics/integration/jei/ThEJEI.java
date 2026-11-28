package thaumicenergistics.integration.jei;

// EN: JEI plugin stub. The old plugin registered the arcane terminal as a transfer handler/catalyst.
// RU: Заглушка JEI-плагина. Старый плагин регистрировал арканый терминал как transfer handler/catalyst.
// EN: TODO(JEI-01): register categories/recipe handlers once the ArcaneResearch crafting bridge is ported.
// RU: TODO(JEI-01): зарегистрировать категории и обработчики рецептов после переноса крафтового моста.

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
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
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(new ACTRecipeTransferHandler(), ACTRecipeTransferHandler.recipeType());
    }
}
