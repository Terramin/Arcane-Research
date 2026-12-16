package arcaneresearch.common.lib.crafting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import arcaneresearch.common.items.armor.ItemRobeArmor;
import java.util.ArrayList;
import java.util.List;
public class RecipesRobeArmorDyes implements CraftingRecipe {
    public RecipesRobeArmorDyes() {
    }

    public RecipesRobeArmorDyes(net.minecraft.resources.Identifier id,
                                net.minecraft.world.item.crafting.CraftingBookCategory category) {
        this();
    }
    @Override
    public boolean matches(CraftingInput inv, Level level) {
        ItemStack armor = ItemStack.EMPTY;
        List<ItemStack> dyes = new ArrayList<>();
        for (int i = 0; i < inv.size(); ++i) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() instanceof ItemRobeArmor) {
                if (!armor.isEmpty()) {
                    return false;
                }
                armor = stack;
            } else {
                if (!(stack.getItem() instanceof DyeItem)) {
                    return false;
                }
                dyes.add(stack);
            }
        }
        return !armor.isEmpty() && !dyes.isEmpty();
    }
    @Override
    public ItemStack assemble(CraftingInput inv) {
        ItemStack armorStack = ItemStack.EMPTY;
        int[] rgb = new int[3];
        int brightnessSum = 0;
        int count = 0;
        ItemRobeArmor armorItem = null;
        for (int k = 0; k < inv.size(); ++k) {
            ItemStack stack = inv.getItem(k);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() instanceof ItemRobeArmor robe) {
                if (!armorStack.isEmpty()) {
                    return ItemStack.EMPTY;
                }
                armorItem = robe;
                armorStack = stack.copy();
                armorStack.setCount(1);
                if (robe.hasCustomColor(stack)) {
                    int color = robe.getColor(stack);
                    float r = (color >> 16 & 0xFF) / 255.0f;
                    float g = (color >> 8 & 0xFF) / 255.0f;
                    float b = (color & 0xFF) / 255.0f;
                    brightnessSum += (int) (Math.max(r, Math.max(g, b)) * 255.0f);
                    rgb[0] += (int) (r * 255.0f);
                    rgb[1] += (int) (g * 255.0f);
                    rgb[2] += (int) (b * 255.0f);
                    ++count;
                }
            } else {
                DyeColor dyeColor = stack.get(DataComponents.DYE);
                if (!(stack.getItem() instanceof DyeItem) || dyeColor == null) {
                    return ItemStack.EMPTY;
                }
                int dyeRgb = dyeColor(dyeColor);
                int r = dyeRgb >> 16 & 0xFF;
                int g = dyeRgb >> 8 & 0xFF;
                int b = dyeRgb & 0xFF;
                brightnessSum += Math.max(r, Math.max(g, b));
                rgb[0] += r;
                rgb[1] += g;
                rgb[2] += b;
                ++count;
            }
        }
        if (armorItem == null || count == 0) {
            return ItemStack.EMPTY;
        }
        int r = rgb[0] / count;
        int g = rgb[1] / count;
        int b = rgb[2] / count;
        float brightness = brightnessSum / (float) count;
        float max = Math.max(r, Math.max(g, b));
        if (max <= 0) {
            return armorStack;
        }
        r = (int) (r * brightness / max);
        g = (int) (g * brightness / max);
        b = (int) (b * brightness / max);
        int color = (r << 8) + g;
        color = (color << 8) + b;
        armorItem.setColor(armorStack, color);
        return armorStack;
    }
    @Override
    public CraftingBookCategory category() {
        return CraftingBookCategory.MISC;
    }
    @Override
    public boolean showNotification() {
        return false;
    }
    @Override
    public String group() {
        return "";
    }
    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }
    @Override
    public RecipeSerializer<? extends CraftingRecipe> getSerializer() {
        return Serializer.INSTANCE;
    }
    public static class Serializer {
        public static final RecipeSerializer<RecipesRobeArmorDyes> INSTANCE = new RecipeSerializer<>(
                com.mojang.serialization.MapCodec.unit(new RecipesRobeArmorDyes()),
                net.minecraft.network.codec.StreamCodec.unit(new RecipesRobeArmorDyes()));
    }

    static int dyeColor(DyeColor color) {
        return switch (color) {
            case WHITE -> 0xF9FFFE;
            case ORANGE -> 0xF9801D;
            case MAGENTA -> 0xC74EBD;
            case LIGHT_BLUE -> 0x3AB3DA;
            case YELLOW -> 0xFED83D;
            case LIME -> 0x80C71F;
            case PINK -> 0xF38BAA;
            case GRAY -> 0x474F52;
            case LIGHT_GRAY -> 0x9D9D97;
            case CYAN -> 0x169C9C;
            case PURPLE -> 0x8932B8;
            case BLUE -> 0x3C44AA;
            case BROWN -> 0x835432;
            case GREEN -> 0x5E7C16;
            case RED -> 0xB02E26;
            case BLACK -> 0x1D1D21;
        };
    }
}
