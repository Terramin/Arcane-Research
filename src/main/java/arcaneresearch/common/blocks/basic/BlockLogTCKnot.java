package arcaneresearch.common.blocks.basic;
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
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;


import javax.annotation.Nullable;
import java.util.function.Supplier;






public class BlockLogTCKnot extends BlockLogTC implements EntityBlock {
    public BlockLogTCKnot(Properties properties) {
        super(properties);
    }

    public static BlockLogTCKnot createGreatwood() {
        return new BlockLogTCKnot(RegistrationId.block(Properties.of())
                .mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ?
                        MapColor.COLOR_BROWN : MapColor.PODZOL)
                .strength(2.0f, 5.0f)
                .sound(BlockSoundSets.WOOD));
    }

    public static BlockLogTCKnot createSilverwood() {
        return new BlockLogTCKnot(RegistrationId.block(Properties.of())
                .mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ?
                        MapColor.QUARTZ : MapColor.WOOL)
                .strength(2.0f, 5.0f)
                .sound(BlockSoundSets.WOOD));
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
