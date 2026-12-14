package arcaneresearch.api.research;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

public interface IScanEventHandler {
    /**
     * @return a scan result, or null when nothing was found; ScanTargets currently
     *         only consumes entity results (type 2)
     */
    @Nullable
    ScanResult scanPhenomena(ItemStack stack, Level level, Player player);
}
