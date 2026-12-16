package arcaneresearch.common.tiles.aura;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.PacketDistributor;
import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.api.capabilities.IPlayerWarp;
import arcaneresearch.common.lib.network.PacketHandler;
import arcaneresearch.common.lib.network.fx.PacketFXBlockZap;
import arcaneresearch.common.tiles.TileArcaneresearch;

public class EldritchTrapTile extends TileArcaneresearch {
    private int count = 20;

    public EldritchTrapTile(BlockEntityType<?> tileType, BlockPos pos, BlockState state) {
        super(tileType, pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, EldritchTrapTile tile) {
        tile.serverTick();
    }

    private void serverTick() {
        if (level == null || level.isClientSide() || count-- > 0) {
            return;
        }


        count = 10 + level.getRandom().nextInt(25);
        double cx = worldPosition.getX() + 0.5D;
        double cy = worldPosition.getY() + 0.5D;
        double cz = worldPosition.getZ() + 0.5D;
        ServerPlayer p = (ServerPlayer) level.getNearestPlayer(cx, cy, cz, 3.0D, e -> e instanceof ServerPlayer sp && sp.isAlive() && !sp.isSpectator());
        if (p == null) {
            return;
        }

        p.hurtOrSimulate(level.damageSources().magic(), 2.0F);

        float tx = (float) p.getX();
        float ty = (float) (p.getBoundingBox().minY + p.getEyeHeight());
        float tz = (float) p.getZ();
        PacketHandler.sendToNear(new PacketFXBlockZap((float) cx, (float) cy, (float) cz, tx, ty, tz),
                new arcaneresearch.common.lib.network.PacketHandler.TargetPoint(
                        cx, cy, cz, 32.0D, level.dimension()));


        if (level.getRandom().nextBoolean()) {
            ArcaneresearchApi.internalMethods.addWarpToPlayer(p, 1 + level.getRandom().nextInt(2), IPlayerWarp.EnumWarpType.TEMPORARY);
        }
    }
}
