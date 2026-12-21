package arcaneresearch.common.lib.scan;

/**
 * What the thaumometer is aimed at.
 *
 * <p>The declaration order is the resolution priority used by
 * {@link ScanResolver}: an entity in front of the player wins over a block,
 * a node is a block with an aura block entity, and the sky is only considered
 * when nothing solid is in reach. {@link #NONE} always comes last.</p>
 *
 * <p>Invariant: a {@link ScanTarget} of a given kind carries exactly the data
 * that kind needs - {@link #BLOCK}/{@link #NODE} a position, {@link #ENTITY}
 * an entity, {@link #SKY} neither.</p>
 */
public enum ScanKind {
    /** A pointed entity. Highest priority. */
    ENTITY,
    /** An aura node block. */
    NODE,
    /** A pointed block. */
    BLOCK,
    /** Nothing in reach and the player is looking up at open sky. */
    SKY,
    /** Nothing to scan. */
    NONE
}
