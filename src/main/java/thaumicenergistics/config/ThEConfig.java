package thaumicenergistics.config;

// EN: Forge 1.20.1 config spec replacing the old @Config static-field configuration.
// RU: Spec конфигурации Forge 1.20.1 вместо старого @Config со статическими полями.
// EN: TODO(CFG-01): migrate ALL old fields (cell capacities, terminal style, search prefixes, tick ranges).
// RU: TODO(CFG-01): перенести ВСЕ старые поля (ёмкости ячеек, стиль терминала, префиксы поиска, тики шин).
// EN: TODO(CFG-02): register this spec from the mod constructor (ModConfig.Type.COMMON and CLIENT split).
// RU: TODO(CFG-02): зарегистрировать spec в конструкторе мода (ModConfig.Type.COMMON и CLIENT).
// EN: TODO(CFG-03): wire onConfigChanged/reload to AE2 ConfigManager sync in phase 5.
// RU: TODO(CFG-03): подключить onConfigChanged/reload к синхронизации AE2 ConfigManager в фазе 5.

import net.minecraftforge.common.ForgeConfigSpec;

public final class ThEConfig {
    private static final ForgeConfigSpec.Builder COMMON_BUILDER = new ForgeConfigSpec.Builder();
    private static final ForgeConfigSpec.Builder CLIENT_BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue BUS_TICK_MIN = COMMON_BUILDER
            .comment("Minimum ticks between essentia bus transfers", "Минимальное число тиков между передачами эссенции")
            .defineInRange("busTickMin", 4, 1, 64);

    public static final ForgeConfigSpec.IntValue BUS_TICK_MAX = COMMON_BUILDER
            .comment("Maximum ticks between essentia bus transfers", "Максимальное число тиков между передачами эссенции")
            .defineInRange("busTickMax", 64, 1, 256);

    // EN: TODO(CFG-04): old config stored a list of cell capacities; use ForgeConfigSpec.ConfigValue<List<Integer>>.
    // RU: TODO(CFG-04): старый конфиг хранил список ёмкостей ячеек; использовать ConfigValue<List<Integer>>.
    public static final ForgeConfigSpec.ConfigValue<String> CELL_CAPACITIES = COMMON_BUILDER
            .comment("Essentia cell capacities (comma separated)", "Ёмкости ячеек эссенции (через запятую)")
            .define("cellCapacities", "1024,4096,16384,65536");

    public static final ForgeConfigSpec.BooleanValue SEARCH_REQUIRE_PREFIX = CLIENT_BUILDER
            .comment("Require an explicit prefix for @mod and #aspect search", "Требовать явный префикс для поиска @mod и #aspect")
            .define("searchRequirePrefix", false);

    public static final ForgeConfigSpec COMMON_SPEC = COMMON_BUILDER.build();
    public static final ForgeConfigSpec CLIENT_SPEC = CLIENT_BUILDER.build();

    private ThEConfig() {
    }
}
