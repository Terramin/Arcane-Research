package thaumicenergistics.init;

// EN: Creative tab for the ported addon.
// RU: Креативный таб портированного аддона.
// EN: TODO(INIT-01): old ModGlobals built a tab with the cell icon — recreate the full content list in phase 8.
// RU: TODO(INIT-01): старый ModGlobals создавал таб с иконкой ячейки — восстановить полный список в фазе 8.
// EN: TODO(INIT-01B): add the tab to the mod constructor's DeferredRegister (see ThaumicEnergistics.CREATIVE_TABS).
// RU: TODO(INIT-01B): добавить таб в DeferredRegister в конструкторе мода.

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraftforge.registries.RegistryObject;

import thaumicenergistics.ThaumicEnergistics;

public final class ModCreativeTabs {
    private ModCreativeTabs() {
    }

    // EN: TODO(INIT-01D): remove this helper once all tabs are registered from a dedicated class.
    // RU: TODO(INIT-01D): убрать этот хелпер после регистрации всех табов в отдельном классе.
    public static void init() {
        // Forces static registration.
    }

    public static final RegistryObject<CreativeModeTab> THAUMIC_ENERGISTICS =
            ThaumicEnergistics.CREATIVE_TABS.register("thaumicenergistics", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.thaumicenergistics"))
                    .icon(() -> new ItemStack(ThEItems.ESSENTIA_CELL_1K.get()))
                    .displayItems((parameters, output) -> {
                        // EN: TODO(INIT-01C): add all registered items/blocks/parts here.
                        // RU: TODO(INIT-01C): добавить сюда все зарегистрированные предметы/блоки/части.
                        output.accept(ThEItems.ESSENTIA_CELL_1K.get());
                        output.accept(ThEItems.ESSENTIA_CELL_4K.get());
                        output.accept(ThEItems.ESSENTIA_CELL_16K.get());
                        output.accept(ThEItems.ESSENTIA_CELL_64K.get());
                        // EN: TODO(INIT-01E): add terminals and infusion provider once implemented (phases 4/5).
                        // RU: TODO(INIT-01E): добавить терминалы и провайдер инфузии после реализации (фазы 4/5).
                        output.accept(ThEParts.ESSENTIA_STORAGE_BUS.get());
                        output.accept(ThEParts.ESSENTIA_IMPORT_BUS.get());
                        output.accept(ThEParts.ESSENTIA_EXPORT_BUS.get());
                        output.accept(ThEParts.ESSENTIA_TERMINAL.get());
                        output.accept(ThEParts.ARCANE_TERMINAL.get());
                    })
                    .build());
}
