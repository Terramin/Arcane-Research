package arcaneresearch.common.lib.scan;

import arcaneresearch.common.lib.aura.INode;
import arcaneresearch.discovered.table.HexNoteTableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * The one scan-target resolution of the mod.
 *
 * <p>Priority is explicit and identical on client and server:</p>
 * <ol>
 *   <li>{@link ScanKind#ENTITY} - a pointed entity within {@link #RANGE};</li>
 *   <li>{@link ScanKind#NODE} or {@link ScanKind#BLOCK} - the first solid
 *       block within {@link #RANGE} (note tables resolve to
 *       {@link ScanKind#NONE} because they are studied, not scanned);</li>
 *   <li>{@link ScanKind#SKY} - nothing in reach, looking up, open sky and
 *       overworld only;</li>
 *   <li>{@link ScanKind#NONE}.</li>
 * </ol>
 *
 * <p>Tolerances are the historical ones: {@link #RANGE} = 9 blocks, entity
 * ray expansion 1.0, entity padding 0 (5 for the highlight ray), highlight
 * range 16. Sky angle tolerances live in {@link ScanSkyAngles}.</p>
 *
 * <p>Invariant: the client (study timer, lens) and the server (validation)
 * resolve with the same method, so a packet can always be checked by
 * re-resolving the same target server-side.</p>
 */
public final class ScanResolver {

    /** Interaction range of the thaumometer, kept from the original item. */
    public static final double RANGE = 9.0D;
    /** Range of the ambient scannable highlight, kept from the original. */
    public static final double HIGHLIGHT_RANGE = 16.0D;
    /** Entity ray expansion passed to the pointed-entity search. */
    public static final double ENTITY_EXPAND = 1.0D;
    /** Entity padding of the precise scan ray. */
    public static final float ENTITY_PADDING = 0.0F;
    /** Entity padding of the highlight ray. */
    public static final float HIGHLIGHT_PADDING = 5.0F;

    private ScanResolver() {
    }

    /** Full resolution, including the sky. */
    public static ScanTarget resolve(ScanProbe probe) {
        return resolve(probe, true);
    }

    /**
     * Resolves a target with the documented priority.
     *
     * @param allowSky false for the aspect-wallet study path, which has no
     *                 sky reward (the celestial research is handled by the
     *                 held-item use path)
     */
    public static ScanTarget resolve(@Nullable ScanProbe probe, boolean allowSky) {
        if (probe == null) {
            return ScanTarget.none();
        }
        Entity pointed = probe.pointedEntity(RANGE, ENTITY_PADDING);
        if (pointed != null) {
            return ScanTarget.entity(pointed);
        }
        BlockPos block = probe.pointedBlock(RANGE);
        if (block != null) {
            if (probe.isNoteTable(block)) {
                return ScanTarget.none();
            }
            if (probe.isNode(block)) {
                return ScanTarget.node(block);
            }
            return ScanTarget.block(block);
        }
        if (allowSky && probe.lookingUp() && probe.canSeeSky() && probe.isOverworld()) {
            return ScanTarget.sky();
        }
        return ScanTarget.none();
    }

    /** Full resolution for a live level/player (client and server). */
    public static ScanTarget resolve(Level level, Player player) {
        return resolve(new LevelProbe(level, player));
    }

    /**
     * Resolution for the aspect-wallet study path: like {@link #resolve}
     * but the sky is not a wallet target.
     */
    public static ScanTarget resolveStudy(Level level, Player player) {
        return resolve(new LevelProbe(level, player), false);
    }

    @Nullable
    public static BlockHitResult blockRay(Level level, Player player, double range) {
        return ScanPlatform.blockRay(level, player, range);
    }

    /** Production probe backed by the real level and the platform seam. */
    public static final class LevelProbe implements ScanProbe {
        private final Level level;
        private final Player player;

        public LevelProbe(Level level, Player player) {
            this.level = level;
            this.player = player;
        }

        @Override
        public @Nullable Entity pointedEntity(double range, float padding) {
            return ScanPlatform.pointedEntity(level, player, range, padding);
        }

        @Override
        public @Nullable BlockPos pointedBlock(double range) {
            BlockHitResult hit = ScanPlatform.blockRay(level, player, range);
            if (hit == null || hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) {
                return null;
            }
            BlockPos pos = hit.getBlockPos();
            return level.isEmptyBlock(pos) ? null : pos;
        }

        @Override
        public boolean isNoteTable(BlockPos pos) {
            try {
                return level.getBlockState(pos).getBlock() instanceof HexNoteTableBlock;
            } catch (Exception e) {
                return false;
            }
        }

        @Override
        public boolean isNode(BlockPos pos) {
            try {
                return level.getBlockEntity(pos) instanceof INode;
            } catch (Exception e) {
                return false;
            }
        }

        @Override
        public boolean lookingUp() {
            return player.getXRot() <= 0.0F;
        }

        @Override
        public boolean canSeeSky() {
            return level.canSeeSky(player.blockPosition().above());
        }

        @Override
        public boolean isOverworld() {
            return level.dimension().equals(Level.OVERWORLD);
        }
    }
}
