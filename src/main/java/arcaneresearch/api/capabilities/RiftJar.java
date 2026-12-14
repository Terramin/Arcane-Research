package arcaneresearch.api.capabilities;

import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.util.INBTSerializable;
import arcaneresearch.api.util.FluxRiftReconstructor;

/**
 * Default {@link IRiftJar} implementation: just a rift plus the NBT format
 * used by both the block entity and the dropped item ({@code seed}/{@code size}).
 */
public class RiftJar implements IRiftJar, INBTSerializable<CompoundTag> {
    protected FluxRiftReconstructor rift;

    public RiftJar() {
        this(0, 0);
    }

    public RiftJar(int seed, int size) {
        this.rift = new FluxRiftReconstructor(seed, size);
    }

    @Override
    public boolean hasRift() {
        return rift != null && rift.getRiftSize() > 0;
    }

    @Override
    public FluxRiftReconstructor getRift() {
        return rift;
    }

    @Override
    public void setRift(FluxRiftReconstructor newRift) {
        this.rift = newRift;
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        if (rift != null) {
            tag.putInt("seed", rift.getRiftSeed());
            tag.putInt("size", rift.getRiftSize());
        }
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        if (nbt == null) {
            return;
        }
        this.rift = new FluxRiftReconstructor(nbt.getInt("seed"), nbt.getInt("size"));
    }
}
