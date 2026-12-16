package arcaneresearch.discovered.table;

import java.util.ArrayList;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.lib.utils.PlayerItemHelper;
import arcaneresearch.discovered.scan.ScanWallet;
import arcaneresearch.discovered.table.HexResearchNoteData.HexEntry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class MsgDupe implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MsgDupe> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("arcaneresearch", "hex_dupe"));
    public static final StreamCodec<FriendlyByteBuf, MsgDupe> STREAM_CODEC =
            StreamCodec.of(
                    (buf, msg) -> msg.encode(buf), MsgDupe::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public MsgDupe() {
    }

    public MsgDupe(FriendlyByteBuf buf) {
    }

    public void encode(FriendlyByteBuf buf) {
    }

    public static void handle(MsgDupe msg, IPayloadContext ctx) {
        if (ctx.flow() != PacketFlow.SERVERBOUND) {
            return;
        }
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!(player.containerMenu instanceof HexResearchTableMenu menu)) {
                return;
            }
            ItemStack source = menu.getSlot(1).getItem();
            if (source.isEmpty() || !HexResearchTableMenu.isNoteStack(source)) {
                return;
            }
            HexResearchNoteData note;
            try {
                note = HexResearchNoteData.getData(source);
            } catch (Exception e) {
                return;
            }
            if (note == null || !note.complete || note.hexEntries == null) {
                return;
            }

            ArrayList<Aspect> targets = new ArrayList<>();
            for (HexEntry entry : note.hexEntries.values()) {
                if (entry != null && entry.type == 1 && entry.aspect != null
                        && !targets.contains(entry.aspect)) {
                    targets.add(entry.aspect);
                }
            }

            AspectList required = null;
            if (note.key != null && !note.key.isEmpty()) {
                try {
                    required = DiscoveredTableResearch.requiredAspects(note.key);
                } catch (Exception ignored) {
                }
            }

            final int size = targets.size();
            final int[] costs = new int[size];
            for (int i = 0; i < size; i++) {
                int amount = 1;
                try {
                    if (required != null) {
                        int a = required.getAmount(targets.get(i));
                        if (a > 0) {
                            amount = a;
                        }
                    }
                } catch (Exception ignored) {
                }
                costs[i] = amount + note.copies;
            }

            for (int i = 0; i < size; i++) {
                try {
                    if (ScanWallet.getAmount(player, targets.get(i)) < costs[i]) {
                        player.sendOverlayMessage(
                                Component.literal("Not enough aspects to copy"));
                        return;
                    }
                } catch (Exception e) {
                    return;
                }
            }

            Inventory inv = player.getInventory();
            if (!hasItem(inv, Items.PAPER)) {
                player.sendOverlayMessage(Component.literal("Need paper to copy"));
                return;
            }
            if (!hasItem(inv, Items.INK_SAC)) {
                player.sendOverlayMessage(Component.literal("Need ink sac to copy"));
                return;
            }
            if (!consumeOne(inv, Items.PAPER) || !consumeOne(inv, Items.INK_SAC)) {
                return;
            }

            for (int i = 0; i < size; i++) {
                try {
                    ScanWallet.remove(player, targets.get(i), costs[i]);
                } catch (Exception ignored) {
                }
            }

            note.copies++;
            ItemStack copy = source.copy();
            HexResearchNoteData.updateData(copy, note);
            PlayerItemHelper.give(player, copy);
            HexResearchNoteData.updateData(source, note);
            menu.broadcastChanges();
            HexTableNetwork.sendToPlayer(new MsgSyncNote(note), player);
            HexEconomy.push(player);
        });
    }

    private static boolean hasItem(Inventory inv, Item item) {
        for (ItemStack stack : inv.getNonEquipmentItems()) {
            if (!stack.isEmpty() && stack.is(item)) {
                return true;
            }
        }
        return false;
    }

    private static boolean consumeOne(Inventory inv, Item item) {
        for (ItemStack stack : inv.getNonEquipmentItems()) {
            if (!stack.isEmpty() && stack.is(item)) {
                stack.shrink(1);
                return true;
            }
        }
        return false;
    }
}