package arcaneresearch.common.golems;

import arcaneresearch.api.golems.EnumGolemTrait;
import arcaneresearch.api.golems.IGolemAPI;
import arcaneresearch.api.golems.IGolemProperties;
import arcaneresearch.api.golems.tasks.Task;
import arcaneresearch.common.entities.construct.EntityOwnedConstruct;
import arcaneresearch.common.golems.ai.FlightMoveHelper;
import arcaneresearch.common.golems.tasks.TaskHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
















public class EntityArcaneresearchGolem extends EntityOwnedConstruct implements IGolemAPI, RangedAttackMob {

    public static final int XP_MULTIPLIER = GolemRank.XP_MULTIPLIER;
    static final net.minecraft.network.syncher.EntityDataAccessor<Integer> PROPS_HIGH =
            net.minecraft.network.syncher.SynchedEntityData.defineId(EntityArcaneresearchGolem.class,
                    net.minecraft.network.syncher.EntityDataSerializers.INT);
    static final net.minecraft.network.syncher.EntityDataAccessor<Integer> PROPS_LOW =
            net.minecraft.network.syncher.SynchedEntityData.defineId(EntityArcaneresearchGolem.class,
                    net.minecraft.network.syncher.EntityDataSerializers.INT);
    static final net.minecraft.network.syncher.EntityDataAccessor<Integer> EXTRA =
            net.minecraft.network.syncher.SynchedEntityData.defineId(EntityArcaneresearchGolem.class,
                    net.minecraft.network.syncher.EntityDataSerializers.INT);
    static final net.minecraft.network.syncher.EntityDataAccessor<Byte> CLIMBING =
            net.minecraft.network.syncher.SynchedEntityData.defineId(EntityArcaneresearchGolem.class,
                    net.minecraft.network.syncher.EntityDataSerializers.BYTE);

    public boolean redrawParts = false;
    protected Task task = null;
    protected int taskID = Integer.MAX_VALUE;
    private int rankXp = 0;
    private boolean firstRun = true;

    public EntityArcaneresearchGolem(EntityType<? extends EntityArcaneresearchGolem> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return EntityOwnedConstruct.createAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.MAX_HEALTH, 10.0)
                .add(Attributes.ATTACK_DAMAGE, 0.0)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        GolemData.define(builder);
    }

    @Override
    protected void registerGoals() {
        rebuildAI();
    }



    @Override
    public IGolemProperties getProperties() {
        return GolemData.properties(this.entityData);
    }

    @Override
    public void setProperties(IGolemProperties properties) {
        GolemData.properties(this.entityData, properties);
    }

    @Override
    public byte getGolemColor() {
        return GolemData.color(this.entityData);
    }

    public void setGolemColor(byte color) {
        GolemData.color(this.entityData, color);
    }

    public byte getFlags() {
        return GolemData.flags(this.entityData);
    }

    public void setFlags(byte flags) {
        GolemData.flags(this.entityData, flags);
    }

    public boolean isFollowingOwner() {
        return GolemData.hasFlag(this.entityData, GolemData.FLAG_FOLLOWING);
    }

    public void setFollowingOwner(boolean following) {
        boolean wasFollowing = isFollowingOwner();
        GolemData.setFlag(this.entityData, GolemData.FLAG_FOLLOWING, following);
        if (!level().isClientSide() && wasFollowing != following) {
            if (task != null) {
                task.setReserved(false);
                task = null;
            }
            rebuildAI();
        }
    }

    @Override
    public boolean isInCombat() {
        return GolemData.hasFlag(this.entityData, GolemData.FLAG_COMBAT);
    }

    public void setInCombat(boolean combat) {
        GolemData.setFlag(this.entityData, GolemData.FLAG_COMBAT, combat);
    }

    public boolean isBesideClimbableBlock() {
        return GolemData.climbing(this.entityData);
    }

    public void setBesideClimbableBlock(boolean climbing) {
        GolemData.climbing(this.entityData, climbing);
    }



     
    void updateEntityAttributes() {
        IGolemProperties props = getProperties();
        setBaseAttribute(Attributes.MAX_HEALTH, GolemStats.maxHealth(props));
        setBaseAttribute(Attributes.FOLLOW_RANGE, GolemStats.followRange(props));
        setBaseAttribute(Attributes.ATTACK_DAMAGE, GolemStats.attackDamage(props));
        setBaseAttribute(Attributes.STEP_HEIGHT, GolemStats.stepHeight(props));
        if (hasHome()) {
            setHomeTo(getHomePosition(), GolemStats.homeRadius(props));
        }
        refreshNavigation(props);
        rebuildAI();
        if (getHealth() > getMaxHealth()) {
            setHealth(getMaxHealth());
        }
    }

    private void setBaseAttribute(net.minecraft.core.Holder<Attribute> attribute, double value) {
        AttributeInstance instance = getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    private void refreshNavigation(IGolemProperties props) {
        if (!GolemNavigator.matches(this.navigation, props)) {
            this.navigation = GolemNavigator.create(props, this, level());
        }
        if (props.hasTrait(EnumGolemTrait.FLYER)) {
            if (!(this.moveControl instanceof FlightMoveHelper)) {
                this.moveControl = new FlightMoveHelper(this);
            }
        } else if (this.moveControl instanceof FlightMoveHelper) {
            this.moveControl = new MoveControl(this);
        }
    }

    private void rebuildAI() {
        GolemGoals.rebuild(this, this.goalSelector, this.targetSelector);
    }

    public float getGolemMoveSpeed() {
        return GolemStats.moveSpeed(getProperties());
    }

    @Override
    public int getArmorValue() {
        return GolemStats.armor(getProperties());
    }



    @Override
    public void tick() {
        super.tick();
        IGolemProperties props = getProperties();
        setNoGravity(props.hasTrait(EnumGolemTrait.FLYER));
        if (level().isClientSide()) {
            if (tickCount < 20 || tickCount % 20 == 0) {
                redrawParts = true;
            }
        } else {
            serverTick(props);
        }
        tickPartFunctions(props);
    }

    private void serverTick(IGolemProperties props) {
        if (firstRun) {
            firstRun = false;
            if (hasHome() && !blockPosition().equals(getHomePosition())) {
                GolemHoming.teleportToRestriction(this);
            }
        }
        if (task != null && task.isSuspended()) {
            task = null;
        }
        validateTarget(props);
        int healInterval = props.hasTrait(EnumGolemTrait.REPAIR) ? 40 : 100;
        if (tickCount % healInterval == 0 && getHealth() < getMaxHealth()) {
            heal(1.0f);
        }
        if (props.hasTrait(EnumGolemTrait.CLIMBER)) {
            setBesideClimbableBlock(horizontalCollision);
        } else if (isBesideClimbableBlock()) {
            setBesideClimbableBlock(false);
        }
    }

    private void validateTarget(IGolemProperties props) {
        LivingEntity target = getTarget();
        if (target == null) {
            return;
        }
        if (target.isDeadOrDying()) {
            setTarget(null);
        } else if (target instanceof Player
                && level() instanceof ServerLevel serverLevel
                && !serverLevel.isPvpAllowed()) {
            setTarget(null);
        } else if (props.hasTrait(EnumGolemTrait.RANGED) && distanceToSqr(target) > 1024.0) {
            setTarget(null);
        }
    }

    private void tickPartFunctions(IGolemProperties props) {
        if (props.getHead() != null && props.getHead().function != null) {
            props.getHead().function.onUpdateTick(this);
        }
        if (props.getArms() != null && props.getArms().function != null) {
            props.getArms().function.onUpdateTick(this);
        }
        if (props.getLegs() != null && props.getLegs().function != null) {
            props.getLegs().function.onUpdateTick(this);
        }
        if (props.getAddon() != null && props.getAddon().function != null) {
            props.getAddon().function.onUpdateTick(this);
        }
    }

    @Override
    public boolean onClimbable() {
        return isBesideClimbableBlock();
    }

    @Override
    protected void playStepSound(@NotNull BlockPos pos, net.minecraft.world.level.block.state.@NotNull BlockState state) {
        IGolemProperties props = getProperties();
        if (props.hasTrait(EnumGolemTrait.HEAVY) && !props.hasTrait(EnumGolemTrait.FLYER)) {
            super.playStepSound(pos, state);
        }
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, @NotNull DamageSource source) {
        IGolemProperties props = getProperties();
        if (props.hasTrait(EnumGolemTrait.FLYER) || props.hasTrait(EnumGolemTrait.CLIMBER)) {
            return false;
        }
        return super.causeFallDamage(distance, multiplier, source);
    }



    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        IGolemProperties props = getProperties();
        if (source.is(DamageTypeTags.IS_FIRE) && props.hasTrait(EnumGolemTrait.FIREPROOF)) {
            return false;
        }
        if (source.is(DamageTypeTags.IS_EXPLOSION) && props.hasTrait(EnumGolemTrait.BLASTPROOF)) {
            amount = Math.min(getMaxHealth() / 2.0f, amount * 0.3f);
        }
        if (source.is(DamageTypes.CACTUS)) {
            return false;
        }
        if (hasHome() && (source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.FELL_OUT_OF_WORLD))) {
            GolemHoming.teleportToRestriction(this);
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean doHurtTarget(@NotNull ServerLevel level, @NotNull Entity target) {
        return GolemCombat.meleeAttack(this, target);
    }

    @Override
    public void performRangedAttack(@NotNull LivingEntity target, float distanceFactor) {
        var arms = getProperties().getArms();
        if (arms != null && arms.function != null) {
            arms.function.onRangedAttack(this, target, distanceFactor);
        }
    }

    @Override
    public void setTarget(LivingEntity target) {
        super.setTarget(target);
        setInCombat(getTarget() != null);
    }

    @Override
    public void swingArm() {
        swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
    }



    public int getRankXp() {
        return rankXp;
    }

    public void setRankXp(int xp) {
        this.rankXp = xp;
    }

    @Override
    public void addRankXp(int xp) {
        if (level().isClientSide() || xp <= 0) {
            return;
        }
        IGolemProperties props = getProperties();
        if (!props.hasTrait(EnumGolemTrait.SMART)) {
            return;
        }
        GolemRank.Result result = GolemRank.apply(props, rankXp, xp);
        rankXp = result.remainingXp();
        if (!result.leveled()) {
            return;
        }
        setProperties(props);
        updateEntityAttributes();
        GolemEmotes.broadcast(this, GolemEmotes.LEVEL_UP);
    }



    @Override
    public ItemStack holdItem(ItemStack stack) {
        return GolemCarrying.hold(this, stack);
    }

    @Override
    public ItemStack dropItem(@Nullable ItemStack stack) {
        return GolemCarrying.drop(this, stack);
    }

    @Override
    public int canCarryAmount(ItemStack stack) {
        return GolemCarrying.capacity(this, stack);
    }

    @Override
    public boolean canCarry(ItemStack stack, boolean partial) {
        return GolemCarrying.canCarry(this, stack, partial);
    }

    @Override
    public boolean isCarrying(ItemStack stack) {
        return GolemCarrying.isCarrying(this, stack);
    }

    @Override
    public NonNullList<ItemStack> getCarrying() {
        return GolemCarrying.carried(this);
    }



    public Task getTask() {
        if (task == null && taskID != Integer.MAX_VALUE) {
            task = TaskHandler.getTask(level().dimension(), taskID);
            taskID = Integer.MAX_VALUE;
        }
        return task;
    }

    public void setTask(Task task) {
        this.task = task;
    }



    @Override
    protected @NotNull InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = GolemInteractions.interact(this, player, hand);
        return result == InteractionResult.PASS ? super.mobInteract(player, hand) : result;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id >= GolemEmotes.FOLLOW && id <= GolemEmotes.LEVEL_UP && level().isClientSide()) {
            arcaneresearch.client.fx.GolemEmoteParticles.spawn(this, id);
        } else {
            super.handleEntityEvent(id);
        }
    }



    @Override
    public void die(DamageSource source) {
        if (task != null) {
            task.setReserved(false);
        }
        super.die(source);
        if (!level().isClientSide()) {
            GolemCarrying.dropAll(this);
        }
    }

    @Override
    protected void dropCustomDeathLoot(@NotNull ServerLevel level, @NotNull DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        float bonus = getLootingLevel(level, source) * 0.15f;
        for (ItemStack stack : getProperties().generateComponents()) {
            if (random.nextFloat() >= 0.3f + bonus) {
                continue;
            }
            ItemStack drop = stack.copy();
            if (drop.getCount() > 1) {
                drop.shrink(random.nextInt(drop.getCount()));
            }
            spawnAtLocation(level, drop, 0.25f);
        }
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putLong("props", getProperties().toLong());
        if (hasHome()) {
            output.putLong("homepos", getHomePosition().asLong());
        }
        output.putByte("gflags", getFlags());
        output.putInt("rankXP", rankXp);
        output.putByte("color", getGolemColor());
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
        super.readAdditionalSaveData(input);
        input.getLong("props").ifPresent(value -> {
            IGolemProperties properties = GolemProperties.fromLong(value);
            if (properties != null) {
                setProperties(properties);
            }
        });
        input.getLong("homepos").ifPresent(value ->
                setHomeTo(BlockPos.of(value), GolemStats.homeRadius(getProperties())));
        setFlags(input.getByteOr("gflags", (byte) 0));
        rankXp = input.getIntOr("rankXP", 0);
        setGolemColor(input.getByteOr("color", (byte) 0));
        updateEntityAttributes();
    }

    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            net.minecraft.world.DifficultyInstance difficulty,
            @NotNull EntitySpawnReason reason,
            @Nullable SpawnGroupData data) {
        if (!hasHome()) {
            setHomeTo(blockPosition(), GolemStats.homeRadius(getProperties()));
        }
        updateEntityAttributes();
        return super.finalizeSpawn(level, difficulty, reason, data);
    }



    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return super.getDefaultDimensions(pose).withEyeHeight(0.7f);
    }

    @Override
    public LivingEntity getGolemEntity() {
        return this;
    }

    @Override
    public Level getGolemWorld() {
        return level();
    }

    public @NotNull AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(0.6, 1.2, 0.6);
    }
}
