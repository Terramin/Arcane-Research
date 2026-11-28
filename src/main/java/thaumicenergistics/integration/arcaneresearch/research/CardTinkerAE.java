package thaumicenergistics.integration.arcaneresearch.research;

// EN: Theorycraft card from the old addon, ported to ArcaneResearch's TheorycraftCard.
// RU: Карточка теории из старого аддона, перенесённая на TheorycraftCard из ArcaneResearch.
/** EN: Grants ARTIFICE theory progress when used in theorycraft. RU: Даёт прогресс теории ARTIFICE в теории. */

import arcaneresearch.api.research.theorycraft.ResearchTableData;
import arcaneresearch.api.research.theorycraft.TheorycraftCard;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public final class CardTinkerAE extends TheorycraftCard {
    @Override
    public int getInspirationCost() {
        return 0;
    }

    @Override
    public String getLocalizedName() {
        return Component.translatable("research.thaumicenergistics.card.tinker_ae").getString();
    }

    @Override
    public String getLocalizedText() {
        return Component.translatable("research.thaumicenergistics.card.tinker_ae.text").getString();
    }

    @Override
    public String getResearchCategory() {
        return "ARTIFICE";
    }

    @Override
    public boolean activate(Player player, ResearchTableData data) {
        data.addTotal("ARTIFICE", Mth.nextInt(player.getRandom(), 15, 25));
        return true;
    }
}
