package thaumicenergistics.tile;

// EN: RV6 TileNetwork parity on the modern AE2 API: an in-world grid node host with a managed node.
// RU: Паритет RV6 TileNetwork на современном API AE2: хост узла сети в мире с управляемым узлом.
// EN: Flags, idle power, exposed sides and colour match the old ThEGridBlock (REQUIRE_CHANNEL, 1 AE/t,
// RU: Флаги, потребление, открытые стороны и цвет соответствуют старому ThEGridBlock (REQUIRE_CHANNEL, 1 AE/t,
// EN: all sides, transparent). Node lifecycle is handled via GridHelper.onFirstTick + create/destroy.
// RU: все стороны, прозрачный). Жизненный цикл узла — через GridHelper.onFirstTick + create/destroy.
// EN: TODO(TILE-NET-01): securityBreak() from RV6 is not ported; AE2 handles denied nodes itself.
// RU: TODO(TILE-NET-01): securityBreak() из RV6 не перенесён; AE2 сам обрабатывает запрещённые узлы.
// EN: TODO(TILE-NET-02): no visual grid-state animation (old markDirty update packet) is implemented.
// RU: TODO(TILE-NET-02): визуальная анимация состояния сети (старый update-пакет markDirty) не реализована.

import java.util.EnumSet;

import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.util.AECableType;
import appeng.api.util.AEColor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TileNetwork extends TileBase implements IInWorldGridNodeHost {
    private static final IGridNodeListener<TileNetwork> NODE_LISTENER = new IGridNodeListener<>() {
        @Override
        public void onSaveChanges(TileNetwork owner, IGridNode node) {
            owner.setChanged();
        }

        @Override
        public void onStateChanged(TileNetwork owner, IGridNode node, IGridNodeListener.State state) {
            owner.setChanged();
            if (owner.level != null && !owner.level.isClientSide) {
                BlockState blockState = owner.getBlockState();
                owner.level.sendBlockUpdated(owner.worldPosition, blockState, blockState, 3);
            }
        }
    };

    private final IManagedGridNode mainNode;

    protected TileNetwork(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.mainNode = GridHelper.createManagedNode(this, NODE_LISTENER)
                .setFlags(GridFlags.REQUIRE_CHANNEL)
                .setIdlePowerUsage(1.0)
                .setInWorldNode(true)
                .setGridColor(AEColor.TRANSPARENT)
                .setExposedOnSides(EnumSet.allOf(Direction.class));
    }

    public final IManagedGridNode getMainNode() {
        return mainNode;
    }

    /** EN: RV6 BlockNetwork.onBlockPlacedBy equivalent. RU: Эквивалент RV6 BlockNetwork.onBlockPlacedBy. */
    public final void setOwningPlayer(Player player) {
        mainNode.setOwningPlayer(player);
    }

    @Override
    public IGridNode getGridNode(Direction dir) {
        return mainNode.getNode();
    }

    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.SMART;
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        // EN: Creating a node must be deferred until the chunk is ticking (AE2 API requirement).
        // RU: Создание узла откладывается до тикающего чанка (требование API AE2).
        GridHelper.onFirstTick(this, be -> be.mainNode.create(be.level, be.worldPosition));
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        mainNode.destroy();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        mainNode.destroy();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        mainNode.saveToNBT(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        mainNode.loadFromNBT(tag);
    }
}
