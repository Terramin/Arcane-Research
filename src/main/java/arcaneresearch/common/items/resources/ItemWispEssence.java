package arcaneresearch.common.items.resources;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.IEssentiaContainerItem;
import javax.annotation.Nullable;
public class ItemWispEssence extends Item implements IEssentiaContainerItem {
    public static final int WISP_AMOUNT = 2;
    public ItemWispEssence() {
        super(RegistrationId.item(new Item.Properties()).stacksTo(64));
    }
    public static ItemStack createStack(Item item, Aspect aspect, int count) {
        ItemStack stack = new ItemStack(item, count);
        if (item instanceof ItemWispEssence wisp) {
            wisp.setAspects(stack, new AspectList().add(aspect, WISP_AMOUNT));
        }
        return stack;
    }
    @Nullable
    public static Aspect getAspect(ItemStack stack) {
        if (stack.getItem() instanceof ItemWispEssence wisp) {
            AspectList aspects = wisp.getAspects(stack);
            if (aspects != null && aspects.size() > 0) {
                return aspects.getAspects()[0];
            }
        }
        return null;
    }
    @Override
    public Component getName(ItemStack stack) {
        AspectList aspects = getAspects(stack);
        if (aspects != null && aspects.size() > 0) {
            Aspect aspect = aspects.getAspects()[0];
            return Component.translatable(this.getDescriptionId(), aspect.getName());
        }
        return super.getName(stack);
    }
    @Override
    public AspectList getAspects(ItemStack stack) {
        if (stack.has(DataComponents.CUSTOM_DATA)) {
            AspectList aspects = new AspectList();
            aspects.readFromNBT(stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag());
            return aspects.size() > 0 ? aspects : null;
        }
        return null;
    }
    @Override
    public void setAspects(ItemStack stack, AspectList aspects) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        aspects.writeToNBT(tag);
        CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
    }
    @Override
    public boolean ignoreContainedAspects() {
        return false;
    }
}
