package arcaneresearch.api.crit;

import net.minecraft.world.entity.player.Player;







@FunctionalInterface
public interface ICriticalModifier {




    CritStats modify(Player player, CritStats current);
}
