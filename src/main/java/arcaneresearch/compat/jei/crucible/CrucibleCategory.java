package arcaneresearch.compat.jei.crucible;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.client.lib.AspectRenderer;
import arcaneresearch.common.lib.crafting.CrucibleRecipeType;
import arcaneresearch.compat.jei.JeiResearch;
import arcaneresearch.compat.jei.ArcaneresearchJEIPlugin;
import arcaneresearch.init.ModBlocks;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class CrucibleCategory implements IRecipeCategory<CrucibleRecipeType> {
    public static final Identifier UID =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "crucible");

    private static final Identifier OVERLAY_TEXTURE =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID,
                    "textures/gui/gui_researchbook_overlay.png");
    private static final int WIDTH = 140;
    private static final int HEIGHT = 130;
    private static final int OX = 70;
    private static final int OY = 60;

    private final IDrawable icon;
    private final Component title;

    private CrucibleRecipeType cachedRecipe;
    private List<AspectSpot> cachedSpots = List.of();

    public CrucibleCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModBlocks.CRUCIBLE.get()));
        this.title = Component.translatable("gui.arcaneresearch.crucible");
    }

    private static List<AspectSpot> layoutAspects(AspectList aspects) {
        List<AspectSpot> spots = new ArrayList<>();
        if (aspects == null || aspects.isEmpty()) {
            return spots;
        }
        Aspect[] sorted = aspects.getAspectsSortedByName();
        if (sorted == null || sorted.length == 0) {
            return spots;
        }
        int size = aspects.size();
        int rows = (size - 1) / 3;
        int shift = (3 - size % 3) * 10;
        int sx = OX - 28;
        int sy = OY + 8 - 10 * rows;
        int total = 0;
        for (Aspect tag : sorted) {
            if (tag == null) {
                continue;
            }
            int m = 0;
            if (total / 3 >= rows && (rows > 1 || size < 3)) {
                m = 1;
            }
            int vx = sx + total % 3 * 20 + shift * m;
            int vy = sy + total / 3 * 20;
            spots.add(new AspectSpot(tag, aspects.getAmount(tag), vx, vy));
            total++;
        }
        return spots;
    }

    private List<AspectSpot> spotsFor(CrucibleRecipeType recipe) {
        if (recipe == null) {
            return List.of();
        }
        if (cachedRecipe != recipe) {
            cachedRecipe = recipe;
            cachedSpots = layoutAspects(recipe.getAspects());
        }
        return cachedSpots;
    }

    @Override
    public @NotNull RecipeType<CrucibleRecipeType> getRecipeType() {
        return ArcaneresearchJEIPlugin.CRUCIBLE_TYPE;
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

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull CrucibleRecipeType recipe, @NotNull IFocusGroup focuses) {
        Ingredient catalyst = recipe.getCatalyst();
        if (catalyst != null && !catalyst.isEmpty()) {
            builder.addSlot(RecipeIngredientRole.INPUT, OX - 65, OY - 57)
                    .addIngredients(catalyst);
        }
        Minecraft mc = Minecraft.getInstance();
        RegistryAccess registryAccess = mc.level != null
                ? mc.level.registryAccess()
                : RegistryAccess.EMPTY;
        ItemStack result = recipe.getResultItem(registryAccess);
        builder.addSlot(RecipeIngredientRole.OUTPUT, OX - 9, OY - 51)
                .addItemStack(result);
    }

    @Override
    public void draw(@NotNull CrucibleRecipeType recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphicsExtractor guiGraphics,
                     double mouseX, double mouseY) {

        var pose = guiGraphics.pose();
        pose.pushMatrix();
        try {
            pose.translate(OX, OY);
            pose.scale(2f, 2f);
            guiGraphics.blit(GuiPipeline.TEXTURED, OVERLAY_TEXTURE, -28, -29, 0, 3, 56, 17, 256, 256);
            guiGraphics.blit(GuiPipeline.TEXTURED, OVERLAY_TEXTURE, -28, -12, 0, 20, 56, 48, 256, 256);
            guiGraphics.blit(GuiPipeline.TEXTURED, OVERLAY_TEXTURE, -25, -26, 100, 84, 11, 13, 256, 256);
        } finally {
            pose.popMatrix();
        }

        for (AspectSpot spot : spotsFor(recipe)) {
            AspectRenderer.drawAspect(guiGraphics, spot.x(), spot.y(), spot.aspect(), spot.amount());
        }

        JeiResearch.drawTopRight(guiGraphics, recipe.getResearch(), WIDTH);
    }

    @Override
    public void getTooltip(@NotNull ITooltipBuilder tooltip, @NotNull CrucibleRecipeType recipe,
                           @NotNull IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        for (AspectSpot spot : spotsFor(recipe)) {
            if (AspectRenderer.isMouseOverAspect(spot.x(), spot.y(), (int) mouseX, (int) mouseY)) {
                List<Component> lines = AspectRenderer.getAspectTooltip(spot.aspect(), spot.amount());
                if (!lines.isEmpty()) {
                    tooltip.addAll(lines);
                }
                return;
            }
        }
        List<Component> lines = JeiResearch.tooltip(recipe.getResearch(), mouseX, mouseY, WIDTH);
        if (!lines.isEmpty()) {
            tooltip.addAll(lines);
        }
    }

    private record AspectSpot(Aspect aspect, int amount, int x, int y) {
    }
}