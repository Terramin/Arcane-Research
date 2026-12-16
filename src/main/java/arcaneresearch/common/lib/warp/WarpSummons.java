package arcaneresearch.common.lib.warp;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import arcaneresearch.common.entities.monster.EntityEldritchGuardian;
import arcaneresearch.common.entities.monster.EntityMindSpider;
import arcaneresearch.common.entities.monster.cult.EntityCultistPortalLesser;
import arcaneresearch.init.ModEntities;








public final class WarpSummons {

    private static final int PLACEMENT_ATTEMPTS = 50;
    private static final int MIN_OFFSET = 7;
    private static final int OFFSET_SPREAD = 18;
    private static final int MAX_SPIDERS = 50;

    private WarpSummons() {
    }







    public static boolean guardian(Player player) {
        Level level = player.level();
        EntityEldritchGuardian guardian =
                new EntityEldritchGuardian(ModEntities.ELDRITCH_GUARDIAN.get(), level);
        if (findSpot(level, guardian, player.blockPosition()) == null) {
            return false;
        }
        guardian.setTarget(player);
        return level.addFreshEntity(guardian);
    }









    public static void mindSpiders(Player player, int warp, boolean real) {
        Level level = player.level();
        int spawns = Math.min(MAX_SPIDERS, warp);
        for (int i = 0; i < spawns; ++i) {
            EntityMindSpider spider = new EntityMindSpider(ModEntities.MIND_SPIDER.get(), level);
            if (findSpot(level, spider, player.blockPosition()) == null) {
                continue;
            }
            spider.setLastHurtByMob(player);
            spider.setTarget(player);
            if (!real) {
                spider.setViewer(player.getName().getString());
                spider.setHarmless(true);
            }
            level.addFreshEntity(spider);
        }
    }







    public static boolean cultistPortal(Player player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }
        EntityCultistPortalLesser portal =
                new EntityCultistPortalLesser(ModEntities.CULTIST_PORTAL_LESSER.get(), level);
        BlockPos origin = player.blockPosition();
        for (int attempt = 0; attempt < PLACEMENT_ATTEMPTS; ++attempt) {
            BlockPos pos = origin.offset(symmetric(level.getRandom()), symmetric(level.getRandom()), symmetric(level.getRandom()));
            portal.setPos(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
            if (level.getBlockState(pos.below()).isSolidRender()
                    && level.noCollision(portal)
                    && !level.containsAnyLiquid(portal.getBoundingBox())) {
                net.neoforged.neoforge.event.EventHooks.finalizeMobSpawn(portal, level,
                        level.getCurrentDifficultyAt(pos), EntitySpawnReason.MOB_SUMMONED, null);
                return level.addFreshEntity(portal);
            }
        }
        return false;
    }









    private static BlockPos findSpot(Level level, Entity entity, BlockPos origin) {
        for (int attempt = 0; attempt < PLACEMENT_ATTEMPTS; ++attempt) {
            BlockPos pos = origin.offset(symmetric(level.getRandom()), symmetric(level.getRandom()), symmetric(level.getRandom()));
            if (!level.getBlockState(pos.below()).isSolidRender()) {
                continue;
            }
            entity.setPos(pos.getX(), pos.getY(), pos.getZ());
            if (level.noCollision(entity) && !level.containsAnyLiquid(entity.getBoundingBox())) {
                return pos;
            }
        }
        return null;
    }








    private static int symmetric(RandomSource random) {
        return (MIN_OFFSET + random.nextInt(OFFSET_SPREAD)) * (random.nextInt(3) - 1);
    }
}
