package arcaneresearch.api.golems.seals;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

public interface ISealConfigFilter {
    // TODO: exposes the mutable backing list while getFilterSlot()/setFilterSlot() already provide per-slot access; callers use both - return a read-only view and keep one accessor pair.
    NonNullList<ItemStack> getInv();

    // TODO: NonNullList<Integer> boxes every size and allows null entries; use int[] (or a primitive list) and adapt the packet serialization.
    NonNullList<Integer> getSizes();

    int getFilterSize();

    ItemStack getFilterSlot(int index);

    int getFilterSlotSize(int index);

    void setFilterSlot(int index, ItemStack stack);

    void setFilterSlotSize(int index, int size);

    boolean isBlacklist();

    void setBlacklist(boolean blacklist);

    boolean hasStacksizeLimiters();
}
