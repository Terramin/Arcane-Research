package arcaneresearch.common.tiles.essentia;

import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.init.ModBlockEntities;
import arcaneresearch.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;








public class TileJarBrain extends TileArcaneresearch {

     
    public static final int MAX_XP = JarBrainRules.DEFAULT_MAX_XP;

     
    public int xp = 0;
     
    public int xpMax = MAX_XP;
     
    public int eatDelay = 0;
     
    public float brainRotation = 0;
     
    public float brainRotationPrev = 0;
     
    public float brainY = 0;
     
    public float brainYPrev = 0;

    private float bobPhase = 0;
    private long lastSigh = System.currentTimeMillis() + JarBrainRules.INITIAL_SIGH_DELAY;
    private float targetRotation = 0;
    private int tickCount = 0;

    @Nullable
    private AABB pullBox;
    @Nullable
    private AABB eatBox;






    public TileJarBrain(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

     
    public TileJarBrain(BlockPos pos, BlockState state) {
        this(ModBlockEntities.JAR_BRAIN.get(), pos, state);
    }





    public static void serverTick(Level level, BlockPos pos, BlockState state, TileJarBrain tile) {
        tile.tickCount++;
        tile.xp = JarBrainRules.clampXp(tile.xp, tile.xpMax);
        boolean mayEat = JarBrainRules.serverMayEat(tile.xp, tile.xpMax, tile.eatDelay);

        if (tile.eatDelay > 0) {
            tile.eatDelay--;
        } else if (mayEat) {
            AABB box = tile.pullBox;
            if (box == null) {
                JarBrainRules.Bounds bounds = JarBrainRules.pullBox(
                        tile.worldPosition.getX(), tile.worldPosition.getY(), tile.worldPosition.getZ());
                box = new AABB(bounds.minX(), bounds.minY(), bounds.minZ(),
                        bounds.maxX(), bounds.maxY(), bounds.maxZ());
                tile.pullBox = box;
            }
            List<ExperienceOrb> orbs = level.getEntitiesOfClass(ExperienceOrb.class, box);
            if (!orbs.isEmpty()) {
                double cx = pos.getX() + 0.5;
                double cy = pos.getY() + 0.5;
                double cz = pos.getZ() + 0.5;

                ExperienceOrb closest = null;
                double best = Double.MAX_VALUE;
                for (ExperienceOrb orb : orbs) {
                    double d = orb.distanceToSqr(cx, cy, cz);
                    if (d < best) {
                        best = d;
                        closest = orb;
                    }
                }

                if (closest != null) {
                    pullOrb(pos, closest);
                }

                AABB eat = tile.eatBox;
                if (eat == null) {
                    JarBrainRules.Bounds bounds = JarBrainRules.eatBox(cx, cy, cz);
                    eat = new AABB(bounds.minX(), bounds.minY(), bounds.minZ(),
                            bounds.maxX(), bounds.maxY(), bounds.maxZ());
                    tile.eatBox = eat;
                }

                boolean ate = false;
                for (ExperienceOrb orb : orbs) {
                    if (eat.intersects(orb.getBoundingBox())) {
                        tile.xp += orb.getValue();

                        orb.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.1f,
                                (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.2f + 1.0f);
                        orb.discard();
                        ate = true;
                    }
                }
                if (ate) {
                    tile.xp = JarBrainRules.clampXp(tile.xp, tile.xpMax);
                    tile.syncTile(false);
                }
            }
        }
    }





    public static void clientTick(Level level, BlockPos pos, BlockState state, TileJarBrain tile) {
        tile.brainRotationPrev = tile.brainRotation;
        tile.brainYPrev = tile.brainY;




        @Nullable ExperienceOrb orb = tile.xp < tile.xpMax ? tile.getClosestXPOrb() : null;
        boolean orbNearby = orb != null;
        if (orb != null && JarBrainRules.clientMayPull(tile.xp, tile.xpMax, tile.eatDelay, orbNearby)) {
            pullOrb(pos, orb);
        }
        Player watcher = null;
        if (JarBrainRules.clientMayWatch(tile.xp, tile.xpMax, orbNearby)) {
            watcher = level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    6.0, e -> e instanceof Player && !e.isSpectator());
            if (watcher != null && tile.lastSigh < System.currentTimeMillis()) {
                level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        ModSounds.BRAIN.get(), SoundSource.AMBIENT, 0.15f,
                        0.8f + level.getRandom().nextFloat() * 0.4f, false);
                tile.lastSigh = JarBrainRules.nextSigh(System.currentTimeMillis(),
                        () -> level.getRandom().nextInt(JarBrainRules.SIGH_JITTER));
            }
        }

        if (watcher != null) {
            double dx = watcher.getX() - (pos.getX() + 0.5);
            double dz = watcher.getZ() - (pos.getZ() + 0.5);
            tile.targetRotation = (float) Math.atan2(dz, dx);
        } else {


            tile.targetRotation = JarBrainRules.idleTarget(tile.targetRotation);
        }

        tile.brainRotation = JarBrainRules.chaseTarget(
                tile.brainRotation, tile.targetRotation, JarBrainRules.ROTATION_SPEED);



        tile.bobPhase = JarBrainRules.advanceBob(tile.bobPhase);
        tile.brainY = JarBrainRules.bobY(tile.bobPhase);


        if (tile.eatDelay > 0) {
            tile.eatDelay--;
        }
    }

     
    private static void pullOrb(BlockPos pos, ExperienceOrb orb) {
        JarBrainRules.Pull pull = JarBrainRules.orbPull(
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                orb.getX(), orb.getY(), orb.getZ());
        Vec3 motion = orb.getDeltaMovement();
        orb.setDeltaMovement(motion.x + pull.x(), motion.y + pull.y(), motion.z + pull.z());
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
        tag.putInt("XP", xp);
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        xp = JarBrainRules.clampXp(tag.getIntOr("XP", 0), xpMax);
    }






    @Nullable
    private ExperienceOrb getClosestXPOrb() {
        if (level == null) {
            return null;
        }
        AABB box = pullBox;
        if (box == null) {
            JarBrainRules.Bounds bounds = JarBrainRules.pullBox(
                    worldPosition.getX(), worldPosition.getY(), worldPosition.getZ());
            box = new AABB(bounds.minX(), bounds.minY(), bounds.minZ(),
                    bounds.maxX(), bounds.maxY(), bounds.maxZ());
            pullBox = box;
        }
        List<ExperienceOrb> ents = level.getEntitiesOfClass(ExperienceOrb.class, box);
        double best = Double.MAX_VALUE;
        ExperienceOrb closest = null;
        double cx = worldPosition.getX() + 0.5;
        double cy = worldPosition.getY() + 0.5;
        double cz = worldPosition.getZ() + 0.5;
        for (ExperienceOrb orb : ents) {
            double d = orb.distanceToSqr(cx, cy, cz);
            if (d < best) {
                best = d;
                closest = orb;
            }
        }
        return closest;
    }








    public int dispenseXP(Player player, boolean all) {
        if (level == null || xp <= 0 || player == null) return 0;
        int toDispense = JarBrainRules.dispenseAmount(xp, player.experienceLevel, all);
        if (toDispense > 0) {
            player.giveExperiencePoints(toDispense);
            xp -= toDispense;
            markDirtyAndSync();
            level.playSound(null, worldPosition, SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundSource.BLOCKS, 0.5f, 1.0f);
        }
        return toDispense;
    }

     
    public int getXP() {
        return xp;
    }

     
    public float getFillPercent() {
        return JarBrainRules.fillPercent(xp, xpMax);
    }

     
    public int getComparatorOutput() {
        return JarBrainRules.comparatorOutput(xp, xpMax);
    }

     
    public int getTickCount() {
        return tickCount;
    }

     
    public void setTickCount(int tickCount) {
        this.tickCount = tickCount;
    }
}