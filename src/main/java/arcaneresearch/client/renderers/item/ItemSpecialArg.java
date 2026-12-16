package arcaneresearch.client.renderers.item;

import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public record ItemSpecialArg(ItemStack stack, ItemDisplayContext context) {
}
