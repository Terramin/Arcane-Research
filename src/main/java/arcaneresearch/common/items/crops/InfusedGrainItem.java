package arcaneresearch.common.items.crops;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.IEssentiaContainerItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** Harvested grain, tagged with the aspect of the crop it came from. */
public final class InfusedGrainItem extends Item implements IEssentiaContainerItem {
    private static final String ASPECT = "grainAspect";

    public InfusedGrainItem() {
        super(new Properties());
    }

    public static InfusedGrainItem get() {
        return (InfusedGrainItem) arcaneresearch.init.ModItems.INFUSED_GRAIN.get();
    }

    public static ItemStack stackFor(Aspect aspect) {
        ItemStack stack = new ItemStack(get());
        AspectList list = new AspectList().add(aspect == null ? Aspect.AIR : aspect, 1);
        CompoundTag tag = new CompoundTag();
        list.writeToNBT(tag);
        stack.getOrCreateTag().put(ASPECT, tag);
        return stack;
    }

    public static Aspect getAspect(ItemStack stack) {
        if (!stack.hasTag() || !stack.getTag().contains(ASPECT)) {
            return Aspect.AIR;
        }
        AspectList list = new AspectList();
        list.readFromNBT(stack.getTag().getCompound(ASPECT));
        Aspect[] aspects = list.getAspects();
        return aspects.length == 0 ? Aspect.AIR : aspects[0];
    }

    @Override
    public AspectList getAspects(ItemStack stack) {
        return new AspectList().add(getAspect(stack), 1);
    }

    @Override
    public void setAspects(ItemStack stack, AspectList aspects) {
        Aspect[] values = aspects.getAspects();
        if (values.length > 0) {
            stackFor(values[0]);
        }
    }

    @Override
    public boolean ignoreContainedAspects() {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        Aspect aspect = getAspect(stack);
        tooltip.add(Component.translatable("tc.aspect." + aspect.getTag())
                .withStyle(style -> style.withColor(aspect.getColor())));
    }
}
