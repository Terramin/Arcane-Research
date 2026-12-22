package arcaneresearch.compat.jei.arcane;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.ArcaneresearchApiHelper;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.crafting.IArcaneRecipe;
import arcaneresearch.compat.jei.JeiResearch;
import arcaneresearch.compat.jei.ArcaneresearchJEIPlugin;
import arcaneresearch.init.ModBlocks;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ArcaneWorkbenchCategory implements IRecipeCategory<IArcaneRecipe> {
    public static final Identifier UID =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "arcane_workbench");

    private static final Identifier OVERLAY_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID,
                    "textures/gui/gui_researchbook_overlay.png");
    private static final int WIDTH = 120;
    private static final int HEIGHT = 200;
    private static final int OX = 60;
    private static final int OY = 100;

    private final IDrawable icon;
    private final Component title;

    public ArcaneWorkbenchCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModBlocks.ARCANE_WORKBENCH.get()));
        this.title = Component.translatable("gui.arcaneresearch.arcane_workbench");
    }

    @Override
    public @NotNull IRecipeType<IArcaneRecipe> getRecipeType() {
        return ArcaneresearchJEIPlugin.ARCANE_TYPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return title;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

     





    /**
     * Uses the book's arcane result resolver so JEI shows exactly what the
     * Thaumonomicon shows. The previous local copy only knew four concrete
     * classes and no wand recipe, so every dynamic wand entry had no output.
     */
    private static ItemStack resolveResult(IArcaneRecipe recipe) {
        try {
            return arcaneresearch.client.gui.RecipeRenderer.getArcaneResult(recipe);
        } catch (Exception ignored) {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull IArcaneRecipe recipe, @NotNull IFocusGroup focuses) {
        ItemStack result = resolveResult(recipe);
        if (result != null && !result.isEmpty()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, OX - 9, OY - 85)
                    .add(result);
        }

        int recipeWidth = 3;
        int recipeHeight = 3;
        if (recipe instanceof arcaneresearch.common.lib.crafting.ShapedArcaneRecipe shaped) {
            recipeWidth = Math.max(1, shaped.getWidth());
            recipeHeight = Math.max(1, shaped.getHeight());
        } else if (recipe instanceof arcaneresearch.api.crafting.ShapedArcaneRecipe shaped) {
            recipeWidth = Math.max(1, shaped.getWidth());
            recipeHeight = Math.max(1, shaped.getHeight());
        }
        List<Ingredient> fallback = recipe instanceof arcaneresearch.common.lib.crafting.ArcaneWandDynamicRecipe wandRecipe
                ? wandRecipe.getIngredients()
                : null;
        Ingredient[] grid = ArcaneJeiLayout.grid(recipe.placementInfo(), fallback,
                recipeWidth, recipeHeight);
        for (int row = 0; row < ArcaneJeiLayout.GRID; row++) {
            for (int col = 0; col < ArcaneJeiLayout.GRID; col++) {
                Ingredient ingredient = grid[row * ArcaneJeiLayout.GRID + col];
                if (ingredient == null) {
                    continue;
                }
                builder.addSlot(RecipeIngredientRole.INPUT,
                                OX - 41 + col * 32,
                                OY - 41 + row * 32)
                        .add(ingredient);
            }
        }

        AspectList crystals = recipe.getCrystals();
        if (crystals != null && crystals.size() > 0) {
            Aspect[] aspects = crystals.getAspects();
            if (aspects != null) {
                int sz = crystals.size();
                int a = 0;
                for (Aspect aspect : aspects) {
                    if (aspect == null) {
                        a++;
                        continue;
                    }
                    int amount = crystals.getAmount(aspect);
                    ItemStack crystal = ArcaneresearchApiHelper.makeCrystal(aspect, amount);
                    if (crystal != null && !crystal.isEmpty()) {
                        builder.addSlot(RecipeIngredientRole.INPUT,
                                        OX + 3 - sz * 10 + a * 20, OY + 58)
                                .add(crystal);
                    }
                    a++;
                }
            }
        }
    }

    @Override
    public void draw(@NotNull IArcaneRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphicsExtractor guiGraphics,
                     double mouseX, double mouseY) {
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;

        var pose = guiGraphics.pose();

        pose.pushMatrix();
        try {
            pose.translate(OX, OY);
            pose.scale(2f, 2f);
            guiGraphics.blit(GuiPipeline.TEXTURED, OVERLAY_TEXTURE, -26, -26, 112, 15, 52, 52, 256, 256);
            guiGraphics.blit(GuiPipeline.TEXTURED, OVERLAY_TEXTURE, -8, -46, 20, 3, 16, 16, 256, 256);
        } finally {
            pose.popMatrix();
        }

        pose.pushMatrix();
        try {
            pose.translate(OX, OY);
            pose.scale(2f, 2f);
            guiGraphics.blit(GuiPipeline.TEXTURED, OVERLAY_TEXTURE, -6, 40, 68, 76, 12, 12, 256, 256);
        } finally {
            pose.popMatrix();
        }

        int visCost = recipe.getVis();
        if (visCost > 0) {
            guiGraphics.centeredText(font, "" + visCost, OX, OY + 90, 0xFF8080FF);
        }

        JeiResearch.drawTopRight(guiGraphics, recipe.getResearch(), WIDTH);
    }

    @Override
    public void getTooltip(@NotNull ITooltipBuilder tooltip, @NotNull IArcaneRecipe recipe,
                           @NotNull IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        List<Component> lines = JeiResearch.tooltip(recipe.getResearch(), mouseX, mouseY, WIDTH);
        if (!lines.isEmpty()) {
            tooltip.addAll(lines);
        }
    }
}