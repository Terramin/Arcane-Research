package arcaneresearch.common.lib.events;

import arcaneresearch.common.items.wands.foci.Foci;

import arcaneresearch.Arcaneresearch;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.UUID;
import arcaneresearch.common.items.armor.AwakenedArmor;

/**
 * Ported from ThaumicTinkerBase AwakenedArmorEvents. The nitor light trail
 * (BrightNitorItem) is not ported in this mod yet, so that bonus is omitted.
 */
@Mod.EventBusSubscriber(modid = Arcaneresearch.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AwakenedArmorEvents {
    private static final String DISABLED_TAG = "arcaneresearch_armor_disabled";
    private static final String FLIGHT_GRANTED_TAG = "arcaneresearch_armor_flight_granted";

    public static final UUID STEP_MODIFIER_ID =
            UUID.fromString("f2b58f4e-1cfb-47a0-be67-dd3d61a48e4f");
    public static final double STEP_BONUS = 0.4;
    public static final int FIRE_RESISTANCE_AMPLIFIER = 10;
    public static final int HASTE_AMPLIFIER = 1;
    public static final int HASTE_DURATION = 2;
    public static final float JUMP_BOOST = 0.3F;
    public static final int EFFECT_DURATION = 202;

    private AwakenedArmorEvents() {
    }

    public static boolean isEnabled(Player player) {
        return !player.getPersistentData().getBoolean(DISABLED_TAG);
    }

    public static void setEnabled(Player player, boolean enabled) {
        if (enabled) {
            player.getPersistentData().remove(DISABLED_TAG);
        } else {
            player.getPersistentData().putBoolean(DISABLED_TAG, true);
        }
    }

    public static boolean isPieceDisabled(ItemStack stack) {
        return AwakenedArmor.AwakenedArmorItem.isPieceDisabled(stack);
    }

    public static boolean isActive(Player player, EquipmentSlot slot, Item item) {
        if (item == null) {
            return false;
        }
        ItemStack stack = player.getItemBySlot(slot);
        return stack.is(item) && !isPieceDisabled(stack) && isEnabled(player);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            tick(event.player);
        }
    }

    public static void tick(Player player) {
        updateStepHeight(player);
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            updateFlight(serverPlayer);
        }
        if (player.level().isClientSide) {
            tickBootsMovement(player);
            return;
        }
        if (isActive(player, EquipmentSlot.CHEST,
                ForgeRegistries.ITEMS.getValue(AwakenedArmor.ROBES))) {
            Foci.DeflectFocus.protect(player);
        }
        tickCowl(player);
        tickLeggings(player);
        tickBoots(player);
    }

    private static void refresh(Player player, MobEffect effect, int duration, int amplifier) {
        MobEffectInstance existing = player.getEffect(effect);
        if (existing == null || (existing.getDuration() <= duration && existing.getAmplifier() <= amplifier)) {
            player.addEffect(new MobEffectInstance(effect, duration, amplifier, true, false));
        }
    }

    private static void tickCowl(Player player) {
        if (!player.getItemBySlot(EquipmentSlot.HEAD).is(AwakenedArmor.cowl())) {
            return;
        }
        if (isActive(player, EquipmentSlot.HEAD, AwakenedArmor.cowl())) {
            if (player.isEyeInFluid(FluidTags.WATER)) {
                player.setAirSupply(300);
                refresh(player, MobEffects.NIGHT_VISION, EFFECT_DURATION, 0);
            }
            if (player.isEyeInFluid(FluidTags.LAVA)) {
                player.setAirSupply(300);
                refresh(player, MobEffects.BLINDNESS, EFFECT_DURATION, 0);
            }
        }
        int food = player.getFoodData().getFoodLevel();
        if (food > 0 && food < 18 && player.isHurt() && player.tickCount % 80 == 0) {
            player.heal(1.0F);
        }
    }

    private static void tickLeggings(Player player) {
        if (isActive(player, EquipmentSlot.LEGS, AwakenedArmor.leggings())) {
            refresh(player, MobEffects.FIRE_RESISTANCE, EFFECT_DURATION, FIRE_RESISTANCE_AMPLIFIER);
        }
    }

    private static void tickBoots(Player player) {
        if (!isActive(player, EquipmentSlot.FEET, AwakenedArmor.boots())) {
            return;
        }
        MobEffectInstance existing = player.getEffect(MobEffects.DIG_SPEED);
        if (existing == null || (existing.getDuration() <= HASTE_DURATION
                && existing.getAmplifier() <= HASTE_AMPLIFIER)) {
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, HASTE_DURATION,
                    HASTE_AMPLIFIER, true, false));
        }
        player.resetFallDistance();
        BlockPos below = new BlockPos(Mth.floor(player.getX()), Mth.floor(player.getY()) - 1,
                Mth.floor(player.getZ()));
        if (player.level().getBlockState(below).is(Blocks.DIRT)) {
            player.level().setBlock(below, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        }
    }

    private static void tickBootsMovement(Player player) {
        if (!player.isLocalPlayer() || !isActive(player, EquipmentSlot.FEET, AwakenedArmor.boots())) {
            return;
        }
        boolean flying = player.getAbilities().flying;
        if ((player.onGround() || flying) && player.zza > 0.0F) {
            player.moveRelative(flying ? 0.075F : 0.15F, new Vec3(0.0, 0.0, 1.0));
        }
        if (!player.onGround() && !flying) {
            float airControl = (player.isSprinting() ? 0.05F : 0.04F) - 0.02F;
            player.moveRelative(airControl, new Vec3(player.xxa, 0.0, player.zza));
        }
        player.resetFallDistance();
    }

    public static void updateStepHeight(Player player) {
        AttributeInstance attribute = player.getAttribute(ForgeMod.STEP_HEIGHT_ADDITION.get());
        if (attribute == null) {
            return;
        }
        boolean wanted = !player.isShiftKeyDown()
                && isActive(player, EquipmentSlot.FEET, AwakenedArmor.boots());
        boolean present = attribute.getModifier(STEP_MODIFIER_ID) != null;
        if (wanted && !present) {
            attribute.addTransientModifier(new AttributeModifier(STEP_MODIFIER_ID,
                    "awakened_boots_step", STEP_BONUS, AttributeModifier.Operation.ADDITION));
        } else if (!wanted && present) {
            attribute.removeModifier(STEP_MODIFIER_ID);
        }
    }

    public static void updateFlight(net.minecraft.server.level.ServerPlayer player) {
        boolean granted = player.getPersistentData().getBoolean(FLIGHT_GRANTED_TAG);
        boolean wanted = isActive(player, EquipmentSlot.CHEST, AwakenedArmor.robes());
        if (wanted) {
            if (!player.getAbilities().mayfly || !granted) {
                boolean changed = !player.getAbilities().mayfly;
                player.getAbilities().mayfly = true;
                player.getPersistentData().putBoolean(FLIGHT_GRANTED_TAG, true);
                if (changed) {
                    player.onUpdateAbilities();
                }
            }
        } else if (granted) {
            revokeFlight(player);
        }
    }

    public static void revokeFlight(net.minecraft.server.level.ServerPlayer player) {
        player.getPersistentData().remove(FLIGHT_GRANTED_TAG);
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        player.getAbilities().mayfly = false;
        player.getAbilities().flying = false;
        player.onUpdateAbilities();
    }

    public static void release(Player player, EquipmentSlot slot) {
        switch (slot) {
            case HEAD -> {
                removeOwned(player, MobEffects.NIGHT_VISION, 0);
                removeOwned(player, MobEffects.BLINDNESS, 0);
            }
            case CHEST -> {
                if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                    updateFlight(serverPlayer);
                }
            }
            case LEGS -> removeOwned(player, MobEffects.FIRE_RESISTANCE, FIRE_RESISTANCE_AMPLIFIER);
            case FEET -> {
                removeOwned(player, MobEffects.DIG_SPEED, HASTE_AMPLIFIER);
                updateStepHeight(player);
            }
            default -> {
            }
        }
    }

    private static void removeOwned(Player player, MobEffect effect, int amplifier) {
        MobEffectInstance existing = player.getEffect(effect);
        if (existing != null && existing.isAmbient() && existing.getAmplifier() == amplifier
                && existing.getDuration() <= EFFECT_DURATION) {
            player.removeEffect(effect);
        }
    }

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide) {
            return;
        }
        if (event.getFrom().getItem() instanceof AwakenedArmor.AwakenedArmorItem
                && !event.getTo().is(event.getFrom().getItem())) {
            release(player, event.getSlot());
        }
    }

    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof Player player
                && isActive(player, EquipmentSlot.FEET, AwakenedArmor.boots())) {
            player.setDeltaMovement(player.getDeltaMovement().add(0.0, JUMP_BOOST, 0.0));
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player
                && player.getItemBySlot(EquipmentSlot.FEET).is(AwakenedArmor.boots())) {
            event.setDamageMultiplier(0.0F);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onIncomingDamage(LivingAttackEvent event) {
        if (event.getEntity() instanceof Player player
                && !player.level().isClientSide
                && event.getSource().is(DamageTypeTags.IS_FIRE)
                && isActive(player, EquipmentSlot.LEGS, AwakenedArmor.leggings())) {
            event.setCanceled(true);
            player.heal(event.getAmount());
        }
    }
}
