package arcaneresearch.common.lib.crafting;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import javax.annotation.Nullable;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Ingredient.Value;
import net.minecraftforge.common.crafting.AbstractIngredient;
import net.minecraftforge.common.crafting.IIngredientSerializer;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.common.items.crops.InfusedGrainItem;

/**
 * Strictly-typed ingredient for {@code arcaneresearch:infused_grain} carrying a
 * specific {@code grainAspect}.
 *
 * <p>Vanilla {@link Ingredient} silently ignores an {@code "nbt"} field in
 * recipe JSON, so an aspect-tagged grain rendered and matched as a blank/AIR
 * stack. This ingredient reads a dedicated {@code "aspect"} field (e.g.
 * {@code {"type":"arcaneresearch:infused_grain","aspect":"vitium"}}), matches
 * only infused grain whose {@link InfusedGrainItem#getAspect(ItemStack)} equals
 * that aspect, and exposes a pre-tagged display stack in {@link #getItems()} so
 * the Thaumonomicon shows the correct input aspect matching the output.
 */
public class InfusedGrainIngredient extends AbstractIngredient {
    public static final ResourceLocation TYPE_ID =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "infused_grain");

    @Nullable
    private final Aspect aspect;

    public InfusedGrainIngredient(@Nullable Aspect aspect) {
        super(aspect == null ? anyAspectValues() : Stream.of(new Ingredient.ItemValue(displayStack(aspect))));
        this.aspect = aspect;
    }

    private static ItemStack displayStack(@Nullable Aspect aspect) {
        return InfusedGrainItem.stackFor(aspect);
    }

    private static Stream<Value> anyAspectValues() {
        List<Value> values = new ArrayList<>();
        values.add(new Ingredient.ItemValue(displayStack(null)));
        for (Aspect aspect : Aspect.aspects.values()) {
            values.add(new Ingredient.ItemValue(displayStack(aspect)));
        }
        return values.stream();
    }

    @Nullable
    public Aspect getAspect() {
        return aspect;
    }

    @Override
    public boolean test(@Nullable ItemStack stack) {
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
    public boolean isSimple() {
        return false;
    }

    @Override
    public IIngredientSerializer<? extends Ingredient> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public com.google.gson.JsonElement toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("type", TYPE_ID.toString());
        if (aspect != null) {
            json.addProperty("aspect", aspect.getTag());
        }
        return json;
    }

    public static class Serializer implements IIngredientSerializer<InfusedGrainIngredient> {
        public static final Serializer INSTANCE = new Serializer();

        @Override
        public InfusedGrainIngredient parse(FriendlyByteBuf buffer) {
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

        @Override
        public InfusedGrainIngredient parse(JsonObject json) {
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

        @Override
        public void write(FriendlyByteBuf buffer, InfusedGrainIngredient ingredient) {
            buffer.writeUtf(ingredient.aspect == null ? "" : ingredient.aspect.getTag());
        }
    }
}
