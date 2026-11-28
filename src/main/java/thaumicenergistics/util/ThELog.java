package thaumicenergistics.util;

// EN: Logging facade migrated from the old log4j wrapper.
// RU: Фасад логирования, перенесённый из старой обёртки log4j.
// EN: TODO(UTIL-06): keep all comments bilingual EN:/RU: as required by COMMENT_CONVENTIONS.md.
// RU: TODO(UTIL-06): все комментарии должны быть двуязычными EN:/RU:according COMMENT_CONVENTIONS.md.
// EN: TODO(UTIL-06B): replace ad-hoc System.out calls found in ported code with these methods.
// RU: TODO(UTIL-06B): заменить System.out в переносимом коде на эти методы.

import org.slf4j.Logger;

import static thaumicenergistics.ThaumicEnergistics.LOGGER;

public final class ThELog {
    private ThELog() {
    }

    public static Logger logger() {
        // EN: TODO(UTIL-06C): expose SLF4J logger directly once all old call sites are migrated.
        // RU: TODO(UTIL-06C): открыть прямой доступ к SLF4J-логгеру после миграции всех вызовов.
        return LOGGER;
    }

    public static void info(String message) {
        LOGGER.info(message);
    }

    public static void warn(String message) {
        LOGGER.warn(message);
    }

    public static void error(String message) {
        LOGGER.error(message);
    }

    public static void debug(String message) {
        // EN: TODO(UTIL-06D): route debug through ArcaneResearch's ArcaneLogger when debug sessions are active.
        // RU: TODO(UTIL-06D): направлять debug в ArcaneLogger из ArcaneResearch во время debug-сессий.
        LOGGER.debug(message);
    }
}
