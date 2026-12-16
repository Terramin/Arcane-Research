package arcaneresearch.common.blocks.crafting;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;

import java.util.function.Consumer;

 
public class DeconstructionTableItem extends BlockItem {
    public DeconstructionTableItem(Block block) {
        super(block, RegistrationId.item(new Properties()));
    }

}
