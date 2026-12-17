package arcaneresearch.common.entities.projectile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import arcaneresearch.client.fx.FXDispatcher;
import arcaneresearch.init.ModEntities;
import arcaneresearch.init.ModSounds;
import java.util.ArrayList;
import java.util.List;
public class EntityRiftBlast extends ThrowableProjectile {
    private static final EntityDataAccessor<Boolean> DATA_RED =
            SynchedEntityData.defineId(EntityRiftBlast.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_TARGET_ID =
            SynchedEntityData.defineId(EntityRiftBlast.class, EntityDataSerializers.INT);
    private static final int TRAIL_LENGTH = 9;
    private final List<Vec3> trail = new ArrayList<>();
    private LivingEntity target = null;
    public EntityRiftBlast(EntityType<? extends EntityRiftBlast> type, Level level) {
        super(type, level);
    }
    public EntityRiftBlast(Level level, LivingEntity owner, LivingEntity target, boolean red) {
        super(ModEntities.RIFT_BLAST.get(), owner.getX(), owner.getEyeY() - 0.1F, owner.getZ(), level);
        setOwner(owner);
        this.target = target;
        entityData.set(DATA_RED, red);
        entityData.set(DATA_TARGET_ID, target.getId());
    }
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_RED, false);
        builder.define(DATA_TARGET_ID, -1);
    }
    public boolean isRed() {
        return entityData.get(DATA_RED);
    }
    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }
    @Override
    public void tick() {
        super.tick();
        if (target == null) {
            int targetId = entityData.get(DATA_TARGET_ID);
            if (targetId >= 0) {
                Entity e = level().getEntity(targetId);
                if (e instanceof LivingEntity le) {
                    target = le;
                }
            }
        }
        int maxLife = isRed() ? 240 : 160;
        if (tickCount > maxLife) {
            discard();
            return;
        }
        if (target != null && !target.isAlive()) {
            discard();
            return;
        }
        if (target != null && target.isAlive()) {
            double distSq = distanceToSqr(target);
            if (distSq > 0) {
                double dx = target.getX() - getX();
                double dy = target.getY() + target.getBbHeight() * 0.6 - getY();
                double dz = target.getZ() - getZ();
                double accel = 1.0;
                dx = dx / distSq * accel;
                dy = dy / distSq * accel;
                dz = dz / distSq * accel;
                Vec3 motion = getDeltaMovement();
                setDeltaMovement(
                        Math.clamp(motion.x + dx, -0.33, 0.33),
                        Math.clamp(motion.y + dy, -0.33, 0.33),
                        Math.clamp(motion.z + dz, -0.33, 0.33)
                );
            }
        }
        if (level().isClientSide()) {
            trail.add(new Vec3(
                    getX() + random.nextGaussian() * 0.05,
                    getY() + random.nextGaussian() * 0.05,
                    getZ() + random.nextGaussian() * 0.05));
            if (trail.size() > TRAIL_LENGTH) {
                trail.remove(0);
            }
            spawnTrailFX();
        }
    }
    public List<Vec3> getTrail() {
        return trail;
    }
    private void spawnTrailFX() {
        FXDispatcher.INSTANCE.drawCurlyWisp(
                getX() + random.nextGaussian() * 0.05,
                getY() + random.nextGaussian() * 0.05,
                getZ() + random.nextGaussian() * 0.05,
                0.0, 0.0, 0.0, 0.3f + random.nextFloat() * 0.2f,
                random.nextFloat(), random.nextFloat() * 0.2f, random.nextFloat() * 0.2f,
                0.5f, null, 1, random.nextInt(2), 0);
    }
    @Override
    protected void onHit(HitResult result) {
        if (result.getType() == HitResult.Type.ENTITY) {
            onHitEntity((EntityHitResult) result);
        }
        playSound(ModSounds.SHOCK.get(), 1.0f, 1.0f + (random.nextFloat() - random.nextFloat()) * 0.2f);
        if (level().isClientSide()) {
            spawnBurstFX();
        }
        discard();
    }
    private void spawnBurstFX() {
        FXDispatcher.INSTANCE.burst(getX(), getY(), getZ(), 6.0f);
    }
    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!level().isClientSide()) {
            Entity owner = getOwner();
            if (owner instanceof LivingEntity livingOwner) {
                double attackDamage = livingOwner.getAttributeValue(Attributes.ATTACK_DAMAGE);
                float damage = (float) (attackDamage * (isRed() ? 1.0 : 0.6));
                DamageSource source = level().damageSources().thrown(this, owner);
                if (level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                    result.getEntity().hurtServer(serverLevel, source, damage);
                }
            }
        }
    }
    @Override
    public boolean hurtServer(net.minecraft.server.level.ServerLevel level, DamageSource source, float amount) {
        if (isInvulnerableToBase(source)) {
            return false;
        }
        Entity attacker = source.getEntity();
        if (attacker != null) {
            Vec3 look = attacker.getLookAngle();
            setDeltaMovement(look.scale(0.9));
            playSound(ModSounds.ZAP.get(), 1.0f, 1.0f + (random.nextFloat() - random.nextFloat()) * 0.2f);
            return true;
        }
        return false;
    }
    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Red", isRed());
        if (target != null) {
            tag.putInt("TargetId", target.getId());
        }
    }
    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(DATA_RED, tag.getBooleanOr("Red", false));
        tag.getInt("TargetId").ifPresent(id -> entityData.set(DATA_TARGET_ID, id));
    }
}
