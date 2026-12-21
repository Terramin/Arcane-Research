package arcaneresearch.discovered.table;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.discovered.note.ItemDiscoveredResearchNote;
import arcaneresearch.api.research.notes.NoteData;

/**
 * Table slot for a note that is not complete yet: a complete note is turned
 * into a discovery by the table and can no longer be inserted.
 */
public class DiscoveredNoteSlot extends Slot {
    private final Player player;

    public DiscoveredNoteSlot(Container container, int slot, int x, int y, Player player) {
        super(container, slot, x, y, Slot.Section.INPUT);
        this.player = player;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (!(stack.getItem() instanceof ItemDiscoveredResearchNote)) {
            return false;
        }
        NoteData data = NoteData.read(stack);
        if (data.isComplete()) {
            return false;
        }
        String key = data.key();
        if (key == null || player == null) {
            return true;
        }
        return !DiscoveredTableResearch.isDiscoverySpent(player, key)
                && !ArcaneresearchCapabilities.isResearchComplete(player, key);
    }
}
