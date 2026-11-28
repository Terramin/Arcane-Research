package thaumicenergistics.init;

// EN: Registration of AE2 part items. In 1.20.1 a part is simply an Item implementing IPartItem.
// RU: Регистрация предметов-частей AE2. В 1.20.1 часть — это просто Item, реализующий IPartItem.
// EN: TODO(ITEM-06/07/08/09/10): register the remaining 5 old part items (terminals, arcane terminal).
// RU: TODO(ITEM-06/07/08/09/10): зарегистрировать остальные 5 старых предметов-частей (терминалы).
// EN: TODO(INIT-05): call appeng.api.parts.PartModels.registerModels(...) before AE2's pre-init freeze.
// RU: TODO(INIT-05): вызвать appeng.api.parts.PartModels.registerModels(...) до заморозки pre-init в AE2.

import appeng.items.parts.PartItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;

import thaumicenergistics.ThaumicEnergistics;
import thaumicenergistics.part.PartArcaneTerminal;
import thaumicenergistics.part.PartEssentiaExportBus;
import thaumicenergistics.part.PartEssentiaImportBus;
import thaumicenergistics.part.PartEssentiaStorageBus;
import thaumicenergistics.part.PartEssentiaTerminal;

public final class ThEParts {
    private ThEParts() {
    }

    public static final RegistryObject<PartItem<PartEssentiaStorageBus>> ESSENTIA_STORAGE_BUS =
            ThaumicEnergistics.ITEMS.register("essentia_storage_bus",
                    () -> new PartItem<>(new Item.Properties(), PartEssentiaStorageBus.class,
                            PartEssentiaStorageBus::new));

    public static final RegistryObject<PartItem<PartEssentiaImportBus>> ESSENTIA_IMPORT_BUS =
            ThaumicEnergistics.ITEMS.register("essentia_import_bus",
                    () -> new PartItem<>(new Item.Properties(), PartEssentiaImportBus.class,
                            PartEssentiaImportBus::new));

    public static final RegistryObject<PartItem<PartEssentiaExportBus>> ESSENTIA_EXPORT_BUS =
            ThaumicEnergistics.ITEMS.register("essentia_export_bus",
                    () -> new PartItem<>(new Item.Properties(), PartEssentiaExportBus.class,
                            PartEssentiaExportBus::new));

    public static final RegistryObject<PartItem<PartEssentiaTerminal>> ESSENTIA_TERMINAL =
            ThaumicEnergistics.ITEMS.register("essentia_terminal",
                    () -> new PartItem<>(new Item.Properties(), PartEssentiaTerminal.class,
                            PartEssentiaTerminal::new));

    public static final RegistryObject<PartItem<PartArcaneTerminal>> ARCANE_TERMINAL =
            ThaumicEnergistics.ITEMS.register("arcane_terminal",
                    () -> new PartItem<>(new Item.Properties(), PartArcaneTerminal.class,
                            PartArcaneTerminal::new));

    public static void register() {
        // EN: Forces static field initialization (DeferredRegister wiring).
        // RU: Принудительная инициализация статических полей (привязка к DeferredRegister).
        // EN: TODO(INIT-05B): remove this helper once part registration is centralised.
        // RU: TODO(INIT-05B): убрать хелпер после централизации регистрации частей.
    }
}
