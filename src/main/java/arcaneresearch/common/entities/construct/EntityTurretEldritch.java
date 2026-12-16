package arcaneresearch.common.entities.construct;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.damagesource.DamageSource;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.entities.IEldritchMob;
import arcaneresearch.common.items.wands.WandItems;
import arcaneresearch.init.ModItems;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EntityTurretEldritch extends EntityTurretFocus implements IEldritchMob {

    public EntityTurretEldritch(EntityType<? extends EntityTurretEldritch> type, Level level) {
        super(type, level);
        this.maxVis = 50;
        this.xpReward = 10;
    }

    public EntityTurretEldritch(EntityType<? extends EntityTurretEldritch> type, Level level,
                                BlockPos pos, Direction facing) {
        super(type, level, pos, facing);
        this.maxVis = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return EntityOwnedConstruct.createAttributes()
                .add(Attributes.MAX_HEALTH, 55.0)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.ARMOR, 8.0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.targetSelector.removeAllGoals(g -> true);
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestValidTargetGoal(this, LivingEntity.class, 5, true, false));
    }

    @Override
    public boolean canAttackType(LivingEntity entity) {
        if (entity instanceof IEldritchMob) {
            return false;
        }
        return !entity.getType().builtInRegistryHolder().is(EntityTypeTags.UNDEAD);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target instanceof IEldritchMob) {
            target = null;
        }
        super.setTarget(target);
    }

    @Override
    protected boolean considersEntityAsAlly(@NotNull net.minecraft.world.entity.Entity other) {
        return other instanceof IEldritchMob || super.considersEntityAsAlly(other);
    }

    @Override
    public boolean isInvulnerableTo(net.minecraft.server.level.ServerLevel level, @NotNull DamageSource source) {
        if (source.getEntity() instanceof IEldritchMob) {
            return true;
        }
        return super.isInvulnerableTo(level, source);
    }

    @Override
    protected void doUpdateStuff() {
        if (getTarget() instanceof IEldritchMob) {
            setTarget(null);
        }
    }

    @Override
    public void tick() {
        if (!level().isClientSide() && getMainHandItem().isEmpty()) {
            initializeFocus();
        }
        super.tick();
    }

    private void initializeFocus() {
        setValidSpawn();
        if (this.vis.visSize() == 0) {
            for (Aspect aspect : Aspect.getPrimalAspects()) {
                this.vis.add(aspect, 10 + this.random.nextInt(10));
            }
        }
        if (getMainHandItem().isEmpty()) {
            Item focus = switch (this.random.nextInt(10)) {
                case 4, 5 -> WandItems.WAND_FOCUS_SHOCK.get();
                case 6, 7 -> WandItems.WAND_FOCUS_FROST.get();
                case 8, 9 -> WandItems.WAND_FOCUS_FIRE.get();
                default -> WandItems.WAND_FOCUS_SHARD.get();
            };
            setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(focus));
        }
        updateFocus();
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, @NotNull DifficultyInstance difficulty,
                                       @NotNull EntitySpawnReason reason, @Nullable SpawnGroupData spawnData) {
        initializeFocus();
        return super.finalizeSpawn(level, difficulty, reason, spawnData);
    }

    @Override
    protected @NotNull InteractionResult mobInteract(Player player, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    @Override
    protected void dropFocus() {
    }

    @Override
    protected void dropEquipment(net.minecraft.server.level.ServerLevel level) {
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(ModItems.CREATIVE_PLACER.get());
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel level, @NotNull DamageSource source, boolean recentlyHit) {
        float bonus = getLootingLevel(level, source) * 0.15f;
        if (random.nextFloat() < 0.3f + bonus) spawnAtLocation(level, new ItemStack(ModItems.BRAIN_CURIOUS.get()), 0.5f);
        if (random.nextFloat() < 0.3f + bonus) spawnAtLocation(level, new ItemStack(ModItems.THAUMIUM_INGOT.get()), 0.5f);
        if (random.nextFloat() < 0.3f + bonus) spawnAtLocation(level, new ItemStack(ModItems.THAUMIUM_INGOT.get()), 0.5f);
        if (random.nextFloat() < 0.15f + bonus / 2.0f) {
            ItemStack held = getMainHandItem();
            if (!held.isEmpty()) {
                spawnAtLocation(level, held, 0.5f);
            }
        }
    }
}
