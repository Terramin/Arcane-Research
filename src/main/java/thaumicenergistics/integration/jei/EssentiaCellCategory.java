package thaumicenergistics.integration.jei;

import java.util.List;

import appeng.core.definitions.AEItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import thaumicenergistics.ThaumicEnergistics;
import thaumicenergistics.init.ThEItems;

/** EN: JEI category showing essentia cell assembly recipes. RU: Категория JEI с рецептами ячеек эссенции. */
public final class EssentiaCellCategory implements IRecipeCategory<EssentiaCellRecipe> {
    public static final RecipeType<EssentiaCellRecipe> TYPE = new RecipeType<>(
            ResourceLocation.fromNamespaceAndPath(ThaumicEnergistics.MOD_ID, "essentia_cell"),
            EssentiaCellRecipe.class);

    private final IDrawable icon;

    public EssentiaCellCategory(IGuiHelper guiHelper) {
        icon = guiHelper.createDrawableItemStack(new ItemStack(ThEItems.ESSENTIA_CELL_1K.get()));
    }

    @Override
    public RecipeType<EssentiaCellRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.thaumicenergistics.essentia_cell");
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return 120;
    }

    @Override
    public int getHeight() {
        return 40;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, EssentiaCellRecipe recipe, IFocusGroup focusGroup) {
        for (int i = 0; i < recipe.inputs().size(); i++) {
            builder.addSlot(RecipeIngredientRole.INPUT, 8 + i * 20, 12)
                    .addItemStack(recipe.inputs().get(i));
        }
        builder.addSlot(RecipeIngredientRole.OUTPUT, 90, 12).addItemStack(recipe.result());
    }

    public static List<EssentiaCellRecipe> recipes() {
        return List.of(
                new EssentiaCellRecipe(List.of(
                        new ItemStack(AEItems.ITEM_CELL_HOUSING.asItem()),
                        new ItemStack(AEItems.CELL_COMPONENT_1K.asItem())),
                        new ItemStack(ThEItems.ESSENTIA_CELL_1K.get())));
    }
}
