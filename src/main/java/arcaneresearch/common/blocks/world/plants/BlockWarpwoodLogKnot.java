package arcaneresearch.common.blocks.world.plants;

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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.TooltipFlag;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Warpwood knot log variant that contains an aura node.
 * <p>
 * Matches legacy code behavior for node-bearing logs, including the reduced vis cap and recharge rate.
 */
public class BlockWarpwoodLogKnot extends BlockWarpwoodLog implements EntityBlock {
    public BlockWarpwoodLogKnot(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public static BlockWarpwoodLogKnot createWarpwoodKnot() {
        return new BlockWarpwoodLogKnot(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BLACK)
                .strength(2.5F, 5.0F)
                .sound(net.minecraft.world.level.block.SoundType.WOOD));
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 0;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 0;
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
            super.onRemove(state, level, pos, newState, movedByPiston);
            level.removeBlockEntity(pos);
        } else {
            super.onRemove(state, level, pos, newState, movedByPiston);
        }
    }
}
