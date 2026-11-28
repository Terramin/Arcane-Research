package thaumicenergistics.integration.appeng;

// EN: Entry point for all AE2 integration, replacing the old RV6 ThEAppliedEnergistics.
// RU: Точка входа для всей интеграции с AE2, заменяет старый ThEAppliedEnergistics из RV6.
// EN: TODO(AE2-01): old code used AEApi.instance().storage().registerStorageChannel(); modern API uses AEKeyTypes.
// RU: TODO(AE2-01): старый код использовал AEApi.instance().storage().registerStorageChannel(); сейчас AEKeyTypes.
// EN: TODO(AE2-27): register ICellHandler / cell models once the essentia cell item is ported (phase 2).
// RU: TODO(AE2-27): зарегистрировать ICellHandler / модели ячеек после переноса предмета ячейки (фаза 2).
// EN: TODO(AE2-28): register AEKeyRendering on the client (separate @Mod.EventBusSubscriber(Dist.CLIENT) class).
// RU: TODO(AE2-28): зарегистрировать AEKeyRendering на клиенте (отдельный класс с Dist.CLIENT).

import appeng.api.parts.PartModels;
import appeng.api.stacks.AEKeyTypes;
import net.minecraft.resources.ResourceLocation;

import thaumicenergistics.ThaumicEnergistics;

public final class ThEAppliedEnergistics {
    private static boolean registered;

    private ThEAppliedEnergistics() {
    }

    /**
     * EN: Must run from the @Mod constructor — AEKeyTypes freezes after registry bootstrap.
     * RU: Должно вызываться из конструктора @Mod — AEKeyTypes замораживается после bootstrap реестров.
     */
    public static void bootstrap() {
        if (registered) {
            // EN: TODO(AE2-29): remove this guard once mod loading order is fully deterministic.
            // RU: TODO(AE2-29): убрать эту защиту после того, как порядок загрузки станет детерминированным.
            return;
        }
        registered = true;

        // EN: The custom storage channel of RV6 is now a key type.
        // RU: Кастомный канал хранения из RV6 теперь является типом ключа.
        AEKeyTypes.register(EssentiaKeyType.INSTANCE);

        // EN: TODO(INIT-05): PartModels must be registered before AE2's pre-init freeze — move earlier if needed.
        // RU: TODO(INIT-05): модели частей нужно зарегистрировать до заморозки pre-init в AE2 — при необходимости перенести.
        for (String part : new String[] {
                "essentia_terminal/base", "essentia_terminal/off", "essentia_terminal/on",
                "arcane_terminal/base", "arcane_terminal/off", "arcane_terminal/on",
                "essentia_import_bus/base", "essentia_import_bus/off", "essentia_import_bus/on",
                "essentia_import_bus/has_channel",
                "essentia_export_bus/base", "essentia_export_bus/off", "essentia_export_bus/on",
                "essentia_export_bus/has_channel",
                "essentia_storage_bus/base", "essentia_storage_bus/off", "essentia_storage_bus/on",
                "essentia_storage_bus/has_channel" }) {
            PartModels.registerModels(ResourceLocation.fromNamespaceAndPath(ThaumicEnergistics.MOD_ID, "part/" + part));
        }

    }

    public static void init() {
        // EN: TODO(AE2-30): StorageCells.addCellHandler(...) is unnecessary for IBasicCellItem cells.
        // RU: TODO(AE2-30): StorageCells.addCellHandler(...) не нужен для ячеек на IBasicCellItem.
        // EN: TODO(AE2-31): implement a MEStorage adapter over IAspectContainer (EssentiaContainerAdapter).
        // RU: TODO(AE2-31): реализовать адаптер MEStorage поверх IAspectContainer (EssentiaContainerAdapter).
    }
}
