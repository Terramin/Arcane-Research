package arcaneresearch.common.blocks.world.ore;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.core.BlockPos;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.NotNull;




public class VisneriteOreBlock extends DropExperienceBlock {
    public VisneriteOreBlock(BlockBehaviour.Properties properties, UniformInt experience) {
        super(experience, properties);
    }

     
    public static VisneriteOreBlock createVisneriteOre() {
        return new VisneriteOreBlock(RegistrationId.block(BlockBehaviour.Properties.of())
                        .mapColor(MapColor.NETHER)
                        .strength(35.0f, 1200.0f)
                        .sound(BlockSoundSets.NETHER_ORE)
                        .requiresCorrectToolForDrops(),
                UniformInt.of(2, 5));
    }

    @Override
    public int getLightDampening(BlockState state) {
        return 15;
    }

    @Override
    public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
        ItemStack held = player.getMainHandItem();
        Tool tool = held.get(DataComponents.TOOL);
        if (tool == null) {
            return false;
        }


        return tool.isCorrectForDrops(state)
                && tool.getMiningSpeed(state) >= ToolMaterial.NETHERITE.speed();
    }
}
