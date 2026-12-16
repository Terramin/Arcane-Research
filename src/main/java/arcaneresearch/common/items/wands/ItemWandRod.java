package arcaneresearch.common.items.wands;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import arcaneresearch.api.wands.WandRod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;






public class ItemWandRod extends Item {

    public static final String TAG = "rod";

     
    public static final String[] ROD_TAGS = {
            "greatwood", "obsidian", "silverwood", "ice", "quartz", "reed", "blaze", "bone",
            "greatwood_staff", "obsidian_staff", "silverwood_staff", "ice_staff",
            "quartz_staff", "reed_staff", "blaze_staff", "bone_staff", "primal_staff",
            "ichorcloth", "warpwood", "warpwood_staff"
    };

    public ItemWandRod() {
        super(RegistrationId.item(new Item.Properties()).stacksTo(64));
    }

    public static String getRodTag(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (tag.contains(TAG)) {
            String rod = tag.getStringOr(TAG, "");
            if (!rod.isEmpty()) {
                return rod;
            }
        }
        return null;
    }

    public static WandRod getRod(ItemStack stack) {
        String tag = getRodTag(stack);
        return tag != null ? WandRod.rods.get(tag) : null;
    }

    public static float getRodIndex(ItemStack stack) {
        String tag = getRodTag(stack);
        if (tag != null) {
            for (int i = 0; i < ROD_TAGS.length; i++) {
                if (tag.equals(ROD_TAGS[i])) {
                    return (float) (i + 1);
                }
            }
        }
        return 0.0F;
    }

    public static ItemStack createStack(String rodTag) {
        if (!WandItems.WAND_ROD.isPresent() || rodTag == null) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(WandItems.WAND_ROD.get());
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(TAG, rodTag));
        return stack;
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        String tag = getRodTag(stack);
        if (tag != null) {
            return Component.translatable("item.WandRod." + tag);
        }
        return super.getName(stack);
    }
}
