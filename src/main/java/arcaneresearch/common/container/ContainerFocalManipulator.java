package arcaneresearch.common.container;

import net.minecraft.world.entity.player.Inventory;
import arcaneresearch.common.menu.FocalManipulatorMenu;
import arcaneresearch.common.tiles.crafting.TileFocalManipulator;

/**
 * Compatibility facade for {@link FocalManipulatorMenu}.
 *
 * @deprecated use {@link FocalManipulatorMenu} directly; this class only delegates to it.
 */
@Deprecated
public class ContainerFocalManipulator extends FocalManipulatorMenu {
    public ContainerFocalManipulator(Inventory playerInventory, TileFocalManipulator tile) {
        super(containerIdOf(playerInventory), playerInventory, tile);
    }

    private static int containerIdOf(Inventory inv) {
        return inv.player.containerMenu.containerId;
    }
}
