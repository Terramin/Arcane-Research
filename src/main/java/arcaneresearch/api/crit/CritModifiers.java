package arcaneresearch.api.crit;

import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;





public final class CritModifiers {


    private static final CopyOnWriteArrayList<ICriticalModifier> MODIFIERS = new CopyOnWriteArrayList<>();

    private CritModifiers() {
    }





    public static void register(ICriticalModifier modifier) {
        if (modifier != null) {
            MODIFIERS.addIfAbsent(modifier);
        }
    }





    public static void unregister(ICriticalModifier modifier) {
        MODIFIERS.remove(modifier);
    }





    public static List<ICriticalModifier> getModifiers() {
        return List.copyOf(MODIFIERS);
    }





    public static CritStats apply(Player player, CritStats stats) {
        CritStats result = stats;
        for (ICriticalModifier modifier : MODIFIERS) {
            CritStats modified = modifier.modify(player, result);


            if (modified != null) {
                result = modified;
            }
        }
        return result;
    }
}
