package arcaneresearch.common.blocks.essentia;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import javax.annotation.Nullable;
import java.util.List;
public class BlockJarBrainItem extends BlockJarItem {
    public BlockJarBrainItem(Block block) {
        super(block);
    }
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        net.minecraft.nbt.CompoundTag tag = stack.getOrDefault(
                net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        if (tag.contains("xp")) {
            int xp = tag.getIntOr("xp", 0);
            if (xp > 0) {
                tooltip.accept(Component.literal(xp + " xp").withStyle(ChatFormatting.GREEN));
            }
        }
    }
}
