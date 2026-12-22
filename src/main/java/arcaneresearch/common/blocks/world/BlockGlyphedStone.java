package arcaneresearch.common.blocks.world;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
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
                          ItemStack tool) {
        return expDrop(tool, level == null ? null : level.getRandom());
    }

    /**
     * 1.20.1 dropped no experience when the block was mined with silk touch. Null-safe: a missing tool
     * counts as unenchanted and a missing level/random yields no experience instead of throwing.
     */
    static int expDrop(ItemStack tool, RandomSource random) {
        if (hasSilkTouch(tool)) return 0;
        return random == null ? 0 : 1 + random.nextInt(4);
    }

    static boolean hasSilkTouch(ItemStack tool) {
        if (tool == null || tool.isEmpty()) return false;
        for (Holder<Enchantment> enchantment : tool.getEnchantments().keySet()) {
            if (enchantment.is(Enchantments.SILK_TOUCH)) return true;
        }
        return false;
    }
}
