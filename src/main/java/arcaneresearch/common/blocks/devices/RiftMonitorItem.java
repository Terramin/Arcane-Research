package arcaneresearch.common.blocks.devices;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

 
public class RiftMonitorItem extends BlockItem {
    public RiftMonitorItem(Block block) {
        super(block, RegistrationId.item(new Properties()));
    }

}
