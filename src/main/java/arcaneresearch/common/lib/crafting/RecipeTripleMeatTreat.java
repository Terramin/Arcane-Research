package arcaneresearch.common.lib.crafting;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import arcaneresearch.init.ModItems;
import java.util.ArrayList;






public class RecipeTripleMeatTreat implements CraftingRecipe {

    public RecipeTripleMeatTreat(Identifier id) {
    }

    public static NonNullList<Ingredient> ingredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(Ingredient.of(ModItems.CHUNKS_BEEF.get()));
        list.add(Ingredient.of(ModItems.CHUNKS_CHICKEN.get()));
        list.add(Ingredient.of(ModItems.CHUNKS_PORK.get()));
        list.add(Ingredient.of(Items.SUGAR));
        return list;
    }

    public NonNullList<Ingredient> getIngredients() {
        return ingredients();
    }

    private static boolean isChunk(Item item) {
        return item == ModItems.CHUNKS_BEEF.get()
                || item == ModItems.CHUNKS_CHICKEN.get()
                || item == ModItems.CHUNKS_PORK.get()
                || item == ModItems.CHUNKS_FISH.get()
                || item == ModItems.CHUNKS_RABBIT.get()
                || item == ModItems.CHUNKS_MUTTON.get();
    }

    @Override
    public boolean matches(CraftingInput inv, Level level) {
        boolean sugar = false;
        ArrayList<Item> meats = new ArrayList<>();
        for (int i = 0; i < inv.size(); ++i) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.is(Items.SUGAR)) {
                if (sugar) return false;
                sugar = true;
            } else if (isChunk(stack.getItem())) {
                if (meats.contains(stack.getItem()) || meats.size() >= 3) return false;
                meats.add(stack.getItem());
            } else {
                return false;
            }
        }
        return sugar && meats.size() == 3;
    }

    @Override
    public ItemStack assemble(CraftingInput inv) {
        return new ItemStack(ModItems.TRIPLE_MEAT_TREAT.get());
    }

    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 4;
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
        private static final RecipeTripleMeatTreat INSTANCE_RECIPE =
                new RecipeTripleMeatTreat(Identifier.fromNamespaceAndPath("arcaneresearch", "triple_meat_treat"));
        public static final RecipeSerializer<RecipeTripleMeatTreat> INSTANCE = new RecipeSerializer<>(
                com.mojang.serialization.MapCodec.unit(INSTANCE_RECIPE),
                net.minecraft.network.codec.StreamCodec.unit(INSTANCE_RECIPE));
    }
}
