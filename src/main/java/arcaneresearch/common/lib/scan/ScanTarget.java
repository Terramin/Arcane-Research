package arcaneresearch.common.lib.scan;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * One immutable thing the thaumometer is aimed at.
 *
 * <p>This is the single target model of the scan pipeline: the held-item
 * steady key, the client study timer, the server validation and the HUD all
 * speak {@link ScanTarget} instead of loose {@code (kind, pos, entity)}
 * triples.</p>
 *
 * <p>Invariants:</p>
 * <ul>
 *   <li>{@link #steadyKey()} is deterministic for a target and is what the
 *       study timer compares between ticks; it is never a wallet key.</li>
 *   <li>A target never carries data for another kind (a block target has no
 *       entity, an entity target has no position).</li>
 * </ul>
 */
public final class ScanTarget {
    /** Steady key of the sky target, kept from the original item code. */
    public static final String SKY_KEY = "SKY";

    private static final ScanTarget NONE = new ScanTarget(ScanKind.NONE, null, null);

    private final ScanKind kind;
    @Nullable
    private final BlockPos pos;
    @Nullable
    private final Entity entity;

    private ScanTarget(ScanKind kind, @Nullable BlockPos pos, @Nullable Entity entity) {
        this.kind = kind == null ? ScanKind.NONE : kind;
        this.pos = pos;
        this.entity = entity;
    }

    public static ScanTarget none() {
        return NONE;
    }

    public static ScanTarget block(BlockPos pos) {
        return pos == null ? NONE : new ScanTarget(ScanKind.BLOCK, pos, null);
    }

    public static ScanTarget node(BlockPos pos) {
        return pos == null ? NONE : new ScanTarget(ScanKind.NODE, pos, null);
    }

    public static ScanTarget entity(Entity entity) {
        return entity == null ? NONE : new ScanTarget(ScanKind.ENTITY, null, entity);
    }

    public static ScanTarget sky() {
        return new ScanTarget(ScanKind.SKY, null, null);
    }

    public ScanKind kind() {
        return kind;
    }

    @Nullable
    public BlockPos pos() {
        return pos;
    }

    @Nullable
    public Entity entity() {
        return entity;
    }

    public boolean isNone() {
        return kind == ScanKind.NONE;
    }

    public boolean isSky() {
        return kind == ScanKind.SKY;
    }

    /**
     * Identity key used by the client study timer (and the held-item use
     * animation) to detect that the aimed target changed. Matches the
     * historical keys exactly: {@code E:<id>}, {@code B:<x,y,z>},
     * {@code N:<x,y,z>}, {@code SKY} and the empty string for none.
     */
    public String steadyKey() {
        return switch (kind) {
            case BLOCK -> pos == null ? "" : "B:" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
            case NODE -> pos == null ? "" : "N:" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
            case ENTITY -> entity == null ? "" : "E:" + entity.getId();
            case SKY -> SKY_KEY;
            default -> "";
        };
    }

    /**
     * The object handed to the {@link arcaneresearch.api.research.IScanThing}
     * registry: the entity, the block position, or {@code null} for sky/none
     * (the sky scan things recognise a null object).
     */
    @Nullable
    public Object scanObject() {
        return switch (kind) {
            case ENTITY -> entity;
            case BLOCK, NODE -> pos;
            default -> null;
        };
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ScanTarget other) || kind != other.kind) {
            return false;
        }
        if (kind == ScanKind.ENTITY) {
            return entity != null && other.entity != null
                    && entity.getId() == other.entity.getId();
        }
        return Objects.equals(pos, other.pos);
    }

    @Override
    public int hashCode() {
        return kind == ScanKind.ENTITY
                ? Objects.hash(kind, entity == null ? 0 : entity.getId())
                : Objects.hash(kind, pos);
    }

    @Override
    public String toString() {
        return "ScanTarget[" + kind + (pos != null ? " " + pos : "")
                + (entity != null ? " " + entity.getId() : "") + "]";
    }
}
