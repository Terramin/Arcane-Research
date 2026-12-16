package arcaneresearch.common.lib.crafting;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.RecipeMatcher;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.crafting.IArcaneresearchRecipe;
import arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.init.ModRecipeTypes;
import javax.annotation.Nullable;
import java.util.List;






public class InfusionRecipeType implements Recipe<RecipeInput>, IArcaneresearchRecipe {
    private final Identifier id;
    private final String group;
    private final Ingredient centralItem;
    private final NonNullList<Ingredient> components;
    private final AspectList aspects;
    private final ItemStackTemplate result;
    private final String research;
    private final int instability;

    public InfusionRecipeType(Identifier id, String group, Ingredient centralItem,
                              NonNullList<Ingredient> components, AspectList aspects,
                              ItemStack result, String research, int instability) {
        this(id, group, centralItem, components, aspects, JsonRecipeCodec.templateOf(result),
                research, instability);
    }

    public InfusionRecipeType(Identifier id, String group, Ingredient centralItem,
                              NonNullList<Ingredient> components, AspectList aspects,
                              @Nullable ItemStackTemplate result, String research, int instability) {
        this.id = id;
        this.group = group;
        this.centralItem = centralItem;
        this.components = components;
        this.aspects = aspects;
        this.result = result;
        this.research = research;
        this.instability = instability;
    }

    @Override
    public boolean matches(RecipeInput input, Level level) {
        return false;
    }

    public boolean matchesInfusion(List<ItemStack> pedestalItems, ItemStack centralItemStack,
                                   Level level, Player player) {
        if (research != null && !research.isEmpty()) {
            if (!ArcaneresearchCapabilities.isResearchKnown(player, research)) {
                return false;
            }
        }
        if (!centralItem.isEmpty() && !centralItem.test(centralItemStack)) {
            return false;
        }
        return RecipeMatcher.findMatches(pedestalItems, components) != null;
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

    public Identifier getId() {
        return id;
    }

    @Override
    public RecipeSerializer<? extends Recipe<RecipeInput>> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<? extends Recipe<RecipeInput>> getType() {
        return ModRecipeTypes.INFUSION.get();
    }

    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> allIngredients = NonNullList.create();
        allIngredients.add(centralItem);
        allIngredients.addAll(components);
        return allIngredients;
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
        java.util.List<Ingredient> ingredients = new java.util.ArrayList<>();
        if (!centralItem.isEmpty()) {
            ingredients.add(centralItem);
        }
        for (Ingredient component : components) {
            if (!component.isEmpty()) {
                ingredients.add(component);
            }
        }
        return PlacementInfo.create(ingredients);
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    public Ingredient getCentralItem() {
        return centralItem;
    }

    public NonNullList<Ingredient> getComponents() {
        return components;
    }

    public AspectList getAspects() {
        return aspects;
    }

    public int getInstability() {
        return instability;
    }

    public ItemStack getRecipeOutput(Player player, ItemStack input, List<ItemStack> pedestalItems) {
        return JsonRecipeCodec.materialize(result);
    }

    public AspectList getAspects(Player player, ItemStack input, List<ItemStack> pedestalItems) {
        return aspects;
    }

    public int getInstability(Player player, ItemStack input, List<ItemStack> pedestalItems) {
        return instability;
    }


    public static class Serializer {
        public static final RecipeSerializer<InfusionRecipeType> INSTANCE = new RecipeSerializer<>(
                JsonRecipeCodec.of((json, registries) -> fromJson(json, registries)),
                StreamCodec.of((buf, recipe) -> toNetwork(buf, recipe), Serializer::fromNetwork));
        public static final Identifier ID = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "infusion");

        public static InfusionRecipeType fromJson(JsonObject json) {
            return fromJson(json, null);
        }

        public static InfusionRecipeType fromJson(JsonObject json, @Nullable HolderGetter.Provider registries) {
            String group = GsonHelper.getAsString(json, "group", "");
            String research = GsonHelper.getAsString(json, "research", "");
            int instability = GsonHelper.getAsInt(json, "instability", 0);
            Ingredient centralItem = Ingredient.of(net.minecraft.world.item.Items.STONE);
            if (json.has("central")) {
                centralItem = JsonRecipeCodec.ingredient(json.get("central"), registries);
            } else if (json.has("center")) {
                centralItem = JsonRecipeCodec.ingredient(json.get("center"), registries);
            } else if (json.has("input")) {
                centralItem = JsonRecipeCodec.ingredient(json.get("input"), registries);
            }
            NonNullList<Ingredient> components = NonNullList.create();
            JsonArray componentsArray = null;
            if (json.has("components")) {
                componentsArray = GsonHelper.getAsJsonArray(json, "components");
            } else if (json.has("ingredients")) {
                componentsArray = GsonHelper.getAsJsonArray(json, "ingredients");
            }
            if (componentsArray != null) {
                for (int i = 0; i < componentsArray.size(); i++) {
                    Ingredient ingredient = JsonRecipeCodec.ingredient(componentsArray.get(i), registries);
                    if (ingredient != JsonRecipeCodec.EMPTY) {
                        components.add(ingredient);
                    }
                }
            }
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
            return new InfusionRecipeType(null, group, centralItem, components, aspects, result, research, instability);
        }

        @Nullable
        public static InfusionRecipeType fromNetwork(RegistryFriendlyByteBuf buffer) {
            String group = buffer.readUtf();
            String research = buffer.readUtf();
            int instability = buffer.readVarInt();
            Ingredient centralItem = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
            int componentCount = buffer.readVarInt();
            NonNullList<Ingredient> components = NonNullList.create();
            for (int i = 0; i < componentCount; i++) {
                components.add(Ingredient.CONTENTS_STREAM_CODEC.decode(buffer));
            }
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
            return new InfusionRecipeType(null, group, centralItem, components, aspects, result, research, instability);
        }

        public static void toNetwork(RegistryFriendlyByteBuf buffer, InfusionRecipeType recipe) {
            buffer.writeUtf(recipe.group);
            buffer.writeUtf(recipe.research);
            buffer.writeVarInt(recipe.instability);
            Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.centralItem);
            buffer.writeVarInt(recipe.components.size());
            for (Ingredient component : recipe.components) {
                Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, component);
            }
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
