package arcaneresearch.common.items.consumables;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.blocks.ILabelable;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ItemLabel extends Item {
    private final boolean isFilled;

    public ItemLabel(boolean filled) {
        super(RegistrationId.item(new Item.Properties()));
        this.isFilled = filled;
    }

    public static ItemLabel createBlank() {
        return new ItemLabel(false);
    }

    public static ItemLabel createFilled() {
        return new ItemLabel(true);
    }

    public Aspect getAspect(ItemStack stack) {
        if (isFilled && stack.has(DataComponents.CUSTOM_DATA)) {
            CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            if (tag.contains("aspect")) {
                return Aspect.getAspect(tag.getStringOr("aspect", ""));
            }
        }
        return null;
    }

    public void setAspect(ItemStack stack, Aspect aspect) {
        if (aspect != null) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString("aspect", aspect.getTag()));
        }
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context,
                                @NotNull net.minecraft.world.item.component.TooltipDisplay display,
                                @NotNull java.util.function.Consumer<Component> tooltip, @NotNull TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);

        if (!isFilled) {
            return;
        }

        Aspect aspect = getAspect(stack);
        if (aspect != null) {
            tooltip.accept(Component.translatable("key.arcaneresearch.label.marked").withStyle(ChatFormatting.GOLD)
                    .append(Component.literal(": ").withStyle(ChatFormatting.GOLD))
                    .append(Component.translatable("arcaneresearch.aspect." + aspect.getTag())
                            .withStyle(style -> style.withColor(0xFF000000 | aspect.getColor()))));
        } else {
            tooltip.accept(Component.translatable("key.arcaneresearch.label.marked").withStyle(ChatFormatting.GOLD)
                    .append(Component.literal(": ").withStyle(ChatFormatting.GOLD))
                    .append(Component.translatable("key.arcaneresearch.label.not_set").withStyle(ChatFormatting.GRAY)));
        }
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction side = context.getClickedFace();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        if (level.isClientSide() || player == null) {
            return InteractionResult.PASS;
        }
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof ILabelable labelable) {
            if (labelable.applyLabel(player, pos, side, stack)) {
                stack.shrink(1);
                player.inventoryMenu.broadcastChanges();
                return InteractionResult.SUCCESS;
            }
        }
        BlockEntity te = level.getBlockEntity(pos);
        if (te instanceof ILabelable labelable) {
            if (labelable.applyLabel(player, pos, side, stack)) {
                stack.shrink(1);
                player.inventoryMenu.broadcastChanges();
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }
}
