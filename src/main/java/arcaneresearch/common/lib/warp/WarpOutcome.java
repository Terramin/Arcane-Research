package arcaneresearch.common.lib.warp;

import net.minecraft.world.entity.player.Player;







@FunctionalInterface
public interface WarpOutcome {







    void apply(Player player, WarpRoll roll);
}
