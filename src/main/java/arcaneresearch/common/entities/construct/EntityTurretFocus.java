package arcaneresearch.common.entities.construct;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Team;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.server.ServerLifecycleHooks;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.wands.FocusItem;
import arcaneresearch.api.wands.IFocusHost;
import arcaneresearch.common.menu.TurretFocusMenu;
import arcaneresearch.common.world.aura.AuraHandler;
import arcaneresearch.init.ModItems;
import arcaneresearch.init.ModSounds;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

public class EntityTurretFocus extends EntityOwnedConstruct {
    private static final EntityDataAccessor<Direction> DATA_FACING =
            SynchedEntityData.defineId(EntityTurretFocus.class, EntityDataSerializers.DIRECTION);
    private static final EntityDataAccessor<Byte> DATA_TARGETS =
            SynchedEntityData.defineId(EntityTurretFocus.class, EntityDataSerializers.BYTE);

    protected AspectList vis = new AspectList();
    protected int maxVis = 100;
    protected int attackTimer = 10;
    protected boolean attackedLastTick = false;
    protected int attackCount = 0;

    public EntityTurretFocus(EntityType<? extends EntityTurretFocus> type, Level level) {
        super(type, level);
        this.setMaxUpStep(0.0f);
        this.xpReward = 6;
        setTargetMob(true);
    }

    public EntityTurretFocus(EntityType<? extends EntityTurretFocus> type, Level level,
                             BlockPos pos, Direction facing) {
        this(type, level);
        this.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        setFacing(facing);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return EntityOwnedConstruct.createAttributes()
                .add(Attributes.MAX_HEALTH, 50.0)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.ARMOR, 4.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new WatchTargetGoal(this));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestValidTargetGoal(this, LivingEntity.class, 5, true, false));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_FACING, Direction.UP);
        this.entityData.define(DATA_TARGETS, (byte) 0);
    }

    @Override
    protected float getStandingEyeHeight(net.minecraft.world.entity.@NotNull Pose pose,
                                        net.minecraft.world.entity.@NotNull EntityDimensions dimensions) {
        return dimensions.height * 0.5f;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected boolean requiresValidSpawn() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public double getMyRidingOffset() {
        return 1.0;
    }

    @Override
    public void move(@NotNull MoverType type, @NotNull Vec3 motion) {
    }

    @Override
    public void travel(@NotNull Vec3 travelVector) {
    }

    @Override
    public int getMaxHeadXRot() {
        return 20;
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        setYRot(getYRot() + (float) (getRandom().nextGaussian() * 45.0));
        setXRot(getXRot() + (float) (getRandom().nextGaussian() * 20.0));
        return super.hurt(source, amount);
    }

    public Direction getFacing() {
        return this.entityData.get(DATA_FACING);
    }

    public void setFacing(Direction facing) {
        this.entityData.set(DATA_FACING, facing);
    }

    private boolean getBit(int bit) {
        return (this.entityData.get(DATA_TARGETS) & (1 << bit)) != 0;
    }

    private void setBit(int bit, boolean value) {
        byte flags = this.entityData.get(DATA_TARGETS);
        if (value) {
            flags = (byte) (flags | (1 << bit));
        } else {
            flags = (byte) (flags & ~(1 << bit));
        }
        this.entityData.set(DATA_TARGETS, flags);
        setTarget(null);
    }

    public boolean getTargetAnimal() {
        return getBit(0);
    }

    public void setTargetAnimal(boolean value) {
        setBit(0, value);
    }

    public boolean getTargetMob() {
        return getBit(1);
    }

    public void setTargetMob(boolean value) {
        setBit(1, value);
    }

    public boolean getTargetPlayer() {
        return getBit(2);
    }

    public void setTargetPlayer(boolean value) {
        setBit(2, value);
    }

    public boolean getTargetFriendly() {
        return getBit(3);
    }

    public void setTargetFriendly(boolean value) {
        setBit(3, value);
    }

    public boolean canAttackType(LivingEntity entity) {
        if (entity instanceof Animal && !(entity instanceof Enemy) && getTargetAnimal()) {
            return true;
        }
        if (entity instanceof Enemy && getTargetMob()) {
            return true;
        }
        if (entity instanceof Player) {
            if (!getTargetPlayer()) {
                return false;
            }
            if (!level().isClientSide) {
                MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
                if (server != null && !server.isPvpAllowed() && !getTargetFriendly()) {
                    setTargetPlayer(false);
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    public FocusItem getFocus() {
        return getMainHandItem().getItem() instanceof FocusItem focus ? focus : null;
    }

    public void updateFocus() {
        AttributeInstance followRange = getAttribute(Attributes.FOLLOW_RANGE);
        if (followRange == null) {
            return;
        }
        FocusItem focus = getFocus();
        if (focus != null) {
            followRange.setBaseValue(focus.getTurretRange(getMainHandItem()));
        } else {
            followRange.setBaseValue(32.0);
        }
    }

    @Override
    public void tick() {
        super.tick();
        doUpdateStuff();
        if (!level().isClientSide) {
            setYRot(getYHeadRot());
            if (tickCount % 4 == 0) {
                rechargeVis();
            }
            if (getHealth() < getMaxHealth() && tickCount % 40 == 0) {
                heal(1.0f);
            }
            if (attackTimer > 0) {
                attackTimer--;
            }
            boolean wasAttacking = this.attackedLastTick;
            this.attackedLastTick = false;
            if (getTarget() != null && attackTimer <= 0) {
                attackEntityWithFocus();
            }
            if (wasAttacking && !this.attackedLastTick) {
                this.attackCount = 0;
            }
        }
    }

    protected void doUpdateStuff() {
        LivingEntity target = getTarget();
        if (target != null && target instanceof EntityTurretFocus && !getTargetFriendly()) {
            setTarget(null);
        }
        if (!level().isClientSide && target != null && target instanceof Player
                && target != getOwner()) {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server != null && !server.isPvpAllowed()) {
                setTarget(null);
            }
        }
    }

    protected void rechargeVis() {
        Aspect low = null;
        int amount = Integer.MAX_VALUE;
        for (Aspect aspect : Aspect.getPrimalAspects()) {
            int current = this.vis.getAmount(aspect);
            if (current < this.maxVis && current < amount) {
                low = aspect;
                amount = current;
            }
        }
        if (low != null) {
            float drained = AuraHandler.drainVis(level(), blockPosition(), 1.0f, false);
            if (drained > 0.0f) {
                this.vis.add(low, Math.round(drained));
            }
        }
    }

    protected boolean consumeVis(AspectList aspects, boolean doit) {
        if (aspects == null || aspects.size() == 0) {
            return false;
        }
        for (Aspect aspect : aspects.getAspects()) {
            if (this.vis.getAmount(aspect) < aspects.getAmount(aspect)) {
                return false;
            }
        }
        if (doit) {
            for (Aspect aspect : aspects.getAspects()) {
                this.vis.remove(aspect, aspects.getAmount(aspect));
            }
        }
        return true;
    }

    protected void attackEntityWithFocus() {
        ItemStack focusStack = getMainHandItem();
        if (!(focusStack.getItem() instanceof FocusItem focus)) {
            return;
        }
        LivingEntity target = getTarget();
        if (target == null) {
            return;
        }
        double distance = distanceTo(target);
        float range = focus.getTurretRange(focusStack);
        if (distance > range || !getSensing().hasLineOfSight(target)) {
            return;
        }
        AspectList cost = focus.getVisCost(focusStack);
        if (!consumeVis(cost, false)) {
            return;
        }
        float ratio = (float) (distance / range);
        setXRot(getXRot() - focus.getTurretCorrection(focusStack) * ratio);
        ItemStack wandStack = createWandStack();
        if (!wandStack.isEmpty()
                && focus.onFocusActivation(wandStack, level(), this, getMovingObjectPosition(), this.attackCount)) {
            if (focus.handlesOwnVisCost(focusStack)) {
                syncVisFromWand(wandStack);
            } else {
                consumeVis(cost, true);
            }
            this.attackTimer = focus.getActivationCooldown(focusStack);
            if (!focus.isVisCostPerTick(focusStack)) {
                this.attackTimer = (int) (this.attackTimer * 1.33);
            }
            setXRot(getXRot() + focus.getTurretCorrection(focusStack) * ratio);
            this.attackedLastTick = true;
            this.attackCount++;
            level().broadcastEntityEvent(this, (byte) 16);
        }
    }

    protected ItemStack createWandStack() {
        ItemStack stack = new ItemStack(ModItems.CASTER_BASIC.get());
        if (!(stack.getItem() instanceof IFocusHost host)) {
            return ItemStack.EMPTY;
        }
        host.setFocus(stack, getMainHandItem());
        CompoundTag tag = stack.getOrCreateTag();
        for (Aspect aspect : Aspect.getPrimalAspects()) {
            tag.putInt(aspect.getTag(), this.vis.getAmount(aspect) * 100);
        }
        return stack;
    }

    protected void syncVisFromWand(ItemStack wand) {
        CompoundTag tag = wand.getTag();
        if (tag == null) {
            return;
        }
        for (Aspect aspect : Aspect.getPrimalAspects()) {
            this.vis.merge(aspect, tag.getInt(aspect.getTag()) / 100);
        }
    }

    protected HitResult getMovingObjectPosition() {
        Vec3 start = getEyePosition();
        Vec3 end = start.add(getLookAngle().scale(5.0));
        return level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 16) {
            if (!level().isClientSide) {
                return;
            }
            ItemStack focusStack = getMainHandItem();
            if (focusStack.getItem() instanceof FocusItem focus) {
                ItemStack wandStack = createWandStack();
                if (!wandStack.isEmpty()) {
                    focus.onFocusActivation(wandStack, level(), this, getMovingObjectPosition(),
                            this.attackCount);
                }
            }
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    protected @NotNull InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!level().isClientSide && isOwner(player) && !isRemoved()) {
            if (player.isShiftKeyDown()) {
                playSound(ModSounds.ZAP.get(), 1.0f, 1.0f);
                dropFocus();
                spawnAtLocation(new ItemStack(ModItems.TURRET_PLACER_FOCUS.get()), 0.5f);
                discard();
                player.swing(hand);
                return InteractionResult.SUCCESS;
            }
            if (player instanceof ServerPlayer serverPlayer) {
                NetworkHooks.openScreen(serverPlayer, new MenuProvider() {
                    @Override
                    public @NotNull Component getDisplayName() {
                        return Component.translatable("item.arcaneresearch.turret_placer_focus");
                    }

                    @Override
                    public AbstractContainerMenu createMenu(int containerId, @NotNull Inventory playerInventory,
                                                            @NotNull Player p) {
                        return new TurretFocusMenu(containerId, playerInventory, EntityTurretFocus.this);
                    }
                }, buf -> buf.writeInt(getId()));
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(ModItems.TURRET_PLACER_FOCUS.get());
    }

    @Override
    public void die(@NotNull DamageSource source) {
        super.die(source);
        if (!level().isClientSide) {
            dropFocus();
        }
    }

    protected void dropFocus() {
        ItemStack held = getMainHandItem();
        if (!held.isEmpty()) {
            spawnAtLocation(held, 0.0f);
        }
    }

    @Override
    protected void dropCustomDeathLoot(@NotNull DamageSource source, int looting, boolean recentlyHit) {
        float bonus = looting * 0.15f;
        if (random.nextFloat() < 0.2f + bonus) spawnAtLocation(new ItemStack(ModItems.BRAIN_CLOCKWORK.get()), 0.5f);
        if (random.nextFloat() < 0.5f + bonus) spawnAtLocation(new ItemStack(ModItems.MECHANISM_SIMPLE.get()), 0.5f);
        if (random.nextFloat() < 0.5f + bonus) spawnAtLocation(new ItemStack(arcaneresearch.init.ModBlocks.GREATWOOD_PLANKS.get()), 0.5f);
        if (random.nextFloat() < 0.5f + bonus) spawnAtLocation(new ItemStack(arcaneresearch.init.ModBlocks.GREATWOOD_PLANKS.get()), 0.5f);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.vis.writeToNBT(tag);
        tag.putByte("face", (byte) getFacing().ordinal());
        tag.putByte("targets", this.entityData.get(DATA_TARGETS));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.vis.readFromNBT(tag);
        setFacing(Direction.values()[Math.floorMod(tag.getByte("face"), Direction.values().length)]);
        this.entityData.set(DATA_TARGETS, tag.getByte("targets"));
        updateFocus();
    }

    protected class WatchTargetGoal extends Goal {
        protected final net.minecraft.world.entity.Mob watcher;
        protected Entity target;
        private int lookTime;

        public WatchTargetGoal(net.minecraft.world.entity.Mob mob) {
            this.watcher = mob;
            this.setFlags(EnumSet.of(Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (watcher.getTarget() != null) {
                target = watcher.getTarget();
            }
            return target != null;
        }

        @Override
        public boolean canContinueToUse() {
            if (target == null || !target.isAlive()) {
                return false;
            }
            double range = getFollowDistance();
            return watcher.distanceToSqr(target) <= range * range && lookTime > 0;
        }

        @Override
        public void start() {
            lookTime = 40 + watcher.getRandom().nextInt(40);
        }

        @Override
        public void stop() {
            target = null;
        }

        @Override
        public void tick() {
            watcher.getLookControl().setLookAt(
                    target.getX(),
                    target.getY() + target.getEyeHeight(),
                    target.getZ(),
                    10.0f,
                    watcher.getMaxHeadXRot()
            );
            lookTime--;
        }

        protected double getFollowDistance() {
            AttributeInstance attr = watcher.getAttribute(Attributes.FOLLOW_RANGE);
            return attr == null ? 16.0 : attr.getValue();
        }
    }

    protected class NearestValidTargetGoal extends TargetGoal {
        protected final Class<? extends LivingEntity> targetClass;
        private final int randomInterval;
        protected LivingEntity target;
        private int targetUnseenTicks;

        public NearestValidTargetGoal(net.minecraft.world.entity.Mob mob, Class<? extends LivingEntity> targetClass,
                                      int interval, boolean mustSee, boolean mustReach) {
            super(mob, mustSee, mustReach);
            this.targetClass = targetClass;
            this.randomInterval = interval;
            this.setFlags(EnumSet.of(Goal.Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            if (randomInterval > 0 && mob.getRandom().nextInt(randomInterval) != 0) {
                return false;
            }
            double range = getFollowDistance();
            List<LivingEntity> targets = mob.level().getEntitiesOfClass(
                    LivingEntity.class,
                    mob.getBoundingBox().inflate(range, 4.0, range),
                    this::isGoodTarget
            );
            if (targets.isEmpty()) {
                return false;
            }
            targets.sort(Comparator.comparingDouble(mob::distanceToSqr));
            target = targets.get(0);
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity current = mob.getTarget();
            if (current == null || !current.isAlive()) {
                return false;
            }
            Team team = mob.getTeam();
            Team targetTeam = current.getTeam();
            if (team != null && targetTeam == team && !getTargetFriendly()) {
                return false;
            }
            if (team != null && targetTeam != team && getTargetFriendly()) {
                return false;
            }
            double range = getFollowDistance();
            if (mob.distanceToSqr(current) > range * range) {
                return false;
            }
            if (mustSee) {
                if (mob.getSensing().hasLineOfSight(current)) {
                    targetUnseenTicks = 0;
                } else if (++targetUnseenTicks > 60) {
                    return false;
                }
            }
            return true;
        }

        protected boolean isGoodTarget(LivingEntity entity) {
            if (entity == null || entity == mob || !entity.isAlive()) {
                return false;
            }
            if (entity instanceof Player player && player.isSpectator()) {
                return false;
            }
            if (!canAttackType(entity)) {
                return false;
            }
            Team team = mob.getTeam();
            Team targetTeam = entity.getTeam();
            if (team != null && targetTeam == team && !getTargetFriendly()) {
                return false;
            }
            if (team != null && targetTeam != team && getTargetFriendly()) {
                return false;
            }
            if (isOwned()) {
                UUID ownerUUID = getOwnerUUID();
                if (entity == getOwner() && !getTargetFriendly()) {
                    return false;
                }
                if (entity instanceof OwnableEntity owned) {
                    UUID theirOwner = owned.getOwnerUUID();
                    if (ownerUUID != null && ownerUUID.equals(theirOwner) && !getTargetFriendly()) {
                        return false;
                    }
                    if (ownerUUID != null && !ownerUUID.equals(theirOwner) && getTargetFriendly()) {
                        return false;
                    }
                } else if (!(entity instanceof Player) && getTargetFriendly()) {
                    return false;
                }
            }
            if (entity instanceof Player player) {
                double range = getFollowDistance();
                if (player.isCrouching()) {
                    range *= 0.8;
                }
                if (player.isInvisible()) {
                    float visibility = player.getArmorCoverPercentage();
                    if (visibility < 0.1f) {
                        visibility = 0.1f;
                    }
                    range *= 0.7f * visibility;
                }
                if (mob.distanceTo(player) > range) {
                    return false;
                }
                if (player.getAbilities().invulnerable && !getTargetFriendly()) {
                    return false;
                }
            }
            return !mustSee || mob.getSensing().hasLineOfSight(entity);
        }

        @Override
        public void start() {
            mob.setTarget(target);
            this.targetUnseenTicks = 0;
            super.start();
        }

        @Override
        public void stop() {
            target = null;
            super.stop();
        }
    }
}
