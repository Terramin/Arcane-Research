package arcaneresearch.common.lib.network.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.api.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.api.crafting.CrucibleRecipe;
import arcaneresearch.common.menu.ThaumatoriumMenu;
import arcaneresearch.common.tiles.crafting.ThaumatoriumRules;
import arcaneresearch.common.tiles.crafting.TileThaumatorium;

import java.util.function.Supplier;





public class PacketSelectThaumotoriumRecipeToServer implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PacketSelectThaumotoriumRecipeToServer> TYPE =
            new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("arcaneresearch", "select_thaumotorium_recipe_to_server"));
    public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, PacketSelectThaumotoriumRecipeToServer> STREAM_CODEC =
            net.minecraft.network.codec.StreamCodec.of(
                    (buf, packet) -> encode(packet, buf), PacketSelectThaumotoriumRecipeToServer::decode);

    @Override
    public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
        return TYPE;
    }
    private final long pos;
    private final int recipeHash;






    public PacketSelectThaumotoriumRecipeToServer(Player player, BlockPos pos, int recipeHash) {
        this.pos = pos.asLong();
        this.recipeHash = recipeHash;
    }

    private PacketSelectThaumotoriumRecipeToServer(long pos, int recipeHash) {
        this.pos = pos;
        this.recipeHash = recipeHash;
    }

     
    public static void encode(PacketSelectThaumotoriumRecipeToServer packet, RegistryFriendlyByteBuf buf) {
        buf.writeLong(packet.pos);
        buf.writeInt(packet.recipeHash);
    }

     
    public static PacketSelectThaumotoriumRecipeToServer decode(RegistryFriendlyByteBuf buf) {
        return new PacketSelectThaumotoriumRecipeToServer(buf.readLong(), buf.readInt());
    }

     
    public void handle(net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        PacketSelectThaumotoriumRecipeToServer packet = this;
        ctx.enqueueWork(() -> {
            Player player = ctx.player();
            if (player == null) return;
            applySelection(player, BlockPos.of(packet.pos), packet.recipeHash);
        });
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
        if (level == null || level.isClientSide()) return false;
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
