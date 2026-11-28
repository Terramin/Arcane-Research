package thaumicenergistics.item;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** EN: Hidden item that carries an aspect in NBT (used for filter ghost slots). RU: Скрытый предмет с аспектом в NBT. */
public final class ItemDummyAspect extends Item {
    public ItemDummyAspect() {
        super(new Item.Properties());
    }

    public static void setAspect(ItemStack stack, Aspect aspect) {
        AspectList list = new AspectList();
        list.add(aspect, 1);
        list.writeToNBT(stack.getOrCreateTag(), "Aspect");
    }

    public static Aspect getAspect(ItemStack stack) {
        if (!stack.hasTag() || !stack.getTag().contains("Aspect")) {
            return null;
        }
        AspectList list = new AspectList();
        list.readFromNBT(stack.getTag(), "Aspect");
        Aspect[] aspects = list.getAspects();
        return aspects.length == 0 ? null : aspects[0];
    }

    @Override
    public Component getName(ItemStack stack) {
        Aspect aspect = getAspect(stack);
        return aspect != null ? Component.translatable("tc.aspect." + aspect.getTag()) : super.getName(stack);
    }
}
