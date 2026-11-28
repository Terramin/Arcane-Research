package thaumicenergistics.config;

// EN: Forge 1.20.1 config spec replacing the old @Config static-field configuration.
// RU: Spec конфигурации Forge 1.20.1 вместо старого @Config со статическими полями.
// EN: NOTE(CFG-03): wire onConfigChanged/reload to AE2 ConfigManager sync in phase 5.
// RU: NOTE(CFG-03): подключить onConfigChanged/reload к синхронизации AE2 ConfigManager в фазе 5.

import java.util.List;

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

    public static final ForgeConfigSpec.ConfigValue<List<? extends Integer>> CELL_CAPACITIES = COMMON_BUILDER
            .comment("Essentia cell capacities", "Ёмкости ячеек эссенции")
            .defineList("cellCapacities", List.of(1024, 4096, 16384, 65536),
                    value -> value instanceof Integer);

    public static final ForgeConfigSpec.BooleanValue SEARCH_REQUIRE_PREFIX = CLIENT_BUILDER
            .comment("Require an explicit prefix for @mod and #aspect search", "Требовать явный префикс для поиска @mod и #aspect")
            .define("searchRequirePrefix", false);

    public static final ForgeConfigSpec COMMON_SPEC = COMMON_BUILDER.build();
    public static final ForgeConfigSpec CLIENT_SPEC = CLIENT_BUILDER.build();

    private ThEConfig() {
    }
}
