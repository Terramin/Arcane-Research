# Arcaneresearch — Release Notes (Forge 1.20.1 & NeoForge 26.4)

## Release Build v1.0.0 — what's new since Beta Build v25

This release ships both loader jars: `Release.Build.v1.0.0.Forge.1.20.1.jar` and `Release.Build.v1.0.0.NeoForge.26.4.jar`. The mod version is now `1.0.0` in both loaders.

### Added

- **Complete rift jar state** ported from the original Thaumic Augmentation mechanic: `IRiftState` (`seed`, `size`, `stability`, `collapse`, `age`) is now owned by the `RiftJar` capability, persisted in the block entity and the dropped item, synced to the client, consumed by the renderer and readable by the rift monitor. Stability is shared with `EntityFluxRift` (`-100..100`) and legacy int saves are still read.
- **In-game GUI regression tests** for the research, hex and cognition note tables, the thaumatorium, golem seals, Pech trade and the focus pouch, plus the temporary diagnostic that verified 19 findings on a real server before being removed.
- **Aspect system in-game tests** for scan identity, empty exact entries, cosmetic components and reload behaviour.
- **MIT license** in the repository root (`LICENSE`), referenced from the README.

### Changed

- **Deprecated classes are now thin delegates of the current API** in both projects: the old container/slot layer forwards to the menus, the theorycraft duplicates extend the live cards, and proxies keep their documented role. Nothing was deleted and the public surface stays source-compatible.
- **The aspect system was optimized and corrected**: generation is bumped by every observable mutation and published in batches, the tooltip cache never stores a value resolved across a generation change, reload now rebuilds the derived layer and re-applies retained tag registrations, `AspectRegistry` publishes an immutable snapshot, aspect lists returned by the API are defensive copies, cosmetic components are ignored when resolving aspects, and sorted aspect views are cached.
- **Version 1.0.0** in `gradle.properties` and `Arcaneresearch.VERSION`.

### Removed

- **The legacy biome-modifier id migration** (mixin, accessor, migration classes, tests and the temporary note) at the user's request. The canonical modifier id stays `arcaneresearch:add_arcaneresearch_ores`.

### Fixed

- **GUI audit findings** across machines, research tables and companion screens, each with a permanent regression GameTest: the research "Create Theory" button was swallowed by 26.4's slot-group hit test; the cognition Research button and all hex input (paging, aspect combining, note drops) were dead because 26.4 renumbered mouse buttons (left is `1`); failure marks from studying never accumulated (rounding to zero); the focus pouch discarded contents when it left the hand; the thaumatorium hotbar shift-click merged a stack into itself; seal menus stayed valid anywhere and accepted mutations from non-owners; the Pech trade output skipped a full stack; and the thaumatorium recipe packet now validates distance, the open menu and the sender's knowledge.
- **Research table** opens with an empty hand and always carries its position to the client; **hex and cognition tables** no longer lose registry-dependent item components on load or throw when the tile is not visible yet.
- **Arcane workbench result shift-click** can no longer dupe or lose the result, and the workbench no longer overwrites synced vis from the client.
- **Aspect tooltips**: the 9-arg path no longer reads a stale item stack, the scanner's display key is component-aware, and empty negative entries no longer shadow later registrations.
- **Cinderpearl only grows on sand** (block placement and world generation), matching the original.
- **Thaumometer ground model** spins around its centre at the size of other items, and the discovery/hex table placement is compensated so it still lies flat.
- **Rift core** is drawn after the outline; **jar glass** is culled so aura nodes are no longer dimmed; **tentacle segments** are re-conjugated so the taper does not spread them apart.
- **Sky scan** selects the sun/moon by actual alignment and phase, so both bodies are obtainable again.

### Tests & docs

- 7 domain audits (wands, machines, worldgen, entities, items, research/GUI, render core) with fixes covered by new unit tests and in-game GameTests in both projects.
- 3 GUI audits reproduced every confirmed bug on a real dedicated GameTest server before fixing it.
- Full unit suites are green in both loaders; the release workflow builds both branches and attaches both jars to this release.
