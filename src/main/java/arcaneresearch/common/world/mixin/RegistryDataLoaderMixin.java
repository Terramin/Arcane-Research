package arcaneresearch.common.world.mixin;

import arcaneresearch.common.world.biomeid.BiomeModifierReconciliation;
import com.mojang.serialization.Decoder;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Reconciles the biome modifier ids after every datapack entry has been registered
 * but before the registry is frozen and applied to biomes.
 */
@Mixin(RegistryDataLoader.class)
public class RegistryDataLoaderMixin {
    @Inject(method = "loadRegistryContents", at = @At("TAIL"))
    private static <E> void arcaneresearch$reconcileBiomeModifierIds(
            RegistryOps.RegistryInfoLookup registryInfoLookup,
            ResourceManager resourceManager,
            ResourceKey<? extends Registry<E>> registryKey,
            WritableRegistry<E> registry,
            Decoder<E> decoder,
            Map<ResourceKey<?>, Exception> loadingErrors,
            CallbackInfo ci) {
        if (!registryKey.equals(ForgeRegistries.Keys.BIOME_MODIFIERS)) {
            return;
        }
        @SuppressWarnings("unchecked")
        WritableRegistry<BiomeModifier> biomeModifiers =
                (WritableRegistry<BiomeModifier>) (WritableRegistry<?>) registry;
        BiomeModifierReconciliation.reconcile(biomeModifiers,
                BiomeModifierReconciliation.sourceLookup(resourceManager));
    }
}
