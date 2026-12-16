package arcaneresearch.common.blocks.basic;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.material.MapColor;
import arcaneresearch.common.blocks.BlockTC;
public class BlockMetalTC extends BlockTC {
    public BlockMetalTC(Properties properties) {
        super(properties);
    }
    public static BlockMetalTC create() {
        return new BlockMetalTC(
                RegistrationId.block(Properties.of())
                        .mapColor(MapColor.METAL)
                        .strength(5.0f, 6.0f)
                        .sound(BlockSoundSets.METAL)
                        .requiresCorrectToolForDrops()
        );
    }
    public static BlockMetalTC create(MapColor color) {
        return new BlockMetalTC(
                RegistrationId.block(Properties.of())
                        .mapColor(color)
                        .strength(5.0f, 6.0f)
                        .sound(BlockSoundSets.METAL)
                        .requiresCorrectToolForDrops()
        );
    }
}
