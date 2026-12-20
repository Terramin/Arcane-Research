package arcaneresearch.common.lib.aura;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Aura node: type, modifier and aspects from NBT")
class NodeStackDataTest {

    @Test
    @DisplayName("type and modifier are read from their ordinals")
    void typeAndModifierAreReadFromTag() {
        CompoundTag tag = new CompoundTag();
        tag.putByte("nodetype", (byte) NodeType.DARK.ordinal());
        tag.putByte("nodemod", (byte) NodeModifier.FADING.ordinal());

        assertEquals(NodeType.DARK, NodeStackData.readType(tag));
        assertEquals(NodeModifier.FADING, NodeStackData.readModifier(tag));
    }

    @Test
    @DisplayName("a missing tag falls back to a NORMAL node without modifier")
    void missingTagFallsBack() {
        assertEquals(NodeType.NORMAL, NodeStackData.readType((CompoundTag) null));
        assertNull(NodeStackData.readModifier(null));
        assertEquals(NodeType.NORMAL, NodeStackData.readType(new CompoundTag()));
        assertNull(NodeStackData.readModifier(new CompoundTag()));
    }

    @Test
    @DisplayName("out-of-range ordinals are ignored instead of throwing")
    void invalidOrdinalsAreIgnored() {
        CompoundTag tag = new CompoundTag();
        tag.putByte("nodetype", (byte) -1);
        tag.putByte("nodemod", (byte) 99);

        assertEquals(NodeType.NORMAL, NodeStackData.readType(tag));
        assertNull(NodeStackData.readModifier(tag));
    }

    @Test
    @DisplayName("aspects used by the node stack survive an NBT round trip")
    void aspectsSurviveNbtRoundTrip() {
        AspectList aspects = new AspectList().add(Aspect.FIRE, 7).add(Aspect.WATER, 3);
        CompoundTag tag = new CompoundTag();
        aspects.writeToNBT(tag, "Aspects");

        AspectList loaded = new AspectList();
        loaded.readFromNBT(tag, "Aspects");

        assertEquals(7, loaded.getAmount(Aspect.FIRE));
        assertEquals(3, loaded.getAmount(Aspect.WATER));
        assertEquals(aspects.size(), loaded.size());
    }
}
