package arcaneresearch.common.container;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.api.wands.FocusItem;
/**
 * Legacy focus pouch inventory.
 * <p>
 * Kept as-is: {@link arcaneresearch.common.menu.WandPouchInventory} is the current focus pouch storage,
 * but it implements {@code Container} directly instead of extending {@code SimpleContainer}, so a facade
 * would break the inherited {@code SimpleContainer} API.
 *
 * @deprecated use {@link arcaneresearch.common.menu.WandPouchInventory}.
 */
@Deprecated
public class InventoryFocusPouch extends SimpleContainer {
    public InventoryFocusPouch(ContainerListener listener) {
        super(18);
        if (listener != null) {
            addListener(listener);
        }
    }
    @Override
    public int getMaxStackSize() {
        return 1;
    }
    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof FocusItem;
    }
}
