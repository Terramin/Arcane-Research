package arcaneresearch.common.items.wands.foci;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.wands.FocusUpgradeType;
import arcaneresearch.api.wands.IFocusHost;
import arcaneresearch.init.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;
import arcaneresearch.common.lib.network.PacketHandler;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Ported from Tainted Magic 1.7.10 ItemFocusDarkMatter (Shadowbeam/Dark Matter focus). */
public final class Shadowbeam {
    public static final ResourceLocation SHADOWBEAM = id("wand_focus_shadowbeam");
    public static final ResourceLocation BEAM_TYPE_ID = id("shadowbeam_staff_beam");

    private static final ResourceLocation MAIN_TAB =
            ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "arcaneresearch_tab");
    private static EntityType<Beam> beamType;

    private Shadowbeam() {
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, path);
    }

    public static void registerItem(net.minecraftforge.registries.DeferredRegister<Item> items) {
        items.register(SHADOWBEAM.getPath(), ShadowbeamFocus::new);
    }

    public static void registerEntity(net.minecraftforge.registries.DeferredRegister<EntityType<?>> entities) {
        entities.register(BEAM_TYPE_ID.getPath(), () -> {
            beamType = EntityType.Builder.<Beam>of(Beam::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .noSave()
                    .noSummon()
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build(BEAM_TYPE_ID.toString());
            return beamType;
        });
    }

    public static final class ShadowbeamFocus extends Foci.TtFocusBase {
        // Original: ENTROPY 150, FIRE 100. Reduced 10x as requested.
        private static final AspectList COST = new AspectList()
                .add(Aspect.ENTROPY, 15).add(Aspect.FIRE, 10);

        public ShadowbeamFocus() {
            super("focus_shadowbeam", 0x4B0053);
        }

        @Override
        public Rarity getRarity(ItemStack stack) {
            return Rarity.EPIC;
        }

        @Override
        public int getFocusColor(ItemStack focus) {
            return 0x4B0053;
        }

        @Override
        public String getSortingHelper(ItemStack focus) {
            return "ELDRITCH" + super.getSortingHelper(focus);
        }

        @Override
        public AspectList getVisCost(ItemStack focus) {
            return COST.copy();
        }

        @Override
        public int getActivationCooldown(ItemStack focus) {
            return 200;
        }

        @Override
        public boolean isVisCostPerTick(ItemStack focus) {
            return false;
        }

        @Nullable
        @Override
        public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack focus, int rank) {
            switch (rank) {
                case 1:
                case 2:
                case 3:
                case 4:
                case 5:
                    return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency, FocusUpgradeType.enlarge};
                default:
                    return null;
            }
        }

        @Override
        public boolean onFocusActivation(ItemStack wand, Level level, LivingEntity entity,
                                         @Nullable net.minecraft.world.phys.HitResult hit, int useCount) {
            if (!(entity instanceof Player player) || !(level instanceof ServerLevel serverLevel)
                    || !(wand.getItem() instanceof IFocusHost host)) {
                return false;
            }
            if (!host.consumeAllVis(wand, player, getVisCost(wand), true, false)) {
                return false;
            }
            float damage = 16.0F + host.getFocusPotency(wand);
            Beam beam = Beam.create(serverLevel, player, damage, host.getFocusEnlarge(wand), false);
            List<Vec3> path = beam.travel();
            send(serverLevel, player.getX(), player.getY(), player.getZ(), path);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.ZAP.get(), SoundSource.PLAYERS, 0.4F, 1.0F + serverLevel.getRandom().nextFloat() * 0.1F);
            return true;
        }
    }

    public static void send(ServerLevel level, double x, double y, double z, List<Vec3> path) {
        List<Vec3> points = new ArrayList<>();
        for (Vec3 point : path) {
            if (points.size() >= 512) break;
            points.add(point);
        }
        PacketHandler.SHADOWBEAM.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(
                x, y, z, Beam.LENGTH * Beam.STEP + 16.0, level.dimension())), new BeamPayload(points));
    }

    public static final class BeamPayload {
        public final List<Vec3> path;

        public BeamPayload(List<Vec3> path) {
            this.path = path;
        }

        public static void encode(BeamPayload payload, FriendlyByteBuf buf) {
            buf.writeVarInt(payload.path.size());
            for (Vec3 point : payload.path) {
                buf.writeDouble(point.x);
                buf.writeDouble(point.y);
                buf.writeDouble(point.z);
            }
        }

        public static BeamPayload decode(FriendlyByteBuf buf) {
            int count = Math.min(buf.readVarInt(), 512);
            List<Vec3> path = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                path.add(new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()));
            }
            return new BeamPayload(path);
        }
    }

    public static final class Beam extends ThrowableProjectile {
        public static final int INITIAL_OFFSET = 2;
        public static final int LENGTH = 298;
        public static final int MAX_TICKS = INITIAL_OFFSET + LENGTH;
        public static final double STEP = 0.15;

        private float damage = 16.0F;
        private int enlarge = 0;
        private boolean corrosive = false;
        private boolean stopped = false;
        private Vec3 movement = Vec3.ZERO;
        private final List<Vec3> path = new ArrayList<>();

        public Beam(EntityType<? extends Beam> type, Level level) {
            super(type, level);
        }

        public static Beam create(ServerLevel level, LivingEntity shooter, float damage, int enlarge, boolean corrosive) {
            Beam beam = new Beam(beamType, level);
            beam.damage = damage;
            beam.enlarge = enlarge;
            beam.corrosive = corrosive;
            beam.setOwner(shooter);
            float yaw = shooter.getYRot();
            float pitch = shooter.getXRot();
            double x = shooter.getX() - Mth.cos(yaw / 180.0F * (float) Math.PI) * 0.16F;
            double y = shooter.getEyeY() - 0.1F;
            double z = shooter.getZ() - Mth.sin(yaw / 180.0F * (float) Math.PI) * 0.16F;
            beam.moveTo(x, y, z, yaw, pitch);
            Vec3 direction = new Vec3(
                    -Mth.sin(yaw / 180.0F * (float) Math.PI) * Mth.cos(pitch / 180.0F * (float) Math.PI),
                    -Mth.sin(pitch / 180.0F * (float) Math.PI),
                    Mth.cos(yaw / 180.0F * (float) Math.PI) * Mth.cos(pitch / 180.0F * (float) Math.PI)
            ).normalize();
            beam.movement = direction.scale(STEP);
            beam.setDeltaMovement(beam.movement);
            return beam;
        }

        public List<Vec3> travel() {
            path.clear();
            path.add(position());
            for (int tick = 0; tick < MAX_TICKS && !this.stopped; tick++) {
                step();
            }
            path.add(position());
            discard();
            return List.copyOf(path);
        }

        private boolean canHit(Entity target) {
            return target != getOwner() && target.canBeHitByProjectile();
        }

        private void step() {
            if (!(level() instanceof ServerLevel serverLevel) || this.stopped) {
                return;
            }
            Vec3 from = position();
            Vec3 to = from.add(movement);
            BlockHitResult blockHit = serverLevel.clip(new ClipContext(from, to,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            Vec3 limit = blockHit.getType() == HitResult.Type.MISS ? to : blockHit.getLocation();
            EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(serverLevel, this, from, limit,
                    getBoundingBox().expandTowards(movement).inflate(1.0), this::canHit, 0.3F);
            if (entityHit != null) {
                impact(serverLevel, entityHit.getEntity());
                path.add(entityHit.getLocation());
                this.stopped = true;
                return;
            }
            if (blockHit.getType() != HitResult.Type.MISS) {
                impact(serverLevel, null);
                path.add(blockHit.getLocation());
                this.stopped = true;
                return;
            }
            setPos(to);
            path.add(to);
        }

        private void impact(ServerLevel serverLevel, @Nullable Entity target) {
            double expand = 1.5D + this.enlarge * 0.5D;
            AABB box = this.getBoundingBox().inflate(expand, expand, expand);
            Entity owner = getOwner();
            for (LivingEntity entity : serverLevel.getEntitiesOfClass(LivingEntity.class, box,
                    e -> e.isAlive() && e != owner)) {
                if (owner instanceof Player player) {
                    entity.hurt(serverLevel.damageSources().playerAttack(player), this.damage);
                } else if (owner instanceof LivingEntity living) {
                    entity.hurt(serverLevel.damageSources().mobAttack(living), this.damage);
                } else {
                    entity.hurt(serverLevel.damageSources().magic(), this.damage);
                }
                if (this.corrosive) {
                    entity.addEffect(new MobEffectInstance(MobEffects.WITHER, 160, 1));
                }
                entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1));
            }
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS,
                    0.5F, 2.6F + (serverLevel.getRandom().nextFloat() - serverLevel.getRandom().nextFloat()) * 0.8F);
        }

        @Override
        protected void defineSynchedData() {
        }

        @Override
        protected float getGravity() {
            return 0.0F;
        }

        @Override
        public void tick() {
        }

        @Override
        protected void readAdditionalSaveData(CompoundTag tag) {
            this.damage = tag.getFloat("dmg");
            this.enlarge = tag.getInt("enlarge");
            this.corrosive = tag.getBoolean("corrosive");
        }

        @Override
        protected void addAdditionalSaveData(CompoundTag tag) {
            tag.putFloat("dmg", this.damage);
            tag.putInt("enlarge", this.enlarge);
            tag.putBoolean("corrosive", this.corrosive);
        }
    }
}
