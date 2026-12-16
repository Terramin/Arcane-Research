package arcaneresearch.common.items.curios;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import arcaneresearch.api.capabilities.IPlayerWarp;
import arcaneresearch.api.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.api.items.IVisDiscountGear;
import arcaneresearch.api.items.IWarpingGear;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class VoidseerCharmItem extends EquippableCurioItem implements IVisDiscountGear, IWarpingGear {
    public VoidseerCharmItem() {
        super(RegistrationId.item(new Item.Properties())
                .rarity(Rarity.RARE), CurioSlot.CHARM);
    }

    @Override
    public int getVisDiscount(ItemStack stack, Player player) {
        int permanentWarp = getPlayerPermanentWarp(player);
        permanentWarp = Math.min(100, permanentWarp);
        return (int) (permanentWarp / 100.0f * 25.0f);
    }

    @Override
    public int getWarp(ItemStack stack, Player player) {
        return getVisDiscount(stack, player) / 5;
    }

    private int getPlayerPermanentWarp(Player player) {
        IPlayerWarp warp = ArcaneresearchCapabilities.getWarp(player);
        if (warp != null) {
            return warp.get(IPlayerWarp.EnumWarpType.PERMANENT);
        }
        return 0;
    }

    
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                @NotNull TooltipDisplay display, @NotNull Consumer<Component> tooltip,
                                @NotNull TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.arcaneresearch.voidseer_charm.text")
                .withStyle(ChatFormatting.DARK_BLUE, ChatFormatting.ITALIC));
    }
}
