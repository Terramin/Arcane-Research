package arcaneresearch.common.world.mixin;

import arcaneresearch.common.world.biomeid.BiomeModifierReconciliation;
import java.util.Map;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.RegistryLoadTask;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Reconciles the biome modifier ids after every datapack entry has been registered
 * (including tags) but before the registry is frozen and applied to biomes.
 */
@Mixin(RegistryLoadTask.class)
public abstract class RegistryLoadTaskMixin {
    @Shadow
    @Final
    WritableRegistry<Object> registry;

    @Inject(method = "freezeRegistry", at = @At("HEAD"))
    private void arcaneresearch$reconcileBiomeModifierIds(Map<ResourceKey<?>, Exception> loadingErrors,
            CallbackInfoReturnable<Boolean> cir) {
        if (!this.registry.key().equals(NeoForgeRegistries.Keys.BIOME_MODIFIERS)) {
            return;
        }
        @SuppressWarnings("unchecked")
        WritableRegistry<BiomeModifier> biomeModifiers =
                (WritableRegistry<BiomeModifier>) (WritableRegistry<?>) this.registry;
        ResourceManager resourceManager = this instanceof ResourceManagerRegistryLoadTaskAccessor accessor
                ? accessor.arcaneresearch$resourceManager()
                : null;
        BiomeModifierReconciliation.reconcile(biomeModifiers,
                BiomeModifierReconciliation.sourceLookup(resourceManager));
    }
}
