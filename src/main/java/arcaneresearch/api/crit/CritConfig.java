package arcaneresearch.api.crit;

import net.neoforged.neoforge.common.ModConfigSpec;





public final class CritConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();





    public static final ModConfigSpec.BooleanValue ENABLED = BUILDER
            .comment(
                    "EN: Enable the critical hit system (default: true).",
                    "RU: Включить систему критического удара (по умолчанию: true).",
                    "EN: Set to false to completely disable crit chance and crit damage.",
                    "RU: Установите false, чтобы полностью отключить шанс и урон крита."
            )
            .define("enabled", true);

     
    public static final ModConfigSpec SPEC = BUILDER.build();

    private CritConfig() {
    }








    public static boolean isEnabled() {
        return ENABLED.get();
    }
}
