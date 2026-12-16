package arcaneresearch.common.blocks.aura;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import arcaneresearch.common.tiles.aura.EldritchTrapTile;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import arcaneresearch.client.fx.FXDispatcher;
import arcaneresearch.common.blocks.aura.AuraBlockEntities;
import javax.annotation.Nullable;







public class EldritchTrapBlock extends BaseEntityBlock {
    public EldritchTrapBlock() {
        super(RegistrationId.block(BlockBehaviour.Properties.of())
                .strength(15.0F, 30.0F)
                .sound(BlockSoundSets.STONE)
                .noOcclusion()
                .noLootTable());
    }
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        try {
            return new EldritchTrapTile(AuraBlockEntities.ELDRITCH_TRAP.get(), pos, state);
        } catch (Exception e) {
            return null;
        }
    }
    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        try {
            if (level.isClientSide()) {
                return null;
            }
            return createTickerHelper(type, AuraBlockEntities.ELDRITCH_TRAP.get(),
                    EldritchTrapTile::serverTick);
        } catch (Exception e) {
            return null;
        }
    }




    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int x = pos.getX() + random.nextInt(2) - random.nextInt(2);
        int y = pos.getY() + random.nextInt(2) - random.nextInt(2);
        int z = pos.getZ() + random.nextInt(2) - random.nextInt(2);
        BlockPos target = new BlockPos(x, y, z);
        if (level.isEmptyBlock(target)) {
            FXDispatcher.INSTANCE.blockRunes(
                    x + random.nextFloat(),
                    y + random.nextFloat(),
                    z + random.nextFloat(),
                    0.5F + random.nextFloat() * 0.5F,
                    random.nextFloat() * 0.3F,
                    0.9F + random.nextFloat() * 0.1F,
                    16 + random.nextInt(4),
                    0.0F);
        }
    }
}
