# Arcaneresearch — Release Notes (Forge 1.20.1 & NeoForge 26.4)

## Beta Build v25 — what's new since Beta Build v24

This release ships both loader jars: `Beta.Build.v25.Forge.1.20.1.jar` and `Beta.Build.v25.NeoForge.26.4.jar`.

### Added

- **Aspects for every mod item and focus** — a full audit of all 668 registered items leaves zero without aspects in both loaders. Foci that only come from infusion recipes (which never reached the recipe fallback) now have explicit aspects, and the same aspect sets are registered in 1.20.1 and 26.4.
- **Vanilla-style spawn egg textures** — a proper 16x16 egg silhouette with highlight/shading and a clustered spot overlay, replacing the flat placeholder; all 20 eggs keep their existing 1.20.1 colour pairs.
- **Galactic alphabet text** in the Thaumonomicon and the discovery note. Hidden text is rendered through Minecraft's `minecraft:alt` font (the enchanting-table Standard Galactic Alphabet) with deterministic per-position glyphs instead of vanilla `§k` obfuscation, so it no longer flickers into random characters every frame. A slow cycle counter is supported but off.
- **Question mark for unstudied aspects** in the discovery note: unknown aspects keep their slot and draw the existing `aspects/_unknown.png` asset instead of leaving an empty space.
- **Shared note subsystem** (`NoteData`, `NoteStage`, `NoteDataCodec`, `NoteStorage`, `NoteResearchIndex`, `NoteDisplay`, `NotePipeline`) and **shared scan subsystem** (`ScanKind`, `ScanTarget`, `ScanResolver`, `ScanAspects`, `ScanPlatform`, `ScanService`, `ScanSkyAngles`, `ScanSkyModel`, `ScanStudyTracker`, `ScanHandAnimation`), with the same class layout in both projects and a platform seam for the version-specific APIs.
- **Sky-scan simulation test** covering a full day cycle, the visible sun/moon, moon phases, hidden-body rejection and the inherited zenith-yaw quirk.
- **Wand-tip architecture** (`WandPose`, `WandTipTracker`): one pose builder shared by the hand renderer and the tip solver, per-hand owner-scoped tracker state, per-slot scratch objects and no global mutable statics.
- **Runtime migration for the legacy biome-modifier id**: worlds/datapacks that still ship `arcaneresearch:add_thaumcraft_ores` are reconciled at load (an old override wins under the new canonical id, an old-only entry is migrated, never both), with one log line per world load. A temporary note (`TEMPORARY_BIOME_MODIFIER_MIGRATION.md`) documents its removal.

### Changed

- **Legacy TC naming cleaned up** in both projects: `TCShaderHandler` → `ArcaneShaderHandler`, `TCRenderTypes` → `ArcaneRenderTypes`, `TCRenderPipelines` → `ArcaneRenderPipelines`, `FXGeneric.TC_*` constants renamed, plus the shader/post-effect assets. The `tc.*` language namespace is now `arcaneresearch.*` (old keys are kept for one release as a compatibility fallback), and Java literals and dynamic prefixes were updated.
- **Depth/order system** for custom rendering (`RenderOrder` bands, `LayerClass`, run-based `MultiBufferSource` with SEQUENTIAL/STRICT_PER_RUN/BY_CATEGORY policies) replacing fixed order constants and ad-hoc ordering.
- **Cross-mod tags** use the `c:` namespace on 26.4; 1.20.1 keeps `forge:`.

### Fixed

- **Research tables**: the "Create Theory" button was swallowed by the 26.4 slot-group hit test (buttons are now tested first); empty-hand opening was missing `useWithoutItem`; the menu payload now always carries the table position.
- **Cognition and hex note tables**: the Research button, hex paging, aspect combining and note drag/drop were all dead because 26.4 changed mouse-button numbering (left is `1`, not `0`); the client menu no longer throws when the tile is not visible; note-table NBT now preserves registry-dependent item components on load and keeps flags in the update tag.
- **Discovery notes**: a complete note is consumed in survival but kept in creative, exactly like 1.20.1 (`ItemStack.consume`).
- **Sky scan**: the sun/moon body is chosen by actual alignment (and only above the horizon) instead of a night flag derived from the sun's elevation, with the 26.4 eased timeline angles honoured; sun and moon are obtainable again in both loaders.
- **Eldritch obelisk**: correct depth write for the tunnel/side/cap layers, unlit shading for the plane layers, additive star layers over the opaque tunnel, an opaque far-LOD quad, and stars visible without painting over the model.
- **Rift core** is drawn after the outline again; **jars** no longer overlap each other (band allocation no longer collapses on higher-band keys, strict per-run order for jar buffers); **aura nodes in jars** are no longer dimmed by double-sided glass; **tentacle segments** are re-conjugated so the taper does not spread them apart.
- **Blueprint preview**: exact fit inside the real 204x240 page rectangle with centring and scissor clipping, and the JEI preview honours the recipe-area pose; page arrows are drawn above the PiP preview.
- **Thaumometer**: the dropped-item model spins around its centre at the size of other items, and the discovery/hex table placement is compensated so the thaumometer still lies flat.
- **World aspect tags** use an unlit, no-depth pipeline with explicit alpha, and 1.20.1 world text is snapped to the pixel grid to stop the shimmer.
- **Infusion matrix particles** restore the 1.20.1 depth-mask per particle type, honour `shouldCull` and the particle AABB, fall back to the missing sprite, and use a dedicated halo pipeline.
- **Thaumatorium** crafting: recipe identity bridge, empty-hand interaction, essentia from the output face, resolved-recipe requirements and a refreshed client recipe list.

### Tests & docs

- New unit tests in both projects: note stage/codec, scan resolver/sky simulation, render-order/layer-class/buffer policies, wand pose/tracker, blueprint projection, slime dimensions, recipe data and language integrity.
- Targeted suites are green in both loaders; the release workflow builds both branches and attaches both jars to this release.
