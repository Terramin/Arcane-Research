package arcaneresearch.common.blocks.essentia;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.nbt.CompoundTag;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import arcaneresearch.api.util.FluxRiftReconstructor;
import arcaneresearch.client.renderers.item.RiftJarItemRenderer;
import java.util.function.Consumer;






public class BlockRiftJarItem extends BlockItem {
    public BlockRiftJarItem(Block block) {
        super(block, RegistrationId.item(new Properties()).stacksTo(1));
    }

    public static boolean hasRift(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        return tag.getInt("seed").isPresent() && tag.getIntOr("size", 0) > 0;
    }

    public static int getRiftSeed(ItemStack stack) {
        return stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getIntOr("seed", 0);
    }

    public static int getRiftSize(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        return tag.getIntOr("size", 0);
    }

    public static FluxRiftReconstructor getRift(ItemStack stack) {
        if (!hasRift(stack)) {
            return null;
        }
        return new FluxRiftReconstructor(getRiftSeed(stack), getRiftSize(stack));
    }

    public static void setRift(ItemStack stack, int seed, int size) {
        net.minecraft.world.item.component.CustomData.update(
                net.minecraft.core.component.DataComponents.CUSTOM_DATA, stack, tag -> {
                    tag.putInt("seed", seed);
                    tag.putInt("size", size);
                });
    }

    @Override
    public net.minecraft.network.chat.Component getName(ItemStack stack) {
        return hasRift(stack) ? super.getName(stack)
                : net.minecraft.network.chat.Component.translatable("block.arcaneresearch.rift_jar_empty");
    }

}
