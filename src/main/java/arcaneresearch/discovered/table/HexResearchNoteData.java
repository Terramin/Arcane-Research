package arcaneresearch.discovered.table;

import java.util.Map;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.research.notes.NoteData;
import arcaneresearch.helper.StackNbtHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/**
 * Hex puzzle sheet of a research note.
 *
 * <p>This is the second layer stored in the same {@link NoteData#NBT_ROOT}
 * compound as {@link NoteData}: the research note owns {@code tags/need/have},
 * the stage flags and the failure counters, while this class owns
 * {@code hexgrid}, {@code color}, {@code complete} and {@code copies}. Both
 * layers share the {@code key} entry, so they must always describe the same
 * research. Solvers advance the note through
 * {@code NotePipeline#markHexSolved} instead of touching the stage flag
 * themselves.</p>
 */
public class HexResearchNoteData {
    public static class HexEntry {
        public Aspect aspect;
        public int type;

        public HexEntry(Aspect aspect, int type) {
            this.aspect = aspect;
            this.type = type;
        }
    }

    public String key;
    public int color;
    public final java.util.HashMap<String, HexEntry> hexEntries = new java.util.HashMap<>();
    public final java.util.HashMap<String, HexUtils.Hex> hexes = new java.util.HashMap<>();
    public boolean complete;
    public int copies;

    public boolean isComplete() {
        return this.complete;
    }

    public void writeToNBT(CompoundTag nbt) {
        if (nbt == null) {
            return;
        }
        nbt.putString("key", key != null ? key : "");
        nbt.putInt("color", color);
        nbt.putBoolean("complete", complete);
        nbt.putInt("copies", copies);
        ListTag grid = new ListTag();
        for (Map.Entry<String, HexEntry> e : hexEntries.entrySet()) {
            HexEntry entry = e.getValue();
            HexUtils.Hex hex = hexes.get(e.getKey());
            if (hex == null || entry == null) {
                continue;
            }
            CompoundTag cell = new CompoundTag();
            cell.putByte("hexq", (byte) hex.q);
            cell.putByte("hexr", (byte) hex.r);
            cell.putByte("type", (byte) entry.type);
            if (entry.aspect != null) {
                cell.putString("aspect", entry.aspect.getTag());
            }
            grid.add(cell);
        }
        nbt.put("hexgrid", grid);
    }

    public void readFromNBT(CompoundTag nbt) {
        hexEntries.clear();
        hexes.clear();
        if (nbt == null) {
            return;
        }
        key = nbt.getStringOr("key", "");
        color = nbt.getIntOr("color", 0);
        complete = nbt.getBooleanOr("complete", false);
        copies = nbt.getIntOr("copies", 0);
        ListTag grid = nbt.getListOrEmpty("hexgrid");
        final int n = grid.size();
        for (int i = 0; i < n; i++) {
            CompoundTag cell = grid.getCompoundOrEmpty(i);
            int q = cell.getByteOr("hexq", (byte)0);
            int r = cell.getByteOr("hexr", (byte)0);
            int type = cell.getByteOr("type", (byte)0);
            Aspect aspect = null;
            if (cell.contains("aspect")) {
                try {
                    aspect = Aspect.getAspect(cell.getStringOr("aspect", ""));
                } catch (Exception ignored) {
                }
            }
            HexUtils.Hex hex = new HexUtils.Hex(q, r);
            String hexKey = hex.toString();
            hexes.put(hexKey, hex);
            hexEntries.put(hexKey, new HexEntry(aspect, type));
        }
    }

    public static HexResearchNoteData getData(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        CompoundTag custom = stack.getOrDefault(
                net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        if (custom.isEmpty()) {
            return null;
        }
        CompoundTag layer = layer(stack, false);
        HexResearchNoteData data = new HexResearchNoteData();
        boolean haveField = layer != null && layer.contains("hexgrid");
        if (haveField) {
            data.readFromNBT(layer);
            if (data.key == null || data.key.isEmpty()) {
                return null;
            }
        } else {
            data.readFromNBT(custom);
            if (data.key == null || data.key.isEmpty()) {
                return null;
            }
            migrateToLayer(stack, data);
        }
        return data;
    }

    private static CompoundTag layer(ItemStack stack, boolean create) {
        try {
            if (create) {
                return StackNbtHelper.getOrCreateCompound(stack, NoteData.NBT_ROOT);
            }
            return StackNbtHelper.getCompoundOrEmpty(stack, NoteData.NBT_ROOT);
        } catch (Exception e) {
            return null;
        }
    }

    private static void migrateToLayer(ItemStack stack, HexResearchNoteData data) {
        try {
            CompoundTag layer = layer(stack, true);
            if (layer == null) {
                return;
            }
            data.writeToNBT(layer);
            StackNbtHelper.putCompound(stack, NoteData.NBT_ROOT, layer);
            StackNbtHelper.removeStackKey(stack, "hexgrid");
            StackNbtHelper.removeStackKey(stack, "pool");
            StackNbtHelper.removeStackKey(stack, "color");
            StackNbtHelper.removeStackKey(stack, "complete");
            StackNbtHelper.removeStackKey(stack, "copies");
            StackNbtHelper.removeStackKey(stack, "key");
        } catch (Exception ignored) {
        }
    }

    public static void updateData(ItemStack stack, HexResearchNoteData data) {
        if (stack == null || stack.isEmpty() || data == null) {
            return;
        }
        CompoundTag layer = layer(stack, true);
        if (layer == null) {
            return;
        }
        data.writeToNBT(layer);
        StackNbtHelper.putCompound(stack, NoteData.NBT_ROOT, layer);
    }
}