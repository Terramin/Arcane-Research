package arcaneresearch.common.container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.SimpleContainer;
public class InventoryHandMirror extends SimpleContainer {
    private final AbstractContainerMenu listener;

    public InventoryHandMirror(AbstractContainerMenu listener) {
        super(1);
        this.listener = listener;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (listener != null) {
            listener.slotsChanged(this);
        }
    }
}
