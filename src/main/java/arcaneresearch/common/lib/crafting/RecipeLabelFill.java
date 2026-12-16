package arcaneresearch.common.lib.crafting;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.items.consumables.ItemLabel;
import arcaneresearch.common.items.consumables.ItemPhial;
import arcaneresearch.init.ModItems;






public class RecipeLabelFill implements CraftingRecipe {

    public RecipeLabelFill(Identifier id) {
    }

    public static NonNullList<Ingredient> ingredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(Ingredient.of(ModItems.LABEL_BLANK.get()));
        list.add(Ingredient.of(ModItems.PHIAL_FILLED.get()));
        return list;
    }

    public NonNullList<Ingredient> getIngredients() {
        return ingredients();
    }

    @Override
    public boolean matches(CraftingInput inv, Level level) {
        boolean label = false;
        boolean phial = false;
        for (int i = 0; i < inv.size(); ++i) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.is(ModItems.LABEL_BLANK.get()) && !label) {
                label = true;
            } else if (!phial && stack.getItem() instanceof ItemPhial phialItem
                    && !phialItem.isEmpty(stack)) {
                phial = true;
            } else {
                return false;
            }
        }
        return label && phial;
    }

    @Override
    public ItemStack assemble(CraftingInput inv) {
        Aspect aspect = null;
        for (int i = 0; i < inv.size(); ++i) {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() instanceof ItemPhial phial && !phial.isEmpty(stack)) {
                AspectList aspects = phial.getAspects(stack);
                if (aspects != null && aspects.size() > 0) {
                    aspect = aspects.getAspects()[0];
                    break;
                }
            }
        }
        ItemStack out = new ItemStack(ModItems.LABEL_FILLED.get());
        if (aspect != null && out.getItem() instanceof ItemLabel label) {
            label.setAspect(out, aspect);
        }
        return out;
    }

    public NonNullList<ItemStack> getRemainingItems(CraftingInput inv) {
        return NonNullList.withSize(inv.size(), ItemStack.EMPTY);
    }

    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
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
        private static final RecipeLabelFill INSTANCE_RECIPE =
                new RecipeLabelFill(Identifier.fromNamespaceAndPath("arcaneresearch", "label_fill"));
        public static final RecipeSerializer<RecipeLabelFill> INSTANCE = new RecipeSerializer<>(
                com.mojang.serialization.MapCodec.unit(INSTANCE_RECIPE),
                net.minecraft.network.codec.StreamCodec.unit(INSTANCE_RECIPE));
    }
}
