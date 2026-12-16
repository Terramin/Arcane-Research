package arcaneresearch.api.lifesteal;

import net.minecraft.world.entity.player.Player;





public final class LifestealApi {
    private LifestealApi() {
    }





    public static void registerSource(ILifestealSource source) {
        LifestealModifiers.register(source);
    }





    public static void unregisterSource(ILifestealSource source) {
        LifestealModifiers.unregister(source);
    }





    public static LifestealStats getStats(Player player) {
        return LifestealManager.resolveStats(player);
    }
}
