package arcaneresearch.common.blocks.world.plants;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import arcaneresearch.common.lib.utils.CreativeHelper;

import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.blocks.aura.AuraBlockEntities;
import arcaneresearch.common.tiles.aura.AuraNodeTile;
import arcaneresearch.common.tiles.aura.TileWarpwoodLogKnot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

import javax.annotation.Nullable;






public class BlockWarpwoodLogKnot extends BlockWarpwoodLog implements EntityBlock {
    public BlockWarpwoodLogKnot(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public static BlockWarpwoodLogKnot createWarpwoodKnot() {
        return new BlockWarpwoodLogKnot(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.COLOR_BLACK)
                .strength(2.5F, 5.0F)
                .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.WOOD));
    }

    @Override
    public int getBurnOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 0;
    }

    @Override
    public int getIgniteOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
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
        if (level.isClientSide()) {
            return type == AuraBlockEntities.WARPWOOD_LOG_KNOT_NODE.get()
                    ? (BlockEntityTicker<T>) (BlockEntityTicker<TileWarpwoodLogKnot>) TileWarpwoodLogKnot::clientTick
                    : null;
        }
        return type == AuraBlockEntities.WARPWOOD_LOG_KNOT_NODE.get()
                ? (BlockEntityTicker<T>) (BlockEntityTicker<TileWarpwoodLogKnot>) TileWarpwoodLogKnot::serverTick
                : null;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, net.minecraft.world.entity.player.Player player) {
        if (!level.isClientSide() && CreativeHelper.isCreative(player)) {
            BlockEntity te = level.getBlockEntity(pos);
            if (te instanceof AuraNodeTile node) {
                node.setAspects(new AspectList());
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

}
