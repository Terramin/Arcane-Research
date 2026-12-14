package arcaneresearch.common.tiles.essentia;

import arcaneresearch.common.blocks.essentia.BlockJar;
import arcaneresearch.common.tiles.TileArcaneresearch;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Base class for jar block entities.
 *
 * <p>It only resolves the storage capacity from the jar's block type. The
 * essentia container behaviour lives in {@link TileJarFillable} and its void
 * subclass, mirroring the original Thaumcraft hierarchy
 * ({@code TileJar -> TileJarFillable -> TileJarFillableVoid}).</p>
 */
public abstract class TileJar extends TileArcaneresearch {

    /** Fallback for tiles created without a block state (tests, legacy data). */
    public static final int DEFAULT_CAPACITY = 64;

    protected int capacity = DEFAULT_CAPACITY;

    public TileJar(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        if (state != null && state.getBlock() instanceof BlockJar jar) {
            this.capacity = jar.getJarType().getCapacity();
        }
    }

    /** Capacity of this jar, taken from its block's jar type. */
    public int getCapacity() {
        return capacity;
    }
}
