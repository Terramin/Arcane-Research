package thaumicenergistics.integration.arcaneresearch.research;

// EN: Scan trigger that unlocks ThaumicEnergistics research when an AE2 item is scanned.
// RU: Скан-триггер, открывающий исследования ThaumicEnergistics при сканировании предмета AE2.
// EN: TODO(TC-05): key now points at our ArcaneResearch entry; verify scan unlock works in-game.
// RU: TODO(TC-05): ключ теперь указывает на нашу запись ArcaneResearch; проверить разблокировку в игре.

import arcaneresearch.api.research.IScanThing;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;

public final class ScanMod implements IScanThing {
    private static final String RESEARCH_KEY = "THE_BASEENERGISTICS";

    @Override
    public boolean checkThing(Player player, Object obj) {
        ItemStack stack = null;
        if (obj instanceof ItemStack is) {
            stack = is;
        } else if (obj instanceof ItemEntity entity) {
            stack = entity.getItem();
        }
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem());
        // EN: TODO(TC-05B): also accept AE2 blocks (controller, drive) that are not items with the "ae2" modid.
        // RU: TODO(TC-05B): принимать также блоки AE2 (контроллер, привод), у которых modid не "ae2".
        return id != null && id.getNamespace().equals("ae2");
    }

    @Override
    public String getResearchKey(Player player, Object object) {
        return RESEARCH_KEY;
    }
}
