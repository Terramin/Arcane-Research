package arcaneresearch.common.container.slot;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.lib.crafting.ArcaneresearchCraftingManager;
/**
 * Legacy slot limited to items carrying aspects.
 * <p>
 * Kept as-is: {@link arcaneresearch.common.menu.slot.AspectSlot} is not behavior-equivalent
 * (it checks {@code IEssentiaContainerItem} first and guards empty stacks), so delegating
 * would change which stacks are accepted.
 *
 * @deprecated use {@link arcaneresearch.common.menu.slot.AspectSlot} if the wider predicate is acceptable.
 */
@Deprecated
public class SlotLimitedHasAspects extends Slot {
    public SlotLimitedHasAspects(Container container, int slot, int x, int y) {
        super(container, slot, x, y, Slot.Section.CONTAINER);
    }
    public static boolean hasAspects(ItemStack stack) {
        AspectList tags = ArcaneresearchCraftingManager.getObjectTags(stack);
        return tags != null && tags.size() > 0;
    }
    @Override
    public boolean mayPlace(ItemStack stack) {
        return hasAspects(stack);
    }
}
