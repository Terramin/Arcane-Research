package arcaneresearch.debug;

import java.util.EnumSet;
import java.util.Locale;
import java.util.stream.Collectors;








public enum LogLevel {
    TRACE(0),
    DEBUG(1),
    INFO(2),
    WARN(3),
    ERROR(4),
    OFF(5);

    private final int severity;

    LogLevel(int severity) {
        this.severity = severity;
    }

    public int severity() {
        return severity;
    }

     
    public static LogLevel parse(String token) {
        if (token == null) {
            return null;
        }
        String value = token.trim().toUpperCase(Locale.ROOT);
        if ("ALL".equals(value)) {
            return TRACE;
        }
        for (LogLevel level : values()) {
            if (level.name().equals(value)) {
                return level;
            }
        }

        return switch (value) {
            case "0" -> OFF;
            case "1" -> ERROR;
            case "2" -> WARN;
            case "3" -> INFO;
            case "4" -> DEBUG;
            case "5" -> TRACE;
            default -> null;
        };
    }











    public static EnumSet<LogLevel> parseSet(String input) {
        EnumSet<LogLevel> result = EnumSet.noneOf(LogLevel.class);
        if (input == null || input.isBlank()) {
            return result;
        }
        for (String raw : input.split(",")) {
            String token = raw.trim();
            if (token.isEmpty()) {
                continue;
            }
            LogLevel level = parse(token);
            if (level == null) {
                return null;
            }
            if (level == OFF) {
                result.clear();
                return result;
            }
            for (LogLevel candidate : values()) {
                if (candidate != OFF && candidate.severity >= level.severity) {
                    result.add(candidate);
                }
            }
        }
        return result;
    }

     
    public static String names() {
        return java.util.stream.Stream.concat(
                        java.util.Arrays.stream(values()).map(Enum::name),
                        java.util.stream.Stream.of("ALL", "0-5"))
                .collect(Collectors.joining(", "));
    }
}
