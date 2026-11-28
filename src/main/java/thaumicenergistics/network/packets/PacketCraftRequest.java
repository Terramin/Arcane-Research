package thaumicenergistics.network.packets;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import appeng.api.networking.crafting.CalculationStrategy;
import appeng.api.networking.crafting.ICraftingSimulationRequester;
import appeng.api.networking.security.IActionHost;
import appeng.api.networking.security.IActionSource;
import appeng.api.parts.IPart;
import appeng.api.parts.IPartHost;
import appeng.api.stacks.GenericStack;
import appeng.parts.AEBasePart;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import thaumicenergistics.container.crafting.ContainerArcaneTerminal;

/** EN: Requests an AE2 crafting job from the arcane terminal. RU: Запрашивает крафт AE2 из арканого терминала. */
public final class PacketCraftRequest {
    private final GenericStack what;
    private final long amount;

    public PacketCraftRequest(GenericStack what, long amount) {
        this.what = what;
        this.amount = amount;
    }

    public static void encode(PacketCraftRequest packet, FriendlyByteBuf buf) {
        GenericStack.writeBuffer(packet.what, buf);
        buf.writeVarLong(packet.amount);
    }

    public static PacketCraftRequest decode(FriendlyByteBuf buf) {
        return new PacketCraftRequest(GenericStack.readBuffer(buf), buf.readVarLong());
    }

    public static void handle(PacketCraftRequest packet, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || packet.what == null
                    || !(player.containerMenu instanceof ContainerArcaneTerminal menu)) {
                return;
            }
            var host = player.level().getBlockEntity(menu.getPos());
            Direction side = menu.getSide();
            IPart part = host instanceof IPartHost partHost ? partHost.getPart(side) : null;
            if (!(part instanceof AEBasePart basePart)) {
                return;
            }
            var node = basePart.getMainNode().getNode();
            if (node == null || node.getGrid() == null || packet.what.what() == null) {
                return;
            }
            IActionSource source = IActionSource.ofPlayer(player, part instanceof IActionHost ah ? ah : null);
            ICraftingSimulationRequester requester = () -> source;
            CompletableFuture<appeng.api.networking.crafting.ICraftingPlan> future =
                    (CompletableFuture<appeng.api.networking.crafting.ICraftingPlan>) node.getGrid()
                            .getCraftingService().beginCraftingCalculation(player.level(), requester,
                                    packet.what.what(), packet.amount, CalculationStrategy.REPORT_MISSING_ITEMS);
            future.whenComplete((plan, error) -> {
                if (plan != null) {
                    node.getGrid().getCraftingService().submitJob(plan, null, null, true, source);
                }
            });
        });
        context.setPacketHandled(true);
    }
}
