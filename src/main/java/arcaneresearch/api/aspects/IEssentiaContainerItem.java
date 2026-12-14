package arcaneresearch.api.aspects;

import net.minecraft.world.item.ItemStack;

/**
 * TODO: document whether get/setAspects copy the list, how empty stacks are
 * handled, and what ignoreContainedAspects() means.
 */
public interface IEssentiaContainerItem {
    AspectList getAspects(ItemStack itemstack);

    void setAspects(ItemStack itemstack, AspectList aspects);

    boolean ignoreContainedAspects();
}
