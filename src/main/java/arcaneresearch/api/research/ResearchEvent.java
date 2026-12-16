package arcaneresearch.api.research;

import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import arcaneresearch.api.capabilities.IPlayerKnowledge.EnumKnowledgeType;
import arcaneresearch.api.event.ModEventBus;



public class ResearchEvent extends Event {
    private final Player player;

    public ResearchEvent(Player player) {
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }

    public static class Knowledge extends ResearchEvent implements ICancellableEvent {
        public static final ModEventBus<Knowledge> BUS = ModEventBus.create(Knowledge.class);

        private final EnumKnowledgeType type;
        private final ResearchCategory category;
        private final int amount;

        public Knowledge(Player player, EnumKnowledgeType type, ResearchCategory category, int amount) {
            super(player);
            this.type = type;
            this.category = category;
            this.amount = amount;
        }

        public EnumKnowledgeType getType() {
            return type;
        }

        public ResearchCategory getCategory() {
            return category;
        }

        public int getAmount() {
            return amount;
        }
    }

    public static class Research extends ResearchEvent implements ICancellableEvent {
        public static final ModEventBus<Research> BUS = ModEventBus.create(Research.class);

        private final String researchKey;

        public Research(Player player, String researchKey) {
            super(player);
            this.researchKey = researchKey;
        }

        public String getResearchKey() {
            return researchKey;
        }
    }
}
