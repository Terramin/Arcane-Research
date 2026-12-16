package arcaneresearch.common.lib.crafting;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.RecipeMatcher;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.crafting.IArcaneRecipe;
import arcaneresearch.api.crafting.IArcaneWorkbench;
import arcaneresearch.init.ModRecipeTypes;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ShapelessArcaneRecipe implements IArcaneRecipe {
    private final Identifier id;
    private final String group;
    private final NonNullList<Ingredient> ingredients;
    private final ItemStackTemplate result;
    private final int visCost;
    private final AspectList crystals;
    private final String research;

    public ShapelessArcaneRecipe(Identifier id, String group,
                                 NonNullList<Ingredient> ingredients, ItemStack result,
                                 int visCost, AspectList crystals, String research) {
        this(id, group, ingredients, JsonRecipeCodec.templateOf(result), visCost, crystals, research);
    }

    public ShapelessArcaneRecipe(Identifier id, String group,
                                 NonNullList<Ingredient> ingredients, @Nullable ItemStackTemplate result,
                                 int visCost, AspectList crystals, String research) {
        this.id = id;
        this.group = group;
        this.ingredients = ingredients;
        this.result = result;
        this.visCost = visCost;
        this.crystals = crystals;
        this.research = research;
    }

    @Override
    public boolean matches(IArcaneWorkbench container, Level level) {
        List<ItemStack> inputs = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            ItemStack item = container.getItem(i);
            if (!item.isEmpty()) {
                inputs.add(item);
            }
        }
        return inputs.size() == ingredients.size() && RecipeMatcher.findMatches(inputs, ingredients) != null;
    }

    @Override
    public ItemStack assemble(IArcaneWorkbench container) {
        return JsonRecipeCodec.materialize(result);
    }

    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= ingredients.size();
    }

    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return JsonRecipeCodec.materialize(result);
    }

    public ItemStack getResultItem() {
        return JsonRecipeCodec.materialize(result);
    }

    public Identifier getId() {
        return id;
    }

    @Override
    public RecipeSerializer<? extends IArcaneRecipe> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<? extends IArcaneRecipe> getType() {
        return ModRecipeTypes.ARCANE_WORKBENCH.get();
    }

    public NonNullList<Ingredient> getIngredients() {
        return ingredients;
    }

    @Override
    public String group() {
        return group;
    }

    @Override
    public String getGroup() {
        return group;
    }

    @Override
    public int getVis() {
        return visCost;
    }

    @Override
    public String getResearch() {
        return research;
    }

    @Override
    public AspectList getCrystals() {
        return crystals;
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.create(this.ingredients);
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }


    public static class Serializer {
        public static final RecipeSerializer<ShapelessArcaneRecipe> INSTANCE = new RecipeSerializer<>(
                JsonRecipeCodec.of((json, registries) -> fromJson(json, registries)),
                StreamCodec.of((buf, recipe) -> toNetwork(buf, recipe), Serializer::fromNetwork));
        public static final Identifier ID = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "arcane_workbench_shapeless");

        private static NonNullList<Ingredient> itemsFromJson(JsonArray jsonArray, HolderGetter.Provider registries) {
            NonNullList<Ingredient> list = NonNullList.create();
            for (int i = 0; i < jsonArray.size(); i++) {
                Ingredient ingredient = JsonRecipeCodec.ingredient(jsonArray.get(i), registries);
                if (ingredient != JsonRecipeCodec.EMPTY) {
                    list.add(ingredient);
                }
            }
            return list;
        }

        public static ShapelessArcaneRecipe fromJson(JsonObject json) {
            return fromJson(json, null);
        }

        public static ShapelessArcaneRecipe fromJson(JsonObject json, @Nullable HolderGetter.Provider registries) {
            String group = GsonHelper.getAsString(json, "group", "");
            String research = GsonHelper.getAsString(json, "research", "");
            int visCost = GsonHelper.getAsInt(json, "vis", 0);
            AspectList crystals = new AspectList();
            if (json.has("crystals")) {
                JsonObject crystalsJson = GsonHelper.getAsJsonObject(json, "crystals");
                for (String aspectName : crystalsJson.keySet()) {
                    Aspect aspect = Aspect.getAspect(aspectName);
                    if (aspect != null) {
                        crystals.add(aspect, crystalsJson.get(aspectName).getAsInt());
                    }
                }
            }
            NonNullList<Ingredient> ingredients = itemsFromJson(GsonHelper.getAsJsonArray(json, "ingredients"), registries);
            if (ingredients.isEmpty()) {
                throw new JsonParseException("No ingredients for shapeless arcane recipe");
            }
            if (ingredients.size() > 9) {
                throw new JsonParseException("Too many ingredients for shapeless arcane recipe. Max is 9");
            }
            ItemStackTemplate result = JsonRecipeCodec.itemStackTemplate(GsonHelper.getAsJsonObject(json, "result"));
            return new ShapelessArcaneRecipe(null, group, ingredients, result, visCost, crystals, research);
        }

        @Nullable
        public static ShapelessArcaneRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
            String group = buffer.readUtf();
            String research = buffer.readUtf();
            int visCost = buffer.readVarInt();
            AspectList crystals = new AspectList();
            int crystalCount = buffer.readVarInt();
            for (int i = 0; i < crystalCount; i++) {
                String aspectName = buffer.readUtf();
                int amount = buffer.readVarInt();
                Aspect aspect = Aspect.getAspect(aspectName);
                if (aspect != null) {
                    crystals.add(aspect, amount);
                }
            }
            int ingredientCount = buffer.readVarInt();
            NonNullList<Ingredient> ingredients = NonNullList.withSize(ingredientCount, JsonRecipeCodec.EMPTY);
            for (int i = 0; i < ingredientCount; i++) {
                ingredients.set(i, Ingredient.CONTENTS_STREAM_CODEC.decode(buffer));
            }
            ItemStack result = ItemStack.STREAM_CODEC.decode(buffer);
            return new ShapelessArcaneRecipe(null, group, ingredients, result, visCost, crystals, research);
        }

        public static void toNetwork(RegistryFriendlyByteBuf buffer, ShapelessArcaneRecipe recipe) {
            buffer.writeUtf(recipe.group);
            buffer.writeUtf(recipe.research);
            buffer.writeVarInt(recipe.visCost);
            Aspect[] aspects = recipe.crystals.getAspects();
            buffer.writeVarInt(aspects.length);
            for (Aspect aspect : aspects) {
                buffer.writeUtf(aspect.getTag());
                buffer.writeVarInt(recipe.crystals.getAmount(aspect));
            }
            buffer.writeVarInt(recipe.ingredients.size());
            for (Ingredient ingredient : recipe.ingredients) {
                Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, ingredient);
            }
            ItemStack.STREAM_CODEC.encode(buffer, JsonRecipeCodec.materialize(recipe.result));
        }
    }
}
