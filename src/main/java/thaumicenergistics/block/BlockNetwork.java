package thaumicenergistics.block;

// EN: RV6 BlockNetwork parity: a block whose block entity hosts an AE2 grid node.
// RU: Паритет RV6 BlockNetwork: блок, чей block entity является хостом узла сети AE2.
// EN: In 1.20.1 the old player-ID assignment is replaced by IManagedGridNode.setOwningPlayer(...).
// RU: В 1.20.1 старая установка ID игрока заменена на IManagedGridNode.setOwningPlayer(...).
// EN: TODO(BLK-03): no separate network block was registered in RV6; this is an abstract base only.
// RU: TODO(BLK-03): отдельный сетевой блок в RV6 не регистрировался; это только абстрактная база.

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import thaumicenergistics.tile.TileNetwork;

public abstract class BlockNetwork extends BlockBase {
    protected BlockNetwork(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer,
                            ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide) {
            return;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof TileNetwork network && placer instanceof Player player) {
            network.setOwningPlayer(player);
        }
    }
}
