package arcaneresearch.common.blocks.basic;

import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Ported from Thaumic Augmentation's BlockFortifiedGlass. Blast resistant
 * glass that always drops itself and requires a pickaxe to harvest.
 */
public class BlockFortifiedGlass extends BlockConnectedGlass {
    public BlockFortifiedGlass(BlockBehaviour.Properties properties) {
        super(properties);
    }
}
