package arcaneresearch.common.lib.network.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;
import arcaneresearch.api.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.api.crafting.CrucibleRecipe;
import arcaneresearch.common.menu.ThaumatoriumMenu;
import arcaneresearch.common.tiles.crafting.ThaumatoriumRules;
import arcaneresearch.common.tiles.crafting.TileThaumatorium;

import java.util.function.Supplier;

/**
 * Client-to-server packet selecting a crucible recipe for a furnace. Adding a recipe
 * records the selecting player's name; removing one also clears the active craft.
 */
public class PacketSelectThaumotoriumRecipeToServer {
    private final long pos;
    private final int recipeHash;

    /**
     * @param player sending player (kept for signature compatibility, unused)
     * @param pos furnace position
     * @param recipeHash hash of the recipe to add or remove
     */
    public PacketSelectThaumotoriumRecipeToServer(Player player, BlockPos pos, int recipeHash) {
        this.pos = pos.asLong();
        this.recipeHash = recipeHash;
    }

    private PacketSelectThaumotoriumRecipeToServer(long pos, int recipeHash) {
        this.pos = pos;
        this.recipeHash = recipeHash;
    }

    /** Writes the packed position and recipe hash. */
    public static void encode(PacketSelectThaumotoriumRecipeToServer packet, FriendlyByteBuf buf) {
        buf.writeLong(packet.pos);
        buf.writeInt(packet.recipeHash);
    }

    /** Reads a packet produced by {@link #encode}. */
    public static PacketSelectThaumotoriumRecipeToServer decode(FriendlyByteBuf buf) {
        return new PacketSelectThaumotoriumRecipeToServer(buf.readLong(), buf.readInt());
    }

    /** Applies the selection on the server thread and syncs the furnace when it changed. */
    public static void handle(PacketSelectThaumotoriumRecipeToServer packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;
            applySelection(player, BlockPos.of(packet.pos), packet.recipeHash);
        });
        ctx.get().setPacketHandled(true);
    }

    /**
     * Applies a recipe selection after validating the sender: the furnace must
     * exist, the sender must have its menu open and be within interaction
     * distance, and a recipe may only be added when the sender can select it.
     * Rejected requests leave the furnace untouched.
     *
     * @return true when the furnace's recipe lists changed
     */
    public static boolean applySelection(Player player, BlockPos pos, int recipeHash) {
        if (player == null || pos == null) return false;
        Level level = player.level();
        if (level == null || level.isClientSide) return false;
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof TileThaumatorium thaumatorium)) return false;
        if (!(player.containerMenu instanceof ThaumatoriumMenu menu)
                || menu.getBlockEntity() != thaumatorium) {
            return false;
        }
        if (!thaumatorium.stillValid(player)) return false;

        boolean changed = false;
        int index = thaumatorium.recipeHash.indexOf(recipeHash);
        if (index >= 0) {
            thaumatorium.recipeEssentia.remove(index);
            thaumatorium.recipePlayer.remove(index);
            thaumatorium.recipeHash.remove(index);
            thaumatorium.clearCurrentRecipe();
            changed = true;
        } else if (ThaumatoriumRules.canAddRecipe(
                thaumatorium.recipeHash.size(), thaumatorium.maxRecipes)) {
            for (CrucibleRecipe cr : thaumatorium.recipes) {
                if (cr.hash != recipeHash) continue;
                if (!cr.catalystMatches(thaumatorium.getItem(0))) break;
                if (!ArcaneresearchCapabilities.knowsResearchStrict(player, cr.getResearch())) break;
                thaumatorium.recipeEssentia.add(cr.getAspects().copy());
                thaumatorium.recipePlayer.add(player.getName().getString());
                thaumatorium.recipeHash.add(cr.hash);
                changed = true;
                break;
            }
        }
        if (changed) {
            thaumatorium.setChanged();
            thaumatorium.syncTile(false);
        }
        return changed;
    }
}
