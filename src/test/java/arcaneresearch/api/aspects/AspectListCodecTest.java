package arcaneresearch.api.aspects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("AspectListCodec: NBT аспектов")
class AspectListCodecTest {

    @Test
    void roundTripWithDefaultLabel() {
        AspectList original = new AspectList()
                .add(Aspect.AIR, 5)
                .add(Aspect.FIRE, 2);

        CompoundTag tag = new CompoundTag();
        original.writeToNBT(tag);
        AspectList restored = new AspectList();
        restored.readFromNBT(tag);

        assertEquals(original, restored);
        assertEquals(5, restored.getAmount(Aspect.AIR));
        assertEquals(2, restored.getAmount(Aspect.FIRE));
    }

    @Test
    void roundTripWithCustomLabel() {
        AspectList original = new AspectList().add(Aspect.WATER, 7);
        CompoundTag tag = new CompoundTag();
        AspectListCodec.write(original, tag, "Custom");

        assertTrue(tag.contains("Custom"));
        assertEquals(original, AspectListCodec.read(tag, "Custom"));
        assertTrue(AspectListCodec.read(tag, "Other").isEmpty());
    }

    @Test
    void unknownAspectsAreSkipped() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        CompoundTag known = new CompoundTag();
        known.putString("key", "aer");
        known.putInt("amount", 3);
        CompoundTag unknown = new CompoundTag();
        unknown.putString("key", "not_an_aspect");
        unknown.putInt("amount", 9);
        CompoundTag malformed = new CompoundTag();
        malformed.putInt("amount", 1);
        list.add(known);
        list.add(unknown);
        list.add(malformed);
        tag.put("Aspects", list);

        AspectList restored = AspectListCodec.read(tag);
        assertEquals(1, restored.size());
        assertEquals(3, restored.getAmount(Aspect.AIR));
    }

    @Test
    void missingInputGivesEmptyList() {
        assertTrue(AspectListCodec.read(null).isEmpty());
        assertTrue(AspectListCodec.read(new CompoundTag()).isEmpty());
        assertFalse(AspectListCodec.read(new CompoundTag(), "Aspects").contains(Aspect.AIR));
    }
}
