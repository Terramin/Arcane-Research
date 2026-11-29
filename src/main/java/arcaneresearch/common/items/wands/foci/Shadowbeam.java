package arcaneresearch.common.items.wands.foci;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.wands.FocusUpgradeType;
import arcaneresearch.api.wands.IFocusHost;
import arcaneresearch.client.fx.FXDispatcher;
import arcaneresearch.init.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;
import arcaneresearch.common.lib.network.PacketHandler;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Ported from KamiFociFeature/ShadowbeamFocus (excluding Recall, per request). */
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
        private static final AspectList COST = new AspectList()
                .add(Aspect.ORDER, 25).add(Aspect.ENTROPY, 25).add(Aspect.AIR, 15);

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
            return "SHADOWBEAM";
        }

        @Override
        public AspectList getVisCost(ItemStack focus) {
            return COST.copy();
        }

        @Override
        public boolean isVisCostPerTick(ItemStack focus) {
            return true;
        }

        @Nullable
        @Override
        public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack focus, int rank) {
            return new FocusUpgradeType[]{FocusUpgradeType.frugal};
        }

        @Override
        public boolean onFocusActivation(ItemStack wand, Level level, LivingEntity entity,
                                         @Nullable HitResult hit, int useCount) {
            if (!(entity instanceof Player player) || !(level instanceof ServerLevel serverLevel)
                    || !(wand.getItem() instanceof IFocusHost host)) {
                return true;
            }
            if (host.consumeAllVis(wand, player, COST.copy(), true, false)) {
                if (serverLevel.getRandom().nextInt(10) == 0) {
                    serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                            ModSounds.BRAIN.get(), SoundSource.PLAYERS, 0.5F, 1.0F);
                }
                Beam beam = Beam.create(serverLevel, player, host.getFocusPotency(wand));
                List<Vec3> path = beam.travel();
                send(serverLevel, player.getX(), player.getY(), player.getZ(), path);
            }
            return true;
        }
    }

    public static void send(ServerLevel level, double x, double y, double z, List<Vec3> path) {
        List<Vec3> points = new ArrayList<>();
        for (Vec3 point : path) {
            if (points.size() >= 512) {
                break;
            }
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
        public static final int BASE_DAMAGE = 8;

        private int potency;
        private Vec3 movement = Vec3.ZERO;
        private final List<Vec3> path = new ArrayList<>();

        public Beam(EntityType<? extends Beam> type, Level level) {
            super(type, level);
        }

        public static Beam create(ServerLevel level, LivingEntity shooter, int potency) {
            Beam beam = new Beam(beamType, level);
            beam.potency = potency;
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
            for (int tick = 0; tick < MAX_TICKS; tick++) {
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
            if (!(level() instanceof ServerLevel serverLevel)) {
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
                damage(serverLevel, entityHit.getEntity());
            }
            if (blockHit.getType() != HitResult.Type.MISS) {
                path.add(from);
                Vec3 normal = Vec3.atLowerCornerOf(blockHit.getDirection().getNormal());
                movement = normal.scale(-2.0 * movement.dot(normal)).add(movement);
                setDeltaMovement(movement);
            }
            setPos(from.add(movement));
        }

        private void damage(ServerLevel level, Entity target) {
            if (getOwner() instanceof Player player
                    && (level.getServer() != null && level.getServer().isPvpAllowed()
                    || !(target instanceof Player))) {
                target.hurt(level.damageSources().playerAttack(player), BASE_DAMAGE + potency);
            }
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
        }

        @Override
        protected void addAdditionalSaveData(CompoundTag tag) {
        }
    }
}
