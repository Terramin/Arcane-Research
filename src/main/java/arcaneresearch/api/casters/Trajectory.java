package arcaneresearch.api.casters;

import net.minecraft.world.phys.Vec3;

import java.util.Objects;

public class Trajectory {
    public Vec3 source;
    public Vec3 direction;

    public Trajectory(Vec3 source, Vec3 direction) {
        this.source = Objects.requireNonNull(source, "source");
        this.direction = Objects.requireNonNull(direction, "direction");
    }

    public Vec3 getPoint(double distance) {
        return source.add(direction.scale(distance));
    }
}
