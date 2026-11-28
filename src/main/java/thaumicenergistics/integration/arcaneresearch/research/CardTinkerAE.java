package thaumicenergistics.integration.arcaneresearch.research;

// EN: Theorycraft card from the old addon, ported to ArcaneResearch's TheorycraftCard.
// RU: Карточка теории из старого аддона, перенесённая на TheorycraftCard из ArcaneResearch.
// EN: TODO(TC-04): grant random ThaumicEnergistics research progress on activation.
// RU: TODO(TC-04): при активации выдавать случайный прогресс исследований ThaumicEnergistics.

import arcaneresearch.api.research.theorycraft.ResearchTableData;
import arcaneresearch.api.research.theorycraft.TheorycraftCard;
import net.minecraft.world.entity.player.Player;

public final class CardTinkerAE extends TheorycraftCard {
    @Override
    public int getInspirationCost() {
        return 0;
    }

    @Override
    public String getLocalizedName() {
        // EN: TODO(TC-04B): add translation key "research.thaumicenergistics.card.tinker_ae" to lang files.
        // RU: TODO(TC-04B): добавить ключ перевода в lang-файлы.
        return "research.thaumicenergistics.card.tinker_ae";
    }

    @Override
    public String getLocalizedText() {
        return "research.thaumicenergistics.card.tinker_ae.text";
    }

    @Override
    public boolean activate(Player player, ResearchTableData data) {
        // EN: TODO(TC-04C): use ResearchManager.progressResearch / IPlayerKnowledge here.
        // RU: TODO(TC-04C): использовать ResearchManager.progressResearch / IPlayerKnowledge.
        return false;
    }
}
