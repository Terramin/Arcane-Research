package arcaneresearch.common.lib.crafting;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.items.resources.ItemCrystalEssence;
import arcaneresearch.init.ModItems;
import java.util.ArrayList;






public class RecipeMagicDust implements CraftingRecipe {

    public RecipeMagicDust(Identifier id) {
    }

    public static NonNullList<Ingredient> ingredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(Ingredient.of(Items.BOWL));
        list.add(Ingredient.of(Items.FLINT));
        list.add(Ingredient.of(Items.REDSTONE));
        list.add(new CrystalAspectIngredient(Aspect.AIR).toVanilla());
        list.add(new CrystalAspectIngredient(Aspect.FIRE).toVanilla());
        list.add(new CrystalAspectIngredient(Aspect.WATER).toVanilla());
        return list;
    }

    public NonNullList<Ingredient> getIngredients() {
        return ingredients();
    }

    @Override
    public boolean matches(CraftingInput inv, Level level) {
        boolean bowl = false;
        boolean flint = false;
        boolean redstone = false;
        ArrayList<String> crystals = new ArrayList<>();
        for (int i = 0; i < inv.size(); ++i) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.is(Items.BOWL) && !bowl) {
                bowl = true;
            } else if (stack.is(Items.FLINT) && !flint) {
                flint = true;
            } else if (stack.is(Items.REDSTONE) && !redstone) {
                redstone = true;
            } else if (stack.getItem() instanceof ItemCrystalEssence ice) {
                AspectList aspects = ice.getAspects(stack);
                if (aspects == null || aspects.size() == 0 || crystals.size() >= 3) {
                    return false;
                }
                String tag = aspects.getAspects()[0].getTag();
                if (crystals.contains(tag)) {
                    return false;
                }
                crystals.add(tag);
            } else {
                return false;
            }
        }
        return bowl && redstone && flint && crystals.size() == 3;
    }

    @Override
    public ItemStack assemble(CraftingInput inv) {
        return new ItemStack(ModItems.SALIS_MUNDUS.get());
    }

    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 6;
    }

    public NonNullList<ItemStack> getRemainingItems(CraftingInput inv) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(inv.size(), ItemStack.EMPTY);
        for (int i = 0; i < remaining.size(); ++i) {
            ItemStack stack = inv.getItem(i);
            ItemStackTemplate remainder = stack.getCraftingRemainder();
            ItemStack rest = remainder == null ? ItemStack.EMPTY : remainder.create();
            if (!stack.isEmpty() && (stack.is(Items.FLINT) || stack.is(Items.BOWL))) {
                ItemStack kept = stack.copy();
                kept.setCount(1);
                rest = kept;
            }
            remaining.set(i, rest);
        }
        return remaining;
    }

    @Override
    public RecipeSerializer<? extends CraftingRecipe> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<CraftingRecipe> getType() {
        return RecipeType.CRAFTING;
    }

    @Override
    public CraftingBookCategory category() {
        return CraftingBookCategory.MISC;
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    public static class Serializer {
        private static final RecipeMagicDust INSTANCE_RECIPE =
                new RecipeMagicDust(Identifier.fromNamespaceAndPath("arcaneresearch", "salis_mundus"));
        public static final RecipeSerializer<RecipeMagicDust> INSTANCE = new RecipeSerializer<>(
                com.mojang.serialization.MapCodec.unit(INSTANCE_RECIPE),
                net.minecraft.network.codec.StreamCodec.unit(INSTANCE_RECIPE));
    }
}
