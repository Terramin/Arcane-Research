package arcaneresearch.api.lifesteal;







public final class LifestealStats {






    public static final double[] CHANCE_BY_LEVEL = {0.0D, 75.0D, 60.0D, 60.0D, 60.0D, 60.0D};
     
    public static final double HEAL_PER_LEVEL = 1.0D;
     
    public static final double MAX_CHANCE = 100.0D;
     
    public static final double MAX_HEAL = 5.0D;

     
    public static final LifestealStats NONE = new LifestealStats(0.0D, 0.0D);

    private final double chance;
    private final double heal;

    public LifestealStats(double chance, double heal) {
        this.chance = Math.max(0.0D, Math.min(MAX_CHANCE, chance));
        this.heal = Math.max(0.0D, Math.min(MAX_HEAL, heal));
    }





    public static LifestealStats of(double chance, double heal) {
        return new LifestealStats(chance, heal);
    }





    public static LifestealStats fromLevel(int level) {
        if (level <= 0 || level >= CHANCE_BY_LEVEL.length) {
            return NONE;
        }
        return new LifestealStats(CHANCE_BY_LEVEL[level], HEAL_PER_LEVEL * level);
    }

     
    public double getChance() {
        return chance;
    }

     
    public double getHeal() {
        return heal;
    }

     
    public double getChanceMultiplier() {
        return chance / 100.0D;
    }

     
    public boolean canLifesteal() {
        return chance > 0.0D && heal > 0.0D;
    }





    public LifestealStats plus(double extraChance, double extraHeal) {
        return new LifestealStats(chance + extraChance, heal + extraHeal);
    }

     
    public LifestealStats plus(LifestealStats other) {
        return plus(other.chance, other.heal);
    }

    @Override
    public String toString() {


        return "LifestealStats{chance=" + chance + "%, heal=" + heal + " HP}";
    }
}
