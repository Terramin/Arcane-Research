package arcaneresearch.init;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.lib.loot.RefiningLootModifier;
import arcaneresearch.common.lib.loot.AddItemLootModifier;
public class ModLootModifiers {
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Arcaneresearch.MODID);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<RefiningLootModifier>> REFINING =
            LOOT_MODIFIERS.register("refining", () -> MapCodec.assumeMapUnsafe(RefiningLootModifier.CODEC.get()));
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<AddItemLootModifier>> ADD_ITEM =
            LOOT_MODIFIERS.register("add_item", () -> MapCodec.assumeMapUnsafe(AddItemLootModifier.CODEC.get()));
}
