package arcaneresearch.common.world.biomeid;

/**
 * Pure decision logic for reconciling the legacy biome modifier id
 * {@code arcaneresearch:add_thaumcraft_ores} with the canonical
 * {@code arcaneresearch:add_arcaneresearch_ores}.
 *
 * <p>Biome modifiers are datapack registry entries, reloaded from every pack on each
 * world start; the id is never stored in the save. The only real breakage is a pack
 * that still ships or references the old id, so the registry is reconciled before it
 * is frozen: an old entry is disabled when the canonical one exists, exposed under the
 * canonical id when it is the only one, and an old entry from a higher-priority pack
 * (a datapack override) is copied onto the canonical entry so its intent wins.</p>
 */
public final class BiomeModifierIdMigration {
    public static final String OLD_ID = "arcaneresearch:add_thaumcraft_ores";
    public static final String NEW_ID = "arcaneresearch:add_arcaneresearch_ores";

    public enum Action {
        /** Nothing to do: the canonical entry is present or neither id exists. */
        UNCHANGED,
        /** Only the old id exists: expose its value under the new id and disable the old entry. */
        MIGRATE_OLD,
        /** Both ids exist and the old one is not an override: keep the canonical entry, disable the old one. */
        DROP_OLD,
        /** Both ids exist and the old one overrides the canonical one: copy the old value onto the new id. */
        ADOPT_OVERRIDE
    }

    /**
     * Provenance of a registry entry.
     *
     * @param packId id of the pack that provides the file
     * @param order  index in {@code ResourceManager.listPacks()}; the resource manager resolves
     *               from the end of that list, so a higher order means a higher priority
     */
    public record PackSource(String packId, int order) {
        public static boolean overrides(PackSource oldSource, PackSource newSource) {
            return oldSource != null && newSource != null
                    && oldSource.order() >= 0 && newSource.order() >= 0
                    && oldSource.order() > newSource.order();
        }
    }

    private BiomeModifierIdMigration() {
    }

    public static Action decide(boolean oldPresent, boolean newPresent, boolean oldOverridesNew) {
        if (!oldPresent) {
            return Action.UNCHANGED;
        }
        if (!newPresent) {
            return Action.MIGRATE_OLD;
        }
        return oldOverridesNew ? Action.ADOPT_OVERRIDE : Action.DROP_OLD;
    }

    /**
     * @param sourcePack pack that provided the old entry, or {@code null} when the loader
     *                   does not expose it
     * @return the log line for the action, or an empty string for {@link Action#UNCHANGED}
     */
    public static String message(Action action, String sourcePack) {
        String source = sourcePack == null || sourcePack.isBlank() ? "unknown" : sourcePack;
        return switch (action) {
            case UNCHANGED -> "";
            case ADOPT_OVERRIDE -> "Biome modifier '" + OLD_ID + "' overrides '" + NEW_ID
                    + "'; applying the overriding entry under the new id (source pack: " + source + ").";
            case DROP_OLD -> "Biome modifier '" + OLD_ID + "' is obsolete and duplicates '" + NEW_ID
                    + "'; the old entry is disabled for this world load (source pack: " + source + "). "
                    + "Delete the old biome_modifier file to silence this warning.";
            case MIGRATE_OLD -> "Biome modifier '" + OLD_ID + "' was migrated to '" + NEW_ID
                    + "' for this world load (source pack: " + source + "). "
                    + "Update the datapack to the new id.";
        };
    }
}
