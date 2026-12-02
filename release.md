# Arcaneresearch — Release Notes (Forge 1.20.1)

**Beta Build 19** — squash-merge `forge/1.20.1-dev` -> `forge/1.20.1`.

Only these branches are covered here: **`forge/1.20.1-dev`** (this branch) and **`forge/1.20.1`** (1.20.1). Nothing here refers to `main`, `neoforge/26.3`, `neoforge/26.3-dev`, `forge/1.20.1-magic-features`, `forge/1.20.1-magicspawner`, `forge/thaumic_energistics/1.20.1`, `npc-layers`, or `Arcane-Research-26.3`.

Same `## Added` / `## Changed` / `## Fixed` layout as `Beta Build 18`. Commit message prefixes: `ADD:` / `FIX:` / `UPDATE:`.

---

## Beta Build 19 — what's new since Beta Build 18

### Added

- **Faithful silverwood sapling (original Thaumcraft 1.12.2 `WorldGenSilverwoodTrees(true,7,4)`).** `arcaneresearch:silverwood_sapling` grows `silverwood_log` + `silverwood_leaves`, **1x1 (no 2x2; 2x2 only for greatwood)**, two-phase `stage 0->1->tree`, `getMaxLocalRawBrightness(pos.above())>=9 && nextInt(7)==0`, not lit; sapling -> `silverwood_tree_from_sapling` (`SilverwoodTreeFeature`, `worldGen=false`, flag 3, no shimmerleaf) instead of `big_silverwood_tree`; `height=nextInt(4)+7 in [7,10]`; `canSustainPlant(...,(IPlantable)Blocks.OAK_SAPLING)`; original `onPlantGrow` grass/mycelium->dirt replicated; space check `i1=y..y+height+1`, `spread=1/0@y/3@top3`, `isAir/isLeaves/isReplaceable`, `i1>y->fail`; canopy `11x11`, `k2=y+height-5..y+height+3+nextInt(3)`, `clamp(k2,y+height-3,y+height)`, `dist<10+nextInt(8)`, `canBeReplacedByLeaves`, `persistent=false`; trunk `plus-5` + cap; base flare `+-2` (axis X/Z) + corners `prob 2/3`; crown flare `y+height-4` `+-2` + corners `prob 1/3`; `func_175903_a` air/leaves/replaceable; sapling removal/restore flag 4 by vanilla `SaplingBlock`+`AbstractTreeGrower` (Forge `SaplingGrowTreeEvent`).
- **Bonemeal parity.** `isValidBonemealTarget=true`; `isBonemealSuccess <0.25` (world random; 1.20.1 name; original `canUseBonemeal <0.25D`); first `stage 0->1`, second (25%) tree; no light check.
- **Shimmerleaf.** Original silverwood sapling does NOT spawn shimmerleaf (`worldgen=!doBlockNotify`); `worldGen=true` `silverwood_tree` + `shimmerleaf_patch` does. `WorldGenCustomFlowers`: 18 attempts, `+-8/+-4/+-8`, air, below `Blocks.GRASS || Blocks.SAND`, flag 3. `BlockShimmerleaf.mayPlaceOn +Blocks.SAND`.
- **Nightshade bush polish.** `arcaneresearch:nightshade_bush`: **flat item** `minecraft:item/generated` + `layer0 block/nightshade_bush`; **non-full bush hitbox** `getShape -> Block.box(5,0,5,11,10,11)`; `noCollission`; `noOcclusion`; `isSuffocating/isViewBlocking/isValidSpawn=false`; **`BlockBehaviour.OffsetType.XZ`**; `BushBlock`; `minecraft:block/cross`; `canSustainPlant(PlantType.PLAINS)`; `canSurvive`; `instabreak`; `SoundType.GRASS`; `mapColor=PLANT`; `getFlammability=0`/`getFireSpreadSpeed=0`; `entityInside` (`!isClientSide`, `LivingEntity`) `hurt(magic,1F)` + `POISON 140`; loot `nightshade_bush` (shears) + `nightshade_berries 1..3`. (Nightshade original is Tainted Magic, not Thaumcraft 1.12.2.)
- **In-game simulation tests** `SilverwoodSaplingSimulationTest` (`@GameTestHolder`, `@GameTest`, `@PrefixGameTestTemplate(false)`, `ingametest/default_3x3x3`, `gradlew runGameTestServer`): bonemeal, direct `advanceTree`, random tick, **leaves persist**, **worldgen shimmerleaf**.

### Changed

- **Flags.** `func_175903_a -> super` `doBlockNotify ? 3 : 2` -> `worldGen ? 2 : 3`; sapling `flag 4`; shimmerleaf `flag 3`.
- **1.12.2 -> 1.20.1.** `material` removed -> `mapColor`; official names; `canBeReplacedByLeaves`≡`isAir||isLeaves||isReplaceable`; `func_176200_f`->`canBeReplaced`; `func_175623_d`->`isAir`; `func_175671_l`->`getMaxLocalRawBrightness`; `canUseBonemeal`->`isBonemealSuccess`; `onEntityCollidedWithBlock`->`entityInside`; `onPlantGrow` removed (replicated; Forge `onTreeGrow` exists); `canSustainLeaves`/`isWood` removed -> `minecraft:logs`; `DamageSource("nightshade")`->`magic`; tags `data/.../tags/blocks`; `minecraft:item/generated`.
- `minecraft:logs_that_burn` = `greatwood_log` + `silverwood_log`; `warpwood*` `0`-flammable not added to `non_flammable_wood` here.

### Fixed

- **Silverwood sapling never grew.** `generateTree` always `return false`. Cause: original MC **1.12.2** `y>=1`, `y+height+1<=256`, `y<256-height-1`, `i1>=0&&i1<256`, `minY=0`, `maxHeight=256`; MC **1.20.1** `minY=-64`, `maxHeight=320`. Now `y<=minY`, `y+height+1>maxBuildHeight`, `y>=maxBuildHeight-height-1`, `i1<minY||i1>=maxY`. (`canSustain=true`, `isBush=true`.)
- **Silverwood leaves decayed.** Original `BlockLogsTC.canSustainLeaves=true`, `isWood=true`, `func_180663_b`+`beginLeavesDecay`, `leavesSilverwood decayable`. 1.20.1 has no `canSustainLeaves`/`isWood`; vanilla `LeavesBlock` uses `DISTANCE` + `minecraft:logs`. `minecraft:tags/blocks/logs.json` `minecraft:logs`; silverwood `persistent=false`. Removed redundant `data/minecraft/tags/block/logs.json`.
- **Wrong silverwood feature.** `big_silverwood_tree`->`silverwood_tree_from_sapling`; `min 8/random 5`->`min 7/random 4`; `worldGen=true` always->`worldGen` flag.
- **Bonemeal combined wrongly.** `<0.25f` on `isValidBonemealTarget` + vanilla `<0.45` -> ~11%; now `isBonemealSuccess <0.25`.
- **Shimmerleaf missing.** sapling no shimmerleaf; `worldGen=true`; ground `grass/sand`; `mayPlaceOn +sand`.
- **Nightshade.** full-cube->`box(5,0,5,11,10,11)`; no offset->`XZ`; 3D item->flat; silverwood sapling `lightLevel(5)` removed; `silverwood_log lightLevel=5` kept.

---

## Tags (1.20.1, `data/<ns>/tags/blocks`, `replace:false`, on these two branches)

- `minecraft:logs`: `greatwood_log`, `silverwood_log`, `taint_log`, `warpwood_log`, `warpwood_log_knot`. `minecraft:logs_that_burn`, `minecraft:leaves`, `minecraft:planks`, `minecraft:saplings`, `minecraft:wooden_slabs`, `minecraft:wooden_stairs`, `minecraft:mineable/axe`, `minecraft:mineable/pickaxe`, `minecraft:mineable/shovel`, `minecraft:beacon_base_blocks`, `minecraft:needs_*`, `minecraft:tags/items/*`, `minecraft:tags/damage_type/*`, `forge:*`.
- `arcaneresearch:tags/blocks/*` + `arcaneresearch:tags/items/*` + `arcaneresearch:tags/worldgen/*`. `arcaneresearch:logs`, `arcaneresearch:leaves`, `arcaneresearch:saplings`, `arcaneresearch:planks`.
- No redundant `data/minecraft/tags/block/logs.json`.
