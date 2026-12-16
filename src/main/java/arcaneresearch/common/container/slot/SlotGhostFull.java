package arcaneresearch.common.container.slot;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
@Deprecated
public class SlotGhostFull extends Slot {
    protected int limit;
    public SlotGhostFull(Container container, int slot, int x, int y, int limit) {
        super(container, slot, x, y, Slot.Section.CONTAINER);
        this.limit = Integer.MAX_VALUE;
        this.limit = limit;
    }
    public SlotGhostFull(Container container, int slot, int x, int y) {
        super(container, slot, x, y, Slot.Section.CONTAINER);
        this.limit = Integer.MAX_VALUE;
    }
    @Override
    public int getMaxStackSize() {
        return limit;
    }
    @Override
    public boolean mayPickup(Player player) {
        return false;
    }
    @Override
    public boolean mayPlace(ItemStack stack) {
        return false;
    }
}
