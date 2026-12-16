package arcaneresearch.common.blocks.misc;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import arcaneresearch.api.damagesource.DamageSourceArcaneresearch;
import arcaneresearch.client.fx.FXDispatcher;
import java.util.function.Supplier;
public class BlockFluidDeath extends LiquidBlock {
    public BlockFluidDeath(Supplier<FlowingFluid> fluid) {
        super(fluid.get(), RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.COLOR_PURPLE)
                .replaceable()
                .noCollision()
                .strength(100.0f)
                .pushReaction(PushReaction.POPPED)
                .noLootTable()
                .liquid()
                .noSound()
                .randomTicks());
    }
    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, net.minecraft.world.entity.InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        super.entityInside(state, level, pos, entity, effectApplier, isPrecise);
        int fluidLevel = state.getValue(LEVEL);
        float quantaPct = fluidLevel >= 8 ? 0.75f : (8 - fluidLevel) / 8.0f;
        float slow = 1.0f - quantaPct / 2.0f;
        Vec3 motion = entity.getDeltaMovement();
        entity.setDeltaMovement(motion.x * slow, motion.y, motion.z * slow);
        if (!level.isClientSide() && entity instanceof LivingEntity living) {
            living.hurtOrSimulate(DamageSourceArcaneresearch.createDissolve(level), 1.0f + quantaPct * 4.0f);
        }
    }
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int fluidLevel = state.getValue(LEVEL);
        float meta = Math.min(4.0f, fluidLevel / 2.0f);
        if (random.nextInt(20) == 0) {
            float h = random.nextFloat() * 0.075f;
            FXDispatcher.INSTANCE.slimyBubbleFX(
                    pos.getX() + random.nextFloat(),
                    pos.getY() + 0.1f + 0.225f * (4.0f - meta),
                    pos.getZ() + random.nextFloat(),
                    0.075f + h,
                    0.3f - random.nextFloat() * 0.1f,
                    0.0f,
                    0.4f + random.nextFloat() * 0.1f
            );
        }
        if (random.nextInt(50) == 0) {
            double x = pos.getX() + random.nextFloat();
            double y = pos.getY();
            double z = pos.getZ() + random.nextFloat();
            level.playLocalSound(x, y, z, SoundEvents.LAVA_POP, SoundSource.BLOCKS,
                    0.1f + random.nextFloat() * 0.1f, 0.9f + random.nextFloat() * 0.15f, false);
        }
    }
}
