package arcaneresearch.common.entities.projectile;
import arcaneresearch.common.lib.client.ClientFx;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;
public class EntityShockOrb extends ThrowableItemProjectile {
    public int area = 4;
    public int damage = 5;
    public EntityShockOrb(EntityType<? extends ThrowableItemProjectile> type, Level level) {
        super(type, level);
    }
    public EntityShockOrb(EntityType<? extends EntityShockOrb> type, Level level, LivingEntity owner) {
        super(type, owner, level, new ItemStack(Items.SNOWBALL));
    }
    @Override
    protected Item getDefaultItem() {
        return Items.SNOWBALL;
    }
    @Override
    protected boolean canHitEntity(Entity entity) {
        return !ProjectileRules.isFriendly(getOwner(), entity) && super.canHitEntity(entity);
    }
    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > 500) {
            this.discard();
        }
    }
    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (this.level() instanceof ServerLevel serverLevel) {
            Entity owner = getOwner();
            List<Entity> list = new ArrayList<>(this.level().getEntities(this,
                    new AABB(this.getX() - this.area, this.getY() - this.area, this.getZ() - this.area,
                            this.getX() + this.area, this.getY() + this.area, this.getZ() + this.area)));
            for (Entity e : list) {
                if (e == this || e == owner) {
                    continue;
                }
                if (owner instanceof arcaneresearch.api.entities.IEldritchMob
                        && e instanceof arcaneresearch.api.entities.IEldritchMob) {
                    continue;
                }
                if (!canSee(e)) {
                    continue;
                }
                e.hurtServer(serverLevel, this.damageSources().indirectMagic(this,
                        owner instanceof LivingEntity o ? o : this), this.damage);
            }
            for (int a = 0; a < 20; a++) {
                int xx = (int) Math.floor(this.getX()) + this.random.nextInt(this.area) - this.random.nextInt(this.area);
                int yy = (int) Math.floor(this.getY()) + this.area;
                int zz = (int) Math.floor(this.getZ()) + this.random.nextInt(this.area) - this.random.nextInt(this.area);
                BlockPos bp = new BlockPos(xx, yy, zz);
                while (this.level().isEmptyBlock(bp) && yy > Math.floor(this.getY()) - this.area) {
                    yy--;
                    bp = new BlockPos(xx, yy, zz);
                }
            }
        } else {
            spawnBurstFX();
        }
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                net.minecraft.sounds.SoundEvents.LIGHTNING_BOLT_THUNDER, net.minecraft.sounds.SoundSource.HOSTILE,
                1.0F, 1.0F);
        this.discard();
    }
    private void spawnBurstFX() {
        ClientFx.get().burst(this.getX(), this.getY(), this.getZ(), 3.0F);
    }

    private boolean canSee(Entity target) {
        Vec3 from = this.position();
        Vec3 to = new Vec3(target.getX(), target.getY() + target.getEyeHeight(), target.getZ());
        return this.level().clip(new ClipContext(from, to,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
    }
}
