package arcaneresearch.common.container;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.SimpleContainer;
@Deprecated
public class InventoryLogistics extends SimpleContainer {
    public InventoryLogistics(net.minecraft.world.inventory.AbstractContainerMenu listener) {
        super(81);

    }
    @Override
    public int getMaxStackSize() {
        return Integer.MAX_VALUE;
    }
}
