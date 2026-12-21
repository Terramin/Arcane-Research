# Что осталось доделать

Состояние ветки `neoforge/26.4`: `compileJava` проходит, игровые тесты (`runGameTestServer`) — **36/36**, JUnit-набор (`test`) — **зелёный**, клиент стабилен (запускается, мир грузится). Остались только пункты, которые нельзя закрыть кодом без новых данных или которых нет в API 26.4.

## Миграция datapack-id

- **`arcaneresearch:add_thaumcraft_ores` → `arcaneresearch:add_arcaneresearch_ores`** (biome_modifier) выполнена. Свой файл мода снова называется `add_arcaneresearch_ores.json`; при загрузке мира реестр биом-модификаторов согласуется до заморозки (`RegistryLoadTaskMixin` в 26.4, `RegistryDataLoaderMixin` в 1.20.1). Если старый id пришёл из более приоритетного пака (оверрайд датапака), его содержимое копируется под новый id и применяется вместо файла мода; иначе старый отключается с одним предупреждением в логе. Если есть только старый id, его значение регистрируется под новым. Сам id нигде в мире не сохраняется, поэтому обычные сохранения переименование не ломает.

## Требует проверки в игре

- **Визуальная проверка рендера**: `TCRenderPipelines`, `TCRenderTypes`, `RiftRenderTypes`, `StarfieldShaders`, пост-эффекты. GLSL скомпилирован shaderc, JSON проверены кодеком 26.4, но картинка вживую не проверялась.
- **Создание мира**: `ModdedOverworldBiomeSource` + переопределённые `world_preset/{normal,large_biomes,amplified}.json`. Структура проверена JUnit-тестом `WorldPresetResourcesTest` (все три файла парсятся, overworld использует `arcaneresearch:overworld`, nether/end не тронуты, регистрация `overworld` в `ModBiomeSources` и её подключение в `Arcaneresearch` подтверждены по исходникам). Ручной выбор каждого пресета и фактическая генерация биомов в игре всё ещё не проверялись.
- **Анимация `teleport_warp`**: рампа (150/900/700 мс, smoothstep) теперь вычисляется в `teleport_warp.fsh` из `Globals.GameTime`, статичный `WarpStrength`-униформ удалён. Осталось только визуально подтвердить анимацию в игре.
- **Аура-нода**: xray-слои и аддитивные слои после перевода на `additiveTexturedNoCull`, `translucentPortal`, `ghostXray` и `additiveTexturedNoCullNoDepth` (плюс новый вариант пайплайна) компилируются и проходят тесты, но вид сквозь стены нужно проверить в игре.
- **Спец-рендеры предметов**: трансформации special-слоёв (`ItemSpecialArg`), rift jar, жезлы/посохи, node-устройства, rift mover, бросок `SpecialItem` (bob/вращение). Проверены модели и ссылки, но не картинка.
- **Таумономикон**: раскладка и цвета книги после перевода тинтов на ARGB; рецепты на страницах появляются после синхронизации рецептов при входе в мир.
- **HUD**: позиции/альфа слоёв, аддитивные vis/flux и блик уведомлений, warp-vignette, hunger tint, перелёт аспектов в угол, иконки knowledge gain, HUD жезла, радиальное меню, runic/soul hearts, отмена camera-overlays при blur.
- **Котёл и верстак**: GUI верстака, рендер котла (цвет воды биома, FX/звуки через `triggerEvent`), JEI-категории; у котла GUI нет и в 1.20.1.
- **Alembic / Smelter / Golem Builder / Focal Manipulator / Research Table / Deconstruction Table**: GUI (тинты, альфы, раскладка), рендеры BE и предметов, частицы/звуки, JEI. Логика и регистрации проверены тестами, картинка вживую — нет.

## Ограничения API 26.4 (точный эквивалент невозможен)

- **`invscan/mixin/GameRendererAccessor.java`** — единственный Java-файл из 1.20.1, которого нет в 26.4: поле `GameRenderer.effectActive` удалено.
- **`JarItemRenderer`** — якорь лейбла по грани модели недоступен: в `net/minecraft/client/renderer/item/ItemStackRenderState.java` класс `LayerRenderState` (строка 142) имеет только сеттеры (`setQuads`, строка 173), геттеров нет, поля `private`. Используется `JarLabelPlacement.fallback(false)`.
- **`Colour.glColour()` / `glColour(int)`** — в `com/mojang/blaze3d/systems/RenderSystem.java` (26.4) больше нет глобального цвета шейдера: `setShaderColor` отсутствует, остались только fog/light uniforms (`setShaderFog`, `setShaderLights`). Цвет теперь передаётся на каждый draw: ARGB-параметры `GuiGraphicsExtractor.fill/text/blit` (`net/minecraft/client/gui/GuiGraphicsExtractor.java`) и `BufferBuilder.setColor(...)` (`com/mojang/blaze3d/vertex/BufferBuilder.java:179,192`). Методы возвращают ARGB.
- **Ремонт брони** (`ArcaneresearchMaterials`, `TaintedMaterials`) — `net/minecraft/world/item/equipment/ArmorMaterial.java` хранит только `TagKey<Item> repairIngredient`; точный предмет ремонта задаётся на уровне предмета через `Item.Properties.repairable(Item)` (`net/minecraft/world/item/Item.java:504`). Пустой тег `arcaneresearch:no_repair` оставлен осознанно (внесён в `EMPTY_TAGS` теста).
- **`ItemPrimalCrusher` / `elemental_hoe`** - `stacksTo(1)`: `ItemStack.validateComponents` (`net/minecraft/world/item/ItemStack.java:279`) отклоняет `MAX_DAMAGE` вместе с `MAX_STACK_SIZE > 1` («Item cannot be both damageable and stackable»). В 1.20.1 у крушителя было 20, у мотыги 5; точное сохранение потребовало бы убрать прочность. Mining level: у `ToolMaterial` (`net/minecraft/world/item/ToolMaterial.java`) нет уровня, а `BlockTags.INCORRECT_FOR_NETHERITE_TOOL` (`net/minecraft/tags/BlockTags.java:177`) - самый мягкий из существующих тегов, то есть уровней выше незерита в 26.4 нет и поведение 1.20.1 (level 5) эквивалентно текущему.
- **`RiftMonitorRenderer`** — восстанавливать нечего: в 1.20.1 `IDimensionalFracture`/`BiomeMonitorColors` были только в TODO-комментариях, `TileRiftMonitor` отслеживает лишь `EntityFluxRift`.
- **`CrystalBlockStateModel.collectParts(RandomSource, List)`** — у перегрузки нет `BlockState`, поэтому цвет кристалла не посчитать; рабочая перегрузка с `level`/`pos` реализована.
- **`SpecialModelRenderer.submit`** не получает `ItemDisplayContext`; контекст передаётся своим `ItemSpecialArg` через собственный `ItemModel`. В `SpecialItemRenderer` смещение `0.25F * modelYScale` из 1.20.1 не воспроизводимо: у `LayerRenderState` нет геттеров, поэтому остаётся только bob-смещение.
- **Тинт иконок-предметов в GUI** невозможен: `graphics.item(...)` в 26.4 не принимает цвет (тинт применяется только к текстурам).
- **Аддитивное смешивание оверлея «запрещённого варпа»** в таумономиконе не воспроизводимо: в `GuiPipeline` нет аддитивного варианта, используется обычный альфа-блендинг.
- **Рецепты на страницах книги** приходят через `OnDatapackSyncEvent.sendRecipes` и `RecipesReceivedEvent`: у клиента 26.4 больше нет `RecipeManager`, поэтому до окончания синхронизации страница может показать «Recipe not found».
- **`CrucibleRecipeType.getId()`** (как и id arcane-рецептов) равен `null`: в 26.4 идентификатор живёт в `RecipeHolder`, а не в объекте рецепта. Мост Thaumatorium имеет fallback на null-ключ; другие потребители `getId()` получат null.
- **`TileCrucible.getRenderBoundingBox()`** больше не вызывается: в 26.4 этот хук переехал на `IBlockEntityRendererExtension`, а у котла нет BER, которому он нужен.
- **Оверлей сканирования в руке / `ScanRippleFx`** упрощён до цветного quad: в submit-модели 26.4 недоступны копирование основного фреймбуфера и кастомный шейдер.
- **`PortalWaveFx`** тоже упрощён до quad: шейдерный эффект `portal_wave` не перенесён на submit-пайплайн 26.4 и требует собственного RenderPipeline с адаптацией GLSL.
- **`RiftMonitorMeter`** не может подменить render type item-модели в submit-пайплайне 26.4: метр может перекрывать голограмму под золотым ободом. Для точного вида нужен ручной рендер квадов или миксин.
- **`EntityRiftJarItem`**: `ItemEntity.hurtServer` в 26.4 `final`, поэтому освобождение рифта перенесено на `onRemoval`; при подборе воронкой или слиянии item-энтити рифт может освободиться там, где 1.20.1 терял его молча.
- **Legacy-частицы**: мост на 26.4 сохраняет полные квады, UV, цвет, текстуру, blend и depth, но отсечение всегда выключено (в 1.20.1 часть типов куллилась), а тинт предметных вариантов `FXBoreParticles`/`FXBreakingFade` не восстановлен из-за другой item-tint системы.
- **`FocalManipulatorRenderer`**: смещения кристаллов вычислялись из GROUND-трансформа item-модели, но `ItemStackRenderState.LayerRenderState` в 26.4 не отдаёт `ItemTransform` — используются константы.

## Известные предупреждения клиента (не фатальны)

- **MaterialBaker**: предупреждений больше нет — `block/empty` получил `particle`, а все OBJ-модели (crystal_*, таумометр, caster/grapple, node_converter) имеют согласованные слоты материалов.
- **Остальные предупреждения устранены**: spawn egg, модели жидкостей, `node_converter`, а также падения JEI на кастомных crafting-рецептах (все они теперь реализуют `CraftingRecipe`).

## Осознанные отличия от 1.20.1

- **`ProxyEntities` / `ProxyTESR`** — `@Deprecated`-делегаты: вызывают `Arcaneresearch.ClientModEvents.registerRegistries(...)` через mod-bus, если регистрация ещё не выполнена. Основная регистрация по-прежнему в `ClientModEntrypoint` → `WandClientSetup` / `Arcaneresearch.registerRegistries`. Классы сохранены, чтобы не менять набор файлов 1.20.1.
- **Рецепты lead/silver/tin**: `crucible/cluster_*` и `*_ingot_to_nuggets` восстановлены, но при отсутствии мода с этими рудами/металлами ссылаются на пустые теги `c:ores/*`/`c:ingots/*` и игнорируются загрузчиком (warning); при наличии такого мода теги непустые и рецепты работают. Ссылки в research-страницах сохранены.
- **`data/forge/loot_modifiers/global_loot_modifiers.json`** удалён: 26.4 автоматически загружает все файлы из `loot_modifiers/`.
- **`TaintedMaterials.durability(ArmorType, int)`** — легаси-таблица воспроизведена по ординалам `ArmorType`; при изменении порядка ординалов значения поедут.

## Внешние дефекты (не наш код)

- **NeoForge 26.4-beta, async STRUCTURE_STARTS**: исключение в асинхронной задаче оставляет future статуса pending, и позже `STRUCTURE_REFERENCES` падает с `Requested chunk unavailable during world generation`. Наши структуры больше не бросают исключение (null-safe `NoiseColumn`), но дефект платформы стоит отправить в NeoForge с минимальным кейсом.

## Унаследовано от 1.20.1 (не регрессия порта)

- **Нет фолбэк-текстуры `textures/foci/unknown.png`** для неизвестного элемента линзы (`FocusEngine`).
- **24 файла `models/item/*.json`** всё ещё содержат legacy-блок `"overrides"`; рабочее поведение перенесено в `items/*.json` (range_dispatch), данные безвредны.
- **~269 `items/*.json`** и часть blockstates без зарегистрированных id — легаси-сироты из 1.20.1.
- **`CasterItemRenderer`** не зарегистрирован, как и в 1.20.1: его BEWLR никогда не вызывался, потому что модель не была custom-rendered. `HungryChestItemRenderer` в 1.20.1 регистрировался через `IClientItemExtensions`, в 26.4 подключён через `HungryChestItemModelEvents`.
