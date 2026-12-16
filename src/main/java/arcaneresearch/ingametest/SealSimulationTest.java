package arcaneresearch.ingametest;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.golems.seals.SealPos;
import arcaneresearch.common.golems.seals.SealEntity;
import arcaneresearch.common.golems.seals.SealHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.server.level.ServerLevel;

 



public final class SealSimulationTest {

    static {
        StructureUtils.testStructuresSourceDir = java.nio.file.Path.of("ingametest");
    }

    private SealSimulationTest() {
    }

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
