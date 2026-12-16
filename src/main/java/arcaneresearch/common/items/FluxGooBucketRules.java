package arcaneresearch.common.items;








public final class FluxGooBucketRules {

    private FluxGooBucketRules() {
    }







    public static int amountToCollect(int bucket, int block, int capacity) {
        if (bucket >= capacity || block <= 0) {
            return 0;
        }
        return Math.min(capacity - bucket, block);
    }







    public static int amountToPour(int bucket, int block, int capacity) {
        if (bucket <= 0 || block >= capacity) {
            return 0;
        }
        return Math.min(bucket, capacity - block);
    }






    public static Transfer planTransfer(int bucket, int block, int capacity, boolean pourFirst) {
        if (pourFirst) {
            int pour = amountToPour(bucket, block, capacity);
            return pour > 0 ? new Transfer(0, pour)
                    : new Transfer(amountToCollect(bucket, block, capacity), 0);
        }
        int collect = amountToCollect(bucket, block, capacity);
        return collect > 0 ? new Transfer(collect, 0)
                : new Transfer(0, amountToPour(bucket, block, capacity));
    }

     
    public record Transfer(int collected, int poured) {
        public boolean isEmpty() {
            return collected == 0 && poured == 0;
        }
    }
}
