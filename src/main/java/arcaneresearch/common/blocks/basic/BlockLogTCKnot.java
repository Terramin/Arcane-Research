package arcaneresearch.common.blocks.basic;

import arcaneresearch.common.lib.utils.CreativeHelper;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.blocks.aura.AuraBlockEntities;
import arcaneresearch.common.items.resources.ItemWispEssence;
import arcaneresearch.common.tiles.aura.AuraNodeTile;
import arcaneresearch.common.tiles.aura.TileWarpwoodLogKnot;
import arcaneresearch.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/**
 * Knot log variant that contains an aura node.
 * <p>
 * Matches legacy code behavior for node-bearing logs, including the reduced vis cap and recharge rate.
 */
public class BlockLogTCKnot extends BlockLogTC implements EntityBlock {
    public BlockLogTCKnot(Properties properties) {
        super(properties);
    }

    public static BlockLogTCKnot createGreatwood() {
        return new BlockLogTCKnot(Properties.of()
                .mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ?
                        MapColor.COLOR_BROWN : MapColor.PODZOL)
                .strength(2.0f, 5.0f)
                .sound(SoundType.WOOD));
    }

    public static BlockLogTCKnot createSilverwood() {
        return new BlockLogTCKnot(Properties.of()
                .mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ?
                        MapColor.QUARTZ : MapColor.WOOL)
                .strength(2.0f, 5.0f)
                .sound(SoundType.WOOD));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileWarpwoodLogKnot(AuraBlockEntities.WARPWOOD_LOG_KNOT_NODE.get(), pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return type == AuraBlockEntities.WARPWOOD_LOG_KNOT_NODE.get()
                    ? (BlockEntityTicker<T>) (BlockEntityTicker<TileWarpwoodLogKnot>) TileWarpwoodLogKnot::clientTick
                    : null;
        }
        return type == AuraBlockEntities.WARPWOOD_LOG_KNOT_NODE.get()
                ? (BlockEntityTicker<T>) (BlockEntityTicker<TileWarpwoodLogKnot>) TileWarpwoodLogKnot::serverTick
                : null;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.arcaneresearch.log_knot").withStyle(ChatFormatting.DARK_PURPLE));
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, net.minecraft.world.entity.player.Player player) {
        if (!level.isClientSide && CreativeHelper.isCreative(player)) {
            BlockEntity te = level.getBlockEntity(pos);
            if (te instanceof AuraNodeTile node) {
                node.setAspects(new AspectList());
            }
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (!level.isClientSide) {
                BlockEntity te = level.getBlockEntity(pos);
                if (te instanceof AuraNodeTile node) {
                    AspectList aspects = node.getAspects();
                    if (aspects != null && aspects.size() > 0) {
                        for (Aspect aspect : aspects.getAspects()) {
                            int amount = aspects.getAmount(aspect);
                            if (amount >= 5) {
                                int stacks = amount / 10 + 1;
                                for (int a = 0; a < stacks; a++) {
                                    ItemStack ess = ItemWispEssence.createStack(ModItems.WISP_ESSENCE.get(), aspect, 1);
                                    ItemEntity entity = new ItemEntity(level,
                                            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, ess);
                                    level.addFreshEntity(entity);
                                }
                            }
                        }
                    }
                }
            }
            // super.onRemove schedules leaf decay checks (BlockLogTC) and removes BE via level call below
            super.onRemove(state, level, pos, newState, movedByPiston);
            level.removeBlockEntity(pos);
        } else {
            super.onRemove(state, level, pos, newState, movedByPiston);
        }
    }
}
