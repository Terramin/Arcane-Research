package arcaneresearch.common.blocks.essentia;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import arcaneresearch.api.util.FluxRiftReconstructor;
import arcaneresearch.client.renderers.item.RiftJarItemRenderer;
import java.util.function.Consumer;

/**
 * Rift in a Jar item. The same item is both the empty reinforced jar and the
 * rift container: a rift is stored in the stack's {@code seed}/{@code size}
 * tags, exactly like the original.
 */
public class BlockRiftJarItem extends BlockItem {
    public BlockRiftJarItem(Block block) {
        super(block, new Properties().stacksTo(1));
    }

    public static boolean hasRift(ItemStack stack) {
        return stack.hasTag() && stack.getTag().contains("seed", net.minecraft.nbt.Tag.TAG_INT)
                && stack.getTag().getInt("size") > 0;
    }

    public static int getRiftSeed(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getInt("seed") : 0;
    }

    public static int getRiftSize(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getInt("size") : 0;
    }

    public static FluxRiftReconstructor getRift(ItemStack stack) {
        if (!hasRift(stack)) {
            return null;
        }
        return new FluxRiftReconstructor(getRiftSeed(stack), getRiftSize(stack));
    }

    public static void setRift(ItemStack stack, int seed, int size) {
        stack.getOrCreateTag().putInt("seed", seed);
        stack.getOrCreateTag().putInt("size", size);
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return hasRift(stack) ? super.getDescriptionId(stack)
                : "block.arcaneresearch.rift_jar_empty";
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private RiftJarItemRenderer renderer;

            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new RiftJarItemRenderer();
                }
                return renderer;
            }
        });
    }
}
