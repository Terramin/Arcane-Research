package arcaneresearch.common.container;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.SimpleContainer;
/** Один слот переноса для меню ручного зеркала. */
public class InventoryHandMirror extends SimpleContainer {
    /**
     * @param listener слушатель изменений (обычно меню ручного зеркала)
     */
    public InventoryHandMirror(ContainerListener listener) {
        super(1);
        if (listener != null) {
            addListener(listener);
        }
    }
}
