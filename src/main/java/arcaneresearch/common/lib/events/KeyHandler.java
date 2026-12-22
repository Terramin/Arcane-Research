package arcaneresearch.common.lib.events;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Legacy key state holder, delegating to {@link arcaneresearch.client.lib.events.KeyHandler}.
 *
 * @deprecated use {@link arcaneresearch.client.lib.events.KeyHandler}.
 */
@Deprecated
@OnlyIn(Dist.CLIENT)
public class KeyHandler extends arcaneresearch.client.lib.events.KeyHandler {
    public static long lastPressH = 0L;

    public KeyHandler() {
        arcaneresearch.client.lib.events.KeyHandler.init();
    }
}
