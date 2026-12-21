package arcaneresearch.api.research.notes;

import arcaneresearch.helper.StackNbtHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/**
 * Platform seam of the note subsystem for 1.20.1.
 *
 * <p>The note compound is stored in the stack's item tag (see
 * {@link StackNbtHelper}); {@link NoteDataCodec} owns the logical keys, so the
 * 26.4 port stores exactly the same NBT under the same root. Only this class
 * knows how a stack is read, written and consumed on this platform.</p>
 */
public final class NoteStorage {
    private NoteStorage() {
    }

    /** @return true when the stack carries a note compound */
    public static boolean has(@Nullable ItemStack stack) {
        return StackNbtHelper.hasCompound(stack, NoteData.NBT_ROOT);
    }

    /** Reads the note of a stack, {@link NoteData#EMPTY} when there is none. */
    public static NoteData read(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return NoteData.EMPTY;
        }
        CompoundTag root = StackNbtHelper.getCompound(stack, NoteData.NBT_ROOT);
        return NoteDataCodec.read(root);
    }

    /** Writes the note to a stack. Server side only. */
    public static void write(@Nullable ItemStack stack, @Nullable NoteData data) {
        if (stack == null || stack.isEmpty() || data == null) {
            return;
        }
        CompoundTag root = StackNbtHelper.getOrCreateCompound(stack, NoteData.NBT_ROOT);
        if (root == null) {
            return;
        }
        NoteDataCodec.write(root, data);
    }

    /**
     * Consumes one note on the server. 1.20.1's
     * {@code ServerPlayerGameMode.useItem} restores the stack count for
     * creative players, so shrinking here keeps the note in creative exactly
     * like 26.4's {@code ItemStack.consume}.
     */
    public static void consume(@Nullable Player player, @Nullable ItemStack stack) {
        if (player == null || stack == null || stack.isEmpty()) {
            return;
        }
        stack.shrink(1);
    }
}
