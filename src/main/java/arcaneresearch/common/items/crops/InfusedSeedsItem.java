package arcaneresearch.common.items.crops;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.common.lib.utils.CreativeHelper;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.crops.InfusedFarmlandBlock;
import arcaneresearch.common.crops.InfusedGrainBlock;
import arcaneresearch.common.crops.InfusedGrainBlockEntity;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.function.Consumer;

 
public final class InfusedSeedsItem extends BlockItem {
    private static final String ASPECT = "mainAspect";
    private static final String TENDENCIES = "aspectTendencies";

    public InfusedSeedsItem() {
        super(ModBlocks.INFUSED_GRAIN.get(), RegistrationId.item(RegistrationId.item(new Properties())).rarity(Rarity.RARE));
    }

    private static CompoundTag getCustomTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    @Nullable
    public static Aspect getAspect(ItemStack stack) {
        if (!stack.has(DataComponents.CUSTOM_DATA) || !getCustomTag(stack).contains(ASPECT)) {
            return Aspect.AIR;
        }
        AspectList list = new AspectList();
        list.readFromNBT(getCustomTag(stack).getCompoundOrEmpty(ASPECT));
        Aspect[] aspects = list.getAspects();
        return aspects.length == 0 ? Aspect.AIR : aspects[0];
    }

    public static void setAspect(ItemStack stack, Aspect aspect) {
        CompoundTag tag = getCustomTag(stack);
        AspectList list = new AspectList().add(aspect == null ? Aspect.AIR : aspect, 1);
        CompoundTag listTag = new CompoundTag();
        list.writeToNBT(listTag);
        tag.put(ASPECT, listTag);
        CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
    }

    public static AspectList getTendencies(ItemStack stack) {
        AspectList list = new AspectList();
        if (stack.has(DataComponents.CUSTOM_DATA) && getCustomTag(stack).contains(TENDENCIES)) {
            list.readFromNBT(getCustomTag(stack).getCompoundOrEmpty(TENDENCIES));
        }
        return list;
    }

    public static void setTendencies(ItemStack stack, AspectList tendencies) {
        CompoundTag listTag = new CompoundTag();
        (tendencies == null ? new AspectList() : tendencies).writeToNBT(listTag);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, custom -> custom.put(TENDENCIES, listTag));
    }

    public static ItemStack stackFor(Aspect aspect) {
        ItemStack stack = new ItemStack(ModItems.INFUSED_SEEDS.get());
        setAspect(stack, aspect);
        setTendencies(stack, new AspectList());
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        Aspect main = getAspect(stack);
        tooltip.accept(Component.translatable("arcaneresearch.aspect." + main.getTag())
                .withStyle(style -> style.withColor(0xFF000000 | main.getColor())));
        AspectList tendencies = getTendencies(stack);
        for (Aspect aspect : tendencies.getAspects()) {
            tooltip.accept(Component.translatable("arcaneresearch.aspect." + aspect.getTag())
                    .withStyle(style -> style.withColor(0xFF000000 | aspect.getColor()))
                    .append(": " + tendencies.getAmount(aspect)));
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getClickedFace() != Direction.UP) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockPos above = pos.above();
        Player player = context.getPlayer();
        if (!(level.getBlockState(pos).getBlock() instanceof FarmlandBlock)
                || level.isOutsideBuildHeight(above)
                || !level.getBlockState(above).canBeReplaced()) {
            return InteractionResult.PASS;
        }
        if (player != null && (!player.mayUseItemAt(pos, Direction.UP, context.getItemInHand())
                || !player.mayUseItemAt(above, Direction.UP, context.getItemInHand()))) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        Aspect aspect = getAspect(context.getItemInHand());
        level.setBlock(pos, ModBlocks.INFUSED_FARMLAND.get().defaultBlockState(), 3);
        BlockState cropState = ((InfusedGrainBlock) ModBlocks.INFUSED_GRAIN.get()).stateFor(aspect);
        level.setBlock(above, cropState, 3);
        BlockEntity entity = level.getBlockEntity(above);
        if (entity instanceof InfusedGrainBlockEntity grain) {
            grain.setup(aspect, getTendencies(context.getItemInHand()));
        }
        level.playSound(null, above, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F);
        if (CreativeHelper.consumesItems(player)) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
