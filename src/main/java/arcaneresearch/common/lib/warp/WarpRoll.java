package arcaneresearch.common.lib.warp;













public record WarpRoll(int strength, int warp, int normalWarp) {






    public int amplifier() {
        return Math.min(3, this.warp / 15);
    }








    public int scaledTicks(int factor, int cap) {
        return Math.min(cap, factor * this.warp);
    }
}
