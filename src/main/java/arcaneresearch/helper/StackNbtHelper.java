package arcaneresearch.helper;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
public final class StackNbtHelper {
    private StackNbtHelper() {
    }
    private static CompoundTag tag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }
    public static boolean hasCompound(ItemStack stack, String key) {
        try {
            return stack != null && !stack.isEmpty() && tag(stack).contains(key);
        } catch (Exception e) {
            return false;
        }
    }
    public static CompoundTag getCompound(ItemStack stack, String key) {
        try {
            if (stack == null || stack.isEmpty()) {
                return null;
            }
            CompoundTag root = tag(stack);
            if (root.contains(key)) {
                return root.getCompoundOrEmpty(key);
            }
        } catch (Exception ignored) {
        }
        return null;
    }
    public static CompoundTag getCompoundOrEmpty(ItemStack stack, String key) {
        CompoundTag found = getCompound(stack, key);
        return found == null ? new CompoundTag() : found;
    }
    public static CompoundTag getOrCreateCompound(ItemStack stack, String key) {
        try {
            if (stack == null || stack.isEmpty()) {
                return null;
            }


            CompoundTag[] ref = new CompoundTag[1];
            CustomData.update(DataComponents.CUSTOM_DATA, stack, root -> {
                CompoundTag child = root.contains(key) ? root.getCompoundOrEmpty(key) : new CompoundTag();
                root.put(key, child);
                ref[0] = child;
            });
            return ref[0];
        } catch (Exception e) {
            return null;
        }
    }
    public static void putCompound(ItemStack stack, String key, CompoundTag value) {
        try {
            if (stack == null || stack.isEmpty() || value == null) {
                return;
            }
            CustomData.update(DataComponents.CUSTOM_DATA, stack, root -> root.put(key, value));
        } catch (Exception ignored) {
        }
    }
    public static void removeStackKey(ItemStack stack, String key) {
        try {
            if (stack == null || stack.isEmpty()) {
                return;
            }
            CustomData.update(DataComponents.CUSTOM_DATA, stack, root -> root.remove(key));
        } catch (Exception ignored) {
        }
    }
    public static void copyStackTag(ItemStack from, ItemStack to) {
        try {
            if (from == null || to == null) {
                return;
            }
            CompoundTag root = from.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            if (!root.isEmpty()) {
                CustomData.set(DataComponents.CUSTOM_DATA, to, root);
            }
        } catch (Exception ignored) {
        }
    }
}
