package arcaneresearch.api.entities;

/**
 * Marker for mobs made of taint.
 *
 * <p>Checked via {@code instanceof}: the flux taint effect heals these mobs instead of
 * hurting them, taint bottles do not infect them, taint creatures treat them specially
 * when choosing targets, and they never turn into taint champions on death.</p>
 */
public interface ITaintedMob {
}
