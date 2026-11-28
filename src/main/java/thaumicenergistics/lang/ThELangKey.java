package thaumicenergistics.lang;

// EN: Translation key holder migrated from the old I18n-based class.
// RU: Хранилище ключей локализации, перенесённое из старого класса на I18n.
// EN: TODO(LANG-02): reconcile every key with the generated en_us.json / ru_ru.json (1.12 keys were flattened).
// RU: TODO(LANG-02): сверить все ключи с en_us.json / ru_ru.json (ключи 1.12 были «сплющены»).
// EN: TODO(LANG-02B): keys that used to be "tc.research_category.*" belong to ArcaneResearch now.
// RU: TODO(LANG-02B): ключи вида "tc.research_category.*" теперь относятся к ArcaneResearch.

import net.minecraft.network.chat.Component;

public final class ThELangKey {
    private final String key;

    public ThELangKey(String key) {
        this.key = key;
    }

    public String getUnlocalizedKey() {
        return key;
    }

    public Component getLocalized(Object... args) {
        // EN: TODO(LANG-02C): switch to Component.translatable(key, args) with Component arguments once call sites are modernized.
        // RU: TODO(LANG-02C): перейти на Component.translatable(key, args) с аргументами-Component после модернизации вызовов.
        return Component.translatable(key, args);
    }
}
