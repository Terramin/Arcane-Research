package arcaneresearch.common.blocks.world.plants;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.MapColor;
import arcaneresearch.Arcaneresearch;




public class BlockWarpwoodSapling extends SaplingBlock {
    public BlockWarpwoodSapling(BlockBehaviour.Properties properties) {
        this(properties, ResourceKey.create(Registries.FEATURE,
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "warpwood_tree")));
    }

    private BlockWarpwoodSapling(BlockBehaviour.Properties properties, ResourceKey<Feature> tree) {
        super(new TreeGrower(WeightedList.of(tree), WeightedList.of(), WeightedList.of(), tree), properties);
    }

    public static BlockWarpwoodSapling createWarpwood() {
        return new BlockWarpwoodSapling(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.COLOR_BLACK)
                .noCollision()
                .noOcclusion()
                .randomTicks()
                .instabreak()
                .sound(BlockSoundSets.GRASS)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos, aabb) -> false)
                .pushReaction(net.minecraft.world.level.material.PushReaction.POPPED));
    }

    @Override
    public ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(this.asItem());
    }

    @Override
    public int getBurnOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 0;
    }

    @Override
    public int getIgniteOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 0;
    }

    @Override
    public boolean isBonemealSuccess(net.minecraft.world.level.Level level, RandomSource random, BlockPos pos, BlockState state, net.minecraft.world.level.block.BonemealSource source) {
        return (double) random.nextFloat() < 0.25D;
    }
}
