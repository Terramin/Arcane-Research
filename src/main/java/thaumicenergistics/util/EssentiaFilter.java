package thaumicenergistics.util;

// EN: Aspect whitelist/blacklist filter carried by essentia buses and cells.
// RU: Фильтр аспектов (белый/чёрный список) для шин и ячеек эссенции.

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
        aspects.aspects.clear();
        aspects.readFromNBT(tag, "Filter");
        blacklist = tag.getBoolean("Blacklist");
    }
}
