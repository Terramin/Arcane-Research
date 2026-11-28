package thaumicenergistics.integration.jei;

// EN: JEI plugin stub. The old plugin registered the arcane terminal as a transfer handler/catalyst.
// RU: Заглушка JEI-плагина. Старый плагин регистрировал арканый терминал как transfer handler/catalyst.
// EN: TODO(JEI-01): register categories/recipe handlers once the ArcaneResearch crafting bridge is ported.
// RU: TODO(JEI-01): зарегистрировать категории и обработчики рецептов после переноса крафтового моста.
// EN: TODO(JEI-01B): plugin only loads when JEI is present (mandatory=false in mods.toml).
// RU: TODO(JEI-01B): плагин загружается только при наличии JEI (mandatory=false в mods.toml).

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.resources.ResourceLocation;

import thaumicenergistics.ThaumicEnergistics;
import thaumicenergistics.container.part.EssentiaTerminalMenu;

@JeiPlugin
public final class ThEJEI implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(ThaumicEnergistics.MOD_ID, "jei");
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        // EN: TODO(JEI-02): register ACTRecipeTransferHandler for EssentiaTerminalMenu when arcane crafting works.
        // RU: TODO(JEI-02): зарегистрировать ACTRecipeTransferHandler для EssentiaTerminalMenu после крафта.
        // registration.addRecipeTransferHandler(new ACTRecipeTransferHandler(), EssentiaTerminalMenu.class);
    }
}
