package arcaneresearch.client.renderers.item;

import java.util.function.LongSupplier;

import javax.annotation.Nullable;

import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector4f;

/**
 * Per-hand cache of the last wand-tip pose captured while the wand was rendered.
 *
 * <p>Every slot stores the pose matrix, the probe point (in the hand frame), the
 * source that wrote it, the {@link Snapshot} of the hand state at capture time and
 * the owner (the {@code LocalPlayer} instance) that captured it. The owner guard
 * makes a matrix from another player or another world unusable instead of drawing
 * the beam at a stale position.
 *
 * <p><b>Thread contract:</b> render thread only. {@link #capture} runs while the
 * hand/item is submitted and {@link #project} runs while effects are drawn in the
 * same frame. The slots (including their scratch objects) are never touched from
 * another thread.
 *
 * <p><b>Validity is time based:</b> the hand is not captured every frame (it can be
 * hidden by the item renderer), so a capture stays valid for {@link #MAX_AGE_NS}.
 * Do not turn this into a frame stamp check without in-game verification.
 */
public final class WandTipTracker {

    /** How long a capture stays usable, in nanoseconds. */
    public static final long MAX_AGE_NS = 250_000_000L;

    /**
     * Where a probe came from. Declaration order is the priority order:
     * {@link #MODEL} is the exact submitted model tip, {@link #HAND} is the
     * approximate hand probe. Captures overwrite each other in call order, which
     * in the render pipeline means the model probe wins when both run.
     */
    public enum Source {
        HAND,
        MODEL
    }

    /** Hand state at capture time, replacing the old {@code lastEquip/lastSwing} statics. */
    public record Snapshot(float equip, float swing, float mirror, ItemStack stack) {
    }

    private static final WandTipTracker INSTANCE = new WandTipTracker(System::nanoTime);

    private final LongSupplier clock;
    private final Slot[] slots = {new Slot(), new Slot()};

    WandTipTracker(LongSupplier clock) {
        this.clock = clock;
    }

    public static WandTipTracker instance() {
        return INSTANCE;
    }

    private static int index(HumanoidArm arm) {
        return arm == HumanoidArm.RIGHT ? 0 : 1;
    }

    private Slot slot(HumanoidArm arm) {
        return this.slots[index(arm)];
    }

    /**
     * Stores a captured probe. {@code owner} identifies the requesting player
     * (normally the {@code LocalPlayer}; tests use a plain token). A null
     * {@code snapshot} keeps the previous hand state, which is what the model
     * capture does: it only refines the matrix and the probe.
     */
    public void capture(Object owner, HumanoidArm arm, Source source, Matrix4fc matrix,
                        float probeX, float probeY, float probeZ, @Nullable Snapshot snapshot) {
        Slot slot = slot(arm);
        if (slot.owner != owner) {
            slot.snapshot = null;
        }
        slot.owner = owner;
        slot.matrix.set(matrix);
        slot.probeX = probeX;
        slot.probeY = probeY;
        slot.probeZ = probeZ;
        slot.source = source;
        slot.stamp = this.clock.getAsLong();
        slot.valid = true;
        if (snapshot != null) {
            slot.snapshot = snapshot;
        }
    }

    /**
     * Transforms {@code (probe + delta)} through the captured matrix.
     *
     * @return false when the slot is stale or was captured for another owner
     */
    public boolean project(HumanoidArm arm, Object owner, float dx, float dy, float dz, Vector3f out) {
        Slot slot = slot(arm);
        if (!this.fresh(slot) || slot.owner != owner) {
            return false;
        }
        slot.scratch.set(slot.probeX + dx, slot.probeY + dy, slot.probeZ + dz, 1.0F);
        slot.matrix.transform(slot.scratch);
        out.set(slot.scratch.x, slot.scratch.y, slot.scratch.z);
        return true;
    }

    /**
     * Hand state stored by the last capture for {@code owner}, or null when the
     * slot belongs to someone else. The snapshot is intentionally not age checked:
     * it is the same "last known" state the old statics provided.
     */
    @Nullable
    public Snapshot snapshot(HumanoidArm arm, Object owner) {
        Slot slot = slot(arm);
        return slot.owner == owner ? slot.snapshot : null;
    }

    /** True when the slot has a fresh capture for {@code owner}. */
    public boolean fresh(HumanoidArm arm, Object owner) {
        Slot slot = slot(arm);
        return slot.owner == owner && this.fresh(slot);
    }

    /** Source of the last capture for {@code owner}, or null for another owner. */
    @Nullable
    public Source source(HumanoidArm arm, Object owner) {
        Slot slot = slot(arm);
        return slot.owner == owner ? slot.source : null;
    }

    /** Drops every capture; call when leaving the world. */
    public void invalidate() {
        for (Slot slot : this.slots) {
            slot.valid = false;
            slot.owner = null;
            slot.snapshot = null;
        }
    }

    /**
     * 26.4 first-person hand poses are pre-multiplied with the inverse camera
     * rotation by {@code GameRenderer}; this undoes it so captures live in the same
     * camera-relative space the probe offsets were tuned in.
     *
     * <p>The returned matrix is this slot's scratch: copy it before the next call
     * for the same arm. Callers capture immediately, so no copy escapes.
     */
    Matrix4fc toCameraSpace(HumanoidArm arm, Matrix4fc pose, Quaternionfc cameraRotation) {
        Slot slot = slot(arm);
        cameraRotation.conjugate(slot.conjugate);
        return slot.normalize.rotation(slot.conjugate).mul(pose);
    }

    private boolean fresh(Slot slot) {
        return slot.valid && this.clock.getAsLong() - slot.stamp <= MAX_AGE_NS;
    }

    /** One hand. All mutable state, including scratch, is confined to the render thread. */
    private static final class Slot {
        private final Matrix4f matrix = new Matrix4f();
        private final Matrix4f normalize = new Matrix4f();
        private final Quaternionf conjugate = new Quaternionf();
        private final Vector4f scratch = new Vector4f();
        private Object owner;
        private float probeX;
        private float probeY = 1.16F;
        private float probeZ;
        private Source source = Source.HAND;
        private long stamp;
        private boolean valid;
        private Snapshot snapshot;
    }
}
