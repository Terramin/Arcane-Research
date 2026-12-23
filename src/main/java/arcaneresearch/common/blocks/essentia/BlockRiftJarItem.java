package arcaneresearch.common.blocks.essentia;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.nbt.CompoundTag;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import arcaneresearch.api.capabilities.RiftJar;
import arcaneresearch.api.util.FluxRiftReconstructor;

/**
 * Rift in a Jar item. The same item is both the empty reinforced jar and the
 * rift container: the complete stored rift state is kept in the stack's
 * {@code CustomData}, so breaking a jar and placing it again preserves the
 * geometry, instability, collapse flag and age.
 */
public class BlockRiftJarItem extends BlockItem {
    public BlockRiftJarItem(Block block) {
        super(block, RegistrationId.item(new Properties()).stacksTo(1));
    }

    private static CustomData data(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
    }

    private static CompoundTag tag(ItemStack stack) {
        return data(stack).copyTag();
    }

    /** Whether the stack carries rift geometry (a seed; the size may be zero). */
    public static boolean hasRiftTag(ItemStack stack) {
        CompoundTag tag = tag(stack);
        return tag.getInt("seed").isPresent();
    }

    public static boolean hasRift(ItemStack stack) {
        CompoundTag tag = tag(stack);
        return tag.getInt("seed").isPresent() && tag.getIntOr("size", 0) > 0;
    }

    public static int getRiftSeed(ItemStack stack) {
        return tag(stack).getIntOr("seed", 0);
    }

    public static int getRiftSize(ItemStack stack) {
        return tag(stack).getIntOr("size", 0);
    }

    /** Stored instability; legacy stacks stored an int or nothing at all. */
    public static float getStability(ItemStack stack) {
        CompoundTag tag = tag(stack);
        return tag.getFloat("stability")
                .orElseGet(() -> (float) tag.getIntOr("stability", 0));
    }

    public static boolean isCollapsing(ItemStack stack) {
        return tag(stack).getBooleanOr("collapse", false);
    }

    public static int getRiftAge(ItemStack stack) {
        return tag(stack).getIntOr("age", 0);
    }

    public static FluxRiftReconstructor getRift(ItemStack stack) {
        if (!hasRift(stack)) {
            return null;
        }
        return new FluxRiftReconstructor(getRiftSeed(stack), getRiftSize(stack));
    }

    /** Legacy geometry-only writer, kept for the creative tab and addons. */
    public static void setRift(ItemStack stack, int seed, int size) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.putInt("seed", seed);
            tag.putInt("size", size);
        });
    }

    /** Writes the complete rift state into the stack. */
    public static void writeState(ItemStack stack, RiftJar state) {
        CompoundTag serialized = state.serializeNBT();
        CustomData.update(DataComponents.CUSTOM_DATA, stack,
                tag -> tag.merge(serialized));
    }

    /** Reads the complete rift state; missing keys fall back to their defaults. */
    public static RiftJar readState(ItemStack stack) {
        RiftJar state = new RiftJar();
        state.deserializeNBT(tag(stack));
        return state;
    }

    @Override
    public net.minecraft.network.chat.Component getName(ItemStack stack) {
        return hasRift(stack) ? super.getName(stack)
                : net.minecraft.network.chat.Component.translatable("block.arcaneresearch.rift_jar_empty");
    }
}
