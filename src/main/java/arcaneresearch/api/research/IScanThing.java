package arcaneresearch.api.research;

import net.minecraft.world.entity.player.Player;

public interface IScanThing {
    // TODO: raw Object parameter loses type safety (every implementation instanceof-casts); consider a
    // typed context. checkThing/getResearchKey are also always called back-to-back, so they could merge.
    boolean checkThing(Player player, Object obj);

    String getResearchKey(Player player, Object object);

    default void onSuccess(Player player, Object object) {
    }
}
