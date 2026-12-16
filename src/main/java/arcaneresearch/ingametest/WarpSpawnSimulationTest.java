package arcaneresearch.ingametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.api.capabilities.IPlayerWarp;
import arcaneresearch.common.entities.monster.EntityEldritchGuardian;
import arcaneresearch.common.entities.monster.EntityMindSpider;
import arcaneresearch.common.entities.monster.cult.EntityCultistPortalLesser;
import arcaneresearch.common.lib.events.WarpEvents;

 



public final class WarpSpawnSimulationTest {

    static {
        StructureUtils.testStructuresSourceDir = java.nio.file.Path.of("ingametest");
    }

     





    private static final int ARENA_SIZE = 55;
    private static final int ARENA_CENTER = 27;
     
    private static final int SEARCH_RADIUS = 28;

    private WarpSpawnSimulationTest() {
    }

     




    public static void warpEventSpawnsGuardian(GameTestHelper helper) {
        Player player = preparePlayer(helper);
        WarpEvents.forceWarpEffect(player, 30);
        if (entities(helper, player, EntityEldritchGuardian.class).isEmpty()) {
            helper.fail("warp effect 30 did not spawn an eldritch guardian");
            return;
        }
        helper.succeed();
    }

     




    public static void warpEventSpawnsIllusorySpiders(GameTestHelper helper) {
        Player player = preparePlayer(helper);
        WarpEvents.forceWarpEffect(player, 60);
        java.util.List<EntityMindSpider> spiders = entities(helper, player, EntityMindSpider.class);
        if (spiders.isEmpty()) {
            helper.fail("warp effect 60 did not spawn mind spiders");
            return;
        }
        if (!spiders.get(0).isHarmless()) {
            helper.fail("warp effect 60 must spawn harmless illusions");
            return;
        }
        helper.succeed();
    }

     




    public static void warpEventSpawnsHostileSpiders(GameTestHelper helper) {
        Player player = preparePlayer(helper);
        WarpEvents.forceWarpEffect(player, 90);
        java.util.List<EntityMindSpider> spiders = entities(helper, player, EntityMindSpider.class);
        if (spiders.isEmpty()) {
            helper.fail("warp effect 90 did not spawn mind spiders");
            return;
        }
        if (spiders.get(0).isHarmless()) {
            helper.fail("warp effect 90 must spawn hostile spiders");
            return;
        }
        helper.succeed();
    }

     




    public static void warpEventSpawnsCultistPortal(GameTestHelper helper) {
        Player player = preparePlayer(helper);
        WarpEvents.forceWarpEffect(player, 85);
        if (entities(helper, player, EntityCultistPortalLesser.class).isEmpty()) {
            helper.fail("warp effect 85 did not spawn a cultist portal");
            return;
        }
        helper.succeed();
    }

     




    public static void warpEventSpawnsDeepMistGuardians(GameTestHelper helper) {
        Player player = preparePlayer(helper);
        WarpEvents.forceWarpEffect(player, 95);
        int guardians = entities(helper, player, EntityEldritchGuardian.class).size();
        if (guardians < 2) {
            helper.fail("warp effect 95 spawned only " + guardians + " eldritch guardians");
            return;
        }
        helper.succeed();
    }

     





    public static void warpEventRollSpawnsSomeone(GameTestHelper helper) {
        Player player = preparePlayer(helper);
        IPlayerWarp warp = ArcaneresearchCapabilities.getWarp(player);
        if (warp == null) {
            helper.fail("mock player has no IPlayerWarp capability");
            return;
        }
        warp.set(IPlayerWarp.EnumWarpType.PERMANENT, 500);
        boolean spawned = false;
        for (int attempt = 0; attempt < 400 && !spawned; ++attempt) {
            warp.setCounter(500);
            WarpEvents.checkWarpEvent(player);
            spawned = !entities(helper, player, EntityEldritchGuardian.class).isEmpty()
                    || !entities(helper, player, EntityMindSpider.class).isEmpty()
                    || !entities(helper, player, EntityCultistPortalLesser.class).isEmpty();
        }
        if (!spawned) {
            helper.fail("400 warp event rolls spawned no creature");
            return;
        }
        helper.succeed();
    }

    private static Player preparePlayer(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        for (int x = 0; x < ARENA_SIZE; ++x) {
            for (int z = 0; z < ARENA_SIZE; ++z) {
                for (int y = 0; y <= 4; ++y) {
                    level.setBlockAndUpdate(origin.offset(x, y, z), y == 0
                            ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()
                            : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                }
            }
        }
        
        
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.setPos(origin.getX() + ARENA_CENTER + 0.5, origin.getY() + 1,
                origin.getZ() + ARENA_CENTER + 0.5);
        return player;
    }

    private static <T extends net.minecraft.world.entity.Entity> java.util.List<T> entities(
            GameTestHelper helper, Player player, Class<T> type) {
        AABB area = player.getBoundingBox().inflate(SEARCH_RADIUS);
        return helper.getLevel().getEntitiesOfClass(type, area);
    }
}
