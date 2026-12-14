package arcaneresearch.common.lib.warp;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import arcaneresearch.common.entities.monster.EntityEldritchGuardian;
import arcaneresearch.common.entities.monster.EntityMindSpider;
import arcaneresearch.common.entities.monster.cult.EntityCultistPortalLesser;
import arcaneresearch.init.ModEntities;

/**
 * Places the creatures summoned by warp events.
 *
 * <p>The search loop mirrors 1.12.2: up to 50 attempts at a position 7 to 24
 * blocks away on each axis, requiring solid ground, free space for the
 * entity and no liquid in its bounding box.</p>
 */
public final class WarpSummons {

    private static final int PLACEMENT_ATTEMPTS = 50;
    private static final int MIN_OFFSET = 7;
    private static final int OFFSET_SPREAD = 18;
    private static final int MAX_SPIDERS = 50;

    private WarpSummons() {
    }

    /**
     * Spawns and targets one Eldritch Guardian.
     *
     * @param player player to target
     * @return {@code true} when a guardian was placed
     */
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

    /**
     * Spawns a swarm of Mind Spiders.
     *
     * @param player player to target
     * @param warp   warp value; the swarm size is {@code min(50, warp)}
     * @param real   {@code true} for hostile spiders, {@code false} for
     *               harmless illusions visible only to the player
     */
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

    /**
     * Spawns a lesser cultist portal when a valid spot is found.
     *
     * @param player player the event happened to
     * @return {@code true} when the portal was placed
     */
    public static boolean cultistPortal(Player player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }
        EntityCultistPortalLesser portal =
                new EntityCultistPortalLesser(ModEntities.CULTIST_PORTAL_LESSER.get(), level);
        BlockPos origin = player.blockPosition();
        for (int attempt = 0; attempt < PLACEMENT_ATTEMPTS; ++attempt) {
            BlockPos pos = origin.offset(symmetric(level.random), symmetric(level.random), symmetric(level.random));
            portal.setPos(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
            if (level.getBlockState(pos.below()).isSolidRender(level, pos.below())
                    && level.noCollision(portal)
                    && !level.containsAnyLiquid(portal.getBoundingBox())) {
                portal.finalizeSpawn(level, level.getCurrentDifficultyAt(pos),
                        MobSpawnType.MOB_SUMMONED, null, null);
                return level.addFreshEntity(portal);
            }
        }
        return false;
    }

    /**
     * Finds a free spot around the player and moves the entity there.
     *
     * @param level  level to search in
     * @param entity entity to place
     * @param origin center of the search, usually the player's block position
     * @return the chosen position, or {@code null} when all attempts failed
     */
    private static BlockPos findSpot(Level level, Entity entity, BlockPos origin) {
        for (int attempt = 0; attempt < PLACEMENT_ATTEMPTS; ++attempt) {
            BlockPos pos = origin.offset(symmetric(level.random), symmetric(level.random), symmetric(level.random));
            if (!level.getBlockState(pos.below()).isSolidRender(level, pos.below())) {
                continue;
            }
            entity.setPos(pos.getX(), pos.getY(), pos.getZ());
            if (level.noCollision(entity) && !level.containsAnyLiquid(entity.getBoundingBox())) {
                return pos;
            }
        }
        return null;
    }

    /**
     * Rolls one axis offset, matching 1.12.2's
     * {@code nextInt(7, 24) * nextInt(-1, 1)} call order.
     *
     * @param random random source
     * @return an offset between -24 and 24, possibly 0
     */
    private static int symmetric(RandomSource random) {
        return (MIN_OFFSET + random.nextInt(OFFSET_SPREAD)) * (random.nextInt(3) - 1);
    }
}
