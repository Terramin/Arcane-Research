package arcaneresearch.common.lib.crafting;
import com.google.gson.JsonObject;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.crafting.IArcaneresearchRecipe;
import arcaneresearch.init.ModRecipeTypes;
import javax.annotation.Nullable;






public class CrucibleRecipeType implements Recipe<RecipeInput>, IArcaneresearchRecipe {
    /**
     * Recipe id. 26.4 keeps the id in the {@link RecipeHolder} that wraps a
     * recipe, not in the recipe itself, so this is assigned by the loader
     * bridge once the holder is known ({@link #setId(Identifier)}).
     */
    private Identifier id;
    private final String group;
    private final Ingredient catalyst;
    private final AspectList aspects;
    private final ItemStackTemplate result;
    private final String research;

    public CrucibleRecipeType(Identifier id, String group, Ingredient catalyst,
                              AspectList aspects, ItemStack result, String research) {
        this(id, group, catalyst, aspects, JsonRecipeCodec.templateOf(result), research);
    }

    public CrucibleRecipeType(Identifier id, String group, Ingredient catalyst,
                              AspectList aspects, @Nullable ItemStackTemplate result, String research) {
        this.id = id;
        this.group = group;
        this.catalyst = catalyst;
        this.aspects = aspects;
        this.result = result;
        this.research = research;
    }

    @Override
    public boolean matches(RecipeInput input, Level level) {
        return false;
    }

    public boolean matchesCrucible(AspectList crucibleAspects, ItemStack catalystStack) {
        if (!catalyst.test(catalystStack)) return false;
        if (crucibleAspects == null) return false;
        for (Aspect aspect : aspects.getAspects()) {
            if (crucibleAspects.getAmount(aspect) < aspects.getAmount(aspect)) {
                return false;
            }
        }
        return true;
    }

    public boolean catalystMatches(ItemStack catalystStack) {
        return catalyst.test(catalystStack);
    }

    public AspectList removeMatchingAspects(AspectList crucibleAspects) {
        AspectList result = crucibleAspects.copy();
        for (Aspect aspect : aspects.getAspects()) {
            result.remove(aspect, aspects.getAmount(aspect));
        }
        return result;
    }

    @Override
    public ItemStack assemble(RecipeInput input) {
        return JsonRecipeCodec.materialize(result);
    }

    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return JsonRecipeCodec.materialize(result);
    }

    public ItemStack getResultItem() {
        return JsonRecipeCodec.materialize(result);
    }

    @Nullable
    public Identifier getId() {
        return id;
    }

    /**
     * Stores the id of the {@code RecipeHolder} this recipe was loaded from.
     * Called by {@link ArcaneresearchCraftingManager#ensureCrucibleBridge} on
     * both sides so the legacy catalogue is keyed exactly like the datapack.
     */
    public void setId(@Nullable Identifier id) {
        this.id = id;
    }

    @Override
    public RecipeSerializer<? extends Recipe<RecipeInput>> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<? extends Recipe<RecipeInput>> getType() {
        return ModRecipeTypes.CRUCIBLE.get();
    }

    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(JsonRecipeCodec.EMPTY, catalyst);
    }

    @Override
    public String group() {
        return group;
    }

    public String getGroup() {
        return group;
    }

    @Override
    public String getResearch() {
        return research;
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.create(catalyst);
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    public Ingredient getCatalyst() {
        return catalyst;
    }

    public AspectList getAspects() {
        return aspects;
    }


    public static class Serializer {
        public static final RecipeSerializer<CrucibleRecipeType> INSTANCE = new RecipeSerializer<>(
                JsonRecipeCodec.of((json, registries) -> fromJson(json, registries)),
                StreamCodec.of((buf, recipe) -> toNetwork(buf, recipe), Serializer::fromNetwork));
        public static final Identifier ID = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "crucible");

        public static CrucibleRecipeType fromJson(JsonObject json) {
            return fromJson(json, null);
        }

        public static CrucibleRecipeType fromJson(JsonObject json, @Nullable HolderGetter.Provider registries) {
            String group = GsonHelper.getAsString(json, "group", "");
            String research = GsonHelper.getAsString(json, "research", "");
            Ingredient catalyst = json.has("catalyst")
                    ? JsonRecipeCodec.ingredient(json.get("catalyst"), registries)
                    : json.has("ingredient") ? JsonRecipeCodec.ingredient(json.get("ingredient"), registries)
                    : JsonRecipeCodec.EMPTY;
            AspectList aspects = new AspectList();
            if (json.has("aspects")) {
                JsonObject aspectsJson = GsonHelper.getAsJsonObject(json, "aspects");
                for (String aspectName : aspectsJson.keySet()) {
                    Aspect aspect = Aspect.getAspect(aspectName);
                    if (aspect != null) {
                        aspects.add(aspect, aspectsJson.get(aspectName).getAsInt());
                    }
                }
            }
            ItemStackTemplate result = JsonRecipeCodec.itemStackTemplate(GsonHelper.getAsJsonObject(json, "result"));
            return new CrucibleRecipeType(null, group, catalyst, aspects, result, research);
        }

        @Nullable
        public static CrucibleRecipeType fromNetwork(RegistryFriendlyByteBuf buffer) {
            String group = buffer.readUtf();
            String research = buffer.readUtf();
            Ingredient catalyst = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
            AspectList aspects = new AspectList();
            int aspectCount = buffer.readVarInt();
            for (int i = 0; i < aspectCount; i++) {
                String aspectName = buffer.readUtf();
                int amount = buffer.readVarInt();
                Aspect aspect = Aspect.getAspect(aspectName);
                if (aspect != null) {
                    aspects.add(aspect, amount);
                }
            }
            ItemStack result = ItemStack.STREAM_CODEC.decode(buffer);
            return new CrucibleRecipeType(null, group, catalyst, aspects, result, research);
        }

        public static void toNetwork(RegistryFriendlyByteBuf buffer, CrucibleRecipeType recipe) {
            buffer.writeUtf(recipe.group);
            buffer.writeUtf(recipe.research);
            Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.catalyst);
            Aspect[] aspectArray = recipe.aspects.getAspects();
            buffer.writeVarInt(aspectArray.length);
            for (Aspect aspect : aspectArray) {
                buffer.writeUtf(aspect.getTag());
                buffer.writeVarInt(recipe.aspects.getAmount(aspect));
            }
            ItemStack.STREAM_CODEC.encode(buffer, JsonRecipeCodec.materialize(recipe.result));
        }
    }
}
