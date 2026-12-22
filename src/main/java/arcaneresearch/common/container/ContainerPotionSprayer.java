package arcaneresearch.common.container;

import net.minecraft.world.entity.player.Inventory;
import arcaneresearch.common.menu.PotionSprayerMenu;
import arcaneresearch.common.tiles.devices.TilePotionSprayer;

/**
 * Compatibility facade for {@link PotionSprayerMenu}.
 *
 * @deprecated use {@link PotionSprayerMenu} directly; this class only delegates to it.
 */
@Deprecated
public class ContainerPotionSprayer extends PotionSprayerMenu {
    public ContainerPotionSprayer(Inventory playerInventory, TilePotionSprayer tilePotionSprayer) {
        super(containerIdOf(playerInventory), playerInventory, tilePotionSprayer);
    }

    private static int containerIdOf(Inventory inv) {
        return inv.player.containerMenu.containerId;
    }

    /**
     * Legacy name for {@link #getBlockEntity()}.
     */
    public TilePotionSprayer getSprayer() {
        return getBlockEntity();
    }
}
