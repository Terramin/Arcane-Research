package arcaneresearch.common.items;
import arcaneresearch.common.lib.utils.RegistrationId;

import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jetbrains.annotations.NotNull;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import arcaneresearch.common.blocks.world.taint.BlockFluxGoo;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModFluids;










public class ItemFluxGooBucket extends Item {

     
    public static final String TAG_AMOUNT = "FluxGoo";
     
    private static final String TAG_MODEL = "CustomModelData";
     
    private static final int BAR_COLOR = 0x931DB7;

    public ItemFluxGooBucket() {
        super(RegistrationId.item(RegistrationId.item(new Properties())).stacksTo(1));
    }

     
    public static int getAmount(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return Math.clamp(tag.getIntOr(TAG_AMOUNT, 0), 0, BlockFluxGoo.QUANTA);
    }

    public static void setAmount(ItemStack stack, int amount) {
        int clamped = Math.clamp(amount, 0, BlockFluxGoo.QUANTA);
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (clamped <= 0) {
            tag.remove(TAG_AMOUNT);
            tag.remove(TAG_MODEL);
            if (tag.isEmpty()) {
                stack.remove(DataComponents.CUSTOM_DATA);
            } else {
                CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
            }
            stack.remove(DataComponents.CUSTOM_MODEL_DATA);
        } else {
            tag.putInt(TAG_AMOUNT, clamped);

            tag.putInt(TAG_MODEL, 1);
            CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
            stack.set(DataComponents.CUSTOM_MODEL_DATA,
                    new CustomModelData(java.util.List.of(1.0F), java.util.List.of(),
                            java.util.List.of(), java.util.List.of()));
        }
    }

     
    public static ItemStack createStack(int amount) {
        ItemStack stack = new ItemStack(ModFluids.FLUX_GOO_BUCKET.get());
        setAmount(stack, amount);
        return stack;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof BlockFluxGoo) {
            return transferWithGoo(context, pos, state);
        }
        return pourIntoWorld(context, pos, state);
    }

     
    private InteractionResult transferWithGoo(UseOnContext context, BlockPos pos, BlockState state) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        if (player != null && !level.mayInteract(player, pos)) {
            return InteractionResult.FAIL;
        }
        int capacity = BlockFluxGoo.QUANTA;
        int bucket = getAmount(stack);
        int block = state.getValue(BlockFluxGoo.LEVEL) + 1;

        boolean pourFirst = player != null && player.isShiftKeyDown();
        FluxGooBucketRules.Transfer transfer =
                FluxGooBucketRules.planTransfer(bucket, block, capacity, pourFirst);
        if (transfer.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            if (transfer.collected() > 0) {
                int drained = BlockFluxGoo.drain(level, pos, state, transfer.collected());
                setAmount(stack, bucket + drained);
                level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0f, 0.5f);
            } else {
                int filled = Math.min(capacity, block + transfer.poured());
                level.setBlock(pos, state.setValue(BlockFluxGoo.LEVEL, filled - 1), 3);
                setAmount(stack, bucket - transfer.poured());
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0f, 0.5f);
            }
        }
        return InteractionResult.SUCCESS;
    }

     
    private InteractionResult pourIntoWorld(UseOnContext context, BlockPos pos, BlockState clicked) {
        ItemStack stack = context.getItemInHand();
        int bucket = getAmount(stack);
        if (bucket <= 0) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos placePos = clicked.canBeReplaced() ? pos : pos.relative(context.getClickedFace());
        BlockState target = level.getBlockState(placePos);
        if (target.getBlock() instanceof BlockFluxGoo || !target.canBeReplaced()) {
            return InteractionResult.PASS;
        }
        if (player != null && (!level.mayInteract(player, placePos)
                || !player.mayUseItemAt(placePos, context.getClickedFace(), stack))) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide()) {
            level.setBlock(placePos, BlockFluxGoo.withLevel(ModBlocks.FLUX_GOO.get(), bucket - 1), 3);
            setAmount(stack, 0);
            level.playSound(null, placePos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0f, 0.5f);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getAmount(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0f * getAmount(stack) / BlockFluxGoo.QUANTA);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, @NotNull TooltipContext context, @NotNull TooltipDisplay display,
                                @NotNull Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable("tooltip.arcaneresearch.flux_goo_bucket",
                getAmount(stack), BlockFluxGoo.QUANTA).withStyle(ChatFormatting.DARK_PURPLE));
    }
}
