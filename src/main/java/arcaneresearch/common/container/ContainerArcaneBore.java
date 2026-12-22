package arcaneresearch.common.container;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.Level;
import arcaneresearch.common.entities.construct.EntityArcaneBore;
import arcaneresearch.common.menu.ArcaneBoreMenu;

/**
 * Compatibility facade for {@link ArcaneBoreMenu}.
 *
 * @deprecated use {@link ArcaneBoreMenu} directly; this class only delegates to it.
 */
@Deprecated
public class ContainerArcaneBore extends ArcaneBoreMenu {
    public ContainerArcaneBore(Inventory playerInventory, Level world, EntityArcaneBore bore) {
        super(containerIdOf(playerInventory), playerInventory, bore);
    }

    private static int containerIdOf(Inventory inv) {
        return inv.player.containerMenu.containerId;
    }
}
