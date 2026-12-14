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
import net.minecraft.world.entity.MobSpawnType;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Thaumcraft-style golem. This class only coordinates; the actual work lives in small helpers:
 * <ul>
 *   <li>{@link GolemData} - synced properties, color, flags and climbing state</li>
 *   <li>{@link GolemStats} - balance numbers</li>
 *   <li>{@link GolemNavigator} - movement traits to navigator</li>
 *   <li>{@link GolemGoals} - AI goal setup</li>
 *   <li>{@link GolemCarrying} - item storage</li>
 *   <li>{@link GolemRank} - smart-golem XP</li>
 *   <li>{@link GolemCombat} - melee attack</li>
 *   <li>{@link GolemHoming} - returning to the home restriction</li>
 *   <li>{@link GolemEmotes} - emote ids and broadcasting</li>
 *   <li>{@link GolemInteractions} - player interactions</li>
 * </ul>
 */
public class EntityArcaneresearchGolem extends EntityOwnedConstruct implements IGolemAPI, RangedAttackMob {

    public static final int XP_MULTIPLIER = GolemRank.XP_MULTIPLIER;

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
    protected void defineSynchedData() {
        super.defineSynchedData();
        GolemData.define(this.entityData);
    }

    @Override
    protected void registerGoals() {
        rebuildAI();
    }

    // ------------------------------------------------------------------ properties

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
        if (!level().isClientSide && wasFollowing != following) {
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

    // ------------------------------------------------------------------ attributes

    /** Recalculates attributes, navigator and goals from the current part loadout. */
    void updateEntityAttributes() {
        IGolemProperties props = getProperties();
        setBaseAttribute(Attributes.MAX_HEALTH, GolemStats.maxHealth(props));
        setBaseAttribute(Attributes.FOLLOW_RANGE, GolemStats.followRange(props));
        setBaseAttribute(Attributes.ATTACK_DAMAGE, GolemStats.attackDamage(props));
        setMaxUpStep(GolemStats.stepHeight(props));
        if (hasRestriction()) {
            restrictTo(getRestrictCenter(), GolemStats.homeRadius(props));
        }
        refreshNavigation(props);
        rebuildAI();
        if (getHealth() > getMaxHealth()) {
            setHealth(getMaxHealth());
        }
    }

    private void setBaseAttribute(Attribute attribute, double value) {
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

    // ------------------------------------------------------------------ ticking

    @Override
    public void tick() {
        super.tick();
        IGolemProperties props = getProperties();
        setNoGravity(props.hasTrait(EnumGolemTrait.FLYER));
        if (level().isClientSide) {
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
            if (hasRestriction() && !blockPosition().equals(getRestrictCenter())) {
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
                && level().getServer() != null
                && !Objects.requireNonNull(level().getServer()).isPvpAllowed()) {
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
    public boolean causeFallDamage(float distance, float multiplier, @NotNull DamageSource source) {
        IGolemProperties props = getProperties();
        if (props.hasTrait(EnumGolemTrait.FLYER) || props.hasTrait(EnumGolemTrait.CLIMBER)) {
            return false;
        }
        return super.causeFallDamage(distance, multiplier, source);
    }

    // ------------------------------------------------------------------ damage

    @Override
    public boolean hurt(DamageSource source, float amount) {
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
        if (hasRestriction() && (source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.FELL_OUT_OF_WORLD))) {
            GolemHoming.teleportToRestriction(this);
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean doHurtTarget(@NotNull Entity target) {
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
        if (!swinging || swingTime >= 3 || swingTime < 0) {
            swingTime = -1;
            swinging = true;
            if (level() instanceof ServerLevel serverLevel) {
                serverLevel.getChunkSource().broadcastAndSend(this,
                        new ClientboundAnimatePacket(this, 0));
            }
        }
    }

    // ------------------------------------------------------------------ rank

    public int getRankXp() {
        return rankXp;
    }

    public void setRankXp(int xp) {
        this.rankXp = xp;
    }

    @Override
    public void addRankXp(int xp) {
        if (level().isClientSide || xp <= 0) {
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

    // ------------------------------------------------------------------ carrying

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

    // ------------------------------------------------------------------ tasks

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

    // ------------------------------------------------------------------ interaction

    @Override
    protected @NotNull InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = GolemInteractions.interact(this, player, hand);
        return result == InteractionResult.PASS ? super.mobInteract(player, hand) : result;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id >= GolemEmotes.FOLLOW && id <= GolemEmotes.LEVEL_UP && level().isClientSide) {
            arcaneresearch.client.fx.GolemEmoteParticles.spawn(this, id);
        } else {
            super.handleEntityEvent(id);
        }
    }

    // ------------------------------------------------------------------ lifecycle

    @Override
    public void die(DamageSource source) {
        if (task != null) {
            task.setReserved(false);
        }
        super.die(source);
        if (!level().isClientSide) {
            GolemCarrying.dropAll(this);
        }
    }

    @Override
    protected void dropCustomDeathLoot(@NotNull DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        float bonus = looting * 0.15f;
        for (ItemStack stack : getProperties().generateComponents()) {
            if (random.nextFloat() >= 0.3f + bonus) {
                continue;
            }
            ItemStack drop = stack.copy();
            if (drop.getCount() > 1) {
                drop.shrink(random.nextInt(drop.getCount()));
            }
            spawnAtLocation(drop, 0.25f);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putLong("props", getProperties().toLong());
        if (hasRestriction()) {
            tag.putLong("homepos", getRestrictCenter().asLong());
        }
        tag.putByte("gflags", getFlags());
        tag.putInt("rankXP", rankXp);
        tag.putByte("color", getGolemColor());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("props")) {
            IGolemProperties properties = GolemProperties.fromLong(tag.getLong("props"));
            if (properties != null) {
                setProperties(properties);
            }
        }
        if (tag.contains("homepos")) {
            restrictTo(BlockPos.of(tag.getLong("homepos")), GolemStats.homeRadius(getProperties()));
        }
        if (tag.contains("gflags")) {
            setFlags(tag.getByte("gflags"));
        }
        rankXp = tag.getInt("rankXP");
        if (tag.contains("color")) {
            setGolemColor(tag.getByte("color"));
        }
        updateEntityAttributes();
    }

    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            net.minecraft.world.DifficultyInstance difficulty,
            @NotNull MobSpawnType reason,
            @Nullable SpawnGroupData data,
            @Nullable CompoundTag tag) {
        if (!hasRestriction()) {
            restrictTo(blockPosition(), GolemStats.homeRadius(getProperties()));
        }
        updateEntityAttributes();
        return super.finalizeSpawn(level, difficulty, reason, data, tag);
    }

    // ------------------------------------------------------------------ misc overrides

    @Override
    public LivingEntity getGolemEntity() {
        return this;
    }

    @Override
    public Level getGolemWorld() {
        return level();
    }

    @Override
    protected float getStandingEyeHeight(@NotNull Pose pose, EntityDimensions dimensions) {
        return 0.7f;
    }

    @Override
    public @NotNull AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(0.6, 1.2, 0.6);
    }
}
