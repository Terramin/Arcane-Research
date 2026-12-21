# TEMPORARY: biome modifier id migration

**Delete this file together with the migration code when it is no longer needed.**

## Why it exists

The datapack id `arcaneresearch:add_thaumcraft_ores` was renamed to
`arcaneresearch:add_arcaneresearch_ores`. Worlds and datapacks can still ship the old id
(for example an override of the old file), and biome modifiers are a datapack registry
that is reloaded on every world start - nothing about the id is stored in `level.dat`.

Without this migration:

- an old-id file plus the mod's new-id file would apply `add_features` **twice**
  (double ore generation);
- a datapack that only ships the old id would silently lose the canonical id;
- an old-id override would be ignored.

## What the code does (both projects)

At the pre-freeze point of the biome modifier registry, after all entries and tags are
loaded and before `ServerLifecycleHooks.runModifiers` applies them:

- it looks up which pack actually provides each file through the `ResourceManager`
  (higher index in `listPacks()` = higher priority);
- if the old id comes from a pack with **higher** priority than the new id
  (`ADOPT_OVERRIDE`), the overriding value is copied onto the canonical new holder and
  the old holder is made inert;
- if only the old id exists (`MIGRATE_OLD`), its value is registered under the new id
  and the old holder is made inert;
- if both exist and the old one is not an override (`DROP_OLD`), the new entry applies
  and the old holder is made inert with a warning;
- the old registry key stays as an inert tombstone: removing it would leave a hole in
  the id map and break datapack references.

Exactly one effective modifier is applied in every case.

## How to remove

1. Delete the mixin config `src/main/resources/arcaneresearch.worldgen.mixins.json`
   (26.4) and its registration in `src/main/templates/META-INF/neoforge.mods.toml`;
   in 1.20.1 remove the config from the `mixin {}` block and the jar/run args in
   `build.gradle`.
2. Delete the package `arcaneresearch/common/world/biomeid/`
   (`BiomeModifierIdMigration`, `BiomeModifierReconciliation`, `NoopBiomeModifier`,
   `DelegatingBiomeModifier`).
3. Delete the mixins/accessors in `arcaneresearch/common/world/mixin/`
   (`RegistryLoadTaskMixin`, `HolderReferenceInvoker`,
   `ResourceManagerRegistryLoadTaskAccessor` in 26.4; `RegistryDataLoaderMixin`
   in 1.20.1).
4. Delete `src/test/java/arcaneresearch/common/world/biomeid/BiomeModifierIdMigrationTest.java`
   and the `arcaneresearch.worldgen.mixins.json` entry in `MixinConfigTest`.
5. Keep the canonical file
   `data/arcaneresearch/neoforge/biome_modifier/add_arcaneresearch_ores.json`
   (`forge/` in 1.20.1) and delete this note from `REMAINING.md`.

Remove it after at least one major release with the new id, or once no old-id
datapacks are expected.

## Never do this

Do not ship `add_thaumcraft_ores.json` and `add_arcaneresearch_ores.json` together:
two identical `add_features` modifiers double the ore generation.
