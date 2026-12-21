package arcaneresearch.discovered.scan;

import arcaneresearch.invscan.InvScanServer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;
import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;

public final class ScanRewards {

    private ScanRewards() {
    }

    public static boolean grant(ServerPlayer player, String key, AspectList aspects, boolean silent) {
        if (player == null || key == null || key.isEmpty()) {
            return false;
        }
        if (ScanWallet.hasScanned(player, key)) {
            return false;
        }
        if (aspects == null || aspects.isEmpty()) {
            if (!silent) {
                player.displayClientMessage(Component.translatable("arcaneresearch.unknownobject"), true);
            }
            return false;
        }

        AspectList granted = new AspectList();
        try {
            for (Aspect aspect : aspects.getAspects()) {
                if (aspect == null) {
                    continue;
                }
                int amount = aspects.getAmount(aspect);
                if (!ScanTargets.known(player, aspect)) {
                    try {
                        ArcaneresearchApi.internalMethods.progressResearch(
                                player, arcaneresearch.common.lib.scan.ScanAspects.aspectResearchKey(aspect));
                    } catch (Exception ignored) {
                    }
                    amount += 2;
                }
                if (amount > 0) {
                    ScanWallet.add(player, aspect, amount);
                    granted.add(aspect, amount);
                }
            }
        } catch (Exception ignored) {
        }

        if (granted.isEmpty()) {
            if (!silent) {
                player.displayClientMessage(Component.translatable("arcaneresearch.unknownobject"), true);
            }
            return false;
        }

        ScanWallet.markScanned(player, key);
        try {
            ScanNetwork.CHANNEL.send(
                    PacketDistributor.PLAYER.with(() -> player),
                    new MsgStudyReward(granted));
        } catch (Exception ignored) {
        }
        try {
            InvScanServer.pushScanned(player, key);
        } catch (Exception ignored) {
        }
        MsgWalletRequest.push(player);
        return true;
    }
}