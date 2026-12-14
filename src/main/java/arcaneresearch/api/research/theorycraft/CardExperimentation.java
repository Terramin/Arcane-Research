package arcaneresearch.api.research.theorycraft;

import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import arcaneresearch.api.research.ResearchCategories;

// TODO: Unregistered duplicate of arcaneresearch.common.lib.research.theorycraft.CardExperimentation;
// the common copy guards an empty category array instead of relying on this try/catch. Delete or keep in sync.
public class CardExperimentation extends TheorycraftCard {
    @Override
    public int getInspirationCost() {
        return 2;
    }

    @Override
    public String getLocalizedName() {
        return Component.translatable("card.experimentation.name").getString();
    }

    @Override
    public String getLocalizedText() {
        return Component.translatable("card.experimentation.text").getString();
    }

    @Override
    public boolean activate(Player player, ResearchTableData data) {
        // TODO: The broad catch (Exception) hides real errors; the only expected failure is an empty
        // category array. Check s.length == 0 and drop the try/catch.
        try {
            String[] s = ResearchCategories.researchCategories.keySet().toArray(new String[0]);
            String cat = s[player.getRandom().nextInt(s.length)];
            // TODO: Adds to a random category even if it is blocked (data.categoriesBlocked) or
            // not available; at least skip blocked categories.
            data.addTotal(cat, Mth.nextInt(player.getRandom(), 15, 30));
            data.addTotal("BASICS", Mth.nextInt(player.getRandom(), 1, 10));
        } catch (Exception e) {
            return false;
        }
        return true;
    }
}