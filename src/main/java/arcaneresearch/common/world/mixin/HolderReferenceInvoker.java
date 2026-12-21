package arcaneresearch.common.world.mixin;

import net.minecraft.core.Holder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Exposes {@link Holder.Reference#bindValue} (protected) so an obsolete registry
 * entry can be made inert without being removed from the registry.
 */
@Mixin(Holder.Reference.class)
public interface HolderReferenceInvoker<T> {
    @Invoker("bindValue")
    void arcaneresearch$bindValue(T value);
}
