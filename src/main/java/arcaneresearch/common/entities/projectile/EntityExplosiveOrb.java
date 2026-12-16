package arcaneresearch.common.entities.projectile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
public class EntityExplosiveOrb extends ThrowableItemProjectile {
    public float strength = 1.0F;
    public boolean onFire = false;
    public EntityExplosiveOrb(EntityType<? extends ThrowableItemProjectile> type, Level level) {
        super(type, level);
    }
    public EntityExplosiveOrb(EntityType<? extends EntityExplosiveOrb> type, Level level, LivingEntity owner) {
        super(type, owner, level, new ItemStack(Items.FIRE_CHARGE));
    }
    @Override
    protected Item getDefaultItem() {
        return Items.FIRE_CHARGE;
    }
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            for (int a = 0; a < 2; a++) {
                arcaneresearch.client.fx.WandFX.flameMote(this.level(),
                        this.xOld + (this.random.nextFloat() - this.random.nextFloat()) * 0.3F,
                        this.yOld + (this.random.nextFloat() - this.random.nextFloat()) * 0.3F,
                        this.zOld + (this.random.nextFloat() - this.random.nextFloat()) * 0.3F,
                        0.0D, 0.0D, 0.0D, 2.0F);
            }
        }
        if (this.tickCount > 500) {
            this.discard();
        }
    }
    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (this.level().isClientSide()) {
            for (int a = 0; a < 8; a++) {
                arcaneresearch.client.fx.WandFX.flameMote(this.level(),
                        this.getX() + (this.random.nextFloat() - this.random.nextFloat()) * 0.5F,
                        this.getY() + (this.random.nextFloat() - this.random.nextFloat()) * 0.5F,
                        this.getZ() + (this.random.nextFloat() - this.random.nextFloat()) * 0.5F,
                        (this.random.nextFloat() - this.random.nextFloat()) * 0.15D,
                        (this.random.nextFloat() - this.random.nextFloat()) * 0.15D,
                        (this.random.nextFloat() - this.random.nextFloat()) * 0.15D, 2.0F);
            }
        }
        if (this.level() instanceof ServerLevel serverLevel) {
            if (hit instanceof EntityHitResult entityHit) {
                Entity owner = this.getOwner();
                entityHit.getEntity().hurtServer(serverLevel, this.damageSources().thrown(this,
                        owner != null ? owner : this), this.strength * 1.5F);
            }
            serverLevel.explode(null, this.getX(), this.getY(), this.getZ(), this.strength, this.onFire,
                    Level.ExplosionInteraction.MOB);
        }
        this.discard();
    }
}
