package arcaneresearch.common.lib.events;

/**
 * Legacy key state holder.
 * <p>
 * Kept as-is: the current key handling lives in
 * {@link arcaneresearch.client.lib.events.KeyHandler}, and {@link #lastPressH} has no equivalent there.
 * It is not extended here because the current handler is client-only.
 *
 * @deprecated use {@link arcaneresearch.client.lib.events.KeyHandler}.
 */
@Deprecated
public class KeyHandler {
    public static long lastPressH = 0L;

    public KeyHandler() {
    }
}
