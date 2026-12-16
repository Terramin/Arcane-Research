package arcaneresearch.common.tiles.misc;

import arcaneresearch.api.aura.AuraHelper;
import arcaneresearch.common.blocks.misc.BlockLiquidAspect;
import arcaneresearch.common.lib.liquid.LiquidAspectRules;
import arcaneresearch.common.lib.liquid.LiquidAspectState;
import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;






public class TileLiquidAspect extends TileArcaneresearch {

    private int evaporationTicks;

    public TileLiquidAspect(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileLiquidAspect(BlockPos pos, BlockState state) {
        this(ModBlockEntities.LIQUID_ASPECT.get(), pos, state);
    }





    public static void serverTick(Level level, BlockPos pos, BlockState state, TileLiquidAspect tile) {
        if (!(state.getBlock() instanceof BlockLiquidAspect)) {
            return;
        }
        tile.evaporationTicks++;
        if (tile.evaporationTicks < LiquidAspectRules.EVAPORATION_TICKS) {
            return;
        }
        tile.evaporationTicks = 0;
        int amount = LiquidAspectState.getAmount(state);
        AuraHelper.polluteAura(level, pos, 1.0f, true);
        if (amount <= 1) {
            level.removeBlock(pos, false);
        } else {

            level.setBlock(pos, LiquidAspectState.withAmount(state, amount - 1), 3);
            level.scheduleTick(pos, state.getBlock(), BlockLiquidAspect.TICK_RATE);
            tile.setChanged();
        }
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
        tag.putInt("Evaporation", evaporationTicks);
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        evaporationTicks = Math.max(0, Math.min(
                LiquidAspectRules.EVAPORATION_TICKS - 1, tag.getIntOr("Evaporation", 0)));
    }
}
