package arcaneresearch.common.lib.research.theorycraft;

import net.minecraft.world.entity.player.Player;
import arcaneresearch.api.research.theorycraft.ResearchTableData;
import arcaneresearch.api.research.theorycraft.TheorycraftCard;

public class CardRiftMonitor extends TheorycraftCard {
    @Override
    public int getInspirationCost() {
        return 1;
    }

    @Override
    public boolean isAidOnly() {
        return true;
    }

    @Override
    public String getResearchCategory() {
        return "ELDRITCH";
    }

    @Override
    public String getLocalizedName() {
        return "card.riftmonitor.name";
    }

    @Override
    public String getLocalizedText() {
        return "card.riftmonitor.text";
    }

    @Override
    public boolean activate(Player player, ResearchTableData data) {
        data.addTotal("ELDRITCH", player.getRandom().nextInt(21) + 20);
        data.bonusDraws++;
        return true;
    }
}
