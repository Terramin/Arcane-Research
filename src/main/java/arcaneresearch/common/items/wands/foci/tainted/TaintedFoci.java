package arcaneresearch.common.items.wands.foci.tainted;
import arcaneresearch.common.lib.client.ClientFx;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.wands.FocusItem;
import arcaneresearch.api.wands.FocusUpgradeType;
import arcaneresearch.api.wands.IFocusHost;

import arcaneresearch.common.entities.monster.tainted.EntityTaintSwarm;
import arcaneresearch.common.entities.projectile.EntityHomingShard;
import arcaneresearch.common.items.wands.foci.ItemFocusShard;
import arcaneresearch.common.items.wands.ItemWand;
import arcaneresearch.common.lib.wands.WandResearchHelper;
import arcaneresearch.common.lib.wands.WandSounds;
import arcaneresearch.common.lib.wands.WandTargets;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;

import javax.annotation.Nullable;
import java.util.List;

public final class TaintedFoci {
    private static final FocusUpgradeType[] BASIC = {
            FocusUpgradeType.frugal, FocusUpgradeType.potency, FocusUpgradeType.enlarge};

    private static Identifier tex(String path) {
        return Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "item/" + path);
    }

    private abstract static class TaintedFocusBase extends FocusItem {
        protected TaintedFocusBase(String id, String texture, int color) {
            super(id, tex(texture), color, RegistrationId.item(new Properties().rarity(Rarity.RARE)));
        }
    }


    public static final class LumosFocus extends TaintedFocusBase {
        private static final AspectList COST = new AspectList().add(Aspect.AIR, 10).add(Aspect.FIRE, 25);

        public LumosFocus() {
            super("lumos", "focus_lumos", 13226744);
        }

        @Override
        public AspectList getVisCost(ItemStack focus) {
            return COST.copy();
        }

        @Override
        public int getActivationCooldown(ItemStack focus) {
            return 20;
        }

        @Override
        public String getSortingHelper(ItemStack focus) {
            return "LUMOS" + super.getSortingHelper(focus);
        }

        @Override
        public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack focus, int rank) {
            return new FocusUpgradeType[]{FocusUpgradeType.frugal};
        }

        @Override
        public boolean onFocusActivation(ItemStack wand, Level level, LivingEntity entity,
                                         @Nullable HitResult hit, int useCount) {
            if (!(entity instanceof Player player) || !(hit instanceof BlockHitResult blockHit)
                    || !(wand.getItem() instanceof IFocusHost host)) {
                return false;
            }
            if (!player.mayUseItemAt(blockHit.getBlockPos(), blockHit.getDirection(), wand)
                    || !level.mayInteract(player, blockHit.getBlockPos())) {
                return false;
            }
            BlockPos target = blockHit.getBlockPos().relative(blockHit.getDirection());
            BlockState state = ModBlocks.LUMOS.get().defaultBlockState();
            if (!level.getBlockState(target).canBeReplaced() || !state.canSurvive(level, target)) {
                return false;
            }
            if (!level.isClientSide()) {
                level.setBlock(target, state, 3);
                level.playSound(null, target, WandSounds.ice(), SoundSource.PLAYERS,
                        0.3F, 1.1F + level.getRandom().nextFloat() * 0.1F);
                ClientFx.get().sparkle(level, target.getX() + 0.5F, target.getY() + 0.5F, target.getZ() + 0.5F,
                        2.0F, 0xFFF2A0, -0.1F);
            }
            return true;
        }
    }

    public static final class MageMaceFocus extends TaintedFocusBase {
        private static final AspectList COST = new AspectList().add(Aspect.ENTROPY, 10);

        public MageMaceFocus() {
            super("mage_mace", "focus_mage_mace", 11315637);
        }

        @Override
        public AspectList getVisCost(ItemStack focus) {
            return COST.copy();
        }

        @Override
        public int getActivationCooldown(ItemStack focus) {
            return -1;
        }

        @Override
        public String getSortingHelper(ItemStack focus) {
            return "MACE" + super.getSortingHelper(focus);
        }

        @Override
        public boolean onFocusActivation(ItemStack wand, Level level, LivingEntity entity,
                                         @Nullable HitResult hit, int useCount) {
            return false;
        }

        @Override
        public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack focus, int rank) {
            return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency};
        }

        @Override
        public void addFocusInformation(ItemStack focus, Level level, List<Component> tooltip,
                                        net.minecraft.world.item.TooltipFlag flag) {
            super.addFocusInformation(focus, level, tooltip, flag);
            tooltip.add(Component.translatable("focus.tainted.mace.damage",
                    8 + getUpgradeLevel(focus, FocusUpgradeType.potency))
                    .withStyle(ChatFormatting.BLUE));
        }

        @EventBusSubscriber(modid = Arcaneresearch.MODID)
        public static final class DamageHandler {
            private record MaceUse(IFocusHost host, ItemStack wand, ItemStack focus, MageMaceFocus mace) {
            }

            @Nullable
            private static MaceUse maceUse(Player player) {
                ItemStack held = player.getMainHandItem();
                if (!(held.getItem() instanceof IFocusHost host) || !(host.getFocus(held) instanceof MageMaceFocus mace)) {
                    return null;
                }
                return new MaceUse(host, held, host.getFocusStack(held), mace);
            }

            /** 1.20.1 cancelled the attack event when the wand had no vis; the bonus itself was applied post-armor. */
            @SubscribeEvent
            public static void onIncoming(LivingIncomingDamageEvent event) {
                if (!(event.getSource().getEntity() instanceof Player player)) {
                    return;
                }
                MaceUse use = maceUse(player);
                if (use == null) {
                    return;
                }
                if (!use.host().consumeAllVis(use.wand(), player, COST.copy(), true, false)) {
                    event.setCanceled(true);
                }
            }

            /** Maps 1.20.1 LivingHurtEvent: armor has already been applied when the flat bonus is added. */
            @SubscribeEvent
            public static void onDamage(LivingDamageEvent.Pre event) {
                if (!(event.getSource().getEntity() instanceof Player player)) {
                    return;
                }
                MaceUse use = maceUse(player);
                if (use == null) {
                    return;
                }
                if (!use.host().consumeAllVis(use.wand(), player, COST.copy(), true, false)) {
                    event.setNewDamage(0.0F);
                    return;
                }
                use.host().consumeAllVis(use.wand(), player, COST.copy(), false, false);
                float bonus = 8.0F + use.mace().getUpgradeLevel(use.focus(), FocusUpgradeType.potency);
                if (use.wand().getItem() instanceof ItemWand wand && wand.isStaff(use.wand())) {
                    bonus += 5.0F;
                }
                event.setNewDamage(event.getNewDamage() + bonus);
            }
        }
    }


    public static final class TaintSwarmFocus extends TaintedFocusBase {
        private static final AspectList COST = new AspectList().add(Aspect.EARTH, 50).add(Aspect.WATER, 50);
        private static final AspectList ANTIBODY = COST.copy().add(Aspect.ORDER, 10);

        public TaintSwarmFocus() {
            super("taint_swarm", "focus_taint_swarm", 10037693);
        }

        @Override
        public AspectList getVisCost(ItemStack focus) {
            return isUpgradedWith(focus, TaintedFocusUpgrades.antibody) ? ANTIBODY.copy() : COST.copy();
        }

        @Override
        public int getActivationCooldown(ItemStack focus) {
            return 60;
        }

        @Override
        public String getSortingHelper(ItemStack focus) {
            return "TAINT" + super.getSortingHelper(focus);
        }

        @Override
        public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack focus, int rank) {
            return rank == 3
                    ? new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency,
                            TaintedFocusUpgrades.antibody}
                    : new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency};
        }

        @Override
        public boolean onFocusActivation(ItemStack wand, Level level, LivingEntity entity,
                                         @Nullable HitResult hit, int useCount) {
            if (!(wand.getItem() instanceof IFocusHost host) || level.isClientSide()) {
                return true;
            }
            Entity pointed = WandTargets.getPointedEntity(level, entity, 0.0D, 32.0D, 1.1F);
            if (!(pointed instanceof LivingEntity target)) {
                return false;
            }
            EntityTaintSwarm swarm = new EntityTaintSwarm(level);
            swarm.setPos(entity.getX(), entity.getEyeY() - 0.1D, entity.getZ());
            swarm.setSummoned(true);
            swarm.setTarget(target);
            if (swarm.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
                swarm.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(5.0D + host.getFocusPotency(wand));
            }
            level.addFreshEntity(swarm);
            ItemStack focus = host.getFocusStack(wand);
            if (!isUpgradedWith(focus, TaintedFocusUpgrades.antibody)
                    && level.getRandom().nextInt(3) == 0) {
                entity.addEffect(new MobEffectInstance(ModEffects.FLUX_TAINT.holder(), 40, 2));
            }
            return true;
        }
    }

    public static final class VisShardFocus extends TaintedFocusBase {
        private static final AspectList COST = new AspectList()
                .add(Aspect.FIRE, 10).add(Aspect.ENTROPY, 10).add(Aspect.AIR, 10);
        private static final AspectList PERSISTENT = COST.copy().add(Aspect.WATER, 10);

        public VisShardFocus() {
            super("vis_shard", "focus_vis_shard", 10037693);
        }

        @Override
        public AspectList getVisCost(ItemStack focus) {
            return isUpgradedWith(focus, TaintedFocusUpgrades.persistent) ? PERSISTENT.copy() : COST.copy();
        }

        @Override
        public int getActivationCooldown(ItemStack focus) {
            return 6;
        }

        @Override
        public String getSortingHelper(ItemStack focus) {
            return "SHARD" + super.getSortingHelper(focus);
        }

        @Override
        public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack focus, int rank) {
            return rank == 5
                    ? new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency,
                            TaintedFocusUpgrades.persistent}
                    : new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.potency};
        }

        @Override
        public boolean onFocusActivation(ItemStack wand, Level level, LivingEntity entity,
                                         @Nullable HitResult hit, int useCount) {
            if (!(wand.getItem() instanceof IFocusHost host) || level.isClientSide()) {
                return true;
            }
            Entity pointed = WandTargets.getPointedEntity(level, entity, 0.0D, 32.0D, 1.1F);
            if (!(pointed instanceof LivingEntity target)) {
                return false;
            }
            ItemStack focus = host.getFocusStack(wand);
            EntityHomingShard shard = new EntityHomingShard(level, entity, target, host.getFocusPotency(wand),
                    isUpgradedWith(focus, TaintedFocusUpgrades.persistent));
            shard.setPos(entity.getX(), entity.getEyeY() - 0.1D, entity.getZ());
            shard.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0.0F, 1.5F, 1.0F);
            level.addFreshEntity(shard);
            return true;
        }
    }

    private TaintedFoci() {
    }
}
