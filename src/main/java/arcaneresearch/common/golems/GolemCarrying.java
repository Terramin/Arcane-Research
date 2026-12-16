package arcaneresearch.common.golems;

import arcaneresearch.api.golems.EnumGolemTrait;
import arcaneresearch.api.golems.IGolemAPI;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;





public final class GolemCarrying {

    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};

    private GolemCarrying() {
    }

    public static int slotCount(IGolemAPI golem) {
        return golem.getProperties().hasTrait(EnumGolemTrait.HAULER) ? 2 : 1;
    }

    public static ItemStack hold(IGolemAPI golem, ItemStack stack) {
        if (stack.isEmpty()) {
            return stack;
        }
        LivingEntity entity = golem.getGolemEntity();
        int slots = slotCount(golem);
        for (int i = 0; i < slots; i++) {
            EquipmentSlot slot = SLOTS[i];
            ItemStack current = entity.getItemBySlot(slot);
            if (current.isEmpty()) {
                entity.setItemSlot(slot, stack.copy());
                return ItemStack.EMPTY;
            }
            if (ItemStack.isSameItemSameComponents(current, stack) && current.getCount() < current.getMaxStackSize()) {
                int space = current.getMaxStackSize() - current.getCount();
                int toAdd = Math.min(stack.getCount(), space);
                current.grow(toAdd);
                stack.shrink(toAdd);
                if (stack.isEmpty()) {
                    return ItemStack.EMPTY;
                }
            }
        }
        return stack;
    }

    public static ItemStack drop(IGolemAPI golem, @Nullable ItemStack stack) {
        LivingEntity entity = golem.getGolemEntity();
        int slots = slotCount(golem);
        ItemStack result = ItemStack.EMPTY;
        for (int i = 0; i < slots; i++) {
            EquipmentSlot slot = SLOTS[i];
            ItemStack current = entity.getItemBySlot(slot);
            if (current.isEmpty()) {
                continue;
            }
            if (stack == null || stack.isEmpty()) {
                result = current.copy();
                entity.setItemSlot(slot, ItemStack.EMPTY);
                break;
            }
            if (ItemStack.isSameItemSameComponents(current, stack)) {
                int toDrop = Math.min(stack.getCount(), current.getCount());
                result = current.copy();
                result.setCount(toDrop);
                current.shrink(toDrop);
                if (current.isEmpty()) {
                    entity.setItemSlot(slot, ItemStack.EMPTY);
                }
                break;
            }
        }
        compact(golem);
        return result;
    }

    public static int capacity(IGolemAPI golem, ItemStack stack) {
        LivingEntity entity = golem.getGolemEntity();
        int total = 0;
        int slots = slotCount(golem);
        for (int i = 0; i < slots; i++) {
            ItemStack current = entity.getItemBySlot(SLOTS[i]);
            if (current.isEmpty()) {
                total += stack.getMaxStackSize();
            } else if (ItemStack.isSameItemSameComponents(current, stack)) {
                total += current.getMaxStackSize() - current.getCount();
            }
        }
        return total;
    }

    public static boolean canCarry(IGolemAPI golem, ItemStack stack, boolean partial) {
        int amount = capacity(golem, stack);
        return amount > 0 && (partial || amount >= stack.getCount());
    }

    public static boolean isCarrying(IGolemAPI golem, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        LivingEntity entity = golem.getGolemEntity();
        int slots = slotCount(golem);
        for (int i = 0; i < slots; i++) {
            ItemStack current = entity.getItemBySlot(SLOTS[i]);
            if (!current.isEmpty() && ItemStack.isSameItemSameComponents(current, stack)) {
                return true;
            }
        }
        return false;
    }

    public static NonNullList<ItemStack> carried(IGolemAPI golem) {
        LivingEntity entity = golem.getGolemEntity();
        int slots = slotCount(golem);
        NonNullList<ItemStack> stacks = NonNullList.withSize(slots, ItemStack.EMPTY);
        for (int i = 0; i < slots; i++) {
            stacks.set(i, entity.getItemBySlot(SLOTS[i]));
        }
        return stacks;
    }

    public static void dropAll(IGolemAPI golem) {
        LivingEntity entity = golem.getGolemEntity();
        int slots = slotCount(golem);
        for (int i = 0; i < slots; i++) {
            ItemStack stack = entity.getItemBySlot(SLOTS[i]);
            if (!stack.isEmpty()) {
                if (entity.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                    entity.spawnAtLocation(serverLevel, stack.copy(), 0.25f);
                }
                entity.setItemSlot(SLOTS[i], ItemStack.EMPTY);
            }
        }
    }

     
    private static void compact(IGolemAPI golem) {
        if (!golem.getProperties().hasTrait(EnumGolemTrait.HAULER)) {
            return;
        }
        LivingEntity entity = golem.getGolemEntity();
        ItemStack main = entity.getItemBySlot(EquipmentSlot.MAINHAND);
        ItemStack off = entity.getItemBySlot(EquipmentSlot.OFFHAND);
        if (main.isEmpty() && !off.isEmpty()) {
            entity.setItemSlot(EquipmentSlot.MAINHAND, off.copy());
            entity.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        }
    }
}
