package arcaneresearch.common.entities.projectile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
public class EntityEmber extends ThrowableItemProjectile {
    public int duration = 20;
    public int firey = 0;
    public float damage = 1.0F;
    public EntityEmber(EntityType<? extends ThrowableItemProjectile> type, Level level) {
        super(type, level);
    }
    public EntityEmber(EntityType<? extends EntityEmber> type, Level level, LivingEntity owner, float scatter) {
        super(type, owner, level, new ItemStack(Items.FIRE_CHARGE));
        this.shootFromRotation(owner, owner.getXRot(), owner.getYRot(), 0.0F, this.getGravityVelocity(), scatter);
    }
    protected float getGravityVelocity() {
        return 1.0F;
    }
    @Override
    protected Item getDefaultItem() {
        return Items.FIRE_CHARGE;
    }
    @Override
    protected boolean canHitEntity(net.minecraft.world.entity.Entity entity) {
        return !ProjectileRules.isFriendly(getOwner(), entity) && super.canHitEntity(entity);
    }
    @Override
    public void tick() {
        if (this.level().isClientSide()) {
            arcaneresearch.client.fx.WandFX.flameMote(this.level(),
                    this.getX() + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F,
                    this.getY() + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F,
                    this.getZ() + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F,
                    -this.getDeltaMovement().x * 0.1D,
                    -this.getDeltaMovement().y * 0.1D,
                    -this.getDeltaMovement().z * 0.1D, 1.2F);
        }
        if (this.tickCount > this.duration) {
            this.discard();
            return;
        }
        double damp = this.duration <= 20 ? 0.95D : 0.975D;
        this.setDeltaMovement(this.getDeltaMovement().scale(damp));
        if (this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.66D));
        }
        super.tick();
    }
    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (this.level().isClientSide()) {
            for (int a = 0; a < 4; a++) {
                arcaneresearch.client.fx.WandFX.flameMote(this.level(),
                        this.getX() + (this.random.nextFloat() - this.random.nextFloat()) * 0.3F,
                        this.getY() + (this.random.nextFloat() - this.random.nextFloat()) * 0.3F,
                        this.getZ() + (this.random.nextFloat() - this.random.nextFloat()) * 0.3F,
                        (this.random.nextFloat() - this.random.nextFloat()) * 0.1D,
                        (this.random.nextFloat() - this.random.nextFloat()) * 0.1D,
                        (this.random.nextFloat() - this.random.nextFloat()) * 0.1D, 1.5F);
            }
        }
        if (this.level() instanceof ServerLevel serverLevel) {
            if (hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity living) {
                if (!living.isDeadOrDying()
                        && living.hurtServer(serverLevel, this.damageSources().indirectMagic(this, this.getOwner() instanceof LivingEntity o ? o : this), this.damage)) {
                    living.igniteForSeconds(3 + this.firey);
                }
            } else if (hit instanceof BlockHitResult blockHit) {
                if (this.random.nextFloat() < 0.025F * this.firey) {
                    boolean grief = true;
                    if (this.getOwner() instanceof LivingEntity) {
                        grief = serverLevel.getGameRules().get(GameRules.MOB_GRIEFING);
                    }
                    if (grief) {
                        BlockPos at = blockHit.getBlockPos().relative(blockHit.getDirection());
                        if (serverLevel.isEmptyBlock(at)) {
                            serverLevel.setBlockAndUpdate(at, Blocks.FIRE.defaultBlockState());
                        }
                    }
                }
            }
        }
        this.discard();
    }
    @Override
    public boolean canBeCollidedWith(net.minecraft.world.entity.@org.jetbrains.annotations.Nullable Entity other) {
        return false;
    }
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }
    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("damage", this.damage);
        tag.putInt("firey", this.firey);
        tag.putInt("duration", this.duration);
    }
    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        this.damage = tag.getFloatOr("damage", 0F);
        this.firey = tag.getIntOr("firey", 0);
        this.duration = tag.getIntOr("duration", 0);
    }
}
