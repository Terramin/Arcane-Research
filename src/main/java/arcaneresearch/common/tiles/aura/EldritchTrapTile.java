package arcaneresearch.common.tiles.aura;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.PacketDistributor;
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
        if (level == null || level.isClientSide || count-- > 0) {
            return;
        }

        // TC 1.7.10 TileEldritchTrap: 10-34 tick cooldown, nearest player within 3.0, no LOS check.
        count = 10 + level.random.nextInt(25);
        double cx = worldPosition.getX() + 0.5D;
        double cy = worldPosition.getY() + 0.5D;
        double cz = worldPosition.getZ() + 0.5D;
        ServerPlayer p = (ServerPlayer) level.getNearestPlayer(cx, cy, cz, 3.0D, e -> e instanceof ServerPlayer sp && sp.isAlive() && !sp.isSpectator());
        if (p == null) {
            return;
        }

        p.hurt(level.damageSources().magic(), 2.0F);
        // TC targets eye position: boundingBox.minY + eyeHeight.
        float tx = (float) p.getX();
        float ty = (float) (p.getBoundingBox().minY + p.getEyeHeight());
        float tz = (float) p.getZ();
        PacketHandler.INSTANCE.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(
                        cx, cy, cz, 32.0D, level.dimension())),
                new PacketFXBlockZap((float) cx, (float) cy, (float) cz, tx, ty, tz));

        // TC: if (rand.nextBoolean()) addWarp 1+rand.nextInt(2) TEMPORARY.
        if (level.random.nextBoolean()) {
            ArcaneresearchApi.internalMethods.addWarpToPlayer(p, 1 + level.random.nextInt(2), IPlayerWarp.EnumWarpType.TEMPORARY);
        }
    }
}
