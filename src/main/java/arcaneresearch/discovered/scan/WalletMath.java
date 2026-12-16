package arcaneresearch.discovered.scan;

 
public final class WalletMath {

    private WalletMath() {
    }

     
    public static int add(int current, int amount) {
        return amount <= 0 ? current : current + amount;
    }

     
    public static int take(int available, int amount) {
        return amount <= 0 ? 0 : Math.min(available, amount);
    }

    public static int remaining(int available, int taken) {
        return available - taken;
    }
}
