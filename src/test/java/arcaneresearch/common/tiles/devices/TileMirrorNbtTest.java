package arcaneresearch.common.tiles.devices;

import arcaneresearch.testutil.NbtSync;
import arcaneresearch.testutil.TestGame;
import com.mojang.serialization.DataResult;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Mirror: buffered output list is decoded element-wise")
class TileMirrorNbtTest {

    @BeforeEach
    void bootstrap() {
        TestGame.ensureBootstrapped();
        // Item components are normally bound while a datapack loads.
        Items.STONE.builtInRegistryHolder().bindComponents(DataComponentMap.EMPTY);
        Items.DIRT.builtInRegistryHolder().bindComponents(DataComponentMap.EMPTY);
    }

    private static CompoundTag encode(ItemStack stack) {
        DataResult<Tag> result = ItemStack.OPTIONAL_CODEC.encodeStart(NbtOps.INSTANCE, stack);
        return (CompoundTag) result.getOrThrow();
    }

    private static CompoundTag corrupted() {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", "arcaneresearch:definitely_missing");
        return tag;
    }

    private static TileMirror loaded(CompoundTag tag) {
        TileMirror mirror = new TileMirror(TestGame.blockEntityType(), TestGame.pos(), TestGame.blockState());
        NbtSync.load(mirror, tag);
        return mirror;
    }

    private static List<ItemStack> savedItems(TileMirror mirror) {
        ListTag list = NbtSync.save(mirror).getListOrEmpty("Items");
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            stacks.add(ItemStack.OPTIONAL_CODEC.parse(NbtOps.INSTANCE, list.get(i)).getOrThrow());
        }
        return stacks;
    }

    @Test
    @DisplayName("one corrupted entry only loses that entry")
    void corruptedEntryKeepsTheOthers() {
        ListTag items = new ListTag();
        items.add(encode(new ItemStack(Items.STONE)));
        items.add(corrupted());
        items.add(encode(new ItemStack(Items.DIRT)));

        CompoundTag tag = new CompoundTag();
        tag.put("Items", items);

        List<ItemStack> saved = savedItems(loaded(tag));

        assertEquals(2, saved.size());
        assertEquals(Items.STONE, saved.get(0).getItem());
        assertEquals(Items.DIRT, saved.get(1).getItem());
    }

    @Test
    @DisplayName("empty entries are dropped but do not clear the list")
    void emptyEntryIsSkipped() {
        ListTag items = new ListTag();
        items.add(new CompoundTag());
        items.add(encode(new ItemStack(Items.STONE)));

        CompoundTag tag = new CompoundTag();
        tag.put("Items", items);

        List<ItemStack> saved = savedItems(loaded(tag));

        assertEquals(1, saved.size());
        assertEquals(Items.STONE, saved.get(0).getItem());
    }

    @Test
    @DisplayName("a fully corrupted list loads as empty instead of throwing")
    void fullyCorruptedListIsEmpty() {
        ListTag items = new ListTag();
        items.add(corrupted());
        items.add(corrupted());

        CompoundTag tag = new CompoundTag();
        tag.put("Items", items);

        assertTrue(savedItems(loaded(tag)).isEmpty());
    }
}
