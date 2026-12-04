package arcaneresearch.invscan;

import java.util.Optional;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.helper.IDsHelper;

public class InvScanNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            IDsHelper.mod("invscan"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static int nextId = 0;

    public static void register() {
        CHANNEL.registerMessage(nextId++, MsgScanSlot.class,
                MsgScanSlot::encode, MsgScanSlot::new, MsgScanSlot::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(nextId++, MsgScanSelf.class,
                MsgScanSelf::encode, MsgScanSelf::new, MsgScanSelf::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(nextId++, MsgScannedSync.class,
                MsgScannedSync::encode, MsgScannedSync::new, MsgScannedSync::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    @Mod.EventBusSubscriber(modid = Arcaneresearch.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeEvents {
        @SubscribeEvent
        public static void onPlayerLoggedIn(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                InvScanServer.sendScannedSync(serverPlayer);
            }
        }

        @SubscribeEvent
        public static void onPlayerRespawn(net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent event) {
            if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                InvScanServer.sendScannedSync(serverPlayer);
            }
        }
    }

    @Mod.EventBusSubscriber(modid = Arcaneresearch.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModEvents {
        @SubscribeEvent
        public static void onCommonSetup(FMLCommonSetupEvent event) {
            event.enqueueWork(InvScanNetwork::register);
        }
    }
}
