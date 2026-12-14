package arcaneresearch.api.casters;

/**
 * Marker for focus effects that operate on a block picked by the player.
 *
 * <p>When a focus package contains such an element, crouching while right-clicking
 * a non-block-entity block with the caster stores that block (its silk-touch drop
 * when available) instead of casting, and crouching while using the caster does not
 * activate the focus. Effects then read the stored block back through the caster
 * item and use it as their target.</p>
 */
public interface IFocusBlockPicker {
}
