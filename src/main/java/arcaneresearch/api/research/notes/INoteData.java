package arcaneresearch.api.research.notes;

import net.minecraft.network.chat.Component;

/**
 * Contract of a discovered research note's data, obtained from an
 * {@link net.minecraft.world.item.ItemStack} via {@link NoteData#read}.
 *
 * <p>Getters may expose live internal data and {@link #addFailed} mutates the
 * note, so callers must treat returned arrays and maps as read-only.</p>
 */
public interface INoteData {

    String getKey();

    arcaneresearch.api.aspects.Aspect[] getTags();

    int[] getNeed();

    int[] getHave();

    java.util.Map<String, Byte> getFailed();

    boolean isStage1();

    boolean isStage2();

    boolean isRevealed();

    float getTotalProgress();

    boolean isComplete();

    boolean requiresHex();

    float getTagProgress(arcaneresearch.api.aspects.Aspect tag);

    byte getFailed(String aspectTag);

    // TODO: the class doc calls this a read-only contract, but addFailed mutates and the getters
    // expose internal arrays/maps; split a mutable view or document that getters return live data.
    void addFailed(String aspectTag, byte amount);
}
