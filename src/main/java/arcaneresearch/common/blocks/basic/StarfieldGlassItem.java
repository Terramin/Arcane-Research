package arcaneresearch.common.blocks.basic;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

/**
 * Block item for the starfield glass variants. The starfield itself is drawn
 * by the block entity renderer in the world; the item uses the plain frame
 * model.
 */
public class StarfieldGlassItem extends BlockItem {
    public StarfieldGlassItem(Block block) {
        super(block, new Properties());
    }

    public BlockStarfieldGlass.Type getType() {
        return getBlock() instanceof BlockStarfieldGlass glass
                ? glass.getType()
                : BlockStarfieldGlass.Type.RIFT;
    }
}
