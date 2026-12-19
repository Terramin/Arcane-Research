package arcaneresearch.common.items.armor;

import arcaneresearch.Arcaneresearch;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import arcaneresearch.common.lib.network.PacketHandler;

 
public final class SoulHearts {
    public static final int MAX_HP = 20;
    private static final String KEY = "arcaneresearch_soul_hearts";

    private static int clientHP;

    private SoulHearts() {
    }

    public record HeartsPayload(int hearts) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
        public static final Type<HeartsPayload> TYPE = new Type<>(
                net.minecraft.resources.Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "soul_hearts"));
        public static final net.minecraft.network.codec.StreamCodec<RegistryFriendlyByteBuf, HeartsPayload> STREAM_CODEC =
                net.minecraft.network.codec.StreamCodec.of(
                        (buf, payload) -> buf.writeVarInt(payload.hearts()),
                        buf -> new HeartsPayload(buf.readVarInt()));

        @Override
        public Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(HeartsPayload payload, net.neoforged.neoforge.network.handling.IPayloadContext context) {
            context.enqueueWork(() -> handleHeartsPayload(payload));
        }
    }

    @EventBusSubscriber(modid = Arcaneresearch.MODID)
    public static final class Network {
        private Network() {
        }

        @SubscribeEvent
        public static void register(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event) {
            event.registrar("1").playToClient(HeartsPayload.TYPE, HeartsPayload.STREAM_CODEC, HeartsPayload::handle);
        }
    }

    public static void handleHeartsPayload(HeartsPayload payload) {
        clientHP = Math.max(0, Math.min(MAX_HP, payload.hearts()));
    }

    public static int getHP(Player player) {
        CompoundTag data = player.getPersistentData();
        return data.contains(KEY) ? data.getIntOr(KEY, 0) : 0;
    }

    public static void setHP(Player player, int hp) {
        int clamped = Math.max(0, Math.min(MAX_HP, hp));
        if (clamped != getHP(player)) {
            player.getPersistentData().putInt(KEY, clamped);
            if (player instanceof ServerPlayer serverPlayer) {
                PacketHandler.sendToPlayer(new HeartsPayload(clamped), serverPlayer);
            }
        }
    }

    public static void addHearts(Player player) {
        setHP(player, getHP(player) + 1);
    }

    @EventBusSubscriber(modid = Arcaneresearch.MODID)
    public static final class ServerEvents {
        private ServerEvents() {
        }

        // 1.20.1 handled fortress-set reduction on LivingHurtEvent (before this post-armor
        // event), so soul hearts always absorbed what the fortress bonus left over.
        @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOW)
        public static void onDamage(LivingDamageEvent.Pre event) {
            if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
                return;
            }
            float damage = event.getNewDamage();
            int absorbable = Math.min(getHP(player), (int) damage);
            if (damage <= 0.0F || absorbable <= 0) {
                return;
            }
            setHP(player, getHP(player) - absorbable);
            event.setNewDamage(damage - absorbable);
        }

        @SubscribeEvent
        public static void onDeath(PlayerEvent.PlayerRespawnEvent event) {
            setHP(event.getEntity(), 0);
        }

        @SubscribeEvent
        public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof ServerPlayer player) {
                PacketHandler.sendToPlayer(new HeartsPayload(getHP(player)), player);
            }
        }
    }

    @EventBusSubscriber(modid = Arcaneresearch.MODID,
            value = Dist.CLIENT)
    public static final class ClientOverlay {
        private ClientOverlay() {
        }

        @SubscribeEvent
        public static void onRender(net.neoforged.neoforge.client.event.RenderHudLayerEvent.Post event) {
            if (!net.neoforged.neoforge.client.gui.VanillaHudLayers.PLAYER_HEALTH.equals(event.getName())
                    || clientHP <= 0 || Minecraft.getInstance().player == null) {
                return;
            }
            int width = Minecraft.getInstance().getWindow().getGuiScaledWidth();
            int height = Minecraft.getInstance().getWindow().getGuiScaledHeight();
            int y = height - 49;
            for (int i = 0; i < clientHP; i++) {
                int x = width / 2 - 91 + (i % 10) * 18;
                int row = i / 10;
                event.getGuiGraphics().fill(x, y + row * 10, x + 9, y + row * 10 + 9, 0xFFB00020);
            }
        }
    }
}
