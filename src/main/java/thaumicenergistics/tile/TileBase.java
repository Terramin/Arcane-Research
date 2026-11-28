package thaumicenergistics.tile;

// EN: Modern replacement for the RV6 TileBase: plain BlockEntity base for all mod block entities.
// RU: Современная замена RV6 TileBase: база на BlockEntity для всех block entity мода.
// EN: TODO(TILE-01): legacy IInventory/TileEntity hooks are intentionally dropped.
// RU: TODO(TILE-01): устаревшие хуки IInventory/TileEntity намеренно удалены.

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TileBase extends BlockEntity {
    protected TileBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
