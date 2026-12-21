package arcaneresearch.common.lib.scan;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/**
 * The world queries {@link ScanResolver} needs, isolated so the priority and
 * tolerance rules are pure and testable without a running game.
 *
 * <p>The production implementation is {@link ScanResolver.LevelProbe}; tests
 * provide a fake.</p>
 */
public interface ScanProbe {

    /** The entity under the crosshair within {@code range}, or null. */
    @Nullable
    Entity pointedEntity(double range, float padding);

    /** The solid block under the crosshair within {@code range}, or null. */
    @Nullable
    BlockPos pointedBlock(double range);

    /** True when this block is a research note table (never scanned). */
    boolean isNoteTable(BlockPos pos);

    /** True when this block holds an aura node block entity. */
    boolean isNode(BlockPos pos);

    /** True when the player is looking up ({@code xRot <= 0}). */
    boolean lookingUp();

    /** True when the player can see the sky above their head. */
    boolean canSeeSky();

    /** True when the current dimension is the overworld. */
    boolean isOverworld();
}
