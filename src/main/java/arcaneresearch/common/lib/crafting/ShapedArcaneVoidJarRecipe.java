package arcaneresearch.common.lib.crafting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Block;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.crafting.IArcaneRecipe;
import arcaneresearch.api.crafting.IArcaneWorkbench;
public class ShapedArcaneVoidJarRecipe extends ShapedArcaneRecipe {
    public ShapedArcaneVoidJarRecipe(Identifier id, String group, int width, int height,
                                     NonNullList<Ingredient> ingredients, ItemStack result,
                                     int visCost, AspectList crystals, String research) {
        super(id, group, width, height, ingredients, result, visCost, crystals, research);
    }
    @Override
    public ItemStack assemble(IArcaneWorkbench container) {
        ItemStack res = super.assemble(container);
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack in = container.getItem(i);
            if (!in.isEmpty() && Block.byItem(in.getItem()) instanceof arcaneresearch.common.blocks.essentia.BlockJar) {
                CustomData data = in.get(DataComponents.CUSTOM_DATA);
                if (data != null) {
                    CustomData.set(DataComponents.CUSTOM_DATA, res, data.copyTag());
                }
                break;
            }
        }
        return res;
    }
    @Override
    public RecipeSerializer<? extends IArcaneRecipe> getSerializer() {
        return Serializer.INSTANCE;
    }
    public static class Serializer {
        public static final RecipeSerializer<ShapedArcaneVoidJarRecipe> INSTANCE = new RecipeSerializer<>(
                JsonRecipeCodec.of((json, registries) -> wrap(ShapedArcaneRecipe.Serializer.fromJson(json, registries))),
                StreamCodec.of((buf, recipe) -> ShapedArcaneRecipe.Serializer.toNetwork(buf, recipe),
                        buf -> wrap(ShapedArcaneRecipe.Serializer.fromNetwork(buf))));
        private static ShapedArcaneVoidJarRecipe wrap(ShapedArcaneRecipe base) {
            if (base == null) {
                return null;
            }
            return new ShapedArcaneVoidJarRecipe(null, base.getGroup(), base.getWidth(), base.getHeight(),
                    base.getIngredients(), base.getResultItem(), base.getVis(), base.getCrystals(),
                    base.getResearch());
        }
    }
}
