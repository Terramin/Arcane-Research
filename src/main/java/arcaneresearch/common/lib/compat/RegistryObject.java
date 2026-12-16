package arcaneresearch.common.lib.compat;
import net.minecraft.core.registries.Registries;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;








public final class RegistryObject<T> implements Supplier<T> {
    private final Holder<T> holder;

    private RegistryObject(Holder<T> holder) {
        this.holder = holder;
    }

    @SuppressWarnings("unchecked")
    public static <T> RegistryObject<T> of(Holder<?> holder) {
        return new RegistryObject<>((Holder<T>) holder);
    }


    @SuppressWarnings("unchecked")
    public static <T> RegistryObject<T> of(RegistryObject<?> other) {
        return (RegistryObject<T>) other;
    }

    @Override
    public T get() {
        return holder.value();
    }

    public Holder<T> holder() {
        return holder;
    }

    public Identifier getId() {
        return getKey().identifier();
    }

    public ResourceKey<T> getKey() {
        return holder.unwrapKey().orElseThrow(() -> new IllegalStateException("Unregistered holder"));
    }

    public Optional<Holder<T>> getHolder() {
        return Optional.of(holder);
    }

    public boolean isPresent() {
        return holder.isBound();
    }

    private Optional<T> opt() {
        return isPresent() ? Optional.of(get()) : Optional.empty();
    }

    public void ifPresent(Consumer<? super T> consumer) {
        opt().ifPresent(consumer);
    }

    public Stream<T> stream() {
        return opt().stream();
    }

    public RegistryObject<T> filter(Predicate<? super T> predicate) {
        return isPresent() && predicate.test(get()) ? this : null;
    }

    public <U> Optional<U> map(Function<? super T, ? extends U> mapper) {
        return opt().map(mapper);
    }

    public <U> Optional<U> flatMap(Function<? super T, ? extends Optional<? extends U>> mapper) {
        return opt().flatMap(mapper);
    }

    public <U> Supplier<U> lazyMap(Function<? super T, ? extends U> mapper) {
        return () -> isPresent() ? mapper.apply(get()) : null;
    }

    public T orElse(T other) {
        return opt().orElse(other);
    }

    public T orElseGet(Supplier<? extends T> supplier) {
        return opt().orElseGet(supplier);
    }

    public <X extends Throwable> T orElseThrow(Supplier<? extends X> supplier) throws X {
        return opt().orElseThrow(supplier);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof RegistryObject<?> that)) return false;
        return holder.equals(that.holder);
    }

    @Override
    public int hashCode() {
        return holder.hashCode();
    }

    @Override
    public String toString() {
        return "RegistryObject[" + holder + "]";
    }
}
