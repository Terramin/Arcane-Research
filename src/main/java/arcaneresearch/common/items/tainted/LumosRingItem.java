package arcaneresearch.common.items.tainted;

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
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.SlotContext;

import javax.annotation.Nullable;
import java.util.List;

/** Ported Tainted Magic bauble: a ring that grants perpetual night vision while equipped. */
public class LumosRingItem extends EquippableCurioItem {
    private static final int EFFECT_DURATION = 202;

    public LumosRingItem() {
        super(new Item.Properties().rarity(Rarity.UNCOMMON), CurioSlot.RING);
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
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.arcaneresearch.lumos_ring.text")
                .withStyle(ChatFormatting.AQUA));
    }
}
