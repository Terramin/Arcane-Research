package arcaneresearch.ingametest;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.golems.seals.SealPos;
import arcaneresearch.common.golems.seals.SealEntity;
import arcaneresearch.common.golems.seals.SealHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * In-game checks for the seal subsystem: a seal entry whose logic could not be
 * resolved (e.g. unknown seal type after loading) must be dropped on tick.
 */
@GameTestHolder(Arcaneresearch.MODID)
public final class SealSimulationTest {

    static {
        StructureUtils.testStructuresDir = "ingametest";
    }

    private SealSimulationTest() {
    }

    @GameTest(template = "default_3x3x3", timeoutTicks = 100)
    @PrefixGameTestTemplate(false)
    public static void dropsSealWithMissingLogic(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        SealPos sealPos = new SealPos(pos, Direction.UP);

        SealHandler.removeSealEntity(level, sealPos, true);
        SealEntity sealEntity = new SealEntity(level, sealPos, null);
        helper.assertTrue(SealHandler.addSealEntity(level, sealEntity),
                "seal entry without logic should still be registered");

        SealHandler.tickSealEntities(level);

        helper.assertTrue(SealHandler.getSealEntity(level.dimension(), sealPos) == null,
                "seal entry without logic should be removed on tick");
        helper.succeed();
    }
}
