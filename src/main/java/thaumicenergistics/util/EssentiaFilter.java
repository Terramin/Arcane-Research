package thaumicenergistics.util;

// EN: Aspect whitelist/blacklist filter carried by essentia buses and cells.
// RU: Фильтр аспектов (белый/чёрный список) для шин и ячеек эссенции.
// EN: TODO(UTIL-02): wire the filter into a ghost-slot GUI (phase 5) and PacketEssentiaFilter handler.
// RU: TODO(UTIL-02): подключить фильтр к GUI с ghost-слотами (фаза 5) и обработчику PacketEssentiaFilter.

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import net.minecraft.nbt.CompoundTag;

public final class EssentiaFilter {
    private final AspectList aspects = new AspectList();
    private boolean blacklist;

    public boolean isInFilter(Aspect aspect) {
        if (aspect == null) {
            return false;
        }
        boolean present = aspects.getAmount(aspect) > 0;
        return blacklist ? !present : (aspects.size() == 0 || present);
    }

    public boolean hasAspects() {
        return aspects.size() > 0;
    }

    public void clear() {
        // EN: TODO(UTIL-02D): called on every server slot change — make sure client sync uses the same path.
        // RU: TODO(UTIL-02D): вызывается при каждом изменении слотов на сервере — синхронизация клиента тем же путём.
        aspects.aspects.clear();
    }

    public AspectList getAspects() {
        return aspects;
    }

    public boolean isBlacklist() {
        return blacklist;
    }

    public void setBlacklist(boolean blacklist) {
        this.blacklist = blacklist;
    }

    public CompoundTag toNBT() {
        CompoundTag tag = new CompoundTag();
        aspects.writeToNBT(tag, "Filter");
        tag.putBoolean("Blacklist", blacklist);
        return tag;
    }

    public void fromNBT(CompoundTag tag) {
        // EN: TODO(UTIL-02B): clear the old filter before reading to avoid stale aspects.
        // RU: TODO(UTIL-02B): очищать старый фильтр перед чтением, чтобы не остались старые аспекты.
        aspects.readFromNBT(tag, "Filter");
        blacklist = tag.getBoolean("Blacklist");
    }
}
