/**
 * Core model for liquid aspects.
 *
 * <ul>
 *     <li>{@link arcaneresearch.common.lib.liquid.LiquidAspectRules} - pure
 *     capacities, bucket transfer planning and evaporation arithmetic;</li>
 *     <li>{@link arcaneresearch.common.lib.liquid.LiquidAspectState} - block
 *     state encoding of aspect and amount;</li>
 *     <li>{@link arcaneresearch.common.lib.liquid.LiquidAspectHelper} - world
 *     operations shared by the block, bucket and phial.</li>
 * </ul>
 *
 * <p>Everything here is independent of the block entity: the block state is
 * the single source of truth for what a liquid block contains.</p>
 */
package arcaneresearch.common.lib.liquid;
