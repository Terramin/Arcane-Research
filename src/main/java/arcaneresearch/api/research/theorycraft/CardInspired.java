package arcaneresearch.api.research.theorycraft;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

// TODO: Unregistered duplicate of arcaneresearch.common.lib.research.theorycraft.CardInspired;
// the common copy has null/empty guards this one lacks. Delete or keep in sync.
public class CardInspired extends TheorycraftCard {
    String cat = null;
    int amt;

    @Override
    public CompoundTag serialize() {
        CompoundTag nbt = super.serialize();
        if (cat != null) {
            nbt.putString("cat", cat);
        }
        nbt.putInt("amt", amt);
        return nbt;
    }

    @Override
    public void deserialize(CompoundTag nbt) {
        super.deserialize(nbt);
        cat = nbt.getString("cat");
        amt = nbt.getInt("amt");
    }

    @Override
    public String getResearchCategory() {
        return cat;
    }

    @Override
    public boolean initialize(Player player, ResearchTableData data) {
        if (data.categoryTotals.size() < 1) return false;
        int hVal = 0;
        String hKey = "";
        for (String category : data.categoryTotals.keySet()) {
            int q = data.getTotal(category);
            if (q > hVal) {
                hVal = q;
                hKey = category;
            }
        }
        cat = hKey;
        amt = 10 + (hVal / 2);
        return true;
    }

    @Override
    public int getInspirationCost() {
        return 2;
    }

    @Override
    public String getLocalizedName() {
        return Component.translatable("card.inspired.name").getString();
    }

    @Override
    public String getLocalizedText() {
        return Component.translatable("card.inspired.text", amt, ChatFormatting.BOLD
                + Component.translatable("arcaneresearch.research_category." + cat).getString()
                + ChatFormatting.RESET).getString();
    }

    @Override
    public boolean activate(Player player, ResearchTableData data) {
        // TODO: Only checks cat == null, but deserialize maps a missing key to ""; also check
        // cat.isEmpty() (the common twin does) or addTotal("", amt) creates a bogus category.
        if (cat == null) return false;
        data.addTotal(cat, amt);
        return true;
    }
}