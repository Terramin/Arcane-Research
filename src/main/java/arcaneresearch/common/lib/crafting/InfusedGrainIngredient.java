package arcaneresearch.common.lib.crafting;

import java.util.stream.Stream;

import javax.annotation.Nullable;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.common.items.crops.InfusedGrainItem;













public class InfusedGrainIngredient implements ICustomIngredient {
    public static final Identifier TYPE_ID =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "infused_grain");

    @Nullable
    private final Aspect aspect;

    public InfusedGrainIngredient(@Nullable Aspect aspect) {
        this.aspect = aspect;
    }

    private static ItemStack displayStack(@Nullable Aspect aspect) {
        return InfusedGrainItem.stackFor(aspect);
    }

    @Nullable
    public Aspect getAspect() {
        return aspect;
    }

    @Override
    public boolean test(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (!(stack.getItem() instanceof InfusedGrainItem)) {
            return false;
        }
        if (aspect == null) {
            return true;
        }
        Aspect contained = InfusedGrainItem.getAspect(stack);
        return contained != null && aspect.getTag().equals(contained.getTag());
    }

    @Override
    public Stream<Holder<Item>> items() {
        if (aspect != null) {
            return Stream.<Holder<Item>>of(displayStack(aspect).getItem().builtInRegistryHolder());
        }
        return Stream.concat(Stream.of(displayStack(null)),
                        Aspect.aspects.values().stream().map(InfusedGrainIngredient::displayStack))
                .filter(stack -> !stack.isEmpty())
                .map(stack -> (Holder<Item>) stack.getItem().builtInRegistryHolder())
                .distinct();
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IngredientType<?> getType() {
        return Serializer.INSTANCE;
    }


    public static class Serializer {
        public static final IngredientType<InfusedGrainIngredient> INSTANCE = new IngredientType<>(
                JsonRecipeCodec.of(Serializer::parse),
                StreamCodec.of((buf, ingredient) -> ingredient.write(buf), Serializer::parse));

        public static InfusedGrainIngredient parse(RegistryFriendlyByteBuf buffer) {
            String tag = buffer.readUtf();
            if (tag.isEmpty()) {
                return new InfusedGrainIngredient(null);
            }
            Aspect aspect = Aspect.getAspect(tag);
            if (aspect == null) {
                throw new IllegalArgumentException("Unknown aspect in arcaneresearch:infused_grain ingredient");
            }
            return new InfusedGrainIngredient(aspect);
        }

        public static InfusedGrainIngredient parse(JsonObject json) {
            if (!json.has("aspect") || json.get("aspect").isJsonNull()) {
                return new InfusedGrainIngredient(null);
            }
            String tag = GsonHelper.getAsString(json, "aspect");
            Aspect aspect = Aspect.getAspect(tag);
            if (aspect == null) {
                throw new JsonSyntaxException("Unknown aspect '" + tag + "' in arcaneresearch:infused_grain ingredient");
            }
            return new InfusedGrainIngredient(aspect);
        }
    }

    private void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeUtf(aspect == null ? "" : aspect.getTag());
    }
}
