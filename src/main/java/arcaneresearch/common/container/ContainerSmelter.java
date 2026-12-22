package arcaneresearch.common.container;

import net.minecraft.world.entity.player.Inventory;
import arcaneresearch.common.menu.SmelterMenu;
import arcaneresearch.common.tiles.essentia.TileSmelter;

/**
 * Compatibility facade for {@link SmelterMenu}.
 *
 * @deprecated use {@link SmelterMenu} directly; this class only delegates to it.
 */
@Deprecated
public class ContainerSmelter extends SmelterMenu {
    public ContainerSmelter(Inventory playerInventory, TileSmelter tileEntity) {
        super(containerIdOf(playerInventory), playerInventory, tileEntity);
    }

    private static int containerIdOf(Inventory inv) {
        return inv.player.containerMenu.containerId;
    }
}
