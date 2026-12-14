package arcaneresearch.api.research;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ScanItem implements IScanThing {
    private final String research;
    private final ItemStack stack;

    public ScanItem(String research, ItemStack stack) {
        this.research = research;
        this.stack = stack.copy();
    }

    @Override
    public boolean checkThing(Player player, Object obj) {
        if (obj == null) return false;
        ItemStack target = ItemStack.EMPTY;
        if (obj instanceof ItemStack is) {
            target = is;
        } else if (obj instanceof ItemEntity itemEntity && !itemEntity.getItem().isEmpty()) {
            target = itemEntity.getItem();
        }
        if (target.isEmpty()) return false;
        // TODO: areItemStacksEqualForCrafting ignores count/durability and skips NBT comparison
        //  when the scanned stack has no tag, so NBT-specific registrations match plain items.
        return arcaneresearch.api.ArcaneresearchInvHelper.areItemStacksEqualForCrafting(target, stack);
    }

    @Override
    public String getResearchKey(Player player, Object object) {
        return research;
    }
}
