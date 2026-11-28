package thaumicenergistics.network;

// EN: Forge 1.20.1 replacement for the old SimpleNetworkWrapper.
// RU: Замена старого SimpleNetworkWrapper на Forge 1.20.1.
// EN: TODO(NET-00): all 11 old messages are registered; only a few have real payloads yet.
// RU: TODO(NET-00): все 11 старых сообщений зарегистрированы; реальные payload'ы пока не у всех.
// EN: TODO(NET-00B): add protocol version negotiation / version range check.
// RU: TODO(NET-00B): добавить согласование версии протокола.

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import thaumicenergistics.ThaumicEnergistics;
import thaumicenergistics.network.packets.PacketCraftRequest;
import thaumicenergistics.network.packets.PacketEssentiaFilter;
import thaumicenergistics.network.packets.PacketInvHeldUpdate;
import thaumicenergistics.network.packets.PacketJEIRecipe;
import thaumicenergistics.network.packets.PacketMEEssentiaUpdate;
import thaumicenergistics.network.packets.PacketMEItemUpdate;
import thaumicenergistics.network.packets.PacketOpenGUI;
import thaumicenergistics.network.packets.PacketSettingChange;
import thaumicenergistics.network.packets.PacketUIAction;
import thaumicenergistics.network.packets.PacketVisUpdate;

public final class PacketHandler {
    private static final String PROTOCOL = "1";
    private static int nextId;

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(ThaumicEnergistics.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private PacketHandler() {
    }

    private static int nextId() {
        return nextId++;
    }

    public static void init() {
        CHANNEL.messageBuilder(PacketOpenGUI.class, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketOpenGUI::encode).decoder(PacketOpenGUI::decode)
                .consumerMainThread(PacketOpenGUI::handle).add();
        CHANNEL.messageBuilder(PacketMEEssentiaUpdate.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketMEEssentiaUpdate::encode).decoder(PacketMEEssentiaUpdate::decode)
                .consumerMainThread(PacketMEEssentiaUpdate::handle).add();
        CHANNEL.messageBuilder(PacketUIAction.class, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketUIAction::encode).decoder(PacketUIAction::decode)
                .consumerMainThread(PacketUIAction::handle).add();
        CHANNEL.messageBuilder(PacketEssentiaFilter.class, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketEssentiaFilter::encode).decoder(PacketEssentiaFilter::decode)
                .consumerMainThread(PacketEssentiaFilter::handle).add();

        // EN: TODO(NET-01..10): remaining messages are registered with empty payloads (stubs).
        // RU: TODO(NET-01..10): остальные сообщения зарегистрированы с пустыми payload'ами (заглушки).
        registerStub(PacketCraftRequest.class, PacketCraftRequest::encode, PacketCraftRequest::decode, PacketCraftRequest::handle);
        registerStub(PacketInvHeldUpdate.class, PacketInvHeldUpdate::encode, PacketInvHeldUpdate::decode, PacketInvHeldUpdate::handle);
        registerStub(PacketJEIRecipe.class, PacketJEIRecipe::encode, PacketJEIRecipe::decode, PacketJEIRecipe::handle);
        registerStub(PacketMEItemUpdate.class, PacketMEItemUpdate::encode, PacketMEItemUpdate::decode, PacketMEItemUpdate::handle);
        registerStub(PacketSettingChange.class, PacketSettingChange::encode, PacketSettingChange::decode, PacketSettingChange::handle);
        registerStub(PacketVisUpdate.class, PacketVisUpdate::encode, PacketVisUpdate::decode, PacketVisUpdate::handle);
    }

    private static <T> void registerStub(Class<T> type,
            java.util.function.BiConsumer<T, net.minecraft.network.FriendlyByteBuf> encoder,
            java.util.function.Function<net.minecraft.network.FriendlyByteBuf, T> decoder,
            java.util.function.BiConsumer<T, java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context>> handler) {
        CHANNEL.messageBuilder(type, nextId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(encoder).decoder(decoder).consumerMainThread(handler).add();
    }
}
