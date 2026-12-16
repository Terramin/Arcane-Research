package arcaneresearch.common.lib.crafting;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.lib.enchantment.EnumInfusionEnchantment;
import javax.annotation.Nullable;





public class InfusionEnchantmentRecipeSerializer {
    public static final RecipeSerializer<InfusionEnchantmentRecipe> INSTANCE = new RecipeSerializer<>(
            JsonRecipeCodec.of((json, registries) -> fromJson(json, registries)),
            StreamCodec.of((buf, recipe) -> toNetwork(buf, recipe),
                    InfusionEnchantmentRecipeSerializer::fromNetwork));
    public static final Identifier ID = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "infusion_enchantment");

    public static InfusionEnchantmentRecipe fromJson(JsonObject json) {
        return fromJson(json, null);
    }

    public static InfusionEnchantmentRecipe fromJson(JsonObject json, @Nullable HolderGetter.Provider registries) {
        String enchantmentName = GsonHelper.getAsString(json, "enchantment");
        EnumInfusionEnchantment enchantment = EnumInfusionEnchantment.valueOf(enchantmentName.toUpperCase());
        NonNullList<Ingredient> components = NonNullList.create();
        if (json.has("components")) {
            JsonArray componentsArray = GsonHelper.getAsJsonArray(json, "components");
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
        return new InfusionEnchantmentRecipe(null, enchantment, aspects, components);
    }

    public static InfusionEnchantmentRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
        int enchantmentOrdinal = buffer.readVarInt();
        EnumInfusionEnchantment enchantment = EnumInfusionEnchantment.values()[enchantmentOrdinal];
        int componentCount = buffer.readVarInt();
        NonNullList<Ingredient> components = NonNullList.withSize(componentCount, JsonRecipeCodec.EMPTY);
        for (int i = 0; i < componentCount; i++) {
            components.set(i, Ingredient.CONTENTS_STREAM_CODEC.decode(buffer));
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
        return new InfusionEnchantmentRecipe(null, enchantment, aspects, components);
    }

    public static void toNetwork(RegistryFriendlyByteBuf buffer, InfusionEnchantmentRecipe recipe) {
        buffer.writeVarInt(recipe.enchantment.ordinal());
        buffer.writeVarInt(recipe.getComponents().size());
        for (Ingredient component : recipe.getComponents()) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, component);
        }
        Aspect[] aspectArray = recipe.getAspects().getAspects();
        buffer.writeVarInt(aspectArray.length);
        for (Aspect aspect : aspectArray) {
            buffer.writeUtf(aspect.getTag());
            buffer.writeVarInt(recipe.getAspects().getAmount(aspect));
        }
    }
}
