package arcaneresearch.common.blocks.world.plants;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;

public class BlockLumos extends Block {
    private static final VoxelShape SHAPE = Shapes.box(0.3D, 0.3D, 0.3D, 0.7D, 0.7D, 0.7D);

    public BlockLumos() {
        super(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.NONE)
                .noCollision()
                .noOcclusion()
                .replaceable()
                .instabreak()
                .lightLevel(state -> 15)
                .sound(BlockSoundSets.AMETHYST_CLUSTER)
                .noTerrainParticles()
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos, aabb) -> false));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }
}
