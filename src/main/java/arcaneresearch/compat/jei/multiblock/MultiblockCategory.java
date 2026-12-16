package arcaneresearch.compat.jei.multiblock;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.api.crafting.Part;
import arcaneresearch.client.gui.BlueprintBlockAccess;
import arcaneresearch.compat.jei.JeiResearch;
import arcaneresearch.compat.jei.ArcaneresearchJEIPlugin;
import arcaneresearch.init.ModItems;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

 





public class MultiblockCategory implements IRecipeCategory<ArcaneresearchApi.BluePrint> {
     
    public static final Identifier UID = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "multiblock");
    private static final int WIDTH = 150;
    private static final int HEIGHT = 150;
    private static final int CX = 75;
    private static final int CY = 62;
    private static final float ROT_X = 25.0f;
    private static final float ROT_Y = -45.0f;
    private static final int PARTS_Y = 124;

     
    private final IDrawable icon;
     
    private final Component title;
     
    private ArcaneresearchApi.BluePrint currentRecipe;
     
    private BlueprintBlockAccess access;

     





    public MultiblockCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModItems.SALIS_MUNDUS.get()));
        this.title = Component.translatable("gui.arcaneresearch.multiblock");
    }

     




    @Override
    public @NotNull RecipeType<ArcaneresearchApi.BluePrint> getRecipeType() {
        return ArcaneresearchJEIPlugin.MULTIBLOCK_TYPE;
    }

     




    @Override
    public @NotNull Component getTitle() {
        return title;
    }

     




    @Override
    public int getWidth() {
        return WIDTH;
    }

     




    @Override
    public int getHeight() {
        return HEIGHT;
    }

     




    @Override
    public IDrawable getIcon() {
        return icon;
    }

     








    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, ArcaneresearchApi.BluePrint recipe, @NotNull IFocusGroup focuses) {
        this.currentRecipe = recipe;
        Part[][][] parts = recipe.getParts();
        this.access = (parts == null) ? null : new BlueprintBlockAccess(parts);
        ItemStack[] ingredients = recipe.getIngredientList();
        if (ingredients != null && ingredients.length > 0) {
            List<ItemStack> list = new ArrayList<>();
            for (ItemStack stack : ingredients) {
                if (stack != null && !stack.isEmpty()) {
                    list.add(stack.copy());
                }
            }
            int n = list.size();
            int sx = (WIDTH - (n * 18 + (n - 1) * 4)) / 2;
            for (int i = 0; i < n; i++) {
                builder.addSlot(RecipeIngredientRole.INPUT, sx + i * 22, PARTS_Y)
                        .addItemStack(list.get(i));
            }
        }
    }

     














    @Override
    public void draw(ArcaneresearchApi.@NotNull BluePrint recipe, @NotNull IRecipeSlotsView recipeSlotsView,
                     @NotNull GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        if (recipe == null || guiGraphics == null) {
            return;
        }
        Part[][][] parts = recipe.getParts();
        if (access == null || currentRecipe != recipe) {
            currentRecipe = recipe;
            access = (parts == null) ? null : new BlueprintBlockAccess(parts);
        }
        if (access == null || parts == null) {
            JeiResearch.drawTopRight(guiGraphics, recipe.getResearch(), WIDTH);
            return;
        }

        int ySize = access.getHeight();
        int xSize = access.getXSize();
        int zSize = access.getZSize();
        if (ySize == 0 || xSize == 0 || zSize == 0) {
            JeiResearch.drawTopRight(guiGraphics, recipe.getResearch(), WIDTH);
            return;
        }
        access.sliceLine = (int) ((System.currentTimeMillis() / 1000L) % (ySize + 1L));

        
        
        int cell = Math.max(8, Math.min(20, Math.min((WIDTH - 20) / xSize, (HEIGHT - 40) / zSize)));
        int x0 = CX - xSize * cell / 2;
        int y0 = CY - zSize * cell / 2;
        int layer = Math.min(access.sliceLine, ySize - 1);
        for (int l = 0; l < xSize; l++) {
            for (int w = 0; w < zSize; w++) {
                BlockState state = access.getBlockState(new BlockPos(l, layer, w));
                if (state.isAir()) {
                    continue;
                }
                ItemStack stack = new ItemStack(state.getBlock().asItem());
                if (stack.isEmpty()) {
                    continue;
                }
                guiGraphics.item(stack, x0 + l * cell, y0 + w * cell);
            }
        }

        JeiResearch.drawTopRight(guiGraphics, recipe.getResearch(), WIDTH);
    }
     









    @Override
    public void getTooltip(ITooltipBuilder tooltip, ArcaneresearchApi.BluePrint recipe, @NotNull IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        tooltip.addAll(JeiResearch.tooltip(recipe.getResearch(), mouseX, mouseY, WIDTH));
    }
}
