package arcaneresearch.common.items.resources;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.common.items.ItemTCBase;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;

public class PrimordialPearlItem extends ItemTCBase {

    public static final int MAX_DAMAGE = 8;
    /** 1.20.1 registered the pearl as {@code Rarity.EPIC}; keep one constant for the property and the stack override. */
    public static final Rarity RARITY = Rarity.EPIC;
    private static final int MAX_USE_DAMAGE = MAX_DAMAGE - 1;

    public PrimordialPearlItem() {
        super(RegistrationId.item(RegistrationId.item(new Properties()))
                .stacksTo(1)
                .rarity(RARITY)
                .durability(MAX_DAMAGE), "primordial_pearl", "pearl", "nodule", "mote");
    }

    public static int getVariant(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        int damage = stack.getDamageValue();
        if (damage < 3) {
            return 0;
        }
        if (damage < 6) {
            return 1;
        }
        return 2;
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        String suffix = switch (getVariant(stack)) {
            case 1 -> "nodule";
            case 2 -> "mote";
            default -> "pearl";
        };
        return Component.translatable(this.getDescriptionId() + "." + suffix);
    }


    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !hasCraftingRemainingItem(stack)) {
            return ItemStack.EMPTY;
        }
        ItemStack result = stack.copy();
        result.setDamageValue(stack.getDamageValue() + 1);
        return result;
    }

    @Override
    public @Nullable net.minecraft.world.item.ItemStackTemplate getCraftingRemainder(
            net.minecraft.world.item.ItemInstance instance) {
        if (!(instance instanceof ItemStack stack) || !hasCraftingRemainingItem(stack)) {
            return null;
        }
        ItemStack result = stack.copy();
        result.setDamageValue(stack.getDamageValue() + 1);
        return net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(result);
    }

    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getDamageValue() < MAX_USE_DAMAGE;
    }


    public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
        return 0;
    }


    public boolean isRepairable(@NotNull ItemStack stack) {
        return false;
    }


    public boolean isValidRepairItem(@NotNull ItemStack toRepair, @NotNull ItemStack repair) {
        return false;
    }


    public boolean isEnchantable(@NotNull ItemStack stack) {
        return false;
    }


    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return false;
    }


    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return false;
    }


    public int getEnchantmentValue() {
        return 0;
    }


    public @NotNull Rarity getRarity(@NotNull ItemStack stack) {
        return RARITY;
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        return false;
    }
}