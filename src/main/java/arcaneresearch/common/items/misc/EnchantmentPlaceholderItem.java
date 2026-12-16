package arcaneresearch.common.items.misc;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class EnchantmentPlaceholderItem extends Item {

    private static final Style TOOLTIP_STYLE = Style.EMPTY
            .withItalic(true)
            .withColor(ChatFormatting.DARK_AQUA);

    public EnchantmentPlaceholderItem() {
        super(RegistrationId.item(RegistrationId.item(new Properties()))
                .stacksTo(1)
                .rarity(Rarity.RARE));
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        return true;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return true;
    }

    
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                @NotNull TooltipDisplay display, @NotNull Consumer<Component> tooltip,
                                @NotNull TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.enchanted_placeholder.text")
                .withStyle(TOOLTIP_STYLE));
    }
}