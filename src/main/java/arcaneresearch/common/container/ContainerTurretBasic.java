package arcaneresearch.common.container;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.Level;
import arcaneresearch.common.entities.construct.EntityTurretCrossbow;
import arcaneresearch.common.menu.TurretMenu;

/**
 * Compatibility facade for {@link TurretMenu}.
 *
 * @deprecated use {@link TurretMenu} directly; this class only delegates to it.
 */
@Deprecated
public class ContainerTurretBasic extends TurretMenu {
    public ContainerTurretBasic(Inventory playerInventory, Level world, EntityTurretCrossbow turret) {
        super(containerIdOf(playerInventory), playerInventory, turret);
    }

    private static int containerIdOf(Inventory inv) {
        return inv.player.containerMenu.containerId;
    }
}
