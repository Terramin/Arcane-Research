package arcaneresearch.common.tiles.aura;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Aura node essence drop lives only in AuraNodeTile.preRemoveSideEffects")
class AuraNodeDropWiringTest {

    private static final Path NODE_TILE = Path.of("src", "main", "java",
            "arcaneresearch", "common", "tiles", "aura", "AuraNodeTile.java");
    private static final Path GREATWOOD_KNOT = Path.of("src", "main", "java",
            "arcaneresearch", "common", "blocks", "basic", "BlockLogTCKnot.java");
    private static final Path WARPWOOD_KNOT = Path.of("src", "main", "java",
            "arcaneresearch", "common", "blocks", "world", "plants", "BlockWarpwoodLogKnot.java");

    private static String strip(Path p) throws IOException {
        return Files.readString(p, StandardCharsets.UTF_8).replaceAll("\\s+", "");
    }

    @Test
    @DisplayName("AuraNodeTile drops wisp essence from node aspects on removal")
    void nodeTileDropsEssence() throws IOException {
        String src = strip(NODE_TILE);
        assertTrue(src.contains("publicvoidpreRemoveSideEffects(BlockPospos,BlockStatestate)"));
        assertTrue(src.contains("ItemWispEssence.createStack(ModItems.WISP_ESSENCE.get(),aspect,1)"));
        assertTrue(src.contains("if(amount<5){continue;}"));
        assertTrue(src.contains("intstacks=amount/10+1;"));
    }

    @Test
    @DisplayName("Knot blocks do not duplicate the drop in affectNeighborsAfterRemoval")
    void knotBlocksDoNotDuplicateDrop() throws IOException {
        for (Path path : new Path[]{GREATWOOD_KNOT, WARPWOOD_KNOT}) {
            String src = strip(path);
            assertFalse(src.contains("affectNeighborsAfterRemoval"), path.toString());
            assertFalse(src.contains("WISP_ESSENCE"), path.toString());
            assertTrue(src.contains("playerWillDestroy"), path.toString());
        }
    }
}
