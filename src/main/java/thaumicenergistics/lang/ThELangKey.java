package thaumicenergistics.lang;

// EN: Translation key holder migrated from the old I18n-based class.
// RU: Хранилище ключей локализации, перенесённое из старого класса на I18n.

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
        return Component.translatable(key, args);
    }
}
