package arcaneresearch.api.internal;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class WorldCoordinates implements Comparable<WorldCoordinates> {
    // TODO: Mutable public fields, yet instances are keys in ConcurrentHashMap (EssentiaHandler);
    //  mutating a key after insertion breaks lookups. Make them final/private or drop the setters.
    public BlockPos pos;
    public String dim;

    public WorldCoordinates() {
        this.pos = BlockPos.ZERO;
        this.dim = Level.OVERWORLD.location().toString();
    }

    public WorldCoordinates(BlockPos pos, String dim) {
        this.pos = pos;
        this.dim = dim;
    }

    public WorldCoordinates(BlockPos pos, ResourceKey<Level> dimension) {
        this.pos = pos;
        this.dim = dimension.location().toString();
    }

    public WorldCoordinates(BlockPos pos, Level level) {
        this.pos = pos;
        this.dim = level.dimension().location().toString();
    }

    public WorldCoordinates(BlockEntity tile) {
        this.pos = tile.getBlockPos();
        this.dim = tile.getLevel() != null ?
                tile.getLevel().dimension().location().toString() :
                Level.OVERWORLD.location().toString();
    }

    public WorldCoordinates(WorldCoordinates other) {
        this.pos = other.pos;
        this.dim = other.dim;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof WorldCoordinates other)) {
            return false;
        }
        return pos.equals(other.pos) && dim.equals(other.dim);
    }

    @Override
    public int hashCode() {
        return pos.hashCode() ^ dim.hashCode();
    }

    // TODO: Public duplicate of compareTo (which only delegates here) and unused outside the class;
    //  implement compareTo directly or make this private.
    public int compareWorldCoordinate(WorldCoordinates other) {
        if (!dim.equals(other.dim)) {
            return dim.compareTo(other.dim);
        }
        return pos.compareTo(other.pos);
    }

    public void set(BlockPos pos, String dim) {
        this.pos = pos;
        this.dim = dim;
    }

    public void set(BlockPos pos, Level level) {
        this.pos = pos;
        this.dim = level.dimension().location().toString();
    }

    public double getDistanceSquared(BlockPos other) {
        return pos.distSqr(other);
    }

    // TODO: Ignores other.dim, so cross-dimension distance is computed as if both were in one world;
    //  check dimension equality or rename. The method is also unused in the repo.
    public double getDistanceSquaredToWorldCoordinates(WorldCoordinates other) {
        return getDistanceSquared(other.pos);
    }

    @Override
    public int compareTo(WorldCoordinates other) {
        return compareWorldCoordinate(other);
    }

    public void readNBT(CompoundTag nbt) {
        int x = nbt.getInt("w_x");
        int y = nbt.getInt("w_y");
        int z = nbt.getInt("w_z");
        pos = new BlockPos(x, y, z);
        dim = nbt.getString("w_d");
        if (dim.isEmpty()) {
            dim = Level.OVERWORLD.location().toString();
        }
    }

    public void writeNBT(CompoundTag nbt) {
        nbt.putInt("w_x", pos.getX());
        nbt.putInt("w_y", pos.getY());
        nbt.putInt("w_z", pos.getZ());
        nbt.putString("w_d", dim);
    }

    @Override
    public String toString() {
        return "WorldCoordinates{" + pos.toShortString() + " in " + dim + "}";
    }
}
