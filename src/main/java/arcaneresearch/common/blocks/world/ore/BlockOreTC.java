package arcaneresearch.common.blocks.world.ore;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;




public class BlockOreTC extends DropExperienceBlock {
    public BlockOreTC(Properties properties, UniformInt xp) {
        super(xp, properties);
    }

     
    public static BlockOreTC createAmberOre() {
        return new BlockOreTC(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.STONE)
                .strength(3.0f, 3.0f)
                .sound(BlockSoundSets.STONE)
                .requiresCorrectToolForDrops(),
                UniformInt.of(1, 4));
    }

     
    public static BlockOreTC createCinnabarOre() {
        return new BlockOreTC(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.STONE)
                .strength(3.0f, 3.0f)
                .sound(BlockSoundSets.STONE)
                .requiresCorrectToolForDrops(),
                UniformInt.of(1, 4));
    }

     
    public static BlockOreTC createQuartzOre() {
        return new BlockOreTC(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.STONE)
                .strength(3.0f, 3.0f)
                .sound(BlockSoundSets.STONE)
                .requiresCorrectToolForDrops(),
                UniformInt.of(2, 5));
    }

     
    public static BlockOreTC createDeepslateAmberOre() {
        return new BlockOreTC(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.DEEPSLATE)
                .strength(4.5f, 3.0f)
                .sound(BlockSoundSets.DEEPSLATE)
                .requiresCorrectToolForDrops(),
                UniformInt.of(1, 4));
    }

     
    public static BlockOreTC createDeepslateCinnabarOre() {
        return new BlockOreTC(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.DEEPSLATE)
                .strength(4.5f, 3.0f)
                .sound(BlockSoundSets.DEEPSLATE)
                .requiresCorrectToolForDrops(),
                UniformInt.of(1, 4));
    }

     
    public static BlockOreTC createDeepslateQuartzOre() {
        return new BlockOreTC(RegistrationId.block(BlockBehaviour.Properties.of())
                .mapColor(MapColor.DEEPSLATE)
                .strength(4.5f, 3.0f)
                .sound(BlockSoundSets.DEEPSLATE)
                .requiresCorrectToolForDrops(),
                UniformInt.of(2, 5));
    }
}
