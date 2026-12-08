package arcaneresearch.common.blocks.world.ore;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Common ore block for Arcane Research stone/deepslate ores that drop experience.
 */
public class BlockOreTC extends DropExperienceBlock {
    public BlockOreTC(Properties properties, UniformInt xp) {
        super(properties, xp);
    }

    /** Amber-bearing stone ore. */
    public static BlockOreTC createAmberOre() {
        return new BlockOreTC(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(3.0f, 3.0f)
                .sound(SoundType.STONE)
                .requiresCorrectToolForDrops(),
                UniformInt.of(1, 4));
    }

    /** Cinnabar-bearing stone ore. */
    public static BlockOreTC createCinnabarOre() {
        return new BlockOreTC(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(3.0f, 3.0f)
                .sound(SoundType.STONE)
                .requiresCorrectToolForDrops(),
                UniformInt.of(1, 4));
    }

    /** Quartz-bearing stone ore. */
    public static BlockOreTC createQuartzOre() {
        return new BlockOreTC(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(3.0f, 3.0f)
                .sound(SoundType.STONE)
                .requiresCorrectToolForDrops(),
                UniformInt.of(2, 5));
    }

    /** Amber-bearing deepslate ore. */
    public static BlockOreTC createDeepslateAmberOre() {
        return new BlockOreTC(BlockBehaviour.Properties.of()
                .mapColor(MapColor.DEEPSLATE)
                .strength(4.5f, 3.0f)
                .sound(SoundType.DEEPSLATE)
                .requiresCorrectToolForDrops(),
                UniformInt.of(1, 4));
    }

    /** Cinnabar-bearing deepslate ore. */
    public static BlockOreTC createDeepslateCinnabarOre() {
        return new BlockOreTC(BlockBehaviour.Properties.of()
                .mapColor(MapColor.DEEPSLATE)
                .strength(4.5f, 3.0f)
                .sound(SoundType.DEEPSLATE)
                .requiresCorrectToolForDrops(),
                UniformInt.of(1, 4));
    }

    /** Quartz-bearing deepslate ore. */
    public static BlockOreTC createDeepslateQuartzOre() {
        return new BlockOreTC(BlockBehaviour.Properties.of()
                .mapColor(MapColor.DEEPSLATE)
                .strength(4.5f, 3.0f)
                .sound(SoundType.DEEPSLATE)
                .requiresCorrectToolForDrops(),
                UniformInt.of(2, 5));
    }
}
