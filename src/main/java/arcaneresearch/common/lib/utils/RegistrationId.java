package arcaneresearch.common.lib.utils;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;










public final class RegistrationId {
    private static final ThreadLocal<Identifier> CURRENT = new ThreadLocal<>();

    private RegistrationId() {
    }

    public static <T> T with(Identifier id, Supplier<T> supplier) {
        Identifier previous = CURRENT.get();
        CURRENT.set(id);
        try {
            return supplier.get();
        } finally {
            if (previous == null) {
                CURRENT.remove();
            } else {
                CURRENT.set(previous);
            }
        }
    }


    public static <T, I extends T> arcaneresearch.common.lib.compat.RegistryObject<I> register(DeferredRegister<T> registry,
                                                                                              String name,
                                                                                              Supplier<? extends I> supplier) {
        return arcaneresearch.common.lib.compat.RegistryObject.of(registry.register(name, id -> with(id, supplier)));
    }

    public static BlockBehaviour.Properties block(BlockBehaviour.Properties properties) {
        Identifier id = CURRENT.get();
        return id == null ? properties : properties.setId(ResourceKey.create(Registries.BLOCK, id));
    }

    public static Item.Properties item(Item.Properties properties) {
        Identifier id = CURRENT.get();
        return id == null ? properties : properties.setId(ResourceKey.create(Registries.ITEM, id));
    }
}
