package thaumicenergistics.client.gui.helpers;

// EN: Client-side terminal settings backed by AE2's ConfigManager (SORT_BY / SORT_DIRECTION / VIEW_MODE / TERMINAL_STYLE).
// RU: Клиентские настройки терминала через ConfigManager AE2 (SORT_BY / SORT_DIRECTION / VIEW_MODE / TERMINAL_STYLE).
// EN: The old addon stored part of these server-side and terminal style in ThEConfig; here all view settings are local.
// RU: В старом аддоне часть настроек была серверной, а стиль терминала хранился в ThEConfig; здесь они локальные.
// TODO(GUI-15): terminal style is only kept in memory; persisting it needs a client config outside this GUI scope.
// TODO(GUI-15): стиль терминала живёт только в памяти; сохранение требует клиентского конфига вне этого GUI.

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import appeng.api.config.Setting;
import appeng.api.config.Settings;
import appeng.api.config.SortDir;
import appeng.api.config.SortOrder;
import appeng.api.config.TerminalStyle;
import appeng.api.config.ViewItems;
import appeng.util.ConfigManager;

public final class GuiSettings {
    private static final GuiSettings INSTANCE = new GuiSettings();

    private final ConfigManager config = new ConfigManager(() -> {
        // EN: Each screen re-applies settings when it renders; no extra listener is needed.
        // RU: Каждый экран применяет настройки при отрисовке; дополнительный слушатель не нужен.
    });

    private GuiSettings() {
        config.registerSetting(Settings.SORT_BY, SortOrder.NAME);
        config.registerSetting(Settings.SORT_DIRECTION, SortDir.ASCENDING);
        config.registerSetting(Settings.VIEW_MODE, ViewItems.ALL);
        config.registerSetting(Settings.TERMINAL_STYLE, TerminalStyle.SMALL);
    }

    public static GuiSettings get() {
        return INSTANCE;
    }

    public <T extends Enum<T>> T getSetting(Setting<T> setting) {
        return config.getSetting(setting);
    }

    public TerminalStyle getTerminalStyle() {
        return config.getSetting(Settings.TERMINAL_STYLE);
    }

    /** EN: Cycles a setting, optionally backwards (right click in the old GUI). RU: Циклически меняет настройку, при backwards — назад (как ПКМ в старом GUI). */
    public <T extends Enum<T>> T cycle(Setting<T> setting, boolean backwards, Predicate<T> isValid) {
        List<T> values = new ArrayList<>();
        for (T value : setting.getValues()) {
            if (isValid.test(value)) {
                values.add(value);
            }
        }
        values.sort((first, second) -> Integer.compare(first.ordinal(), second.ordinal()));
        if (values.isEmpty()) {
            return getSetting(setting);
        }
        T current = getSetting(setting);
        int index = values.indexOf(current);
        if (index < 0) {
            index = 0;
        } else {
            index = (index + (backwards ? values.size() - 1 : 1)) % values.size();
        }
        T next = values.get(index);
        config.putSetting(setting, next);
        return next;
    }

    public <T extends Enum<T>> T cycle(Setting<T> setting, boolean backwards) {
        return cycle(setting, backwards, value -> true);
    }

    /** EN: Number of ME rows for the selected terminal style, capped by the available screen space. RU: Число строк ME для выбранного стиля с ограничением по высоте экрана. */
    public static int rowsFor(TerminalStyle style, int screenHeight) {
        int maxRows = Math.max(1, (screenHeight - 114) / 18);
        return switch (style) {
            case SMALL -> Math.min(3, maxRows);
            case MEDIUM -> Math.min(4, maxRows);
            case TALL -> Math.min(6, maxRows);
            case FULL -> maxRows;
        };
    }
}
