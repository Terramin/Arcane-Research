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
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.crafting.IArcaneRecipe;
import arcaneresearch.api.crafting.IArcaneWorkbench;
import arcaneresearch.init.ModRecipeTypes;
import javax.annotation.Nullable;
import java.util.Map;

public class ShapedArcaneRecipe implements IArcaneRecipe {
    private final Identifier id;
    private final String group;
    private final int width;
    private final int height;
    private final NonNullList<Ingredient> ingredients;
    private final ItemStackTemplate result;
    private final int visCost;
    private final AspectList crystals;
    private final String research;

    public ShapedArcaneRecipe(Identifier id, String group, int width, int height,
                              NonNullList<Ingredient> ingredients, ItemStack result,
                              int visCost, AspectList crystals, String research) {
        this(id, group, width, height, ingredients, JsonRecipeCodec.templateOf(result),
                visCost, crystals, research);
    }

    public ShapedArcaneRecipe(Identifier id, String group, int width, int height,
                              NonNullList<Ingredient> ingredients, @Nullable ItemStackTemplate result,
                              int visCost, AspectList crystals, String research) {
        this.id = id;
        this.group = group;
        this.width = width;
        this.height = height;
        this.ingredients = ingredients;
        this.result = result;
        this.visCost = visCost;
        this.crystals = crystals;
        this.research = research;
    }

    @Override
    public boolean matches(IArcaneWorkbench container, Level level) {
        for (int x = 0; x <= 3 - width; x++) {
            for (int y = 0; y <= 3 - height; y++) {
                if (matches(container, x, y, true) || matches(container, x, y, false)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean matches(IArcaneWorkbench container, int offsetX, int offsetY, boolean mirrored) {
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                int checkX = x - offsetX;
                int checkY = y - offsetY;
                Ingredient ingredient = JsonRecipeCodec.EMPTY;
                if (checkX >= 0 && checkY >= 0 && checkX < width && checkY < height) {
                    if (mirrored) {
                        ingredient = ingredients.get(width - checkX - 1 + checkY * width);
                    } else {
                        ingredient = ingredients.get(checkX + checkY * width);
                    }
                }
                if (!ingredient.test(container.getItem(x + y * 3))) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public ItemStack assemble(IArcaneWorkbench container) {
        return JsonRecipeCodec.materialize(result);
    }

    public boolean canCraftInDimensions(int width, int height) {
        return width >= this.width && height >= this.height;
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

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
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
        java.util.List<java.util.Optional<Ingredient>> slots = new java.util.ArrayList<>();
        for (int i = 0; i < this.width * this.height; i++) {
            Ingredient ingredient = this.ingredients.get(i);
            slots.add(ingredient.isEmpty() ? java.util.Optional.empty() : java.util.Optional.of(ingredient));
        }
        return PlacementInfo.createFromOptionals(slots);
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }


    public static class Serializer {
        public static final RecipeSerializer<ShapedArcaneRecipe> INSTANCE = new RecipeSerializer<>(
                JsonRecipeCodec.of((json, registries) -> fromJson(json, registries)),
                StreamCodec.of((buf, recipe) -> toNetwork(buf, recipe), Serializer::fromNetwork));
        public static final Identifier ID = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "arcane_workbench_shaped");

        private static Map<String, Ingredient> keyFromJson(JsonObject json, HolderGetter.Provider registries) {
            Map<String, Ingredient> map = new java.util.HashMap<>();
            for (Map.Entry<String, com.google.gson.JsonElement> entry : json.entrySet()) {
                if (entry.getKey().length() != 1) {
                    throw new JsonParseException("Invalid key entry: '" + entry.getKey() + "' is not a single character symbol");
                }
                if (" ".equals(entry.getKey())) {
                    throw new JsonParseException("Invalid key entry: ' ' is a reserved symbol");
                }
                map.put(entry.getKey(), JsonRecipeCodec.ingredient(entry.getValue(), registries));
            }
            map.put(" ", JsonRecipeCodec.EMPTY);
            return map;
        }

        private static String[] patternFromJson(JsonArray jsonArray) {
            String[] pattern = new String[jsonArray.size()];
            if (pattern.length > 3) {
                throw new JsonParseException("Invalid pattern: too many rows, 3 is maximum");
            }
            if (pattern.length == 0) {
                throw new JsonParseException("Invalid pattern: empty pattern not allowed");
            }
            for (int i = 0; i < pattern.length; i++) {
                String row = GsonHelper.convertToString(jsonArray.get(i), "pattern[" + i + "]");
                if (row.length() > 3) {
                    throw new JsonParseException("Invalid pattern: too many columns, 3 is maximum");
                }
                if (i > 0 && pattern[0].length() != row.length()) {
                    throw new JsonParseException("Invalid pattern: each row must be the same width");
                }
                pattern[i] = row;
            }
            return pattern;
        }

        private static String[] shrink(String... pattern) {
            int firstNonSpace = Integer.MAX_VALUE;
            int lastNonSpace = 0;
            int firstNonEmptyRow = 0;
            int lastNonEmptyRow = pattern.length - 1;
            for (int row = 0; row < pattern.length; row++) {
                String rowStr = pattern[row];
                boolean empty = true;
                for (int col = 0; col < rowStr.length(); col++) {
                    if (rowStr.charAt(col) != ' ') {
                        firstNonSpace = Math.min(firstNonSpace, col);
                        lastNonSpace = Math.max(lastNonSpace, col);
                        empty = false;
                    }
                }
                if (!empty) {
                    if (firstNonEmptyRow == 0 && row > 0) {
                        boolean allEmpty = true;
                        for (int r = 0; r < row; r++) {
                            if (!pattern[r].trim().isEmpty()) {
                                allEmpty = false;
                                break;
                            }
                        }
                        if (allEmpty) firstNonEmptyRow = row;
                    }
                    lastNonEmptyRow = row;
                }
            }
            if (firstNonSpace == Integer.MAX_VALUE) {
                return new String[0];
            }
            String[] shrunk = new String[lastNonEmptyRow - firstNonEmptyRow + 1];
            for (int i = 0; i < shrunk.length; i++) {
                shrunk[i] = pattern[firstNonEmptyRow + i].substring(firstNonSpace, lastNonSpace + 1);
            }
            return shrunk;
        }

        private static NonNullList<Ingredient> dissolvePattern(String[] pattern, Map<String, Ingredient> key, int width, int height) {
            NonNullList<Ingredient> ingredients = NonNullList.withSize(width * height, JsonRecipeCodec.EMPTY);
            for (int row = 0; row < height; row++) {
                for (int col = 0; col < width; col++) {
                    String s = pattern[row].substring(col, col + 1);
                    Ingredient ingredient = key.get(s);
                    if (ingredient == null) {
                        if (!" ".equals(s)) {
                            throw new JsonParseException("Pattern references symbol '" + s + "' but it's not defined in the key");
                        }
                        ingredient = JsonRecipeCodec.EMPTY;
                    }
                    ingredients.set(col + row * width, ingredient);
                }
            }
            return ingredients;
        }

        public static ShapedArcaneRecipe fromJson(JsonObject json) {
            return fromJson(json, null);
        }

        public static ShapedArcaneRecipe fromJson(JsonObject json, @Nullable HolderGetter.Provider registries) {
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
            Map<String, Ingredient> key = keyFromJson(GsonHelper.getAsJsonObject(json, "key"), registries);
            String[] pattern = shrink(patternFromJson(GsonHelper.getAsJsonArray(json, "pattern")));
            int width = pattern[0].length();
            int height = pattern.length;
            NonNullList<Ingredient> ingredients = dissolvePattern(pattern, key, width, height);
            ItemStackTemplate result = JsonRecipeCodec.itemStackTemplate(GsonHelper.getAsJsonObject(json, "result"));
            return new ShapedArcaneRecipe(null, group, width, height, ingredients, result, visCost, crystals, research);
        }

        @Nullable
        public static ShapedArcaneRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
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
            int width = buffer.readVarInt();
            int height = buffer.readVarInt();
            NonNullList<Ingredient> ingredients = NonNullList.withSize(width * height, JsonRecipeCodec.EMPTY);
            for (int i = 0; i < ingredients.size(); i++) {
                ingredients.set(i, Ingredient.CONTENTS_STREAM_CODEC.decode(buffer));
            }
            ItemStack result = ItemStack.STREAM_CODEC.decode(buffer);
            return new ShapedArcaneRecipe(null, group, width, height, ingredients, result, visCost, crystals, research);
        }

        public static void toNetwork(RegistryFriendlyByteBuf buffer, ShapedArcaneRecipe recipe) {
            buffer.writeUtf(recipe.group);
            buffer.writeUtf(recipe.research);
            buffer.writeVarInt(recipe.visCost);
            Aspect[] aspects = recipe.crystals.getAspects();
            buffer.writeVarInt(aspects.length);
            for (Aspect aspect : aspects) {
                buffer.writeUtf(aspect.getTag());
                buffer.writeVarInt(recipe.crystals.getAmount(aspect));
            }
            buffer.writeVarInt(recipe.width);
            buffer.writeVarInt(recipe.height);
            for (Ingredient ingredient : recipe.ingredients) {
                Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, ingredient);
            }
            ItemStack.STREAM_CODEC.encode(buffer, JsonRecipeCodec.materialize(recipe.result));
        }
    }
}
