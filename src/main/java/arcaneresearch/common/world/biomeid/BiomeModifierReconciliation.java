package arcaneresearch.common.world.biomeid;

import arcaneresearch.Arcaneresearch;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Reconciles the legacy and canonical biome modifier ids in the datapack registry
 * before it is frozen. Runs on every world load, so the result is never persisted.
 */
public final class BiomeModifierReconciliation {
    private static final ResourceKey<BiomeModifier> OLD_KEY = ResourceKey.create(
            ForgeRegistries.Keys.BIOME_MODIFIERS, ResourceLocation.parse(BiomeModifierIdMigration.OLD_ID));
    private static final ResourceKey<BiomeModifier> NEW_KEY = ResourceKey.create(
            ForgeRegistries.Keys.BIOME_MODIFIERS, ResourceLocation.parse(BiomeModifierIdMigration.NEW_ID));

    private BiomeModifierReconciliation() {
    }

    /**
     * Resolves the pack that provides each biome modifier file and its position in the
     * resource manager's pack list (higher position = higher priority).
     */
    public static Function<ResourceKey<BiomeModifier>, BiomeModifierIdMigration.PackSource> sourceLookup(
            ResourceManager resourceManager) {
        if (resourceManager == null) {
            return key -> null;
        }
        List<String> packOrder = resourceManager.listPacks().map(PackResources::packId).toList();
        return key -> {
            ResourceLocation file = ResourceLocation.fromNamespaceAndPath(key.location().getNamespace(),
                    "forge/biome_modifier/" + key.location().getPath() + ".json");
            return resourceManager.getResource(file)
                    .map(resource -> {
                        String packId = resource.sourcePackId();
                        int order = packOrder.indexOf(packId);
                        return new BiomeModifierIdMigration.PackSource(packId, order);
                    })
                    .orElse(null);
        };
    }

    public static void reconcile(WritableRegistry<BiomeModifier> registry,
            Function<ResourceKey<BiomeModifier>, BiomeModifierIdMigration.PackSource> sourceLookup) {
        boolean oldPresent = registry.containsKey(OLD_KEY);
        boolean newPresent = registry.containsKey(NEW_KEY);
        if (!oldPresent) {
            return;
        }

        BiomeModifierIdMigration.PackSource oldSource = sourceLookup.apply(OLD_KEY);
        BiomeModifierIdMigration.PackSource newSource = newPresent ? sourceLookup.apply(NEW_KEY) : null;
        BiomeModifierIdMigration.Action action = BiomeModifierIdMigration.decide(
                oldPresent, newPresent, BiomeModifierIdMigration.PackSource.overrides(oldSource, newSource));
        if (action == BiomeModifierIdMigration.Action.UNCHANGED) {
            return;
        }

        Holder.Reference<BiomeModifier> oldHolder = registry.getHolder(OLD_KEY).orElse(null);
        if (oldHolder == null || oldHolder.value() == NoopBiomeModifier.INSTANCE) {
            return;
        }

        BiomeModifier oldValue = oldHolder.value();
        if (action == BiomeModifierIdMigration.Action.ADOPT_OVERRIDE) {
            Holder.Reference<BiomeModifier> newHolder = registry.getHolder(NEW_KEY).orElse(null);
            if (newHolder == null) {
                return;
            }
            // The old entry comes from a higher-priority pack: its content wins, but it is
            // applied under the canonical id.
            newHolder.bindValue(oldValue);
        }

        // Keep the entry registered (removing registry entries leaves holes in the id map),
        // but make it inert so it can never be applied together with the canonical one.
        oldHolder.bindValue(NoopBiomeModifier.INSTANCE);

        if (action == BiomeModifierIdMigration.Action.MIGRATE_OLD) {
            registry.register(NEW_KEY, new DelegatingBiomeModifier(oldValue), registry.lifecycle(oldValue));
        }

        Arcaneresearch.LOGGER.warn(BiomeModifierIdMigration.message(action,
                oldSource == null ? null : oldSource.packId()));
    }
}
