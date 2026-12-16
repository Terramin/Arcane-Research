package arcaneresearch.common.tiles;

import arcaneresearch.common.lib.network.PacketHandler;
import arcaneresearch.common.lib.network.tiles.PacketTileToClient;
import arcaneresearch.common.lib.network.tiles.PacketTileToServer;
import arcaneresearch.common.lib.utils.WholeTagCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.extensions.IMenuProviderExtension;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public abstract class TileArcaneresearch extends BlockEntity implements IMenuProviderExtension {





    @Override
    public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(worldPosition);
    }

    public TileArcaneresearch(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        CompoundTag tag = new CompoundTag();
        writeSyncNBT(tag);
        output.store(WholeTagCodec.MAP_CODEC, tag);
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        input.read(WholeTagCodec.MAP_CODEC).ifPresent(this::readSyncNBT);
    }

    protected void writeSyncNBT(CompoundTag tag) {
    }

    protected void readSyncNBT(CompoundTag tag) {
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        writeSyncNBT(tag);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public void syncTile(boolean rerender) {
        if (level != null && !level.isClientSide()) {
            setChanged();
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, rerender ? 3 : 2);
        }
    }

    public void markDirtyAndSync() {
        if (level != null && !level.isClientSide()) {
            syncTile(false);
        } else {
            setChanged();
        }
    }

    public void messageFromServer(CompoundTag nbt) {
    }

    public void messageFromClient(CompoundTag nbt, ServerPlayer player) {
    }

    public void sendMessageToClients(CompoundTag nbt) {
        if (level != null && !level.isClientSide()) {
            PacketHandler.sendToAllTracking(new PacketTileToClient(worldPosition, nbt), this);
        }
    }

    public void sendMessageToServer(CompoundTag nbt) {
        if (level != null && level.isClientSide()) {
            PacketHandler.sendToServer(new PacketTileToServer(worldPosition, nbt));
        }
    }
}