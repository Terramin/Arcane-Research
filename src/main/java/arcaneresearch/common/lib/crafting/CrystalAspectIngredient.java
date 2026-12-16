package arcaneresearch.common.lib.crafting;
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
import arcaneresearch.api.ArcaneresearchApiHelper;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.items.resources.ItemCrystalEssence;
import javax.annotation.Nullable;
import java.util.stream.Stream;







public class CrystalAspectIngredient implements ICustomIngredient {
    public static final Identifier TYPE_ID =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "crystal");
    @Nullable
    private final Aspect aspect;

    public CrystalAspectIngredient(@Nullable Aspect aspect) {
        this.aspect = aspect;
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
        if (!(stack.getItem() instanceof ItemCrystalEssence crystal)) {
            return false;
        }
        if (aspect == null) {
            return true;
        }
        AspectList contained = crystal.getAspects(stack);
        if (contained == null || contained.size() == 0) {
            return false;
        }
        return aspect.getTag().equals(contained.getAspects()[0].getTag());
    }

    @Override
    public Stream<Holder<Item>> items() {
        Item item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "crystal_essence"));
        return item == null ? Stream.empty() : Stream.of(item.builtInRegistryHolder());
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
        public static final IngredientType<CrystalAspectIngredient> INSTANCE = new IngredientType<>(
                JsonRecipeCodec.of(Serializer::parse),
                StreamCodec.of((buf, ingredient) -> ingredient.write(buf), Serializer::parse));

        public static CrystalAspectIngredient parse(RegistryFriendlyByteBuf buffer) {
            String tag = buffer.readUtf();
            if (tag.isEmpty()) {
                return new CrystalAspectIngredient(null);
            }
            Aspect aspect = Aspect.getAspect(tag);
            if (aspect == null) {
                throw new IllegalArgumentException("Unknown aspect in arcaneresearch:crystal ingredient");
            }
            return new CrystalAspectIngredient(aspect);
        }

        public static CrystalAspectIngredient parse(JsonObject json) {
            if (!json.has("aspect") || json.get("aspect").isJsonNull()) {
                return new CrystalAspectIngredient(null);
            }
            String tag = GsonHelper.getAsString(json, "aspect");
            Aspect aspect = Aspect.getAspect(tag);
            if (aspect == null) {
                throw new JsonSyntaxException("Unknown aspect '" + tag + "' in arcaneresearch:crystal ingredient");
            }
            return new CrystalAspectIngredient(aspect);
        }
    }

    private void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeUtf(aspect == null ? "" : aspect.getTag());
    }
}
