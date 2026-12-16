package arcaneresearch.api.capabilities;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.capabilities.EntityCapability;
import arcaneresearch.Arcaneresearch;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class ArcaneresearchCapabilities {
    public static final EntityCapability<IPlayerKnowledge, Void> KNOWLEDGE = EntityCapability.createVoid(
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "knowledge"), IPlayerKnowledge.class);

    @Nullable
    public static IPlayerKnowledge getKnowledge(@Nonnull Player player) {
        return player.getCapability(KNOWLEDGE);
    }



    public static boolean knowsResearch(@Nonnull Player player, @Nonnull String... research) {
        IPlayerKnowledge knowledge = getKnowledge(player);
        if (knowledge == null) return false;
        for (String r : research) {
            if (r.contains("&&")) {
                String[] rr = r.split("&&");
                if (!knowsResearch(player, rr)) return false;
            } else if (r.contains("||")) {
                String[] rr = r.split("\\|\\|");
                boolean anyTrue = false;
                for (String str : rr) {
                    if (knowsResearch(player, str)) {
                        anyTrue = true;
                        break;
                    }
                }
                if (!anyTrue) return false;
            } else {
                if (!knowledge.isResearchKnown(r.trim())) return false;
            }
        }
        return true;
    }

     
    public static boolean knowsResearchStrict(@Nonnull Player player, @Nonnull String... research) {
        IPlayerKnowledge knowledge = getKnowledge(player);
        if (knowledge == null) return false;

        arcaneresearch.common.lib.research.ResearchKeyRules.State state =
                new arcaneresearch.common.lib.research.ResearchKeyRules.State() {
                    @Override
                    public boolean known(String key) {
                        return knowledge.isResearchKnown(key);
                    }

                    @Override
                    public boolean complete(String key) {
                        return knowledge.isResearchComplete(key);
                    }

                    @Override
                    public int stage(String key) {
                        return knowledge.getResearchStage(key);
                    }
                };

        for (String key : research) {
            if (!arcaneresearch.common.lib.research.ResearchKeyRules.matches(key, state)) {
                return false;
            }
        }
        return true;
    }

    public static boolean isResearchKnown(@Nonnull Player player, @Nonnull String researchKey) {
        IPlayerKnowledge knowledge = getKnowledge(player);
        return knowledge != null && knowledge.isResearchKnown(researchKey);
    }

    public static final EntityCapability<IPlayerWarp, Void> WARP = EntityCapability.createVoid(
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "warp"), IPlayerWarp.class);

    @Nullable
    public static IPlayerWarp getWarp(@Nonnull Player player) {
        return player.getCapability(WARP);
    }
}
