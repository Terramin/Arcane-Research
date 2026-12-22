package arcaneresearch.common.container;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.SimpleContainer;
/**
 * Legacy logistics display inventory.
 * <p>
 * Kept as-is: {@link arcaneresearch.common.menu.LogisticsMenu} builds its display container as an
 * anonymous {@code SimpleContainer}, so there is no named current type to delegate to.
 *
 * @deprecated use {@link arcaneresearch.common.menu.LogisticsMenu}.
 */
@Deprecated
public class InventoryLogistics extends SimpleContainer {
    public InventoryLogistics(ContainerListener listener) {
        super(81);
        if (listener != null) {
            addListener(listener);
        }
    }
    @Override
    public int getMaxStackSize() {
        return Integer.MAX_VALUE;
    }
}
