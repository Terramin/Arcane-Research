package arcaneresearch.common.blocks.basic;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;






public class StarfieldGlassItem extends BlockItem {
    public StarfieldGlassItem(Block block) {
        super(block, RegistrationId.item(new Properties()));
    }

    public BlockStarfieldGlass.Type getType() {
        return getBlock() instanceof BlockStarfieldGlass glass
                ? glass.getType()
                : BlockStarfieldGlass.Type.RIFT;
    }
}
