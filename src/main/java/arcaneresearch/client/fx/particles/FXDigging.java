package arcaneresearch.client.fx.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import arcaneresearch.client.fx.ParticleRenderType;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class FXDigging extends TerrainParticle {
    public FXDigging(ClientLevel level, double x, double y, double z,
                     double vx, double vy, double vz, BlockState state) {
        super(level, x, y, z, vx, vy, vz, state);
    }

    public FXDigging(ClientLevel level, double x, double y, double z,
                     double vx, double vy, double vz, BlockState state, BlockPos pos) {
        super(level, x, y, z, vx, vy, vz, state);
        this.updateSprite(state, pos);
    }

    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.TERRAIN_SHEET;
    }
}
