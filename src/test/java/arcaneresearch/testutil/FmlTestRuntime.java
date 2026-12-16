package arcaneresearch.testutil;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.LoadingModList;

 










public final class FmlTestRuntime {

    private static boolean installed;

    private FmlTestRuntime() {
    }

    public static synchronized void ensureLoader() {
        if (installed) {
            return;
        }
        try {
            if (FMLLoader.getCurrentOrNull() == null) {
                FMLLoader loader = allocate(FMLLoader.class);
                set(FMLLoader.class, "production", loader, Boolean.FALSE);
                set(FMLLoader.class, "dist", loader, Dist.CLIENT);
                set(FMLLoader.class, "loadingModList", loader, LoadingModList.of(
                        List.of(), List.of(), List.of(), List.of(), List.of(), Map.of()));
                Field current = FMLLoader.class.getDeclaredField("current");
                current.setAccessible(true);
                ((AtomicReference<FMLLoader>) current.get(null)).set(loader);
            }
            installed = true;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot install the test FML loader", e);
        }
    }

    private static void set(Class<?> owner, String name, Object target, Object value)
            throws ReflectiveOperationException {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static <T> T allocate(Class<T> type) throws ReflectiveOperationException {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
        return type.cast(allocateInstance.invoke(unsafe, type));
    }
}
