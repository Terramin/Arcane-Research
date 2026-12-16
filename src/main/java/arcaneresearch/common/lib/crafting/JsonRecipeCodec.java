package arcaneresearch.common.lib.crafting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.KeyCompressor;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapDecoder;
import com.mojang.serialization.MapEncoder;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;









public final class JsonRecipeCodec {

    public static final IngredientType<EmptyIngredient> EMPTY_TYPE =
            new IngredientType<>(com.mojang.serialization.MapCodec.unit(EmptyIngredient.INSTANCE));

    public static final Ingredient EMPTY = new Ingredient(EmptyIngredient.INSTANCE);

    public static <T> MapCodec<T> of(Function<JsonObject, T> decoder) {
        return of((json, registries) -> decoder.apply(json));
    }







    public static <T> MapCodec<T> of(BiFunction<JsonObject, HolderGetter.Provider, T> decoder) {
        return MapCodec.of(new Encoder<>(), new Decoder<>(decoder));
    }


    public static final class EmptyIngredient implements ICustomIngredient {
        public static final EmptyIngredient INSTANCE = new EmptyIngredient();

        private EmptyIngredient() {
        }

        @Override
        public boolean test(ItemStack stack) {
            return stack.isEmpty();
        }

        @Override
        public Stream<Holder<Item>> items() {
            return Stream.empty();
        }

        @Override
        public boolean isSimple() {
            return true;
        }

        @Override
        public IngredientType<?> getType() {
            return EMPTY_TYPE;
        }

        @Override
        public SlotDisplay display() {
            return SlotDisplay.Empty.INSTANCE;
        }
    }

    private JsonRecipeCodec() {
    }








    public static ItemStack itemStack(JsonObject json) {
        return itemStackTemplate(json).create();
    }






    public static ItemStackTemplate itemStackTemplate(JsonObject json) {
        JsonObject copy = json.deepCopy();
        if (copy.has("item") && !copy.has("id")) {
            copy.add("id", copy.remove("item"));
        }
        if (copy.has("nbt")) {
            JsonObject components = copy.has("components")
                    ? copy.getAsJsonObject("components") : new JsonObject();
            components.add("minecraft:custom_data", copy.remove("nbt"));
            copy.add("components", components);
        }
        return ItemStackTemplate.CODEC.parse(JsonOps.INSTANCE, copy)
                .getOrThrow(msg -> new IllegalArgumentException("Invalid item stack: " + msg));
    }


    @Nullable
    public static ItemStackTemplate templateOf(ItemStack stack) {
        return stack.isEmpty() ? null : ItemStackTemplate.fromNonEmptyStack(stack);
    }


    public static ItemStack materialize(@Nullable ItemStackTemplate template) {
        return template == null ? ItemStack.EMPTY : template.create();
    }





    public static Ingredient ingredient(JsonElement json) {
        return ingredient(json, null);
    }






    public static Ingredient ingredient(JsonElement json, @Nullable HolderGetter.Provider registries) {
        if (json == null || json.isJsonNull()) {
            return EMPTY;
        }
        HolderGetter<Item> items = BuiltInRegistries.ITEM;
        if (registries != null) {
            Optional<? extends HolderGetter<Item>> lookup = registries.lookup(Registries.ITEM);
            if (lookup.isPresent()) {
                items = lookup.get();
            }
        }
        List<Holder<Item>> direct = new ArrayList<>();
        List<Ingredient> tagParts = new ArrayList<>();
        collectIngredient(json, items, direct, tagParts);
        List<Ingredient> parts = new ArrayList<>(tagParts.size() + 1);
        if (!direct.isEmpty()) {
            parts.add(Ingredient.of(HolderSet.direct(direct)));
        }
        parts.addAll(tagParts);
        if (parts.isEmpty()) {
            return EMPTY;
        }
        return parts.size() == 1 ? parts.get(0) : CompoundIngredient.of(parts.toArray(Ingredient[]::new));
    }

    private static void collectIngredient(JsonElement json, HolderGetter<Item> items,
                                          List<Holder<Item>> direct, List<Ingredient> tagParts) {
        if (json == null || json.isJsonNull()) {
            return;
        }
        if (json.isJsonArray()) {
            JsonArray array = json.getAsJsonArray();
            for (JsonElement element : array) {
                collectIngredient(element, items, direct, tagParts);
            }
            return;
        }
        if (json.isJsonPrimitive()) {
            String name = json.getAsString();
            if (name.startsWith("#")) {
                addTag(name.substring(1), items, tagParts);
            } else {
                direct.add(itemHolder(name, items));
            }
            return;
        }
        JsonObject object = json.getAsJsonObject();
        if (object.has("tag")) {
            addTag(object.get("tag").getAsString(), items, tagParts);
        } else if (object.has("item")) {
            direct.add(itemHolder(object.get("item").getAsString(), items));
        } else if (object.has("neoforge:ingredient_type")) {
            Identifier typeId = Identifier.parse(object.get("neoforge:ingredient_type").getAsString());
            IngredientType<?> type = net.neoforged.neoforge.registries.NeoForgeRegistries.INGREDIENT_TYPES.getValue(typeId);
            if (type != null) {
                ICustomIngredient custom = (ICustomIngredient) type.codec()
                        .codec().parse(JsonOps.INSTANCE, object).getOrThrow();
                tagParts.add(new Ingredient(custom));
            }
        }
    }

    private static Holder<Item> itemHolder(String id, HolderGetter<Item> items) {
        return items.getOrThrow(ResourceKey.create(Registries.ITEM, Identifier.parse(id)));
    }

    private static void addTag(String tagId, HolderGetter<Item> items, List<Ingredient> tagParts) {
        TagKey<Item> tag = TagKey.create(Registries.ITEM, Identifier.parse(tagId));
        HolderSet.Named<Item> named = items.get(tag)
                .orElseThrow(() -> new IllegalStateException("Missing tag " + tag));
        tagParts.add(Ingredient.of(named));
    }

    private static final class Encoder<T> implements MapEncoder<T> {
        @Override
        public <O> RecordBuilder<O> encode(T input, DynamicOps<O> ops, RecordBuilder<O> prefix) {
            return prefix;
        }

        @Override
        public <O> Stream<O> keys(DynamicOps<O> ops) {
            return Stream.empty();
        }

        @Override
        public <O> KeyCompressor<O> compressor(DynamicOps<O> ops) {
            return new KeyCompressor<>(ops, Stream.empty());
        }
    }

    private static final class Decoder<T> implements MapDecoder<T> {
        private final BiFunction<JsonObject, HolderGetter.Provider, T> decoder;

        private Decoder(BiFunction<JsonObject, HolderGetter.Provider, T> decoder) {
            this.decoder = decoder;
        }

        @Override
        public <O> DataResult<T> decode(DynamicOps<O> ops, MapLike<O> input) {
            try {
                JsonObject json = new JsonObject();
                input.entries().forEach(pair -> {
                    String key = ops.getStringValue(pair.getFirst()).getOrThrow();
                    JsonElement value = ops.convertTo(JsonOps.INSTANCE, pair.getSecond());
                    json.add(key, value);
                });
                return DataResult.success(decoder.apply(json, registryLookup(ops)));
            } catch (Exception e) {
                return DataResult.error(() -> "Failed to decode recipe: " + e.getMessage());
            }
        }

        @Nullable
        private static HolderGetter.Provider registryLookup(DynamicOps<?> ops) {
            if (!(ops instanceof RegistryOps<?> registryOps)) {
                return null;
            }
            return new HolderGetter.Provider() {
                @Override
                public <T> Optional<? extends HolderGetter<T>> lookup(
                        ResourceKey<? extends Registry<? extends T>> key) {
                    return registryOps.getter(key);
                }
            };
        }

        @Override
        public <O> Stream<O> keys(DynamicOps<O> ops) {
            return Stream.empty();
        }

        @Override
        public <O> KeyCompressor<O> compressor(DynamicOps<O> ops) {
            return new KeyCompressor<>(ops, Stream.empty());
        }
    }
}
