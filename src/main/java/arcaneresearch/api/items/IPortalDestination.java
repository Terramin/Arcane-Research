package arcaneresearch.api.items;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import arcaneresearch.api.portals.PortalDestination;

public interface IPortalDestination {

    // TODO: Redundant with getSavedDestination(stack) != null; make it a default method built on it,
    //  so implementations cannot drift apart.
    boolean hasSavedPosition(ItemStack stack);

    @Nullable
    PortalDestination getSavedDestination(ItemStack stack);

    // TODO: The boolean result is undocumented and the only implementation always returns true;
    //  document the failure cases or change the return type to void.
    boolean bindPosition(ItemStack stack, Level level, BlockPos pos);
}
