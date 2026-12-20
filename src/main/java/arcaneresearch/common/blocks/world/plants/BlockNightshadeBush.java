package arcaneresearch.common.blocks.world.plants;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockNightshadeBush extends BushBlock {


    protected static final VoxelShape SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 10.0, 11.0);

    public BlockNightshadeBush(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public static BlockNightshadeBush createNightshade() {
        return new BlockNightshadeBush(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.PLANT)
                .noCollision()
                .noOcclusion()
                .instabreak()
                .sound(BlockSoundSets.GRASS)

                .offsetType(BlockBehaviour.OffsetType.XZ)
                .isValidSpawn((state, level, pos, type) -> false)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos, aabb) -> false)
                .pushReaction(net.minecraft.world.level.material.PushReaction.POPPED));
    }


    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, net.minecraft.world.entity.InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        super.entityInside(state, level, pos, entity, effectApplier, isPrecise);
        if (!level.isClientSide() && entity instanceof LivingEntity living) {
            living.hurtOrSimulate(level.damageSources().magic(), 1.0F);
            living.addEffect(new MobEffectInstance(MobEffects.POISON, 140, 0));
        }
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
    public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state,
                                        net.minecraft.world.level.block.BonemealSource source) {
        return false;
    }
}
