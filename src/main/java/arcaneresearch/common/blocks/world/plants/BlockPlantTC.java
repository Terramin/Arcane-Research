package arcaneresearch.common.blocks.world.plants;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
public class BlockPlantTC extends BushBlock {
    protected static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 13.0, 14.0);
    public BlockPlantTC(Properties properties) {
        super(properties);
    }
    public static BlockPlantTC createShimmerleaf() {
        return new BlockPlantTC(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.PLANT)
                .noCollision()
                .noOcclusion()
                .instabreak()
                .sound(BlockSoundSets.GRASS)
                .lightLevel(state -> 6)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos, aabb) -> false)
                .pushReaction(net.minecraft.world.level.material.PushReaction.POPPED));
    }
    public static BlockPlantTC createCinderpearl() {
        return new BlockPlantTC(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.COLOR_ORANGE)
                .noCollision()
                .noOcclusion()
                .instabreak()
                .sound(BlockSoundSets.GRASS)
                .lightLevel(state -> 8)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos, aabb) -> false)
                .pushReaction(net.minecraft.world.level.material.PushReaction.POPPED));
    }
    public static BlockPlantTC createVishroom() {
        return new BlockPlantTC(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.COLOR_PURPLE)
                .noCollision()
                .noOcclusion()
                .instabreak()
                .sound(BlockSoundSets.GRASS)
                .lightLevel(state -> 3)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos, aabb) -> false)
                .pushReaction(net.minecraft.world.level.material.PushReaction.POPPED));
    }
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
    @Override
    public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state,
                                        net.minecraft.world.level.block.BonemealSource source) {
        return false;
    }
}
