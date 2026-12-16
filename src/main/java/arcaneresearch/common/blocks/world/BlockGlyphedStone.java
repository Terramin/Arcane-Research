package arcaneresearch.common.blocks.world;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;





public class BlockGlyphedStone extends Block {
    public BlockGlyphedStone() {
        super(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.STONE)
                .strength(2.0F, 30.0F)
                .lightLevel(s -> 12)
                .sound(BlockSoundSets.STONE)
                .requiresCorrectToolForDrops());
    }

    @Override
    public int getExpDrop(BlockState state, net.minecraft.world.level.LevelAccessor level, BlockPos pos,
                          net.minecraft.world.level.block.entity.@org.jspecify.annotations.Nullable BlockEntity blockEntity,
                          net.minecraft.world.entity.@org.jspecify.annotations.Nullable Entity breaker,
                          net.minecraft.world.item.ItemStack tool) {
        return 1 + level.getRandom().nextInt(4);
    }
}
