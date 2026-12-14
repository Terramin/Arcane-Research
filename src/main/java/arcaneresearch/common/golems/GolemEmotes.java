package arcaneresearch.common.golems;

import arcaneresearch.common.config.ModConfig;
import net.minecraft.sounds.SoundEvents;

/**
 * Emote ids and server-side broadcasting for golem reactions. Ids match the original mod's
 * entity event bytes; the client-side particles live in
 * {@code arcaneresearch.client.fx.GolemEmoteParticles}.
 */
public final class GolemEmotes {

    public static final byte FOLLOW = 5;
    public static final byte BLOCKED = 6;
    public static final byte CONFUSED = 7;
    public static final byte STAY = 8;
    public static final byte LEVEL_UP = 9;

    private GolemEmotes() {
    }

    public static void broadcast(EntityArcaneresearchGolem golem, byte id) {
        if (!ModConfig.CONFIG_GRAPHICS.showGolemEmotes) {
            return;
        }
        golem.level().broadcastEntityEvent(golem, id);
        if (id == LEVEL_UP) {
            golem.playSound(SoundEvents.PLAYER_LEVELUP, 0.25f, 1.0f);
        }
    }
}
