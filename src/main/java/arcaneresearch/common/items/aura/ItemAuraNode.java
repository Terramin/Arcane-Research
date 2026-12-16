package arcaneresearch.common.items.aura;

import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.IEssentiaContainerItem;
import arcaneresearch.common.blocks.aura.AuraBlocks;
import arcaneresearch.common.lib.aura.NodeModifier;
import arcaneresearch.common.lib.aura.NodeStackData;
import arcaneresearch.common.lib.aura.NodeType;
import arcaneresearch.common.tiles.aura.AuraNodeTile;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class ItemAuraNode extends BlockItem implements IEssentiaContainerItem {
    public ItemAuraNode(Block block, Properties properties) {
        super(block, properties);
    }

    public static ItemStack createStack(NodeType type, NodeModifier modifier, AspectList aspects) {
        try {
            return NodeStackData.create(AuraBlocks.AURA_NODE_ITEM.get(), type, modifier, aspects);
        } catch (Exception e) {
            return ItemStack.EMPTY;
        }
    }

    public static ItemStack createStack(NodeType type, NodeModifier modifier,
                                        AspectList aspects, AspectList base) {
        try {
            return NodeStackData.create(AuraBlocks.AURA_NODE_ITEM.get(), type, modifier, aspects, base);
        } catch (Exception e) {
            return ItemStack.EMPTY;
        }
    }

    public static ItemStack createStack(AuraNodeTile node) {
        try {
            AspectList aspects = node.getAspects();
            AspectList base = node.getAspectsBase();
            return NodeStackData.create(AuraBlocks.AURA_NODE_ITEM.get(),
                    node.getNodeType(), node.getNodeModifier(),
                    aspects == null ? null : aspects.copy(),
                    base == null ? null : base.copy(),
                    node.getId());
        } catch (Exception e) {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public net.minecraft.world.InteractionResult place(net.minecraft.world.item.context.BlockPlaceContext context) {
        ItemStack stack = context.getItemInHand();
        net.minecraft.world.InteractionResult result = super.place(context);
        if (!result.consumesAction() || !stack.has(DataComponents.CUSTOM_DATA)) {
            return result;
        }
        try {
            BlockEntity tile = context.getLevel().getBlockEntity(context.getClickedPos());
            if (tile instanceof AuraNodeTile node) {
                NodeStackData.applyTo(node,
                        stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag());
                node.syncTile(true);
            }
        } catch (Exception ignored) {
        }
        return result;
    }

    
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull net.minecraft.world.item.Item.TooltipContext context,
                                @NotNull TooltipDisplay display, @NotNull Consumer<Component> tooltip,
                                @NotNull TooltipFlag flag) {
        List<Component> lines = new java.util.ArrayList<>();
        NodeStackData.appendTooltip(stack, lines);
        lines.forEach(tooltip);
    }

    @Override
    public AspectList getAspects(ItemStack itemstack) {
        return NodeStackData.readAspects(itemstack);
    }

    @Override
    public void setAspects(ItemStack itemstack, AspectList aspects) {
        try {
            CustomData.update(DataComponents.CUSTOM_DATA, itemstack,
                    tag -> aspects.writeToNBT(tag, "Aspects"));
        } catch (Exception ignored) {
        }
    }

    @Override
    public boolean ignoreContainedAspects() {
        return false;
    }

}
