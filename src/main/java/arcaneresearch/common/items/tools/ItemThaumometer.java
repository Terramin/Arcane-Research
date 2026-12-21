package arcaneresearch.common.items.tools;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.api.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.api.research.ScanningManager;
import arcaneresearch.client.fx.FXDispatcher;
import arcaneresearch.common.items.ItemTC;
import arcaneresearch.common.lib.network.PacketHandler;
import arcaneresearch.common.lib.network.misc.PacketAuraToClient;
import arcaneresearch.common.lib.research.ResearchManager;
import arcaneresearch.common.lib.scan.ScanKind;
import arcaneresearch.common.lib.scan.ScanPlatform;
import arcaneresearch.common.lib.scan.ScanResolver;
import arcaneresearch.common.lib.scan.ScanTarget;
import arcaneresearch.common.world.aura.AuraChunk;
import arcaneresearch.common.world.aura.AuraHandler;
import arcaneresearch.init.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class ItemThaumometer extends ItemTC {
    private static final double HIGHLIGHT_RANGE = ScanResolver.HIGHLIGHT_RANGE;
    private static final int STUDY_DURATION = 25;
    private static final int STUDY_COMPLETE_AT = 5;
    private static final java.util.Map<java.util.UUID, String> CLIENT_KEY = new java.util.HashMap<>();
    private static final java.util.Map<java.util.UUID, String> SERVER_KEY = new java.util.HashMap<>();

    public ItemThaumometer() {
        super(RegistrationId.item(RegistrationId.item(new Properties()))
                .stacksTo(1)
                .rarity(Rarity.UNCOMMON));
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity user) {
        return STUDY_DURATION;
    }

    @Override
    public @NotNull ItemUseAnimation getUseAnimation(@NotNull ItemStack stack) {
        return ItemUseAnimation.NONE;
    }

    @Override
    public @NotNull InteractionResult use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand == InteractionHand.OFF_HAND) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            level.playSound(player, player.getX(), player.getY(), player.getZ(),
                    ModSounds.SCAN.get(), SoundSource.PLAYERS, 0.5f, 1.0f);
            drawFX(level, player);
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUseTick(@NotNull Level tickLevel, @NotNull LivingEntity entity, @NotNull ItemStack stack, int count) {
        if (!(entity instanceof Player player)) {
            return;
        }
        if (player.getOffhandItem() == stack) {
            player.stopUsingItem();
            return;
        }
        java.util.Map<java.util.UUID, String> keys =
                tickLevel.isClientSide() ? CLIENT_KEY : SERVER_KEY;
        String key = steadyKey(tickLevel, player);
        if (count >= STUDY_DURATION) {
            if (key.isEmpty()) {
                player.stopUsingItem();
                return;
            }
            keys.put(player.getUUID(), key);
            return;
        }
        String held = keys.get(player.getUUID());
        if (held == null || !held.equals(key)) {
            keys.remove(player.getUUID());
            player.stopUsingItem();
            return;
        }
        if (count <= STUDY_COMPLETE_AT) {
            keys.remove(player.getUUID());
            if (!tickLevel.isClientSide()) {
                doScan(tickLevel, player);
            }
            player.stopUsingItem();
        }
    }

    @Override
    public boolean releaseUsing(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity, int timeLeft) {
        if (entity instanceof Player player) {
            CLIENT_KEY.remove(player.getUUID());
            SERVER_KEY.remove(player.getUUID());
            return true;
        }
        return false;
    }

    private String steadyKey(Level level, Player player) {
        return ScanResolver.resolve(level, player).steadyKey();
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull net.minecraft.server.level.ServerLevel level,
                              @NotNull Entity entity, net.minecraft.world.entity.EquipmentSlot slot) {
        if (!(entity instanceof Player player)) return;
        if (slot != net.minecraft.world.entity.EquipmentSlot.MAINHAND
                && slot != net.minecraft.world.entity.EquipmentSlot.OFFHAND) return;
        if (entity.tickCount % 20 == 0 && player instanceof ServerPlayer serverPlayer) {
            updateAura(stack, level, serverPlayer);
        }
    }

    @Override
    public void clientInventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity,
                                    net.minecraft.world.entity.EquipmentSlot slot) {
        if (!(entity instanceof Player player) || slot != net.minecraft.world.entity.EquipmentSlot.MAINHAND) return;
        if (entity.tickCount % 5 == 0) {
            highlightScannables(level, player);
        }
    }

    private void doScan(Level level, Player player) {
        ScanTarget target = ScanResolver.resolve(level, player);
        switch (target.kind()) {
            case ENTITY -> ScanningManager.scanTheThing(player, target.entity());
            case BLOCK, NODE -> ScanningManager.scanTheThing(player, target.pos());
            default -> ScanningManager.scanTheThing(player, null);
        }
    }

    private void updateAura(ItemStack stack, Level level, ServerPlayer player) {
        AuraChunk ac = AuraHandler.getAuraChunk(level.dimension(),
                player.blockPosition().getX() >> 4, player.blockPosition().getZ() >> 4);
        if (ac != null) {
            if ((ac.getFlux() > ac.getVis() || ac.getFlux() > (float) ac.getBase() / 3)
                    && !ArcaneresearchCapabilities.knowsResearch(player, "FLUX")) {
                ResearchManager.startResearchWithPopup(player, "FLUX");
                player.sendOverlayMessage(
                        Component.translatable("research.FLUX.warn").withStyle(ChatFormatting.DARK_PURPLE));
            }
            PacketHandler.sendToPlayer(new PacketAuraToClient(ac), player);
        }
    }

    private void drawFX(Level level, Player player) {
        ScanTarget target = ScanResolver.resolve(level, player);
        if (target.kind() == ScanKind.ENTITY && target.entity() != null) {
            Entity entity = target.entity();
            for (int a = 0; a < 10; ++a) {
                FXDispatcher.INSTANCE.blockRunes(entity.getX() - 0.5, entity.getY() + entity.getEyeHeight() / 2.0f,
                        entity.getZ() - 0.5, 0.3f + level.getRandom().nextFloat() * 0.7f, 0.0f,
                        0.3f + level.getRandom().nextFloat() * 0.7f, (int) (entity.getBbHeight() * 15.0f), 0.03f);
            }
        } else if ((target.kind() == ScanKind.BLOCK || target.kind() == ScanKind.NODE)
                && target.pos() != null) {
            BlockPos pos = target.pos();
            for (int a = 0; a < 10; ++a) {
                FXDispatcher.INSTANCE.blockRunes(pos.getX(), pos.getY() + 0.25, pos.getZ(),
                        0.3f + level.getRandom().nextFloat() * 0.7f, 0.0f,
                        0.3f + level.getRandom().nextFloat() * 0.7f, 15, 0.03f);
            }
        }
    }

    private void highlightScannables(Level level, Player player) {
        Entity target = ScanPlatform.pointedEntity(level, player, HIGHLIGHT_RANGE, ScanResolver.HIGHLIGHT_PADDING);
        if (target != null && ScanningManager.isThingStillScannable(player, target)) {
            FXDispatcher.INSTANCE.scanHighlight(target);
        }
        BlockHitResult mop = getWildBlockHit(level, player);
        if (mop.getType() == HitResult.Type.BLOCK
                && ScanningManager.isThingStillScannable(player, mop.getBlockPos())) {
            FXDispatcher.INSTANCE.scanHighlight(mop.getBlockPos());
        }
    }

    private BlockHitResult getWildBlockHit(Level level, Player player) {
        float pitch = player.getXRot() + level.getRandom().nextInt(25) - level.getRandom().nextInt(25);
        float yaw = player.getYRot() + level.getRandom().nextInt(25) - level.getRandom().nextInt(25);
        Vec3 eyePos = player.getEyePosition();
        Vec3 look = Vec3.directionFromRotation(pitch, yaw);
        Vec3 targetPos = eyePos.add(look.scale(HIGHLIGHT_RANGE));
        return level.clip(new ClipContext(eyePos, targetPos,
                ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, player));
    }
}
