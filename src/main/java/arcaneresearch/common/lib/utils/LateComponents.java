package arcaneresearch.common.lib.utils;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.world.item.Item;

import java.util.Iterator;
import java.util.Set;











public final class LateComponents implements DataComponentMap {
    private final Holder<Item> holder;

    public LateComponents(Holder<Item> holder) {
        this.holder = holder;
    }

    private DataComponentMap delegate() {
        DataComponentMap map = holder.components();

        if (map == this) {
            return DataComponentMap.EMPTY;
        }
        return map;
    }

    @Override
    public <T> T get(DataComponentType<? extends T> type) {
        return delegate().get(type);
    }

    @Override
    public Set<DataComponentType<?>> keySet() {
        return delegate().keySet();
    }

    @Override
    public Iterator<TypedDataComponent<?>> iterator() {
        return delegate().iterator();
    }
}
