package arcaneresearch.api.research;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class ScanOreDictionary implements IScanThing {
    private final String research;
    private final List<TagKey<Item>> tagKeys;
    private final ConcurrentHashMap<Item, Boolean> cache = new ConcurrentHashMap<>();

    public ScanOreDictionary(String research, String... entries) {
        this.research = research;
        List<TagKey<Item>> keys = new ArrayList<>();
        for (String entry : entries) {
            ResourceLocation id = ResourceLocation.tryParse(translateEntry(entry));
            if (id != null) {
                keys.add(TagKey.create(ForgeRegistries.ITEMS.getRegistryKey(), id));
            }
        }
        this.tagKeys = keys;
    }

    @Override
    public boolean checkThing(Player player, Object obj) {
        ItemStack stack = null;
        if (obj != null) {
            if (obj instanceof BlockPos pos) {
                BlockState state = player.level().getBlockState(pos);
                stack = state.getBlock().getCloneItemStack(player.level(), pos, state);
            } else if (obj instanceof ItemStack) {
                stack = (ItemStack) obj;
            } else if (obj instanceof ItemEntity itemEntity && !itemEntity.getItem().isEmpty()) {
                stack = itemEntity.getItem();
            }
        }
        if (stack != null && !stack.isEmpty()) {
            // The match depends only on the item (stack.is(tagKey) is item-level),
            // so an Item key is exact and avoids ItemStack hashCode collisions.
            Item item = stack.getItem();
            Boolean cached = cache.get(item);
            if (cached != null) {
                return cached;
            }
            for (TagKey<Item> tagKey : tagKeys) {
                if (stack.is(tagKey)) {
                    cache.put(item, true);
                    return true;
                }
            }
            cache.put(item, false);
        }
        return false;
    }

    static String translateEntry(String entry) {
        if (entry.contains(":") || entry.contains("/")) {
            return entry;
        }
        String[][] prefixes = {
                {"ore", "ores"}, {"ingot", "ingots"}, {"block", "storage_blocks"},
                {"plate", "plates"}, {"gem", "gems"}, {"dust", "dusts"},
                {"nugget", "nuggets"}
        };
        for (String[] prefix : prefixes) {
            if (entry.startsWith(prefix[0]) && entry.length() > prefix[0].length()) {
                String rest = entry.substring(prefix[0].length());
                return "forge:" + prefix[1] + "/" + Character.toLowerCase(rest.charAt(0)) + rest.substring(1);
            }
        }
        return "forge:" + entry;
    }

    @Override
    public String getResearchKey(Player player, Object object) {
        return research;
    }
}