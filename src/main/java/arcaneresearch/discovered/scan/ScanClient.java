package arcaneresearch.discovered.scan;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.client.fx.FXDispatcher;
import arcaneresearch.client.fx.ScanRippleFx;
import arcaneresearch.common.lib.scan.ScanKind;
import arcaneresearch.common.lib.scan.ScanResolver;
import arcaneresearch.common.lib.scan.ScanStudyTracker;
import arcaneresearch.common.lib.scan.ScanTarget;
import arcaneresearch.init.ModSounds;

/**
 * Client driver of the world scan: studies the resolved target for
 * {@link ScanStudyTracker#STUDY_TICKS} ticks and then asks the server to
 * grant it.
 *
 * <p>It only resolves, animates and asks; {@link arcaneresearch.common.lib.scan.ScanService}
 * owns validation and rewards.</p>
 */
public final class ScanClient {

    private ScanClient() {
    }

    private static final ScanStudyTracker STUDY = new ScanStudyTracker();
    private static ScanTarget studyingTarget;
    private static boolean released = true;
    private static boolean sentCooldown;

    private static boolean holdingThaumometer(Player player) {
        return ScanTargets.holdingThaumometer(player);
    }

    public static void notifyReward(AspectList granted) {
        Minecraft mc = Minecraft.getInstance();
        if (granted == null || mc.level == null) {
            return;
        }
        Aspect[] aspects = granted.getAspects();
        if (aspects == null) {
            return;
        }
        for (Aspect aspect : aspects) {
            if (aspect == null) {
                continue;
            }
            int amount = granted.getAmount(aspect);
            if (amount <= 0) {
                continue;
            }
            String text = Component.translatable("arcaneresearch.addaspectpool", amount, aspect.getName()).getString();
            arcaneresearch.client.lib.PlayerNotifications.addNotification(text, aspect);
            for (int i = 0; i < amount; i++) {
                arcaneresearch.client.lib.PlayerNotifications.addAspectNotification(aspect);
            }
        }
        Player player = mc.player;
        if (player != null) {
            player.level().playLocalSound(player.getX(), player.getY(), player.getZ(),
                    SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5F, 1.0F, false);
        }
        ScanRippleFx.trigger();
    }

    @EventBusSubscriber(modid = Arcaneresearch.MODID, value = Dist.CLIENT)
    public static class ForgeEvents {
        @SubscribeEvent
        public static void onClientSetup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
            event.enqueueWork(() -> MsgStudyReward.setClientNotifier(ScanClient::notifyReward));
        }

        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            Player player = mc.player;
            if (player == null || mc.level == null) {
                STUDY.reset();
                studyingTarget = null;
                released = true;
                return;
            }
            boolean useHeld = mc.options.keyUse.isDown() && holdingThaumometer(player)
                    && mc.gui.screen() == null;
            if (!useHeld) {
                STUDY.reset();
                studyingTarget = null;
                released = true;
                sentCooldown = false;
                return;
            }
            if (sentCooldown) {
                return;
            }
            if (released) {
                released = false;
                STUDY.reset();
            }
            ScanTarget target = ScanResolver.resolveStudy(mc.level, player);
            if (target.isNone()) {
                STUDY.reset();
                studyingTarget = null;
                return;
            }
            String key = target.steadyKey();
            boolean changed = !key.equals(STUDY.key());
            ScanStudyTracker.State state = STUDY.update(key);
            if (changed) {
                studyingTarget = target;
                runes(mc, target);
                return;
            }
            int ticks = STUDY.ticks();
            if (ticks > 0 && (ticks & 1) == 0) {
                try {
                    player.level().playLocalSound(player.getX(), player.getY(), player.getZ(),
                            ModSounds.TICKS.get(), SoundSource.PLAYERS, 0.2F,
                            0.45F + player.getRandom().nextFloat() * 0.1F, false);
                } catch (Exception ignored) {
                }
            }
            if (state == ScanStudyTracker.State.COMPLETE && studyingTarget != null) {
                ScanTarget completed = studyingTarget;
                studyingTarget = null;
                try {
                    ScanNetwork.sendToServer(new MsgStudyComplete(completed));
                } catch (Exception ignored) {
                }
                sentCooldown = true;
            }
        }

        private static void runes(Minecraft mc, ScanTarget target) {
            if (target == null || mc == null || mc.level == null) {
                return;
            }
            try {
                if ((target.kind() == ScanKind.BLOCK || target.kind() == ScanKind.NODE)
                        && target.pos() != null) {
                    blockRunes(mc, target.pos());
                } else if (target.kind() == ScanKind.ENTITY && target.entity() != null) {
                    Entity entity = target.entity();
                    for (int a = 0; a < 10; a++) {
                        FXDispatcher.INSTANCE.blockRunes(entity.getX() - 0.5D,
                                entity.getY() + entity.getEyeHeight() / 2.0D, entity.getZ() - 0.5D,
                                0.3F + mc.level.getRandom().nextFloat() * 0.7F, 0.0F,
                                0.3F + mc.level.getRandom().nextFloat() * 0.7F,
                                (int) (entity.getBbHeight() * 15.0F), 0.03F);
                    }
                }
            } catch (Exception ignored) {
            }
        }

        private static void blockRunes(Minecraft mc, BlockPos pos) {
            for (int a = 0; a < 10; a++) {
                assert mc.level != null;
                FXDispatcher.INSTANCE.blockRunes(pos.getX(), pos.getY() + 0.25D, pos.getZ(),
                        0.3F + mc.level.getRandom().nextFloat() * 0.7F, 0.0F,
                        0.3F + mc.level.getRandom().nextFloat() * 0.7F, 15, 0.03F);
            }
        }

        @SubscribeEvent
        public static void onRightClickBlock(
                net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
            try {
                if (event.getLevel().isClientSide()) {
                    Player player = event.getEntity();
                    if (holdingThaumometer(player)
                            && arcaneresearch.discovered.table.HexTableFormer.findPairSide(
                            event.getLevel(), event.getPos()) != null) {
                        arcaneresearch.discovered.table.HexTableNetwork.sendToServer(
                                new arcaneresearch.discovered.table.MsgStudyTable(event.getPos()));
                    }
                }
            } catch (Exception ignored) {
            }
        }
    }
}
