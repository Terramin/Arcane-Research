package arcaneresearch.common.container;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.common.menu.GolemBuilderMenu;
import arcaneresearch.common.tiles.crafting.TileGolemBuilder;

/**
 * Compatibility facade for {@link GolemBuilderMenu}.
 * <p>
 * The legacy {@link #redo} flag is kept and updated exactly where the old implementation set it.
 *
 * @deprecated use {@link GolemBuilderMenu} directly; this class only delegates to it.
 */
@Deprecated
public class ContainerGolemBuilder extends GolemBuilderMenu {
    public static boolean redo = false;

    public ContainerGolemBuilder(Inventory playerInventory, TileGolemBuilder tileEntity) {
        super(containerIdOf(playerInventory), playerInventory, tileEntity);
    }

    private static int containerIdOf(Inventory inv) {
        return inv.player.containerMenu.containerId;
    }

    @Override
    public void clicked(int slotId, int button, ContainerInput clickType, Player player) {
        redo = true;
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public void setItem(int slotId, int stateId, ItemStack stack) {
        redo = true;
        super.setItem(slotId, stateId, stack);
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId == 99) {
            redo = true;
        }
        return super.clickMenuButton(player, buttonId);
    }
}
