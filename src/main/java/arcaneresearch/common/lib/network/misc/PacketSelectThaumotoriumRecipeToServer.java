package arcaneresearch.common.lib.network.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import arcaneresearch.api.crafting.CrucibleRecipe;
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
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player == null) return;
            Level level = player.level();
            BlockPos bp = BlockPos.of(packet.pos);
            if (level == null || bp == null) return;
            BlockEntity be = level.getBlockEntity(bp);
            if (!(be instanceof TileThaumatorium thaumatorium)) return;
            boolean flag = false;
            int i = 0;
            for (int idx = 0; idx < thaumatorium.recipeHash.size(); idx++) {
                if (packet.recipeHash == thaumatorium.recipeHash.get(idx)) {
                    thaumatorium.recipeEssentia.remove(idx);
                    thaumatorium.recipePlayer.remove(idx);
                    thaumatorium.recipeHash.remove(idx);
                    thaumatorium.clearCurrentRecipe();
                    flag = true;
                    break;
                }
                i++;
            }
            if (!flag && arcaneresearch.common.tiles.crafting.ThaumatoriumRules.canAddRecipe(
                    thaumatorium.recipeHash.size(), thaumatorium.maxRecipes)) {
                for (CrucibleRecipe cr : thaumatorium.recipes) {
                    if (cr.hash == packet.recipeHash) {
                        thaumatorium.recipeEssentia.add(cr.getAspects().copy());
                        thaumatorium.recipePlayer.add(player.getName().getString());
                        thaumatorium.recipeHash.add(cr.hash);
                        flag = true;
                        break;
                    }
                }
            }
            if (flag) {
                thaumatorium.setChanged();
                thaumatorium.syncTile(false);
            }
        });
    }
}
