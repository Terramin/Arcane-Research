package arcaneresearch.api.crafting;

import net.minecraft.world.Container;
import net.minecraft.world.item.crafting.RecipeInput;

public interface IArcaneWorkbench extends Container, RecipeInput {
    @Override
    default int size() {
        return getContainerSize();
    }

    @Override
    default boolean isEmpty() {
        return RecipeInput.super.isEmpty();
    }
}
