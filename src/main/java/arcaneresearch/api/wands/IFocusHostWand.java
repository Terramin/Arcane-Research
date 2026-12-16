package arcaneresearch.api.wands;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;





public interface IFocusHostWand extends IFocusHost {

    WandRod getRod(ItemStack stack);

    void setRod(ItemStack stack, WandRod rod);

    WandCap getCap(ItemStack stack);

    void setCap(ItemStack stack, WandCap cap);

    boolean isStaff(ItemStack stack);







    default boolean isSceptre(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.getBooleanOr("sceptre", false);
    }

    default void setSceptre(ItemStack stack, boolean sceptre) {
        if (stack.isEmpty()) {
            return;
        }
        if (sceptre) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean("sceptre", true));
        } else if (stack.has(DataComponents.CUSTOM_DATA)) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove("sceptre"));
        }
    }
}
