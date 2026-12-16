package arcaneresearch.common.blocks.devices;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

 
public class RiftMoverBlockItem extends BlockItem {
    public enum Kind {
        INPUT,
        OUTPUT
    }

    private final Kind kind;

    public RiftMoverBlockItem(Block block, Kind kind) {
        super(block, RegistrationId.item(new Properties()));
        this.kind = kind;
    }

    public Kind getKind() {
        return kind;
    }

}
