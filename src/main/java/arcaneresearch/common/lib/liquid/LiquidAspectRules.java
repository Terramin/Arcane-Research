package arcaneresearch.common.lib.liquid;









public final class LiquidAspectRules {

     
    public static final int BLOCK_CAPACITY = 20;
     
    public static final int BUCKET_CAPACITY = 20;
     
    public static final int EVAPORATION_TICKS = 7200;

    private LiquidAspectRules() {
    }

     
    public static int blocksPerBucket() {
        return BUCKET_CAPACITY / BLOCK_CAPACITY;
    }







    public static int amountToCollect(int bucket, int block) {
        if (bucket >= BUCKET_CAPACITY || block <= 0) {
            return 0;
        }
        return Math.min(BUCKET_CAPACITY - bucket, block);
    }







    public static int amountToPour(int bucket, int block) {
        if (bucket <= 0 || block >= BLOCK_CAPACITY) {
            return 0;
        }
        return Math.min(bucket, BLOCK_CAPACITY - block);
    }






    public static Transfer planTransfer(int bucket, int block, boolean pourFirst) {
        if (pourFirst) {
            int pour = amountToPour(bucket, block);
            return pour > 0 ? new Transfer(0, pour)
                    : new Transfer(amountToCollect(bucket, block), 0);
        }
        int collect = amountToCollect(bucket, block);
        return collect > 0 ? new Transfer(collect, 0)
                : new Transfer(0, amountToPour(bucket, block));
    }

     
    public static int evaporated(int ticks) {
        return Math.max(0, ticks) / EVAPORATION_TICKS;
    }

     
    public static int evaporationRemainder(int ticks) {
        return Math.max(0, ticks) % EVAPORATION_TICKS;
    }













    public static Mix mixAmounts(int first, int second) {
        int total = Math.max(0, first) + Math.max(0, second);
        int a = Math.min(BLOCK_CAPACITY, (total + 1) / 2);
        return new Mix(a, total - a);
    }

     
    public record Transfer(int collected, int poured) {
        public boolean isEmpty() {
            return collected == 0 && poured == 0;
        }
    }

     
    public record Mix(int first, int second) {
    }
}
