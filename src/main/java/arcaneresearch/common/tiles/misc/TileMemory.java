package arcaneresearch.common.tiles.misc;
import net.minecraft.core.registries.Registries;
import arcaneresearch.common.lib.utils.WholeTagCodec;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class TileMemory extends BlockEntity {

    protected BlockState oldBlock = Blocks.AIR.defaultBlockState();
    protected CompoundTag tileEntityCompound = null;

    public TileMemory(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileMemory(BlockEntityType<?> type, BlockPos pos, BlockState state, BlockState originalBlock) {
        super(type, pos, state);
        this.oldBlock = originalBlock != null ? originalBlock : Blocks.AIR.defaultBlockState();
    }

    public BlockState getOldBlock() {
        return oldBlock;
    }

    public void setOldBlock(BlockState state) {
        BlockState next = state != null ? state : Blocks.AIR.defaultBlockState();
        if (next != oldBlock) {
            this.oldBlock = next;
            setChanged();
        }
    }

    public CompoundTag getTileEntityCompound() {
        return tileEntityCompound;
    }

    public void setTileEntityCompound(CompoundTag tag) {
        if (this.tileEntityCompound != tag) {
            this.tileEntityCompound = tag;
            setChanged();
        }
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        CompoundTag tag = new CompoundTag();
        portSaveExtra(tag);
        output.store(WholeTagCodec.MAP_CODEC, tag);
    }

    private void portSaveExtra(CompoundTag tag) {
        tag.put("oldBlock", NbtUtils.writeBlockState(oldBlock));
        if (tileEntityCompound != null) {
            tag.put("tileData", tileEntityCompound);
        }
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        input.read(WholeTagCodec.MAP_CODEC).ifPresent(this::portLoadExtra);
    }

    private void portLoadExtra(CompoundTag tag) {
        if (tag.contains("oldBlock")) {
            oldBlock = NbtUtils.readBlockState(BuiltInRegistries.BLOCK, tag.getCompoundOrEmpty("oldBlock"));
        } else {
            oldBlock = Blocks.AIR.defaultBlockState();
        }
        tileEntityCompound = tag.contains("tileData") ? tag.getCompoundOrEmpty("tileData") : null;
    }
}