package arcaneresearch.common.world.mixin;

import net.minecraft.resources.ResourceManagerRegistryLoadTask;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes the resource manager of a datapack registry load so the reconciliation can
 * resolve which pack provides each biome modifier file and in which order.
 */
@Mixin(ResourceManagerRegistryLoadTask.class)
public interface ResourceManagerRegistryLoadTaskAccessor {
    @Accessor("resourceManager")
    ResourceManager arcaneresearch$resourceManager();
}
