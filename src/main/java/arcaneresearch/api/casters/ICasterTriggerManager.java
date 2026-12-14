package arcaneresearch.api.casters;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface ICasterTriggerManager {
    /**
     * Called when a block trigger registered in {@link CasterTriggerRegistry} fires.
     *
     * @param event the id supplied when the trigger was registered; its meaning is
     *              defined by the manager implementation
     * @return true when the interaction was handled and should consume the click
     */
    boolean performTrigger(Level world, ItemStack casterStack, Player player,
                           BlockPos pos, Direction side, int event);
}
