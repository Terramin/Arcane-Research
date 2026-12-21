package arcaneresearch.api.research.notes;

import arcaneresearch.api.aspects.Aspect;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * NBT shape of {@link NoteData} inside {@link NoteData#NBT_ROOT}.
 *
 * <p>The logical keys are shared by both supported platforms; only the way the
 * compound is stored on an {@link net.minecraft.world.item.ItemStack} differs
 * (see {@link NoteStorage}). The hex sheet ({@code HexResearchNoteData}) lives
 * in the same compound and shares the {@code key} entry, so this codec only
 * touches its own keys and the legacy {@code hex} alias.</p>
 *
 * <p>Keys: {@code key}, {@code tags}/{@code need}/{@code have} (parallel
 * lists), {@code fail} (aspect tag to counter), {@code stage1},
 * {@code stage2}, {@code revealed}. {@code hex} is a legacy alias of
 * {@code stage2} and is removed on the next write.</p>
 */
public final class NoteDataCodec {
    public static final String TAG_KEY = "key";
    public static final String TAG_TAGS = "tags";
    public static final String TAG_NEED = "need";
    public static final String TAG_HAVE = "have";
    public static final String TAG_FAILED = "fail";
    public static final String TAG_STAGE1 = "stage1";
    public static final String TAG_STAGE2 = "stage2";
    public static final String TAG_REVEALED = "revealed";
    /** Legacy alias of {@link #TAG_STAGE2}; read as a fallback, never written. */
    public static final String TAG_LEGACY_HEX = "hex";

    private NoteDataCodec() {
    }

    /**
     * Reads a note from its compound.
     *
     * @param root note compound, may be null
     * @return the note value, {@link NoteData#EMPTY} when there is nothing
     */
    public static NoteData read(@Nullable CompoundTag root) {
        if (root == null) {
            return NoteData.EMPTY;
        }
        String key = root.contains(TAG_KEY, Tag.TAG_STRING) ? root.getString(TAG_KEY) : "";

        ListTag tagList = root.getList(TAG_TAGS, Tag.TAG_STRING);
        ListTag needList = root.getList(TAG_NEED, Tag.TAG_INT);
        ListTag haveList = root.getList(TAG_HAVE, Tag.TAG_INT);
        List<NoteData.AspectRequirement> requirements = new ArrayList<>();
        for (int i = 0; i < tagList.size(); i++) {
            Aspect aspect = Aspect.getAspect(tagList.getString(i));
            if (aspect == null) {
                // Unknown aspect: drop the entry, keeping the parallel lists aligned.
                continue;
            }
            int need = i < needList.size() ? Math.max(0, needList.getInt(i)) : 0;
            int have = i < haveList.size() ? Math.max(0, haveList.getInt(i)) : 0;
            requirements.add(new NoteData.AspectRequirement(aspect, need, have));
        }

        Map<String, Byte> failed = new LinkedHashMap<>();
        CompoundTag fail = root.getCompound(TAG_FAILED);
        for (String tag : fail.getAllKeys()) {
            if (tag != null) {
                failed.put(tag, fail.getByte(tag));
            }
        }

        boolean stage1 = root.getBoolean(TAG_STAGE1);
        boolean stage2 = root.getBoolean(TAG_STAGE2) || root.getBoolean(TAG_LEGACY_HEX);
        boolean revealed = root.getBoolean(TAG_REVEALED);
        return new NoteData(key.isEmpty() ? null : key, requirements, failed,
                stage1, stage2, revealed);
    }

    /**
     * Writes a note into an existing compound, leaving foreign keys (the hex
     * sheet) untouched.
     *
     * @param root target compound, ignored when null
     * @param data note value, ignored when null
     */
    public static void write(@Nullable CompoundTag root, @Nullable NoteData data) {
        if (root == null || data == null) {
            return;
        }
        root.putString(TAG_KEY, data.key() == null ? "" : data.key());

        ListTag tagList = new ListTag();
        ListTag needList = new ListTag();
        ListTag haveList = new ListTag();
        for (NoteData.AspectRequirement requirement : data.requirements()) {
            Aspect aspect = requirement.aspect();
            if (aspect == null || aspect.getTag() == null) {
                continue;
            }
            tagList.add(StringTag.valueOf(aspect.getTag()));
            needList.add(IntTag.valueOf(requirement.need()));
            haveList.add(IntTag.valueOf(requirement.have()));
        }
        root.put(TAG_TAGS, tagList);
        root.put(TAG_NEED, needList);
        root.put(TAG_HAVE, haveList);

        root.putBoolean(TAG_STAGE1, data.stage1());
        root.putBoolean(TAG_STAGE2, data.stage2());
        root.putBoolean(TAG_REVEALED, data.revealed());

        CompoundTag fail = new CompoundTag();
        for (Map.Entry<String, Byte> entry : data.failed().entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null) {
                fail.putByte(entry.getKey(), entry.getValue());
            }
        }
        root.put(TAG_FAILED, fail);

        // stage2 now carries the information; do not keep the legacy alias.
        root.remove(TAG_LEGACY_HEX);
    }
}
