package arcaneresearch.common.blocks.misc;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockBehaviour;






















public class BlockActivatorRailTC extends PoweredRailBlock {





    public BlockActivatorRailTC() {
        super(RegistrationId.block(BlockBehaviour.Properties.of())
                        .noCollision()
                        .strength(0.7F)
                        .sound(BlockSoundSets.METAL),
                false);
    }
}
