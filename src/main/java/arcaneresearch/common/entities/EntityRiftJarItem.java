package arcaneresearch.common.entities;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aura.AuraHelper;
import arcaneresearch.common.blocks.essentia.BlockRiftJarItem;
import arcaneresearch.common.config.ModConfig;
import arcaneresearch.common.entities.monster.EntityWisp;
import arcaneresearch.common.lib.network.PacketHandler;
import arcaneresearch.common.lib.network.fx.PacketFXBlockBamf;
import arcaneresearch.init.ModEntities;
import arcaneresearch.init.ModSounds;






public class EntityRiftJarItem extends ItemEntity {
    protected boolean ignoreDamage;

    public EntityRiftJarItem(EntityType<? extends ItemEntity> type, Level level) {
        super(type, level);
        this.setPickUpDelay(10);
    }

    public EntityRiftJarItem(Level level, double x, double y, double z, ItemStack stack) {
        this(ModEntities.RIFT_JAR_ITEM.get(), level);
        this.setPos(x, y, z);
        this.setItem(stack);
        this.setYRot((float) (Math.random() * 360.0));
        this.setDeltaMovement(Math.random() * 0.2 - 0.1, 0.2, Math.random() * 0.2 - 0.1);
    }

    public boolean hasRift() {
        return BlockRiftJarItem.hasRift(getItem());
    }

    @Override
    public void onRemoval(net.minecraft.world.entity.Entity.RemovalReason reason) {
        super.onRemoval(reason);
        if (reason.shouldDestroy() && !ignoreDamage && hasRift()) {
            ignoreDamage = true;
            releaseRift(level(), position(), getItem(), 32.0);
        }
    }

    @Override
    public void playerTouch(net.minecraft.world.entity.player.Player player) {

        boolean previous = ignoreDamage;
        ignoreDamage = true;
        super.playerTouch(player);
        if (!isRemoved()) {
            ignoreDamage = previous;
        }
    }

    @Override
    public void tick() {
        if (!level().isClientSide() && this.getAge() >= this.lifespan) {

            ignoreDamage = true;
        }
        super.tick();
    }

    @Override
    public void kill(ServerLevel level) {
        if (!ignoreDamage && hasRift() && !ModConfig.wussMode) {
            AuraHelper.polluteAura(level, blockPosition(),
                    BlockRiftJarItem.getRiftSize(getItem()), true);
        }

        ignoreDamage = true;
        super.kill(level);
    }

     
    public void onRiftCollision() {
        if (ignoreDamage || !hasRift()) {
            return;
        }
        ignoreDamage = true;
        if (!level().isClientSide()) {
            consumeRiftsAt(level(), position(), 1.0);
            level().explode(null, getX(), getY(), getZ(), 3.0f,
                    Level.ExplosionInteraction.NONE);
            spawnWisp(level(), position());
        }
    }





    public static void releaseRift(Level level, Vec3 pos, ItemStack stack, double searchRadius) {
        if (level.isClientSide() || !BlockRiftJarItem.hasRift(stack)) {
            return;
        }
        int seed = BlockRiftJarItem.getRiftSeed(stack);
        int size = BlockRiftJarItem.getRiftSize(stack);
        java.util.List<EntityFluxRift> rifts = level.getEntitiesOfClass(EntityFluxRift.class,
                new AABB(pos, pos).inflate(searchRadius));
        if (!rifts.isEmpty()) {
            for (EntityFluxRift rift : rifts) {
                AuraHelper.polluteAura(level, rift.blockPosition(),
                        (float) Math.sqrt(rift.getRiftSize()), true);
                rift.discard();
            }
            spawnWisp(level, pos);
            return;
        }
        EntityFluxRift rift = new EntityFluxRift(level);
        rift.snapTo(pos.x, pos.y, pos.z, level.getRandom().nextFloat() * 360.0f, 0.0f);
        rift.setRiftSeed(seed);
        rift.setRiftSize(size);
        rift.setRiftStability(-50.0f);
        if (level.addFreshEntity(rift)) {
            AuraHelper.polluteAura(level, rift.blockPosition(), (float) Math.sqrt(size), true);
            playRiftSounds(level, pos);
        }
    }

    public static void consumeRiftsAt(Level level, Vec3 pos, double radius) {
        if (level.isClientSide()) {
            return;
        }
        for (EntityFluxRift rift : level.getEntitiesOfClass(EntityFluxRift.class,
                new AABB(pos, pos).inflate(radius))) {
            rift.discard();
        }
    }

    public static void spawnWisp(Level level, Vec3 pos) {
        if (level.isClientSide()) {
            return;
        }
        EntityWisp wisp = new EntityWisp(level);
        wisp.snapTo(pos.x, pos.y + 0.5, pos.z,
                (float) (level.getRandom().nextInt(360) - 180), 0.0f);
        wisp.setYHeadRot(wisp.getYRot());
        wisp.setWispType(Aspect.ELDRITCH.getTag());
        if (level instanceof ServerLevel serverLevel) {
            wisp.finalizeSpawn(serverLevel,
                    serverLevel.getCurrentDifficultyAt(wisp.blockPosition()),
                    net.minecraft.world.entity.EntitySpawnReason.EVENT, null);
        }
        if (level.addFreshEntity(wisp)) {
            level.playSound(null, pos.x, pos.y, pos.z,
                    ModSounds.WISP_LIVE.get(), SoundSource.HOSTILE, 0.75f, 1.0f);
            level.playSound(null, pos.x, pos.y, pos.z,
                    ModSounds.WISP_DEAD.get(), SoundSource.HOSTILE, 1.0f, 0.75f);
            if (level instanceof ServerLevel serverLevel) {
                PacketHandler.sendToAllTrackingChunk(
                        new PacketFXBlockBamf(pos.x, pos.y, pos.z, 0xFF8844FF, false, true, null),
                        serverLevel, blockPosOf(pos));
            }
        }
    }

    private static void playRiftSounds(Level level, Vec3 pos) {
        level.playSound(null, pos.x, pos.y, pos.z,
                ModSounds.EVIL_PORTAL.get(), SoundSource.BLOCKS, 0.75f, 1.0f);
    }

    private static net.minecraft.core.BlockPos blockPosOf(Vec3 pos) {
        return net.minecraft.core.BlockPos.containing(pos);
    }
}
