package arcaneresearch.common.blocks.essentia;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import arcaneresearch.api.capabilities.RiftJar;
import arcaneresearch.api.util.FluxRiftReconstructor;
import arcaneresearch.client.renderers.item.RiftJarItemRenderer;
import java.util.function.Consumer;

/**
 * Rift in a Jar item. The same item is both the empty reinforced jar and the
 * rift container: the complete stored rift state is kept in the stack tag, so
 * breaking a jar and placing it again preserves the geometry, instability,
 * collapse flag and age.
 */
public class BlockRiftJarItem extends BlockItem {
    public BlockRiftJarItem(Block block) {
        super(block, new Properties().stacksTo(1));
    }

    private static CompoundTag tag(ItemStack stack) {
        return stack.hasTag() ? stack.getTag() : new CompoundTag();
    }

    /** Whether the stack carries rift geometry (a seed). */
    public static boolean hasRiftTag(ItemStack stack) {
        return stack.hasTag() && stack.getTag().contains("seed", Tag.TAG_INT);
    }

    public static boolean hasRift(ItemStack stack) {
        return hasRiftTag(stack) && stack.getTag().getInt("size") > 0;
    }

    public static int getRiftSeed(ItemStack stack) {
        return tag(stack).getInt("seed");
    }

    public static int getRiftSize(ItemStack stack) {
        return tag(stack).getInt("size");
    }

    /** Stored instability; legacy stacks stored an int or nothing at all. */
    public static float getStability(ItemStack stack) {
        CompoundTag tag = tag(stack);
        if (tag.contains("stability", Tag.TAG_FLOAT)) {
            return tag.getFloat("stability");
        }
        if (tag.contains("stability", Tag.TAG_INT)) {
            return tag.getInt("stability");
        }
        return 0.0f;
    }

    public static boolean isCollapsing(ItemStack stack) {
        return tag(stack).getBoolean("collapse");
    }

    public static int getRiftAge(ItemStack stack) {
        return tag(stack).getInt("age");
    }

    public static FluxRiftReconstructor getRift(ItemStack stack) {
        if (!hasRift(stack)) {
            return null;
        }
        return new FluxRiftReconstructor(getRiftSeed(stack), getRiftSize(stack));
    }

    /** Legacy geometry-only writer, kept for the creative tab and addons. */
    public static void setRift(ItemStack stack, int seed, int size) {
        stack.getOrCreateTag().putInt("seed", seed);
        stack.getOrCreateTag().putInt("size", size);
    }

    /** Writes the complete rift state into the stack tag. */
    public static void writeState(ItemStack stack, RiftJar state) {
        stack.getOrCreateTag().merge(state.serializeNBT());
    }

    /** Reads the complete rift state; missing keys fall back to their defaults. */
    public static RiftJar readState(ItemStack stack) {
        RiftJar state = new RiftJar();
        state.deserializeNBT(tag(stack));
        return state;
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
