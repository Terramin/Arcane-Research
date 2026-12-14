package arcaneresearch.api.internal;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.api.ArcaneresearchApi.EntityTags;
import arcaneresearch.api.ArcaneresearchApi.SmeltBonus;
import arcaneresearch.api.crafting.IArcaneresearchRecipe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CommonInternals {
    // TODO: Public non-final mutable statics written directly from many call sites; only craftingRecipeCatalog is thread-safe. Make them final/private with accessors and use consistent concurrent collections.
    public static Map<String, ResourceLocation> jsonLocs = new HashMap<>();
    public static List<EntityTags> scanEntities = new ArrayList<>();
    public static Map<ResourceLocation, IArcaneresearchRecipe> craftingRecipeCatalog = new ConcurrentHashMap<>();
    public static Map<ResourceLocation, Object> craftingRecipeCatalogFake = new HashMap<>();
    public static List<SmeltBonus> smeltingBonus = new ArrayList<>();
    public static Map<Object, Integer> warpMap = new HashMap<>();
    public static Map<String, ItemStack> seedList = new HashMap<>();

    public static IArcaneresearchRecipe getCatalogRecipe(ResourceLocation key) {
        return craftingRecipeCatalog.get(key);
    }

    public static Object getCatalogRecipeFake(ResourceLocation key) {
        return craftingRecipeCatalogFake.get(key);
    }

    // TODO: Not actually unique: 32-bit String.hashCode collides, and this duplicates generateUniqueItemstackIdStripped. Extract shared logic and document the collision risk (or return the NBT string).
    public static int generateUniqueItemstackId(ItemStack stack) {
        ItemStack sc = stack.copy();
        sc.setCount(1);
        CompoundTag nbt = new CompoundTag();
        sc.save(nbt);
        return nbt.toString().hashCode();
    }

    public static int generateUniqueItemstackIdStripped(ItemStack stack) {
        ItemStack sc = stack.copy();
        sc.setCount(1);
        sc.setTag(null);
        CompoundTag nbt = new CompoundTag();
        sc.save(nbt);
        return nbt.toString().hashCode();
    }
}
