package arcaneresearch.api.crit;

import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.fml.config.ModConfig;





public final class CritApi {
    private CritApi() {
    }





    public static void init(net.neoforged.bus.api.IEventBus modEventBus, net.neoforged.fml.ModContainer modContainer) {
        CritAttributes.ATTRIBUTES.register(modEventBus);


        modContainer.registerConfig(ModConfig.Type.SYNCED, CritConfig.SPEC, "arcaneresearch-crit.toml");
    }





    public static void addPlayerAttributes(EntityAttributeModificationEvent event) {
        CritAttributes.addPlayerAttributes(event);
    }





    public static void registerModifier(ICriticalModifier modifier) {
        CritModifiers.register(modifier);
    }





    public static void unregisterModifier(ICriticalModifier modifier) {
        CritModifiers.unregister(modifier);
    }





    public static CritStats getStats(Player player) {
        return CritManager.resolveStats(player);
    }
}
