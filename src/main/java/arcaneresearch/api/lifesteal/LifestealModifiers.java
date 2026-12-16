package arcaneresearch.api.lifesteal;

import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;





public final class LifestealModifiers {


    private static final CopyOnWriteArrayList<ILifestealSource> SOURCES = new CopyOnWriteArrayList<>();

    private LifestealModifiers() {
    }

     
    public static void register(ILifestealSource source) {
        if (source != null) {
            SOURCES.addIfAbsent(source);
        }
    }

     
    public static void unregister(ILifestealSource source) {
        SOURCES.remove(source);
    }

     
    public static List<ILifestealSource> getSources() {
        return List.copyOf(SOURCES);
    }

     
    public static LifestealStats apply(Player player, LifestealStats stats) {
        LifestealStats result = stats;
        for (ILifestealSource source : SOURCES) {
            result = source.modify(player, result);
        }
        return result;
    }
}
