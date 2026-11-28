package thaumicenergistics.client.gui.helpers;

// EN: Client-side ME list repository, the 1.20.1 counterpart of the old MERepo (based on AE2's ItemRepo).
// RU: Клиентское хранилище списка ME, аналог старого MERepo (основанного на ItemRepo из AE2).
// EN: Holds GenericStack entries received by PacketMEEssentiaUpdate / PacketMEItemUpdate and applies
// RU: Хранит записи GenericStack из PacketMEEssentiaUpdate / PacketMEItemUpdate и применяет
// EN: search, view mode and sorting before a screen draws them into virtual ME slots.
// RU: поиск, режим отображения и сортировку перед отрисовкой в виртуальные слоты ME.
// EN: CRAFTABLE view falls back to stored entries because the old craftable flag is not in the packet.
// RU: Режим CRAFTABLE использует хранящиеся записи, потому что старый флаг крафта отсутствует в пакете.
// TODO(GUI-04B): send real craftable keys from the server once PacketMEItemUpdate may be extended.
// RU: отправлять настоящие крафтовые ключи с сервера, когда PacketMEItemUpdate можно будет расширить.

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import appeng.api.config.SortDir;
import appeng.api.config.SortOrder;
import appeng.api.config.ViewItems;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;

import thaumicenergistics.integration.appeng.AEEssentiaKey;

public final class MERepo {
    private final List<GenericStack> entries = new ArrayList<>();
    private final List<GenericStack> view = new ArrayList<>();

    private String searchString = "";
    private SortOrder sortOrder = SortOrder.NAME;
    private SortDir sortDir = SortDir.ASCENDING;
    private ViewItems viewMode = ViewItems.ALL;
    private GuiScrollBar scrollBar;

    public void clear() {
        entries.clear();
        view.clear();
    }

    /** EN: Replaces the whole server snapshot with a new one. RU: Заменяет весь серверный снимок новым. */
    public void setStacks(List<GenericStack> stacks) {
        entries.clear();
        for (GenericStack stack : stacks) {
            if (stack != null && stack.what() != null && stack.amount() > 0) {
                entries.add(stack);
            }
        }
        updateView();
    }

    /** EN: Adds or updates a single entry (old postUpdate semantics). RU: Добавляет/обновляет одну запись (как старый postUpdate). */
    public void postUpdate(GenericStack stack) {
        if (stack == null || stack.what() == null) {
            return;
        }
        entries.removeIf(existing -> existing.what().equals(stack.what()));
        if (stack.amount() > 0) {
            entries.add(stack);
        }
        updateView();
    }

    public void updateView() {
        view.clear();
        Pattern pattern = compile(searchString);

        for (GenericStack stack : entries) {
            if (viewMode == ViewItems.STORED && stack.amount() <= 0) {
                continue;
            }
            if (viewMode == ViewItems.CRAFTABLE && stack.amount() <= 0) {
                continue; // EN: Approximate RV6's craftable-only view with stored entries. RU: Приближение: только хранящиеся записи.
            }
            if (pattern != null && !matches(stack, pattern)) {
                continue;
            }
            view.add(stack);
        }

        Comparator<GenericStack> comparator = switch (sortOrder) {
            case AMOUNT -> Comparator.comparingLong(GenericStack::amount);
            case MOD -> Comparator.comparing(stack -> modName(stack.what()));
            default -> Comparator.comparing(stack -> displayName(stack.what()), String.CASE_INSENSITIVE_ORDER);
        };
        if (sortDir == SortDir.DESCENDING) {
            comparator = comparator.reversed();
        }
        view.sort(comparator);
    }

    private static Pattern compile(String search) {
        if (search == null || search.isEmpty()) {
            return null;
        }
        try {
            return Pattern.compile(search, Pattern.CASE_INSENSITIVE);
        } catch (PatternSyntaxException ignored) {
            try {
                return Pattern.compile(Pattern.quote(search), Pattern.CASE_INSENSITIVE);
            } catch (PatternSyntaxException ignoredAgain) {
                return null;
            }
        }
    }

    private static boolean matches(GenericStack stack, Pattern pattern) {
        boolean prefixMatch = matchesPrefix(stack, pattern.pattern());
        if (prefixMatch) {
            return true;
        }
        if (pattern.matcher(displayName(stack.what())).find()) {
            return true;
        }
        // EN: Simple '@mod' / '#aspect' prefixes from the old config; both also match the plain name.
        // RU: Простые префиксы '@mod' / '#aspect' из старого конфига; они тоже ищутся по имени.
        return pattern.matcher(modName(stack.what())).find();
    }

    private static boolean matchesPrefix(GenericStack stack, String raw) {
        if (raw.startsWith("@")) {
            return raw.substring(1).isEmpty() || displayName(stack.what()).toLowerCase().contains(raw.substring(1).toLowerCase());
        }
        if (raw.startsWith("#")) {
            String tag = raw.substring(1).toLowerCase();
            AEKey key = stack.what();
            return key instanceof AEEssentiaKey essentia
                    && essentia.getAspect().getTag().toLowerCase().contains(tag);
        }
        return false;
    }

    /** EN: Entry under a virtual slot index, taking the current scroll offset into account. RU: Запись под индексом виртуального слота с учётом прокрутки. */
    public GenericStack getReferenceStack(int index) {
        int offset = 0;
        if (scrollBar != null) {
            int maxOffset = Math.max(0, (view.size() + 8) / 9 - scrollBar.getRows());
            offset = Math.max(Math.min(scrollBar.getCurrentPosition(), maxOffset), 0) * 9;
        }
        int actual = index + offset;
        return actual >= 0 && actual < view.size() ? view.get(actual) : null;
    }

    public int size() {
        return view.size();
    }

    public void setScrollBar(GuiScrollBar scrollBar) {
        this.scrollBar = scrollBar;
    }

    public GuiScrollBar getScrollBar() {
        return scrollBar;
    }

    public void setSearchString(String searchString) {
        this.searchString = searchString == null ? "" : searchString;
        updateView();
    }

    public String getSearchString() {
        return searchString;
    }

    public void setSortOrder(SortOrder sortOrder) {
        this.sortOrder = sortOrder;
        updateView();
    }

    public SortOrder getSortOrder() {
        return sortOrder;
    }

    public void setSortDir(SortDir sortDir) {
        this.sortDir = sortDir;
        updateView();
    }

    public SortDir getSortDir() {
        return sortDir;
    }

    public void setViewMode(ViewItems viewMode) {
        this.viewMode = viewMode;
        updateView();
    }

    public ViewItems getViewMode() {
        return viewMode;
    }

    /** EN: Recalculates the scrollbar range for the given number of visible rows. RU: Пересчитывает диапазон ползунка под число видимых строк. */
    public void updateScroll(int rows) {
        if (scrollBar == null) {
            return;
        }
        scrollBar.setRows(rows);
        scrollBar.setRange(0, (view.size() + 8) / 9 - rows, Math.max(1, rows / 6));
    }

    /** EN: Display name fallback: aspect keys use the readable aspect name instead of an unresolved translation key. RU: Имя: для аспектов берётся читаемое имяAspect, а не неразрешённый ключ локализации. */
    public static String displayName(AEKey key) {
        if (key instanceof AEEssentiaKey essentia) {
            return essentia.getAspect().getName();
        }
        return key.getDisplayName().getString();
    }

    private static String modName(AEKey key) {
        if (key instanceof AEEssentiaKey) {
            return "thaumicenergistics";
        }
        return key.getId().getNamespace();
    }
}
