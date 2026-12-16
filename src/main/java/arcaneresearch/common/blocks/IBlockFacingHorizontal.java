package arcaneresearch.common.blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.core.Direction;
public interface IBlockFacingHorizontal {
    EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
}
