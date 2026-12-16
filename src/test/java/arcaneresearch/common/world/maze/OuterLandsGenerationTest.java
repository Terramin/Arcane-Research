package arcaneresearch.common.world.maze;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Outer Lands: генерация лабиринта и параметры")
class OuterLandsGenerationTest {

    private static final int START = MazeFeature.SIZE / 2 + 1;

    @AfterEach
    void tearDown() {
        MazeHandler.clear();
    }

    @Test
    void outerLandsMazeUsesTheCarvedMazeParameters() {
        assertEquals(22, MazeFeature.SIZE);
        assertEquals(12, TeleporterArcaneresearch.ARRIVAL_CHUNK_X);
        assertEquals(12, TeleporterArcaneresearch.ARRIVAL_CHUNK_Z);
        assertEquals(50, MazeFeature.FLOOR_Y);
    }

    @Test
    void outerLandsLabyrinthIsGeneratedWithinTheCarvedBounds() {
        MazeHandler.clear();
        new MazeThread(START, START, MazeFeature.SIZE, MazeFeature.SIZE, 4242L).run();
        assertTrue(MazeHandler.mazesInRange(START, START, MazeFeature.SIZE, MazeFeature.SIZE),
                "Outer Lands labyrinth was not generated");
    }

    @Test
    void outerLandsLabyrinthGenerationIsDeterministicForTheSameSeed() {
        MazeHandler.clear();
        new MazeThread(START, START, MazeFeature.SIZE, MazeFeature.SIZE, 4242L).run();
        Set<CellLoc> first = snapshot();
        MazeHandler.clear();
        new MazeThread(START, START, MazeFeature.SIZE, MazeFeature.SIZE, 4242L).run();
        assertEquals(first, snapshot());
    }

    @Test
    void mazeReadyFlagTracksGenerationAndClear() {
        MazeHandler.clear();
        assertFalse(MazeHandler.isGenerated());
        new MazeThread(START, START, MazeFeature.SIZE, MazeFeature.SIZE, 4242L).run();
        MazeHandler.markGenerated();
        assertTrue(MazeHandler.isGenerated());
        MazeHandler.clear();
        assertFalse(MazeHandler.isGenerated());
    }

    private static Set<CellLoc> snapshot() {
        Set<CellLoc> keys = new HashSet<>();
        MazeHandler.labyrinth.keySet().forEach(keys::add);
        return keys;
    }
}
