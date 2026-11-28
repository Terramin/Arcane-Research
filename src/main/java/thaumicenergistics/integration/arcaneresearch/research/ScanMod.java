package thaumicenergistics.integration.arcaneresearch.research;

// EN: Scan trigger that unlocks ThaumicEnergistics research when an AE2 item is scanned.
// RU: Скан-триггер, открывающий исследования ThaumicEnergistics при сканировании предмета AE2.

import arcaneresearch.api.research.IScanThing;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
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
        if (id != null && id.getNamespace().equals("ae2")) {
            return true;
        }
        // EN: Scanning a placed block yields its BlockState as obj.
        // RU: При сканировании блока объектом является его BlockState.
        if (obj instanceof net.minecraft.world.level.block.state.BlockState state) {
            Block block = state.getBlock();
            ResourceLocation blockId = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(block);
            return blockId != null && blockId.getNamespace().equals("ae2");
        }
        return false;
    }

    @Override
    public String getResearchKey(Player player, Object object) {
        return RESEARCH_KEY;
    }
}
