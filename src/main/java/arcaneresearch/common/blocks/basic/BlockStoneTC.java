package arcaneresearch.common.blocks.basic;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import arcaneresearch.common.blocks.BlockTC;
public class BlockStoneTC extends BlockTC {
    private final boolean canSpawnMobs;
    public BlockStoneTC(Properties properties, boolean canSpawnMobs) {
        super(properties);
        this.canSpawnMobs = canSpawnMobs;
    }
    public static BlockStoneTC create(boolean canSpawnMobs) {
        return new BlockStoneTC(
                RegistrationId.block(Properties.of())
                        .mapColor(MapColor.STONE)
                        .strength(2.0f, 10.0f)
                        .sound(BlockSoundSets.STONE)
                        .isValidSpawn((state, level, pos, type) -> canSpawnMobs),
                canSpawnMobs
        );
    }
    public static BlockStoneTC createUnbreakable() {
        return new BlockStoneTC(
                RegistrationId.block(Properties.of())
                        .mapColor(MapColor.STONE)
                        .strength(-1.0f, 3600000.0f)
                        .sound(BlockSoundSets.STONE)
                        .noLootTable()
                        .isValidSpawn((state, level, pos, type) -> false),
                false
        );
    }
    public static BlockStoneTC createReinforced() {
        return new BlockStoneTC(
                RegistrationId.block(Properties.of())
                        .mapColor(MapColor.STONE)
                        .strength(15.0f, 1000.0f)
                        .sound(BlockSoundSets.STONE)
                        .requiresCorrectToolForDrops()
                        .isValidSpawn((state, level, pos, type) -> true),
                true
        );
    }
    @Override
    public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        return state.getDestroySpeed(level, pos) >= 0.0F;
    }
}
