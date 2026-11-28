package thaumicenergistics.client.gui.helpers;

// EN: Client-side terminal settings backed by AE2's ConfigManager and persisted to a small JSON file.
// RU: Клиентские настройки терминала через ConfigManager AE2, сохраняются в небольшой JSON-файл.
// EN: The old addon kept terminal style in ThEConfig; this is the 1.20.1 equivalent.
// RU: В старом аддоне стиль терминала хранился в ThEConfig; это аналог для 1.20.1.
// TODO(GUI-15B): search prefixes and per-side settings from the old client config are still not exposed.
// RU: префиксы поиска и настройки по сторонам из старого клиентского конфига пока не доступны.

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import appeng.api.config.Setting;
import appeng.api.config.Settings;
import appeng.api.config.SortDir;
import appeng.api.config.SortOrder;
import appeng.api.config.TerminalStyle;
import appeng.api.config.ViewItems;
import appeng.util.ConfigManager;
import net.minecraftforge.fml.loading.FMLPaths;

public final class GuiSettings {
    private static final GuiSettings INSTANCE = new GuiSettings();
    private static final Gson GSON = new Gson();
    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("thaumicenergistics-client.json");

    private final ConfigManager config = new ConfigManager(() -> {
        // EN: Each screen re-applies settings when it renders; no extra listener is needed.
        // RU: Каждый экран применяет настройки при отрисовке; дополнительный слушатель не нужен.
    });

    private GuiSettings() {
        config.registerSetting(Settings.SORT_BY, SortOrder.NAME);
        config.registerSetting(Settings.SORT_DIRECTION, SortDir.ASCENDING);
        config.registerSetting(Settings.VIEW_MODE, ViewItems.ALL);
        config.registerSetting(Settings.TERMINAL_STYLE, TerminalStyle.SMALL);
        load();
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
        save();
        return next;
    }

    public <T extends Enum<T>> T cycle(Setting<T> setting, boolean backwards) {
        return cycle(setting, backwards, value -> true);
    }

    private void load() {
        try {
            if (!Files.exists(FILE)) {
                return;
            }
            JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            readEnum(root, "sortBy", Settings.SORT_BY);
            readEnum(root, "sortDirection", Settings.SORT_DIRECTION);
            readEnum(root, "viewMode", Settings.VIEW_MODE);
            readEnum(root, "terminalStyle", Settings.TERMINAL_STYLE);
        } catch (Exception ignored) {
            // EN: A missing or malformed file simply means defaults are used.
            // RU: Отсутствующий или повреждённый файл означает использование значений по умолчанию.
        }
    }

    private <T extends Enum<T>> void readEnum(JsonObject root, String key, Setting<T> setting) {
        if (root.has(key)) {
            String name = root.get(key).getAsString();
            for (T value : setting.getValues()) {
                if (value.name().equals(name)) {
                    config.putSetting(setting, value);
                    return;
                }
            }
        }
    }

    private void save() {
        try {
            JsonObject root = new JsonObject();
            root.addProperty("sortBy", getSetting(Settings.SORT_BY).name());
            root.addProperty("sortDirection", getSetting(Settings.SORT_DIRECTION).name());
            root.addProperty("viewMode", getSetting(Settings.VIEW_MODE).name());
            root.addProperty("terminalStyle", getSetting(Settings.TERMINAL_STYLE).name());
            Files.writeString(FILE, GSON.toJson(root));
        } catch (Exception ignored) {
            // EN: Persistence is best-effort; the in-memory values still work.
            // RU: Сохранение выполняется по возможности; значения в памяти продолжают работать.
        }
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
