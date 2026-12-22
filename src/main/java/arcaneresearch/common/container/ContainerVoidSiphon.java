package arcaneresearch.common.container;

import net.minecraft.world.entity.player.Inventory;
import arcaneresearch.common.menu.VoidSiphonMenu;
import arcaneresearch.common.tiles.crafting.TileVoidSiphon;

/**
 * Compatibility facade for {@link VoidSiphonMenu}.
 *
 * @deprecated use {@link VoidSiphonMenu} directly; this class only delegates to it.
 */
@Deprecated
public class ContainerVoidSiphon extends VoidSiphonMenu {
    public ContainerVoidSiphon(Inventory playerInventory, TileVoidSiphon tileEntity) {
        super(containerIdOf(playerInventory), playerInventory, tileEntity);
    }

    private static int containerIdOf(Inventory inv) {
        return inv.player.containerMenu.containerId;
    }
}
