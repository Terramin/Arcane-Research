package arcaneresearch.common.items.curios;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.items.IRunicArmor;
import arcaneresearch.api.wands.IFocusHost;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.SlotContext;
import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;
import java.util.Objects;

public class AmuletVisItem extends EquippableCurioItem implements IRunicArmor {
    private final boolean isCrafted;

    private static net.minecraft.nbt.CompoundTag getCustomTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public AmuletVisItem(boolean crafted) {
        super(RegistrationId.item(new Item.Properties())
                .rarity(crafted ? Rarity.RARE : Rarity.UNCOMMON), CurioSlot.AMULET);
        this.isCrafted = crafted;
    }

    public static AmuletVisItem createFound() {
        return new AmuletVisItem(false);
    }

    public static AmuletVisItem createCrafted() {
        return new AmuletVisItem(true);
    }

    @Override
    public int getRunicCharge(ItemStack stack) {
        return 0;
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity entity = slotContext.entity();
        if (entity instanceof Player player && !player.level().isClientSide()) {
            tickWorn(player, stack);
        }
    }

    public void tickWorn(Player player, ItemStack stack) {
        if (player.tickCount % 5 != 0) {
            return;
        }
        try {
            ItemStack held = player.getMainHandItem();
            if (!held.isEmpty() && held.getItem() instanceof IFocusHost wand) {
                AspectList room = wand.getAspectsWithRoom(held);
                if (room != null) {
                    for (Aspect aspect : room.getAspects()) {
                        if (aspect == null || getVis(stack, aspect) <= 0) {
                            continue;
                        }
                        int wandVis = held.has(DataComponents.CUSTOM_DATA) ? getCustomTag(held).getIntOr(aspect.getTag(), 0) : 0;
                        int amt = Math.min(5, wand.getMaxVisHundredths(held) - wandVis);
                        amt = Math.min(amt, getVis(stack, aspect));
                        if (amt > 0) {
                            storeVis(stack, aspect, getVis(stack, aspect) - amt);
                            final int added = amt;
                            CustomData.update(DataComponents.CUSTOM_DATA, held, tag -> tag.putInt(aspect.getTag(), wandVis + added));
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                @NotNull TooltipDisplay display, @NotNull Consumer<Component> tooltip,
                                @NotNull TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.arcaneresearch.amulet_vis.text")
                .withStyle(ChatFormatting.AQUA));
        if (isCrafted) {
            tooltip.accept(Component.translatable("item.arcaneresearch.amulet_vis.crafted")
                    .withStyle(ChatFormatting.GRAY));
        }
        try {
            java.text.DecimalFormat fmt = new java.text.DecimalFormat("#######.##");
            tooltip.accept(Component.translatable("item.capacity.text")
                    .append(": " + fmt.format(getMaxVis(stack) / 100.0F))
                    .withStyle(ChatFormatting.GOLD));
            if (stack.has(DataComponents.CUSTOM_DATA)) {
                for (Aspect aspect : Aspect.getPrimalAspects()) {
                    if (aspect != null && getCustomTag(stack).contains(aspect.getTag())) {
                        String amount = fmt.format(getCustomTag(stack).getIntOr(aspect.getTag(), 0) / 100.0F);
                        tooltip.accept(Component.literal(" §" + aspect.getChatcolor() + aspect.getName()
                                + "§r x " + amount));
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    public int getMaxVis(ItemStack stack) {
        return isCrafted ? 25000 : 2500;
    }

    public int getVis(ItemStack stack, Aspect aspect) {
        if (aspect != null && stack.has(DataComponents.CUSTOM_DATA) && getCustomTag(stack).contains(aspect.getTag())) {
            return getCustomTag(stack).getIntOr(aspect.getTag(), 0);
        }
        return 0;
    }

    public void storeVis(ItemStack stack, Aspect aspect, int amount) {
        if (aspect != null && !stack.isEmpty()) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(aspect.getTag(), Math.max(0, amount)));
        }
    }

    public AspectList getAllVis(ItemStack stack) {
        AspectList out = new AspectList();
        try {
            for (Aspect aspect : Aspect.getPrimalAspects()) {
                if (aspect == null) {
                    continue;
                }
                out.merge(aspect, stack.has(DataComponents.CUSTOM_DATA) ? getCustomTag(stack).getIntOr(aspect.getTag(), 0) : 0);
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    public AspectList getAspectsWithRoom(ItemStack stack) {
        AspectList out = new AspectList();
        try {
            AspectList cur = getAllVis(stack);
            for (Aspect aspect : cur.getAspects()) {
                if (aspect != null && cur.getAmount(aspect) < getMaxVis(stack)) {
                    out.add(aspect, 1);
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    public boolean consumeAllVis(ItemStack stack, Player player, AspectList cost,
                                 boolean doit, boolean crafting) {
        if (cost == null || cost.size() == 0) {
            return false;
        }
        try {
            for (Aspect aspect : cost.getAspects()) {
                if (aspect == null) {
                    continue;
                }
                if (getVis(stack, aspect) < cost.getAmount(aspect) * 100) {
                    return false;
                }
            }
            if (doit) {
                for (Aspect aspect : cost.getAspects()) {
                    if (aspect == null) {
                        continue;
                    }
                    storeVis(stack, aspect, getVis(stack, aspect) - cost.getAmount(aspect) * 100);
                }
            }
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    public int addVis(ItemStack stack, Aspect aspect, int amount, boolean simulate) {
        if (aspect == null || !aspect.isPrimal()) {
            return amount;
        }
        int storeAmount = getVis(stack, aspect) + amount * 100;
        int leftover = Math.max(storeAmount - getMaxVis(stack), 0);
        if (!simulate) {
            storeVis(stack, aspect, Math.min(storeAmount, getMaxVis(stack)));
        }
        return leftover / 100;
    }
}
