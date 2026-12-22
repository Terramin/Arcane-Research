package arcaneresearch.common.entities.monster.cult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import arcaneresearch.common.lib.client.ClientFx;
import arcaneresearch.common.lib.utils.EntityMath;
import arcaneresearch.common.entities.monster.EntityEldritchGuardian;
import arcaneresearch.common.entities.projectile.EntityGolemOrb;
import arcaneresearch.init.ModEntities;
import arcaneresearch.init.ModItems;
import arcaneresearch.init.ModSounds;
public class EntityCultistCleric extends EntityCultist implements RangedAttackMob, IEntityWithComplexSpawn {
    private static final EntityDataAccessor<Boolean> DATA_RITUALIST =
            SynchedEntityData.defineId(EntityCultistCleric.class, EntityDataSerializers.BOOLEAN);
    public int rage = 0;
    // Explicit opaque alpha; FXBeamWand reads the RGB components only.
    private static final int RITUAL_BEAM_COLOR = 0xFFAA55FF;


    private Object ritualBeam;
    public EntityCultistCleric(EntityType<? extends EntityCultistCleric> type, Level level) {
        super(type, level);
    }
    public EntityCultistCleric(Level level) {
        this(ModEntities.CULTIST_CLERIC.get(), level);
    }
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.MAX_HEALTH, 24.0);
    }
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_RITUALIST, false);
    }
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1,
                new arcaneresearch.common.entities.ai.misc.AIAltarFocus(this));
        this.goalSelector.addGoal(2, new arcaneresearch.common.entities.ai.combat.AILongRangeAttack(this, 2.0, 1.0, 20, 40, 24.0f));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(4, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(6, new MoveTowardsRestrictionGoal(this, 0.8));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new arcaneresearch.common.entities.ai.combat.AICultistHurtByTarget(this, true));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, EntityEldritchGuardian.class, true));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, AbstractIllager.class, true));
    }
    public boolean isRitualist() {
        return this.entityData.get(DATA_RITUALIST);
    }
    public void setRitualist(boolean ritualist) {
        this.entityData.set(DATA_RITUALIST, ritualist);
        if (!this.level().isClientSide()) {




            BlockPos home = getHomePos();
            if (level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(
                        serverLevel, null, getX(), getY(), getZ(), 64.0D,
                        new arcaneresearch.common.lib.network.fx.PacketCultistRitual(
                                getId(), home == null ? BlockPos.ZERO : home, ritualist));
            }
        }
    }
    @Override
    protected void setLoot(DifficultyInstance difficulty) {
        setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.CRIMSON_ROBE_HELM.get()));
        setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.CRIMSON_ROBE_CHEST.get()));
        setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.CRIMSON_ROBE_LEGS.get()));
        float bootChance = (level().getDifficulty() == Difficulty.HARD) ? 0.3f : 0.1f;
        if (random.nextFloat() < bootChance) {
            setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.CRIMSON_BOOTS.get()));
        }
    }
    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        double dx = target.getX() - getX();
        double dy = target.getBoundingBox().minY + target.getBbHeight() / 2.0f - (getY() + getBbHeight() / 2.0f);
        double dz = target.getZ() - getZ();
        swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
        float roll = random.nextFloat();
        if (roll > 0.66f) {
            EntityGolemOrb orb = new EntityGolemOrb(level(), this, target, true);
            Vec3 targetVel = new Vec3(target.getDeltaMovement().x * 10.0,
                    target.getDeltaMovement().y * 10.0,
                    target.getDeltaMovement().z * 10.0);
            Vec3 direction = target.position().add(targetVel).subtract(position()).normalize();
            orb.setPos(orb.getX() + direction.x, orb.getY() + direction.y, orb.getZ() + direction.z);
            orb.shoot(direction.x, direction.y, direction.z, 0.66f, 3.0f);
            playSound(ModSounds.EG_ATTACK.get(), 1.0f, 1.0f + random.nextFloat() * 0.1f);
            level().addFreshEntity(orb);
        } else {
            float scatter = Mth.sqrt(power) * 0.5f;
            level().levelEvent(null, 1009, blockPosition(), 0);
            for (int i = 0; i < 3; ++i) {
                SmallFireball fireball = new SmallFireball(level(), this,
                        new Vec3(dx + random.nextGaussian() * scatter,
                                dy,
                                dz + random.nextGaussian() * scatter));
                fireball.setPos(getX(), getY() + getBbHeight() / 2.0f + 0.5, getZ());
                level().addFreshEntity(fireball);
            }
        }
    }
    @Override
    public boolean removeWhenFarAway(double distance) {
        return !isRitualist();
    }





    @Override
    public boolean isPushable() {
        return !isRitualist();
    }
    @Override
    public boolean hurtServer(net.minecraft.server.level.ServerLevel level, DamageSource source, float amount) {
        if (isInvulnerableTo(level, source)) {
            return false;
        }
        setRitualist(false);
        return super.hurtServer(level, source, amount);
    }
    @Override
    public void tick() {
        super.tick();





        if (isRitualist() && hasHome()) {
            BlockPos home = getHomePos();
            double dx = home.getX() + 0.5 - getX();
            double dy = EntityMath.cultistAimDeltaY(home.getY(), getY(), getEyeHeight());
            double dz = home.getZ() + 0.5 - getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            float targetYaw = (float) (Math.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0f;
            float targetPitch = (float) (-(Math.atan2(dy, dist) * Mth.RAD_TO_DEG));
            setXRot(rotlerp(getXRot(), targetPitch, 10.0f));
            float newYaw = rotlerp(getYRot(), targetYaw, (float) getHeadRotSpeed());
            setYRot(newYaw);
            yHeadRot = newYaw;
            setYBodyRot(newYaw);
        }


        if (level().isClientSide()) {
            if (isRitualist() && hasHome()) {
                BlockPos home = getHomePos();
                this.ritualBeam = ClientFx.get().beamCont(level(), this,
                        home.getX() + 0.5D, home.getY() + 1.5D, home.getZ() + 0.5D,
                        0, RITUAL_BEAM_COLOR, false, 0.0F, this.ritualBeam, 0);
            } else if (this.ritualBeam != null) {

                this.ritualBeam = null;
            }
        }
        if (!level().isClientSide() && isRitualist() && rage >= 5) {
            setRitualist(false);
        }
    }
    private float rotlerp(float current, float target, float max) {
        float diff = Mth.wrapDegrees(target - current);
        if (diff > max) diff = max;
        if (diff < -max) diff = -max;
        return current + diff;
    }
    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.CHANT.get();
    }
    @Override
    public int getAmbientSoundInterval() {
        return 500;
    }
    @Override
    public void handleEntityEvent(byte id) {
        if (id == 19) {
            for (int i = 0; i < 3; ++i) {
                double dx = random.nextGaussian() * 0.02;
                double dy = random.nextGaussian() * 0.02;
                double dz = random.nextGaussian() * 0.02;
                level().addParticle(ParticleTypes.ANGRY_VILLAGER,
                        getX() + random.nextFloat() * getBbWidth() * 2.0f - getBbWidth(),
                        getY() + 0.5 + random.nextFloat() * getBbHeight(),
                        getZ() + random.nextFloat() * getBbWidth() * 2.0f - getBbWidth(),
                        dx, dy, dz);
            }
        } else {
            super.handleEntityEvent(id);
        }
    }
    @Override
    public void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("ritualist", isRitualist());
    }
    @Override
    public void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput tag) {
        super.readAdditionalSaveData(tag);
        setRitualist(tag.getBooleanOr("ritualist", false));
    }
    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        BlockPos home = getHomePos();
        if (home != null) {
            buffer.writeInt(home.getX());
            buffer.writeInt(home.getY());
            buffer.writeInt(home.getZ());
        } else {
            buffer.writeInt(0);
            buffer.writeInt(0);
            buffer.writeInt(0);
        }
    }
    @Override
    public void readSpawnData(RegistryFriendlyByteBuf buffer) {
        BlockPos home = new BlockPos(buffer.readInt(), buffer.readInt(), buffer.readInt());
        if (home.getX() != 0 || home.getY() != 0 || home.getZ() != 0) {
            setHomePos(home, 8);
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (isRitualist() && getHomePos() != null) {
            arcaneresearch.common.lib.network.PacketHandler.sendToPlayer(
                    new arcaneresearch.common.lib.network.fx.PacketCultistRitual(getId(), getHomePos(), true),
                    player);
        }
    }
}
