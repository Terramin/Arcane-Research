package arcaneresearch.common.lib.research;

import arcaneresearch.api.research.IScanThing;
import arcaneresearch.api.research.ScanningManager;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public class ScanEnchantment implements IScanThing {

    private final Holder<Enchantment> enchantment;
    private String researchKey;

    public ScanEnchantment(Holder<Enchantment> enchantment) {
        this.enchantment = enchantment;
    }


    public ScanEnchantment(Enchantment enchantment) {
        this(Holder.direct(enchantment));
    }

    @Override
    public boolean checkThing(Player player, Object obj) {
        return getEnchantment(player, obj) != null;
    }

    private Enchantment getEnchantment(Player player, Object obj) {
        if (obj == null || enchantment == null || enchantment.value() == null) return null;
        if (player == null) return null;

        ItemStack stack = ScanningManager.getItemFromParams(player, obj);
        if (stack == null || stack.isEmpty()) return null;

        net.minecraft.world.item.enchantment.ItemEnchantments enchantments =
                EnchantmentHelper.getEnchantmentsForCrafting(stack);
        if (enchantments.isEmpty()) return null;

        return enchantments.keySet().stream().anyMatch(holder -> holder.value() == enchantment.value())
                ? enchantment.value() : null;
    }

    @Override
    public String getResearchKey(Player player, Object obj) {
        if (enchantment == null || enchantment.value() == null) return null;

        if (researchKey == null) {
            researchKey = enchantment.unwrapKey()
                    .map(key -> "!" + key.identifier())
                    .orElse("");
        }
        return researchKey;
    }
}
