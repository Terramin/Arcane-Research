package arcaneresearch.common.lib.scan;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Сканирование: приоритет целей")
class ScanResolverTest {

    /** Probe with every query stubbed; override only what a test needs. */
    private static final class FakeProbe implements ScanProbe {
        Entity entity;
        BlockPos block;
        boolean noteTable;
        boolean node;
        boolean lookingUp;
        boolean canSeeSky;
        boolean overworld = true;

        @Override
        public Entity pointedEntity(double range, float padding) {
            return entity;
        }

        @Override
        public BlockPos pointedBlock(double range) {
            return block;
        }

        @Override
        public boolean isNoteTable(BlockPos pos) {
            return noteTable;
        }

        @Override
        public boolean isNode(BlockPos pos) {
            return node;
        }

        @Override
        public boolean lookingUp() {
            return lookingUp;
        }

        @Override
        public boolean canSeeSky() {
            return canSeeSky;
        }

        @Override
        public boolean isOverworld() {
            return overworld;
        }
    }

    @Test
    void skyOnlyWhenNothingElseAndLookingUp() {
        FakeProbe probe = new FakeProbe();
        probe.lookingUp = true;
        probe.canSeeSky = true;
        assertEquals(ScanKind.SKY, ScanResolver.resolve(probe).kind());

        probe.overworld = false;
        assertEquals(ScanKind.NONE, ScanResolver.resolve(probe).kind());
        probe.overworld = true;

        probe.canSeeSky = false;
        assertEquals(ScanKind.NONE, ScanResolver.resolve(probe).kind());
        probe.canSeeSky = true;

        probe.lookingUp = false;
        assertEquals(ScanKind.NONE, ScanResolver.resolve(probe).kind());
    }

    @Test
    void blockBeatsSkyAndNodeIsClassified() {
        FakeProbe probe = new FakeProbe();
        probe.lookingUp = true;
        probe.canSeeSky = true;
        probe.block = new BlockPos(1, 2, 3);

        assertEquals(ScanKind.BLOCK, ScanResolver.resolve(probe).kind());

        probe.node = true;
        assertEquals(ScanKind.NODE, ScanResolver.resolve(probe).kind());
    }

    @Test
    void noteTableResolvesToNone() {
        FakeProbe probe = new FakeProbe();
        probe.block = new BlockPos(4, 5, 6);
        probe.noteTable = true;
        assertEquals(ScanKind.NONE, ScanResolver.resolve(probe).kind());
    }

    @Test
    void skyIsNotAWalletTarget() {
        FakeProbe probe = new FakeProbe();
        probe.lookingUp = true;
        probe.canSeeSky = true;
        assertEquals(ScanKind.SKY, ScanResolver.resolve(probe, true).kind());
        assertEquals(ScanKind.NONE, ScanResolver.resolve(probe, false).kind());
    }
}
