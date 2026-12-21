package arcaneresearch.client.renderers.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Трекер кончика: слоты рук, владелец, источник и окно валидности")
class WandTipTrackerTest {

    private static final float EPS = 1.0E-5F;

    private long now = 1_000L;
    private final WandTipTracker tracker = new WandTipTracker(() -> this.now);

    private static Matrix4f translate(float x, float y, float z) {
        return new Matrix4f().translate(x, y, z);
    }

    @Test
    @DisplayName("правая и левая руки хранятся в разных слотах")
    void capturesAreStoredPerArm() {
        Object owner = new Object();
        this.tracker.capture(owner, HumanoidArm.RIGHT, WandTipTracker.Source.HAND,
                translate(1.0F, 2.0F, 3.0F), 0.0F, 0.0F, 0.0F, null);
        this.tracker.capture(owner, HumanoidArm.LEFT, WandTipTracker.Source.HAND,
                translate(-1.0F, -2.0F, -3.0F), 0.0F, 0.0F, 0.0F, null);

        Vector3f out = new Vector3f();
        assertTrue(this.tracker.project(HumanoidArm.RIGHT, owner, 0.0F, 0.0F, 0.0F, out));
        assertEquals(1.0F, out.x, EPS);
        assertEquals(2.0F, out.y, EPS);
        assertEquals(3.0F, out.z, EPS);

        assertTrue(this.tracker.project(HumanoidArm.LEFT, owner, 0.0F, 0.0F, 0.0F, out));
        assertEquals(-1.0F, out.x, EPS);
        assertEquals(-2.0F, out.y, EPS);
        assertEquals(-3.0F, out.z, EPS);
    }

    @Test
    @DisplayName("другой владелец не может прочитать чужой захват")
    void projectRejectsAnotherOwner() {
        Object owner = new Object();
        this.tracker.capture(owner, HumanoidArm.RIGHT, WandTipTracker.Source.HAND,
                translate(1.0F, 2.0F, 3.0F), 0.0F, 0.0F, 0.0F, null);
        assertFalse(this.tracker.project(HumanoidArm.RIGHT, new Object(),
                0.0F, 0.0F, 0.0F, new Vector3f()));
        assertTrue(this.tracker.project(HumanoidArm.RIGHT, owner, 0.0F, 0.0F, 0.0F, new Vector3f()));
    }

    @Test
    @DisplayName("окно 250 мс: на границе валидно, на миллисекунду позже - нет")
    void captureExpiresAfterTheTimeWindow() {
        Object owner = new Object();
        this.tracker.capture(owner, HumanoidArm.RIGHT, WandTipTracker.Source.HAND,
                new Matrix4f(), 0.0F, 0.0F, 0.0F, null);

        this.now += WandTipTracker.MAX_AGE_NS;
        assertTrue(this.tracker.project(HumanoidArm.RIGHT, owner, 0.0F, 0.0F, 0.0F, new Vector3f()));

        this.now += 1L;
        assertFalse(this.tracker.project(HumanoidArm.RIGHT, owner, 0.0F, 0.0F, 0.0F, new Vector3f()));
    }

    @Test
    @DisplayName("invalidate сбрасывает оба слота")
    void invalidateDropsCaptures() {
        Object owner = new Object();
        this.tracker.capture(owner, HumanoidArm.RIGHT, WandTipTracker.Source.HAND,
                new Matrix4f(), 0.0F, 0.0F, 0.0F, null);
        this.tracker.capture(owner, HumanoidArm.LEFT, WandTipTracker.Source.HAND,
                new Matrix4f(), 0.0F, 0.0F, 0.0F, null);
        this.tracker.invalidate();
        assertFalse(this.tracker.project(HumanoidArm.RIGHT, owner, 0.0F, 0.0F, 0.0F, new Vector3f()));
        assertFalse(this.tracker.project(HumanoidArm.LEFT, owner, 0.0F, 0.0F, 0.0F, new Vector3f()));
    }

    @Test
    @DisplayName("последний захват выигрывает: модель уточняет руку")
    void lastCaptureWins() {
        Object owner = new Object();
        this.tracker.capture(owner, HumanoidArm.RIGHT, WandTipTracker.Source.HAND,
                translate(1.0F, 0.0F, 0.0F), 0.0F, 0.0F, 0.0F, null);
        assertEquals(WandTipTracker.Source.HAND, this.tracker.source(HumanoidArm.RIGHT, owner));
        this.tracker.capture(owner, HumanoidArm.RIGHT, WandTipTracker.Source.MODEL,
                translate(2.0F, 0.0F, 0.0F), 0.0F, 0.0F, 0.0F, null);

        Vector3f out = new Vector3f();
        assertTrue(this.tracker.project(HumanoidArm.RIGHT, owner, 0.0F, 0.0F, 0.0F, out));
        assertEquals(2.0F, out.x, EPS);
        assertEquals(WandTipTracker.Source.MODEL, this.tracker.source(HumanoidArm.RIGHT, owner));
        assertNull(this.tracker.source(HumanoidArm.RIGHT, new Object()));
    }

    @Test
    @DisplayName("смещение пробы прибавляется до проекции")
    void probeDeltaIsAddedBeforeProjection() {
        Object owner = new Object();
        this.tracker.capture(owner, HumanoidArm.RIGHT, WandTipTracker.Source.HAND,
                translate(1.0F, 2.0F, 3.0F), 0.5F, 0.25F, -0.5F, null);

        Vector3f out = new Vector3f();
        assertTrue(this.tracker.project(HumanoidArm.RIGHT, owner, 0.1F, 0.2F, 0.3F, out));
        assertEquals(1.6F, out.x, EPS);
        assertEquals(2.45F, out.y, EPS);
        assertEquals(2.8F, out.z, EPS);
    }

    @Test
    @DisplayName("снимок состояния руки читается только владельцем")
    void snapshotIsOwnerGuarded() {
        Object owner = new Object();
        this.tracker.capture(owner, HumanoidArm.RIGHT, WandTipTracker.Source.HAND,
                new Matrix4f(), 0.0F, 0.0F, 0.0F,
                new WandTipTracker.Snapshot(0.3F, 0.7F, 1.0F, null));

        WandTipTracker.Snapshot snapshot = this.tracker.snapshot(HumanoidArm.RIGHT, owner);
        assertNotNull(snapshot);
        assertEquals(0.3F, snapshot.equip(), EPS);
        assertEquals(0.7F, snapshot.swing(), EPS);
        assertEquals(1.0F, snapshot.mirror(), EPS);
        assertNull(this.tracker.snapshot(HumanoidArm.RIGHT, new Object()));
    }

    @Test
    @DisplayName("захват модели без снимка не затирает состояние руки")
    void modelCaptureKeepsTheHandSnapshot() {
        Object owner = new Object();
        this.tracker.capture(owner, HumanoidArm.RIGHT, WandTipTracker.Source.HAND,
                new Matrix4f(), 0.0F, 0.0F, 0.0F,
                new WandTipTracker.Snapshot(0.3F, 0.7F, 1.0F, null));
        this.tracker.capture(owner, HumanoidArm.RIGHT, WandTipTracker.Source.MODEL,
                new Matrix4f(), 0.0F, 0.0F, 0.0F, null);

        WandTipTracker.Snapshot snapshot = this.tracker.snapshot(HumanoidArm.RIGHT, owner);
        assertNotNull(snapshot);
        assertEquals(0.3F, snapshot.equip(), EPS);
        assertEquals(0.7F, snapshot.swing(), EPS);
    }

    @Test
    @DisplayName("смена владельца стирает снимок прошлого игрока")
    void newOwnerClearsTheOldSnapshot() {
        Object first = new Object();
        Object second = new Object();
        this.tracker.capture(first, HumanoidArm.RIGHT, WandTipTracker.Source.HAND,
                new Matrix4f(), 0.0F, 0.0F, 0.0F,
                new WandTipTracker.Snapshot(0.3F, 0.7F, 1.0F, null));
        this.tracker.capture(second, HumanoidArm.RIGHT, WandTipTracker.Source.HAND,
                new Matrix4f(), 0.0F, 0.0F, 0.0F, null);

        assertNull(this.tracker.snapshot(HumanoidArm.RIGHT, first));
        assertNull(this.tracker.snapshot(HumanoidArm.RIGHT, second));
    }
}
