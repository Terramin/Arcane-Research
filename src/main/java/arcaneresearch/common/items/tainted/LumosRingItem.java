package arcaneresearch.common.items.tainted;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.common.items.curios.CurioSlot;
import arcaneresearch.common.items.curios.EquippableCurioItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.SlotContext;

import java.util.function.Consumer;

 
public class LumosRingItem extends EquippableCurioItem {
    private static final int EFFECT_DURATION = 202;

    public LumosRingItem() {
        super(RegistrationId.item(new Item.Properties()).rarity(Rarity.UNCOMMON), CurioSlot.RING);
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity entity = slotContext.entity();
        if (entity instanceof Player player && !player.level().isClientSide()) {
            player.addEffect(new MobEffectInstance(
                    MobEffects.NIGHT_VISION, EFFECT_DURATION, 0, true, true));
        }
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        LivingEntity entity = slotContext.entity();
        if (entity instanceof Player player && !player.level().isClientSide()) {
            player.removeEffect(MobEffects.NIGHT_VISION);
        }
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context,
                                @NotNull TooltipDisplay display, @NotNull Consumer<Component> tooltip,
                                @NotNull TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.arcaneresearch.lumos_ring.text")
                .withStyle(ChatFormatting.AQUA));
    }
}
