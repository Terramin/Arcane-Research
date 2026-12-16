package arcaneresearch.api.lifesteal;

import net.minecraft.world.entity.player.Player;





@FunctionalInterface
public interface ILifestealSource {




    LifestealStats modify(Player player, LifestealStats current);
}
