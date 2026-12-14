package arcaneresearch.common.tiles.misc;

import arcaneresearch.common.blocks.basic.BlockStarfieldGlass;
import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Ported from Thaumic Augmentation's TileStarfieldGlass. Carries no data of its
 * own; it only marks the block for the starfield renderer.
 */
public class TileStarfieldGlass extends TileArcaneresearch {
    public TileStarfieldGlass(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileStarfieldGlass(BlockPos pos, BlockState state) {
        this(ModBlockEntities.STARFIELD_GLASS.get(), pos, state);
    }

    public BlockStarfieldGlass.Type getGlassType() {
        return getBlockState().getBlock() instanceof BlockStarfieldGlass glass
                ? glass.getType()
                : BlockStarfieldGlass.Type.RIFT;
    }
}
