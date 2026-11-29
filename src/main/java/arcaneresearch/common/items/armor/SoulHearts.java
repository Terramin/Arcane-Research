package arcaneresearch.common.items.armor;

import arcaneresearch.Arcaneresearch;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import arcaneresearch.common.lib.network.PacketHandler;

/** Ported from SoulHeartHandler: the Soul Mode heart pool and its HUD. */
public final class SoulHearts {
    public static final int MAX_HP = 20;
    private static final String KEY = "arcaneresearch_soul_hearts";

    private static int clientHP;

    private SoulHearts() {
    }

    public record HeartsPayload(int hearts) {
    }

    public static void handleHeartsPayload(HeartsPayload payload) {
        clientHP = Math.max(0, Math.min(MAX_HP, payload.hearts()));
    }

    public static int getHP(Player player) {
        CompoundTag data = player.getPersistentData();
        return data.contains(KEY) ? data.getInt(KEY) : 0;
    }

    public static void setHP(Player player, int hp) {
        int clamped = Math.max(0, Math.min(MAX_HP, hp));
        if (clamped != getHP(player)) {
            player.getPersistentData().putInt(KEY, clamped);
            if (player instanceof ServerPlayer serverPlayer) {
                PacketHandler.SOUL_HEARTS.send(PacketDistributor.PLAYER.with(() -> serverPlayer),
                        new HeartsPayload(clamped));
            }
        }
    }

    public static void addHearts(Player player) {
        setHP(player, getHP(player) + 1);
    }

    @Mod.EventBusSubscriber(modid = Arcaneresearch.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class ServerEvents {
        private ServerEvents() {
        }

        @SubscribeEvent
        public static void onDamage(LivingDamageEvent event) {
            if (!(event.getEntity() instanceof Player player) || player.level().isClientSide) {
                return;
            }
            float damage = event.getAmount();
            int absorbable = Math.min(getHP(player), (int) damage);
            if (damage <= 0.0F || absorbable <= 0) {
                return;
            }
            setHP(player, getHP(player) - absorbable);
            event.setAmount(damage - absorbable);
        }

        @SubscribeEvent
        public static void onDeath(PlayerEvent.PlayerRespawnEvent event) {
            setHP(event.getEntity(), 0);
        }

        @SubscribeEvent
        public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof ServerPlayer player) {
                PacketHandler.SOUL_HEARTS.send(PacketDistributor.PLAYER.with(() -> player), new HeartsPayload(getHP(player)));
            }
        }
    }

    @Mod.EventBusSubscriber(modid = Arcaneresearch.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE,
            value = Dist.CLIENT)
    public static final class ClientOverlay {
        private ClientOverlay() {
        }

        @SubscribeEvent
        public static void onRender(RenderGuiOverlayEvent.Post event) {
            if (!event.getOverlay().id().equals(VanillaGuiOverlay.PLAYER_HEALTH.id())
                    || clientHP <= 0 || Minecraft.getInstance().player == null) {
                return;
            }
            int y = event.getWindow().getGuiScaledHeight() - 49;
            for (int i = 0; i < clientHP; i++) {
                int x = event.getWindow().getGuiScaledWidth() / 2 - 91 + (i % 10) * 18;
                int row = i / 10;
                event.getGuiGraphics().fill(x, y + row * 10, x + 9, y + row * 10 + 9, 0xFFB00020);
            }
        }
    }
}
