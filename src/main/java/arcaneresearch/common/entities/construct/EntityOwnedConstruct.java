package arcaneresearch.common.entities.construct;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.scores.PlayerTeam;
import arcaneresearch.init.ModSounds;
import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;
public abstract class EntityOwnedConstruct extends PathfinderMob implements OwnableEntity {
    private static final EntityDataAccessor<Byte> DATA_FLAGS =
            SynchedEntityData.defineId(EntityOwnedConstruct.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> DATA_OWNER_UUID =
            SynchedEntityData.defineId(EntityOwnedConstruct.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
    private static final byte FLAG_OWNED = 0x04;
    private boolean validSpawn = false;
    protected EntityOwnedConstruct(EntityType<? extends EntityOwnedConstruct> type, Level level) {
        super(type, level);
    }
    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FLAGS, (byte) 0);
        builder.define(DATA_OWNER_UUID, Optional.empty());
    }
    public boolean isOwned() {
        return (this.entityData.get(DATA_FLAGS) & FLAG_OWNED) != 0;
    }
    public void setOwned(boolean owned) {
        byte flags = this.entityData.get(DATA_FLAGS);
        if (owned) {
            this.entityData.set(DATA_FLAGS, (byte) (flags | FLAG_OWNED));
        } else {
            this.entityData.set(DATA_FLAGS, (byte) (flags & ~FLAG_OWNED));
        }
    }
    @Nullable
    public UUID getOwnerUUID() {
        EntityReference<LivingEntity> reference = getOwnerReference();
        return reference == null ? null : reference.getUUID();
    }
    public void setOwnerUUID(@Nullable UUID uuid) {
        this.entityData.set(DATA_OWNER_UUID, uuid == null ? Optional.empty() : Optional.of(EntityReference.of(uuid)));
    }
    @Nullable
    @Override
    public EntityReference<LivingEntity> getOwnerReference() {
        return this.entityData.get(DATA_OWNER_UUID).orElse(null);
    }
    @Nullable
    @Override
    public LivingEntity getOwner() {
        return EntityReference.getLivingEntity(getOwnerReference(), level());
    }
    public boolean isOwner(LivingEntity entity) {
        return entity == getOwner();
    }




    protected static int getLootingLevel(ServerLevel level, DamageSource source) {
        if (source.getEntity() instanceof LivingEntity killer) {
            return net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantmentLevel(
                    level.registryAccess()
                            .lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                            .get(net.minecraft.world.item.enchantment.Enchantments.LOOTING)
                            .orElseThrow(),
                    killer);
        }
        return 0;
    }
    @Nullable
    @Override
    public PlayerTeam getTeam() {
        if (isOwned()) {
            LivingEntity owner = getOwner();
            if (owner != null) {
                return owner.getTeam();
            }
        }
        return super.getTeam();
    }
    @Override
    protected boolean considersEntityAsAlly(Entity other) {
        if (isOwned()) {
            LivingEntity owner = getOwner();
            if (other == owner) {
                return true;
            }
            if (owner != null) {
                return owner.isAlliedTo(other);
            }
        }
        return super.considersEntityAsAlly(other);
    }
    public void setValidSpawn() {
        this.validSpawn = true;
    }
    public boolean hasValidSpawn() {
        return this.validSpawn;
    }
    @Override
    public void tick() {
        super.tick();
        if (getTarget() != null && isAlliedTo(getTarget())) {
            setTarget(null);
        }
        if (!level().isClientSide() && !validSpawn && requiresValidSpawn()) {
            discard();
        }
    }
    protected boolean requiresValidSpawn() {
        return true;
    }
    @Override
    protected int decreaseAirSupply(int air) {
        return air;
    }
    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }
    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.CLACK.get();
    }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CLACK.get();
    }
    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.TOOL.get();
    }
    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (isRemoved()) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (!level().isClientSide() && !isOwner(player)) {
            player.sendOverlayMessage(Component.translatable("arcaneresearch.notowned"));
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }
    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide() && level() instanceof ServerLevel serverLevel
                && serverLevel.getGameRules().get(GameRules.SHOW_DEATH_MESSAGES)
                && hasCustomName() && getOwner() instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(getCombatTracker().getDeathMessage());
        }
        super.die(source);
    }
    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("ValidSpawn", validSpawn);
        EntityReference.store(getOwnerReference(), tag, "Owner");
    }
    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        validSpawn = tag.getBooleanOr("ValidSpawn", false) || tag.getBooleanOr("v", false);
        EntityReference<LivingEntity> owner = EntityReference.readWithOldOwnerConversion(tag, "Owner", level());
        if (owner != null) {
            setOwnerUUID(owner.getUUID());
            setOwned(true);
        } else {
            String uuidStr = tag.getStringOr("OwnerUUID", "");
            if (!uuidStr.isEmpty()) {
                try {
                    setOwnerUUID(UUID.fromString(uuidStr));
                    setOwned(true);
                } catch (Throwable e) {
                    setOwned(false);
                }
            }
        }
    }
}
