package arcaneresearch.common.tiles.aura;
import arcaneresearch.common.lib.utils.WholeTagCodec;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import arcaneresearch.common.blocks.aura.BlockStabilizer;
import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.client.fx.FXDispatcher;
import net.neoforged.api.distmarker.Dist;
import org.jetbrains.annotations.NotNull;

public class StabilizerTile extends TileArcaneresearch {
    public int count = 0;
    private int lock = 1;

    private AABB renderBox;

    public StabilizerTile(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);

        if (state.getBlock() instanceof BlockStabilizer stab) {
            this.lock = stab.isAdvanced() ? 2 : 1;
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, StabilizerTile tile) {
        if (level == null) return;

        BlockEntity above = level.getBlockEntity(pos.above());
        if (pos.getY() < level.getMaxY() - 1
                && (above instanceof AuraNodeTile || above instanceof TileNodeEnergized)
                && !level.hasNeighborSignal(pos)) {

            if (tile.count < 37) {
                tile.count++;
            }

            if (tile.count > 30 && tile.count % 3 == 0) {
                double x = pos.getX() + 0.5D + (level.getRandom().nextFloat() - 0.5D) * 0.6D;
                double z = pos.getZ() + 0.5D + (level.getRandom().nextFloat() - 0.5D) * 0.6D;

                FXDispatcher.INSTANCE.drawStabilizerParticles(
                        x, pos.getY() + 1.0D, z, 0.0D, 0.06D, 0.0D, 24);
            }
        } else if (tile.count > 0) {
            tile.count--;
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, StabilizerTile tile) {
    }

    public int getLock() {
        return this.lock;
    }

        public AABB getRenderBoundingBox() {
        if (renderBox == null) {
            renderBox = new AABB(
                    worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    worldPosition.getX() + 1, worldPosition.getY() + 2, worldPosition.getZ() + 1
            );
        }

        return renderBox;
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        CompoundTag tag = new CompoundTag();
        portSaveExtra(tag);
        output.store(WholeTagCodec.MAP_CODEC, tag);
    }

    private void portSaveExtra(CompoundTag tag) {
        tag.putInt("stabLock", this.lock);
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
        tag.putInt("stabLock", this.lock);
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        input.read(WholeTagCodec.MAP_CODEC).ifPresent(this::portLoadExtra);
    }

    private void portLoadExtra(CompoundTag tag) {
        if (tag.contains("stabLock")) {
            this.lock = tag.getIntOr("stabLock", 0);
        }
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);

        if (tag.contains("stabLock")) {
            this.lock = tag.getIntOr("stabLock", 0);
        }
    }
}