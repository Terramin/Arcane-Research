package arcaneresearch.api.crit;

import net.minecraft.world.entity.player.Player;







public final class CritStats {






    public static final CritStats BASE = new CritStats(5.0D, 150.0D);




    public static final CritStats NONE = new CritStats(0.0D, 0.0D);

    private final double chance;
    private final double damage;





    public CritStats(double chance, double damage) {
        this.chance = Math.max(0.0D, chance);
        this.damage = Math.max(0.0D, damage);
    }





    public static CritStats of(double chance, double damage) {
        return new CritStats(chance, damage);
    }





    public static CritStats fromPlayer(Player player) {
        return new CritStats(
                player.getAttributeValue(CritAttributes.CRIT_CHANCE.holder()),
                player.getAttributeValue(CritAttributes.CRIT_DAMAGE.holder()));
    }





    public double getChance() {
        return chance;
    }





    public double getDamage() {
        return damage;
    }





    public double getChanceMultiplier() {
        return chance / 100.0D;
    }





    public double getDamageMultiplier() {
        return damage / 100.0D;
    }





    public boolean canCrit() {
        return chance > 0.0D && damage > 0.0D;
    }





    public CritStats plus(double extraChance, double extraDamage) {
        return new CritStats(chance + extraChance, damage + extraDamage);
    }





    public CritStats plus(CritStats other) {
        return plus(other.chance, other.damage);
    }

    @Override
    public String toString() {


        return "CritStats{chance=" + chance + "%, damage=" + damage + "%}";
    }
}
