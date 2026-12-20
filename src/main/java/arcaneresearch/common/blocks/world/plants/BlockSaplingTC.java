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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.MapColor;
import arcaneresearch.Arcaneresearch;
import javax.annotation.Nullable;






public class BlockSaplingTC extends SaplingBlock {
    public BlockSaplingTC(TreeGrower treeGrower, Properties properties) {
        super(treeGrower, properties);
    }
    public static BlockSaplingTC createGreatwood() {
        ResourceKey<Feature> greatwoodTree = ResourceKey.create(Registries.FEATURE,
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "greatwood_tree"));
        return new BlockSaplingTC(
                new TreeGrower(WeightedList.of(greatwoodTree), WeightedList.of(), WeightedList.of(), greatwoodTree),
                RegistrationId.block(BlockBehaviour.Properties.of())
                        .mapColor(MapColor.PLANT)
                        .noCollision()
                        .noOcclusion()
                        .randomTicks()
                        .instabreak()
                        .sound(BlockSoundSets.GRASS)
                        .isSuffocating((state, level, pos) -> false)
                        .isViewBlocking((state, level, pos, aabb) -> false)
                        .pushReaction(net.minecraft.world.level.material.PushReaction.POPPED));
    }



    public static BlockSaplingTC createSilverwood() {

        ResourceKey<Feature> silverwoodFromSapling = ResourceKey.create(Registries.FEATURE,
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "silverwood_tree_from_sapling"));
        return new BlockSaplingTC(
                new TreeGrower(WeightedList.of(silverwoodFromSapling), WeightedList.of(), WeightedList.of(), silverwoodFromSapling),
                RegistrationId.block(BlockBehaviour.Properties.of())
                        .mapColor(MapColor.QUARTZ)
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
        return 100;
    }
    @Override
    public int getIgniteOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 60;
    }
    @Override
    public boolean isBonemealSuccess(net.minecraft.world.level.Level level, RandomSource random, BlockPos pos, BlockState state, net.minecraft.world.level.block.BonemealSource source) {

        return level.getRandom().nextFloat() < 0.25f;
    }
    @Override
    public void advanceTree(net.minecraft.server.level.ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (this == arcaneresearch.init.ModBlocks.GREATWOOD_SAPLING.get()) {
            for (int i = 0; i >= -1; --i) {
                for (int j = 0; j >= -1; --j) {
                    if (isTwoByTwoOfType(level, pos, i, j)) {
                        BlockPos origin = pos.offset(i, 0, j);
                        ResourceKey<Feature> key = ResourceKey.create(
                                Registries.FEATURE,
                                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "big_greatwood_tree"));
                        var holder = level.registryAccess().lookupOrThrow(Registries.FEATURE).get(key);
                        if (holder.isPresent()) {
                            BlockState air = Blocks.AIR.defaultBlockState();
                            level.setBlock(origin, air, 4);
                            level.setBlock(origin.offset(1, 0, 0), air, 4);
                            level.setBlock(origin.offset(0, 0, 1), air, 4);
                            level.setBlock(origin.offset(1, 0, 1), air, 4);
                            if (!holder.get().value().place(level, level.getChunkSource().getGenerator(),
                                    random, origin)) {
                                level.setBlock(origin, state, 4);
                                level.setBlock(origin.offset(1, 0, 0), state, 4);
                                level.setBlock(origin.offset(0, 0, 1), state, 4);
                                level.setBlock(origin.offset(1, 0, 1), state, 4);
                            }
                            return;
                        }
                    }
                }
            }
        }
        super.advanceTree(level, pos, state, random);
    }
    private boolean isTwoByTwoOfType(net.minecraft.world.level.LevelReader level, BlockPos pos, int dx, int dz) {
        Block block = this;
        return level.getBlockState(pos.offset(dx, 0, dz)).is(block)
                && level.getBlockState(pos.offset(dx + 1, 0, dz)).is(block)
                && level.getBlockState(pos.offset(dx, 0, dz + 1)).is(block)
                && level.getBlockState(pos.offset(dx + 1, 0, dz + 1)).is(block);
    }

}
