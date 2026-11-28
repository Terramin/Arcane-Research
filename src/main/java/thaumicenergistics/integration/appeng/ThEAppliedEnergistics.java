package thaumicenergistics.integration.appeng;

// EN: Entry point for all AE2 integration, replacing the old RV6 ThEAppliedEnergistics.
// RU: Точка входа для всей интеграции с AE2, заменяет старый ThEAppliedEnergistics из RV6.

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
            return;
        }
        registered = true;

        // EN: The custom storage channel of RV6 is now a key type.
        // RU: Кастомный канал хранения из RV6 теперь является типом ключа.
        AEKeyTypes.register(EssentiaKeyType.INSTANCE);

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
    }
}
