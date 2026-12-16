package arcaneresearch.api;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import javax.annotation.Nullable;

public class ArcaneresearchInvHelper {

    public static final int WILDCARD_DAMAGE = 32767;

    public static class InvFilter {
        public boolean igDmg;
        public boolean igNBT;
        public boolean useOre;
        public boolean useMod;
        public boolean relaxedNBT = false;

        public InvFilter(boolean ignoreDamage, boolean ignoreNBT, boolean useOre, boolean useMod) {
            this.igDmg = ignoreDamage;
            this.igNBT = ignoreNBT;
            this.useOre = useOre;
            this.useMod = useMod;
        }

        public InvFilter setRelaxedNBT() {
            this.relaxedNBT = true;
            return this;
        }

        public static final InvFilter STRICT = new InvFilter(false, false, false, false);
        public static final InvFilter BASEORE = new InvFilter(false, false, true, false);
    }

    public static boolean containsMatch(boolean strict, ItemStack[] inputs, java.util.List<ItemStack> targets) {
        for (ItemStack input : inputs) {
            for (ItemStack target : targets) {
                if (strict ? ItemStack.isSameItemSameComponents(target, input)
                        : target.is(input.getItem())) {
                    return true;
                }
            }
        }
        return false;
    }

    @Nullable
    public static ResourceHandler<ItemResource> getItemHandlerAt(Level level, BlockPos pos, Direction side) {
        ResourceHandler<ItemResource> capability = level.getCapability(Capabilities.Item.BLOCK, pos, side);
        if (capability != null) {
            return capability;
        }
        if (level.getBlockEntity(pos) instanceof Container container) {
            return wrapInventory(container, side);
        }
        return null;
    }

    public static ResourceHandler<ItemResource> wrapInventory(Container inventory, Direction side) {
        if (inventory instanceof WorldlyContainer worldly) {
            return new WorldlyContainerWrapper(worldly, side);
        }
        return VanillaContainerWrapper.of(inventory);
    }


    private static CompoundTag getCustomTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static boolean hasCustomTag(ItemStack stack) {
        return stack.has(DataComponents.CUSTOM_DATA);
    }

    public static boolean areItemStackTagsEqualRelaxed(ItemStack prime, ItemStack other) {
        if (prime.isEmpty() && other.isEmpty()) {
            return true;
        }
        if (!prime.isEmpty() && !other.isEmpty()) {
            CompoundTag primeTag = getCustomTag(prime);
            return primeTag.isEmpty() || compareTagsRelaxed(primeTag, getCustomTag(other));
        }
        return false;
    }

    public static boolean compareTagsRelaxed(CompoundTag prime, CompoundTag other) {
        if (prime == null) return true;
        if (other == null) return prime.isEmpty();
        for (String key : prime.keySet()) {
            Tag expected = prime.get(key);
            Tag actual = other.get(key);
            if (actual == null || !actual.equals(expected)) return false;
        }
        return true;
    }

    public static boolean areItemStacksEqualForCrafting(ItemStack stack0, Object input) {
        if (stack0 == null && input != null) return false;
        if (stack0 != null && input == null) return false;
        if (stack0 == null) return true;
        if (input instanceof Object[]) return true;
        if (input instanceof ItemStack other) {
            boolean nbtMatch = !hasCustomTag(stack0) || areItemStackTagsEqualForCrafting(stack0, other);
            if (!nbtMatch) return false;
            return ItemStack.isSameItem(stack0, other);
        }
        return false;
    }

    public static boolean containsTagMatch(ItemStack input, ItemStack target) {
        for (var tag : input.typeHolder().tags().toList()) {
            if (target.is(tag)) {
                return true;
            }
        }
        return false;
    }

    public static boolean areItemsEqual(ItemStack s1, ItemStack s2) {
        if (s1.isDamageableItem() && s2.isDamageableItem()) {
            return s1.is(s2.getItem());
        }
        return ItemStack.isSameItemSameComponents(s1, s2);
    }

    public static boolean areItemStackTagsEqualForCrafting(ItemStack slotItem, ItemStack recipeItem) {
        if (recipeItem == null || slotItem == null) return false;
        if (hasCustomTag(recipeItem) && !hasCustomTag(slotItem)) return false;
        if (!hasCustomTag(recipeItem)) return true;
        CompoundTag recipeTag = getCustomTag(recipeItem);
        CompoundTag slotTag = getCustomTag(slotItem);
        for (String key : recipeTag.keySet()) {
            Tag expected = recipeTag.get(key);
            Tag actual = slotTag.get(key);
            if (actual == null) return false;
            if (!actual.toString().equals(expected.toString())) {
                return false;
            }
        }
        return true;
    }







    public static ItemStack insertStackAt(Level level, BlockPos pos, Direction side, ItemStack stack, boolean simulate) {
        ResourceHandler<ItemResource> inventory = getItemHandlerAt(level, pos, side);
        if (inventory == null || stack.isEmpty()) {
            return stack;
        }
        ItemResource resource = ItemResource.of(stack);
        int inserted;
        if (simulate) {
            try (Transaction tx = Transaction.open(null)) {
                inserted = ResourceHandlerUtil.insertStacking(inventory, resource, stack.getCount(), tx);

            }
        } else {
            inserted = ResourceHandlerUtil.insertStacking(inventory, resource, stack.getCount(), null);
        }
        if (inserted <= 0) {
            return stack.copy();
        }
        ItemStack result = stack.copy();
        result.shrink(inserted);
        return result;
    }

    public static ItemStack hasRoomFor(Level level, BlockPos pos, Direction side, ItemStack stack) {
        ItemStack testStack = insertStackAt(level, pos, side, stack.copy(), true);
        if (testStack.isEmpty()) {
            return stack.copy();
        }
        ItemStack result = stack.copy();
        result.setCount(stack.getCount() - testStack.getCount());
        return result;
    }

    public static boolean hasRoomForSome(Level level, BlockPos pos, Direction side, ItemStack stack) {
        ItemStack testStack = insertStackAt(level, pos, side, stack.copy(), true);
        return stack.isEmpty() || testStack.getCount() != stack.getCount();
    }

    public static boolean hasRoomForAll(Level level, BlockPos pos, Direction side, ItemStack stack) {
        return insertStackAt(level, pos, side, stack.copy(), true).isEmpty();
    }

    public static int countTotalItemsIn(ResourceHandler<ItemResource> inventory, ItemStack stack, InvFilter filter) {
        int count = 0;
        if (inventory != null) {
            for (int slot = 0; slot < inventory.size(); slot++) {
                ItemStack slotStack = inventory.getResource(slot).toStack(inventory.getAmountAsInt(slot));
                if (areItemStacksEqualWithFilter(stack, slotStack, filter)) {
                    count += slotStack.getCount();
                }
            }
        }
        return count;
    }

    public static int countTotalItemsIn(Level level, BlockPos pos, Direction side, ItemStack stack, InvFilter filter) {
        return countTotalItemsIn(getItemHandlerAt(level, pos, side), stack, filter);
    }

    public static boolean areItemStacksEqualWithFilter(ItemStack stack0, ItemStack stack1, InvFilter filter) {
        if (filter == null) filter = InvFilter.STRICT;
        if (stack0 == null && stack1 != null) return false;
        if (stack0 != null && stack1 == null) return false;
        if (stack0 == null) return true;
        if (stack0.isEmpty() && !stack1.isEmpty()) return false;
        if (!stack0.isEmpty() && stack1.isEmpty()) return false;
        if (stack0.isEmpty()) return true;
        if (filter.useMod) {
            String mod0 = stack0.getItem().builtInRegistryHolder().key().identifier().getNamespace();
            String mod1 = stack1.getItem().builtInRegistryHolder().key().identifier().getNamespace();
            return mod0.equals(mod1);
        }
        if (filter.useOre) {
            if (containsTagMatch(stack0, stack1)) {
                return true;
            }
        }
        boolean nbtMatch = true;
        if (!filter.igNBT) {
            if (filter.relaxedNBT) {
                nbtMatch = areItemStackTagsEqualRelaxed(stack0, stack1);
            } else {
                nbtMatch = ItemStack.isSameItemSameComponents(stack0, stack1);
            }
        }
        boolean damageMatch = filter.igDmg ||
                stack0.getDamageValue() == WILDCARD_DAMAGE || stack1.getDamageValue() == WILDCARD_DAMAGE ||
                stack0.getDamageValue() == stack1.getDamageValue() ||
                !stack0.isDamageableItem();
        return stack0.is(stack1.getItem()) && damageMatch && nbtMatch;
    }
}
