package arcaneresearch.api.research;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class ScanBlockState implements IScanThing {
    private final String research;
    private final BlockState blockState;

    public ScanBlockState(BlockState blockState) {
        // TODO: BlockState#toString is not a stable id (includes properties, depends on toString);
        //  build the key from the block registry id plus property values like ScanBlock does.
        this.research = "!" + blockState.toString();
        this.blockState = blockState;
    }

    public ScanBlockState(String research, BlockState blockState) {
        this.research = research;
        this.blockState = blockState;
    }

    public ScanBlockState(String research, BlockState blockState, boolean item) {
        this.research = research;
        this.blockState = blockState;
        if (item) {
            // TODO: Drops the BlockState (bare block item), so the registered ScanItem is broader
            //  than this state check and matches other variants.
            ScanningManager.addScannableThing(new ScanItem(research,
                    new ItemStack(blockState.getBlock())));
        }
    }

    @Override
    public boolean checkThing(Player player, Object obj) {
        if (obj instanceof BlockPos pos) {
            return player.level().getBlockState(pos) == blockState;
        }
        return false;
    }

    @Override
    public String getResearchKey(Player player, Object object) {
        return research;
    }
}