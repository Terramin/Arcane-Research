package arcaneresearch.common.tiles.essentia;

import arcaneresearch.common.blocks.essentia.BlockJar;
import arcaneresearch.common.tiles.TileArcaneresearch;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;









public abstract class TileJar extends TileArcaneresearch {

     
    public static final int DEFAULT_CAPACITY = 64;

    protected int capacity = DEFAULT_CAPACITY;

    public TileJar(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        if (state != null && state.getBlock() instanceof BlockJar jar) {
            this.capacity = jar.getJarType().getCapacity();
        }
    }

     
    public int getCapacity() {
        return capacity;
    }
}
