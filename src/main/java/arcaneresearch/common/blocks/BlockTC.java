package arcaneresearch.common.blocks;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.material.MapColor;
public class BlockTC extends Block {
    public BlockTC(Properties properties) {
        super(properties);
    }
    public static Properties defaultStoneProperties() {
        return RegistrationId.block(Properties.of())
                .mapColor(MapColor.STONE)
                .strength(2.0f, 10.0f)
                .sound(BlockSoundSets.STONE)
                .requiresCorrectToolForDrops();
    }
    public static Properties defaultWoodProperties() {
        return RegistrationId.block(Properties.of())
                .mapColor(MapColor.WOOD)
                .strength(2.0f, 3.0f)
                .sound(BlockSoundSets.WOOD);
    }
    public static Properties defaultMetalProperties() {
        return RegistrationId.block(Properties.of())
                .mapColor(MapColor.METAL)
                .strength(5.0f, 6.0f)
                .sound(BlockSoundSets.METAL)
                .requiresCorrectToolForDrops();
    }
    public static Properties defaultGlassProperties() {
        return RegistrationId.block(Properties.of())
                .mapColor(MapColor.NONE)
                .strength(0.3f)
                .sound(BlockSoundSets.GLASS)
                .noOcclusion();
    }
}
