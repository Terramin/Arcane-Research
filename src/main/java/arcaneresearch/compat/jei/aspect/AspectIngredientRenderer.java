package arcaneresearch.compat.jei.aspect;

import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.rendering.IIngredientRenderContext;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.client.lib.AspectRenderer;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class AspectIngredientRenderer implements IIngredientRenderer<AspectList> {

    @SuppressWarnings("removal")
    @Override
    public void render(@NotNull GuiGraphicsExtractor guiGraphics, @Nullable AspectList ingredient) {
        render(guiGraphics, ingredient, 0, 0, IIngredientRenderContext.INGREDIENT);
    }

    @Override
    public void render(@NotNull GuiGraphicsExtractor guiGraphics, @Nullable AspectList ingredient,
                       int posX, int posY, @NotNull IIngredientRenderContext context) {
        if (ingredient == null) {
            return;
        }
        Aspect aspect = AspectIngredient.first(ingredient);
        if (aspect != null) {
            AspectRenderer.drawAspect(guiGraphics, posX, posY, aspect);
        }
    }

    @Override
    public @NotNull List<Component> getTooltip(@NotNull AspectList ingredient,
                                              net.minecraft.world.item.Item.@NotNull TooltipContext tooltipContext,
                                              @Nullable Player player,
                                              @NotNull TooltipFlag tooltipFlag) {
        return buildTooltip(ingredient);
    }

    private static List<Component> buildTooltip(AspectList ingredient) {
        if (ingredient == null) {
            return List.of();
        }
        Aspect aspect = AspectIngredient.first(ingredient);
        if (aspect == null) {
            return List.of();
        }
        List<Component> lines = new ArrayList<>(2);
        String name = aspect.getName();
        if (name != null && !name.isEmpty()) {
            lines.add(Component.literal(name).withStyle(ChatFormatting.AQUA));
        }
        String desc = aspect.getLocalizedDescription();
        if (desc != null && !desc.isEmpty()) {
            lines.add(Component.literal(desc).withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }
}