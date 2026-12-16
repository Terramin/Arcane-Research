package arcaneresearch.common.lib.research.theorycraft;

import net.minecraft.world.entity.player.Player;
import arcaneresearch.api.research.theorycraft.ResearchTableData;
import arcaneresearch.api.research.theorycraft.TheorycraftCard;

import java.util.List;
import java.util.Random;






public class CardRiftJar extends TheorycraftCard {
    @Override
    public int getInspirationCost() {
        return 1;
    }

    @Override
    public boolean isAidOnly() {
        return true;
    }

    @Override
    public String getLocalizedName() {
        return "card.riftjar.name";
    }

    @Override
    public String getLocalizedText() {
        return "card.riftjar.text";
    }

    @Override
    public boolean activate(Player player, ResearchTableData data) {
        List<String> choices = data.getAvailableCategories(player);
        choices.removeAll(data.categoriesBlocked);
        if (choices.isEmpty()) {
            return false;
        }
        Random random = new Random(getSeed());


        for (int i = 0; i < Math.min(choices.size(), 3); i++) {
            String key = choices.get(random.nextInt(choices.size()));
            data.addTotal(key, random.nextInt(21) + 10);
        }
        data.penaltyStart += 2;
        return true;
    }
}
