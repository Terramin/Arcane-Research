package thaumicenergistics.util;

// EN: Logging facade migrated from the old log4j wrapper.
// RU: Фасад логирования, перенесённый из старой обёртки log4j.

import org.slf4j.Logger;

import static thaumicenergistics.ThaumicEnergistics.LOGGER;

public final class ThELog {
    private ThELog() {
    }

    public static Logger logger() {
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
        LOGGER.debug(message);
    }
}
