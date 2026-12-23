package arcaneresearch.api.capabilities;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraftforge.common.util.INBTSerializable;
import arcaneresearch.api.util.FluxRiftReconstructor;

/**
 * Default {@link IRiftJar} implementation: the complete state of the stored
 * rift (geometry, instability, collapse flag, age and the last update time)
 * plus the NBT format shared by the block entity and the dropped item.
 *
 * <p>Stability is clamped to {@link IRiftState#MIN_STABILITY} ..
 * {@link IRiftState#MAX_STABILITY}, the same range as the live rift entity, and
 * recovers by one point per {@link #RECOVERY_INTERVAL} elapsed ticks towards
 * zero. Only the <em>elapsed</em> time may be used for that: adding the
 * absolute world time (as the original 1.12.2 code did) makes any negative
 * stability snap back to zero after the first interval.</p>
 */
public class RiftJar implements IRiftJar, INBTSerializable<CompoundTag> {
    /** Ticks between two stability recovery points. */
    public static final int RECOVERY_INTERVAL = 100;
    /** Stability drained per voided item. */
    public static final float STABILITY_PER_ITEM = 3.0f;
    public static final float MIN_STABILITY = IRiftState.MIN_STABILITY;
    public static final float MAX_STABILITY = IRiftState.MAX_STABILITY;

    protected FluxRiftReconstructor rift;
    protected float stability;
    protected boolean collapsing;
    protected int age;
    /** Game time of the last stability change / recovery step. */
    protected long lastUpdate;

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

    /**
     * Replaces the stored rift. As in the original, the container's
     * instability survives the replacement (it belongs to the jar), while the
     * collapse flag and the age describe the new rift and are reset.
     */
    @Override
    public void setRift(FluxRiftReconstructor newRift) {
        this.rift = newRift;
        this.collapsing = false;
        this.age = 0;
    }

    @Override
    public int getRiftSeed() {
        return rift != null ? rift.getRiftSeed() : 0;
    }

    @Override
    public int getRiftSize() {
        return rift != null ? rift.getRiftSize() : 0;
    }

    @Override
    public float getRiftStability() {
        return stability;
    }

    @Override
    public void setRiftStability(float newStability) {
        this.stability = Math.max(Math.min(newStability, MAX_STABILITY), MIN_STABILITY);
    }

    @Override
    public void addRiftStability(float amount) {
        setRiftStability(stability + amount);
    }

    @Override
    public boolean isCollapsing() {
        return collapsing;
    }

    @Override
    public void setCollapsing(boolean collapsing) {
        this.collapsing = collapsing;
    }

    @Override
    public int getRiftAge() {
        return age;
    }

    @Override
    public void setRiftAge(int age) {
        this.age = Math.max(age, 0);
    }

    public long getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(long lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public boolean tick(long gameTime) {
        if (hasRift() && age < Integer.MAX_VALUE) {
            age++;
        }
        if (lastUpdate <= 0L || gameTime < lastUpdate) {
            // No anchor yet (freshly loaded legacy save) or the clock went
            // backwards: re-anchor instead of recovering a bogus amount.
            lastUpdate = gameTime;
            return false;
        }
        long elapsed = gameTime - lastUpdate;
        if (elapsed < RECOVERY_INTERVAL) {
            return false;
        }
        long steps = elapsed / RECOVERY_INTERVAL;
        // Keep the remainder so recovery owns exactly the elapsed intervals.
        lastUpdate += steps * RECOVERY_INTERVAL;
        if (stability >= 0.0f) {
            return false;
        }
        float before = stability;
        setRiftStability(Math.min(0.0f, stability + steps));
        return stability != before;
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        if (rift != null) {
            tag.putInt("seed", rift.getRiftSeed());
            tag.putInt("size", rift.getRiftSize());
        }
        tag.putFloat("stability", stability);
        tag.putBoolean("collapse", collapsing);
        tag.putInt("age", age);
        tag.putLong("lastStabUpdate", lastUpdate);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        if (nbt == null) {
            return;
        }
        this.rift = new FluxRiftReconstructor(nbt.getInt("seed"), nbt.getInt("size"));
        // Older saves stored stability as an int (and the item as seed/size only).
        float stored = 0.0f;
        if (nbt.contains("stability", Tag.TAG_FLOAT)) {
            stored = nbt.getFloat("stability");
        } else if (nbt.contains("stability", Tag.TAG_INT)) {
            stored = nbt.getInt("stability");
        }
        this.stability = Math.max(Math.min(stored, MAX_STABILITY), MIN_STABILITY);
        this.collapsing = nbt.getBoolean("collapse");
        this.age = Math.max(nbt.getInt("age"), 0);
        this.lastUpdate = nbt.getLong("lastStabUpdate");
    }
}
