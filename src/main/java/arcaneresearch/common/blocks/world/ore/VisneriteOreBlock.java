package arcaneresearch.common.blocks.world.ore;
import net.minecraft.core.BlockPos;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.NotNull;

/**
 * Visnerite ore found in netherrack. Requires a netherite-tier pickaxe to harvest.
 */
public class VisneriteOreBlock extends DropExperienceBlock {
    public VisneriteOreBlock(BlockBehaviour.Properties properties, UniformInt experience) {
        super(properties, experience);
    }

    /** Creates the default visnerite ore block. */
    public static VisneriteOreBlock createVisneriteOre() {
        return new VisneriteOreBlock(BlockBehaviour.Properties.of()
                        .mapColor(MapColor.NETHER)
                        .strength(35.0f, 1200.0f)
                        .sound(SoundType.NETHER_ORE)
                        .requiresCorrectToolForDrops(),
                UniformInt.of(2, 5));
    }

    @Override
    public int getLightBlock(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos) {
        return 15;
    }

    @Override
    public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
        ItemStack tool = player.getMainHandItem();
        if (tool.getItem() instanceof PickaxeItem pickaxe) {
            return pickaxe.getTier().getLevel() >= Tiers.NETHERITE.getLevel();
        }
        return false;
    }
}
