package arcaneresearch.api.rarity;

import net.minecraft.ChatFormatting;
import net.minecraft.world.item.Rarity;

public class RarityApi {
    public static final CustomRarity COMMON = new CustomRarity("common", ChatFormatting.WHITE);
    public static final CustomRarity UNCOMMON = new CustomRarity("uncommon", ChatFormatting.GREEN);
    public static final CustomRarity MAGIC = new CustomRarity("magic", ChatFormatting.BLUE);
    public static final CustomRarity LEGACY = new CustomRarity("legacy", ChatFormatting.GOLD);


    public static class CustomRarity {
        private final String tag;
        private final ChatFormatting color;
        private Rarity mainRarity;

        public CustomRarity(String tag, ChatFormatting color) {
            this.tag = tag;
            this.color = color;
        }

        public Rarity getMainRarity() {
            if (mainRarity == null) {
                mainRarity = Rarity.create(tag + "_item", color);
            }
            return mainRarity;
        }

        public String getTAG() {
            return this.tag;
        }

        public ChatFormatting getColor() {
            return this.color;
        }
    }
}
