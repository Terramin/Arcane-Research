package arcaneresearch.common.container.slot;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
/**
 * Legacy fluid-item ghost slot.
 * <p>
 * Kept as-is: {@link arcaneresearch.common.menu.slot.GhostSlot} has no fluid-handler predicate,
 * so there is no current equivalent to delegate to without changing behavior.
 *
 * @deprecated use {@link arcaneresearch.common.menu.slot.GhostSlot} where a plain ghost slot suffices.
 */
@Deprecated
public class SlotGhostFluid extends SlotGhost {
    public SlotGhostFluid(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
    }
    @Override
    public int getMaxStackSize() {
        return 1;
    }
    @Override
    public boolean mayPlace(ItemStack stack) {
        return !stack.isEmpty()
                && stack.getCapability(Capabilities.Fluid.ITEM, net.neoforged.neoforge.transfer.access.ItemAccess.forStack(stack)) != null;
    }
    @Override
    public boolean mayPickup(Player player) {
        return false;
    }
}
