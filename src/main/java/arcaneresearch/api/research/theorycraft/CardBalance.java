package arcaneresearch.api.research.theorycraft;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

// TODO: Unregistered duplicate of arcaneresearch.common.lib.research.theorycraft.CardBalance
// (the one TheoryRegistry registers); the copies have diverged (this one lacks isAidOnly() and
// returns translated names). Delete or keep in sync.
public class CardBalance extends TheorycraftCard {
    @Override
    public int getInspirationCost() {
        return 1;
    }

    @Override
    public String getLocalizedName() {
        return Component.translatable("card.balance.name").getString();
    }

    @Override
    public String getLocalizedText() {
        return Component.translatable("card.balance.text").getString();
    }

    // TODO: The total/size aggregation is duplicated in initialize and activate; extract a helper
    // so both guards stay consistent.
    @Override
    public boolean initialize(Player player, ResearchTableData data) {
        int total = 0;
        int size = 0;
        for (String c : data.categoryTotals.keySet()) {
            if (data.categoriesBlocked.contains(c)) continue;
            total += data.categoryTotals.get(c);
            size++;
        }
        return data.categoriesBlocked.size() < data.categoryTotals.size() - 1 && total >= size;
    }

    @Override
    public boolean activate(Player player, ResearchTableData data) {
        int total = 0;
        int size = 0;
        for (String c : data.categoryTotals.keySet()) {
            if (data.categoriesBlocked.contains(c)) continue;
            total += data.categoryTotals.get(c);
            size++;
        }
        if (data.categoriesBlocked.size() >= data.categoryTotals.size() - 1 || total < size) return false;
        for (String category : data.categoryTotals.keySet()) {
            if (data.categoriesBlocked.contains(category)) continue;
            data.categoryTotals.put(category, total / size);
        }
        data.addTotal("BASICS", 5);
        data.penaltyStart++;
        return true;
    }
}