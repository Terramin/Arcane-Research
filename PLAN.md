# План порта: `forge/1.20.1` -> `neoforge/26.4`

Список всех файлов ветки `forge/1.20.1` (Forge 1.20.1) и их состояние в текущей ветке `neoforge/26.4` (NeoForge 26.4 / MC 26.4).

## Легенда

- `[x]` файл уже совпадает с 1.20.1
- `[ ]` файл есть, но отличается (нужен порт/сверка)
- `[!]` файл есть в 1.20.1, но отсутствует в 26.4 (нужно перенести)
- `[-]` файл есть только в 26.4 (не было в 1.20.1; проверить, не лишний ли)

## Сводка

| Всего в 1.20.1 | Совпадает | Отличается | Отсутствует | Лишних в 26.4 |
|---|---|---|---|---|
| 6409 | 3621 | 1568 | 1220 | 2291 |

## Java (main) (1665)


### `src\main\java\arcaneresearch`

- [ ] `Arcaneresearch.java`

### `src\main\java\arcaneresearch\api`

- [ ] `ArcaneresearchApi.java`
- [ ] `ArcaneresearchApiHelper.java`
- [ ] `ArcaneresearchInvHelper.java`
- [ ] `ArcaneresearchMaterials.java`
- [ ] `OreDictionaryEntries.java`

### `src\main\java\arcaneresearch\api\aspects`

- [ ] `Aspect.java`
- [x] `AspectEventProxy.java`
- [ ] `AspectHelper.java`
- [x] `AspectList.java`
- [ ] `AspectListCodec.java`
- [ ] `AspectLookupRules.java`
- [x] `AspectRegistry.java`
- [ ] `AspectRegistryEvent.java`
- [x] `AspectSourceHelper.java`
- [ ] `EntityTagRules.java`
- [x] `IAspectContainer.java`
- [x] `IAspectSource.java`
- [x] `IEssentiaContainerItem.java`
- [x] `IEssentiaTransport.java`

### `src\main\java\arcaneresearch\api\aura`

- [ ] `AuraHelper.java`

### `src\main\java\arcaneresearch\api\blocks`

- [ ] `BlocksTC.java`
- [x] `ILabelable.java`

### `src\main\java\arcaneresearch\api\capabilities`

- [ ] `ArcaneresearchCapabilities.java`
- [ ] `IPlayerKnowledge.java`
- [ ] `IPlayerWarp.java`
- [x] `IRiftJar.java`
- [ ] `RiftJar.java`

### `src\main\java\arcaneresearch\api\casters`

- [x] `CasterTriggerRegistry.java`
- [x] `FocusEffect.java`
- [ ] `FocusEngine.java`
- [x] `FocusMedium.java`
- [x] `FocusMediumRoot.java`
- [x] `FocusMod.java`
- [ ] `FocusModSplit.java`
- [ ] `FocusNode.java`
- [ ] `FocusPackage.java`
- [x] `ICasterTriggerManager.java`
- [x] `IFocusBlockPicker.java`
- [x] `IFocusElement.java`
- [x] `IInteractWithCaster.java`
- [ ] `NodeSetting.java`
- [x] `Trajectory.java`

### `src\main\java\arcaneresearch\api\crafting`

- [x] `ContainerDummy.java`
- [ ] `CrucibleRecipe.java`
- [x] `IArcaneRecipe.java`
- [ ] `IArcaneWorkbench.java`
- [x] `IArcaneresearchRecipe.java`
- [x] `IDustTrigger.java`
- [x] `IInfusionStabiliser.java`
- [x] `IInfusionStabiliserExt.java`
- [x] `IStabilizable.java`
- [ ] `InfusionRecipe.java`
- [ ] `IngredientNBTTC.java`
- [x] `Part.java`
- [x] `RecipeMisc.java`
- [ ] `ShapedArcaneRecipe.java`
- [ ] `ShapelessArcaneRecipe.java`

### `src\main\java\arcaneresearch\api\crit`

- [ ] `CritApi.java`
- [ ] `CritAttributes.java`
- [ ] `CritConfig.java`
- [ ] `CritEventHandler.java`
- [ ] `CritManager.java`
- [x] `CritModifiers.java`
- [ ] `CritStats.java`
- [x] `CritTooltips.java`
- [x] `ICriticalModifier.java`

### `src\main\java\arcaneresearch\api\crit\events`

- [ ] `CriticalHitAppliedEvent.java`
- [ ] `CriticalHitEvent.java`

### `src\main\java\arcaneresearch\api\crit\mixin`

- [x] `CriticalHitMixin.java`

### `src\main\java\arcaneresearch\api\damagesource`

- [ ] `DamageSourceArcaneresearch.java`
- [ ] `DamageSourceIndirectArcaneresearchEntity.java`

### `src\main\java\arcaneresearch\api\entities`

- [x] `IEldritchMob.java`
- [x] `ITaintedMob.java`

### `src\main\java\arcaneresearch\api\event`

- [ ] `RiftJarVoidItemEvent.java`

### `src\main\java\arcaneresearch\api\golems`

- [ ] `EnumGolemTrait.java`
- [ ] `GolemHelper.java`
- [x] `IGolemAPI.java`
- [x] `IGolemProperties.java`
- [x] `ISealDisplayer.java`
- [ ] `ProvisionRequest.java`

### `src\main\java\arcaneresearch\api\golems\parts`

- [ ] `GolemAddon.java`
- [ ] `GolemArm.java`
- [ ] `GolemHead.java`
- [ ] `GolemLeg.java`
- [ ] `GolemMaterial.java`
- [x] `GolemPartRegistry.java`
- [x] `IGenericFunction.java`
- [ ] `PartModel.java`

### `src\main\java\arcaneresearch\api\golems\seals`

- [ ] `ISeal.java`
- [x] `ISealConfigArea.java`
- [x] `ISealConfigFilter.java`
- [x] `ISealConfigToggles.java`
- [x] `ISealEntity.java`
- [x] `ISealGui.java`
- [x] `SealPos.java`

### `src\main\java\arcaneresearch\api\golems\tasks`

- [x] `Task.java`

### `src\main\java\arcaneresearch\api\internal`

- [ ] `CommonInternals.java`
- [x] `DummyInternalMethodHandler.java`
- [x] `IInternalMethodHandler.java`
- [x] `WeightedRandomLoot.java`
- [ ] `WorldCoordinates.java`

### `src\main\java\arcaneresearch\api\items`

- [x] `IArchitect.java`
- [x] `ICriticalGear.java`
- [x] `IGoggles.java`
- [x] `IGogglesDisplayExtended.java`
- [x] `IPortalDestination.java`
- [x] `IRechargable.java`
- [x] `IRevealer.java`
- [x] `IRunicArmor.java`
- [x] `IScribeTools.java`
- [x] `IVisDiscountGear.java`
- [x] `IWarpingGear.java`
- [ ] `ItemGenericEssentiaContainer.java`
- [ ] `ItemsTC.java`
- [ ] `RechargeHelper.java`

### `src\main\java\arcaneresearch\api\lifesteal`

- [x] `ILifestealSource.java`
- [x] `LifestealApi.java`
- [ ] `LifestealManager.java`
- [x] `LifestealModifiers.java`
- [x] `LifestealStats.java`

### `src\main\java\arcaneresearch\api\lifesteal\events`

- [ ] `LifestealAppliedEvent.java`
- [ ] `LifestealEvent.java`

### `src\main\java\arcaneresearch\api\lore`

- [x] `LoreAPI.java`

### `src\main\java\arcaneresearch\api\lore\mixin`

- [ ] `ItemStackLoreMixin.java`

### `src\main\java\arcaneresearch\api`

- [x] `package-info.java`

### `src\main\java\arcaneresearch\api\portals`

- [x] `IPortal.java`
- [x] `IPortalShape.java`
- [ ] `PortalApi.java`
- [x] `PortalDestination.java`

### `src\main\java\arcaneresearch\api\potions`

- [ ] `PotionFluxTaint.java`
- [ ] `PotionVisExhaust.java`

### `src\main\java\arcaneresearch\api\rarity`

- [ ] `RarityApi.java`

### `src\main\java\arcaneresearch\api\research`

- [x] `IScanEventHandler.java`
- [x] `IScanThing.java`
- [ ] `ResearchAddendum.java`
- [ ] `ResearchCategories.java`
- [ ] `ResearchCategory.java`
- [ ] `ResearchEntry.java`
- [ ] `ResearchEvent.java`
- [ ] `ResearchStage.java`
- [x] `ScanAspect.java`
- [ ] `ScanBlock.java`
- [x] `ScanBlockState.java`
- [ ] `ScanEntity.java`
- [x] `ScanItem.java`
- [ ] `ScanMaterial.java`
- [ ] `ScanOreDictionary.java`
- [x] `ScanResult.java`
- [ ] `ScanningManager.java`

### `src\main\java\arcaneresearch\api\research\knowledge`

- [ ] `KnowledgeDataSerializer.java`
- [x] `KnowledgeKey.java`
- [x] `PlayerKnowledgeData.java`
- [x] `ResearchState.java`

### `src\main\java\arcaneresearch\api\research\notes`

- [x] `INoteData.java`
- [ ] `NoteData.java`
- [x] `Notes.java`

### `src\main\java\arcaneresearch\api\research\theorycraft`

- [x] `AidBookshelf.java`
- [ ] `CardAnalyze.java`
- [x] `CardBalance.java`
- [x] `CardExperimentation.java`
- [ ] `CardInspired.java`
- [ ] `CardNotation.java`
- [x] `CardPonder.java`
- [ ] `CardReject.java`
- [x] `CardRethink.java`
- [ ] `CardStudy.java`
- [x] `ITheorycraftAid.java`
- [ ] `ResearchTableData.java`
- [ ] `TheorycraftCard.java`
- [x] `TheorycraftManager.java`

### `src\main\java\arcaneresearch\api\util`

- [x] `FluxRiftReconstructor.java`

### `src\main\java\arcaneresearch\api\wands`

- [ ] `FocusItem.java`
- [ ] `FocusUpgradeType.java`
- [x] `IArchitectExtended.java`
- [x] `IFocusHost.java`
- [ ] `IFocusHostWand.java`
- [x] `IFocusPicker.java`
- [x] `IWandRodOnUpdate.java`
- [x] `IWandTriggerManager.java`
- [x] `IWandable.java`
- [ ] `WandCap.java`
- [x] `WandHelper.java`
- [ ] `WandRod.java`
- [x] `WandTriggerRegistry.java`

### `src\main\java\arcaneresearch\client`

- [ ] `WandClientSetup.java`

### `src\main\java\arcaneresearch\client\events`

- [ ] `ClientRenderEvents.java`
- [ ] `WandClientEvents.java`

### `src\main\java\arcaneresearch\client\fx`

- [ ] `FXDispatcher.java`
- [ ] `FxWaveShaders.java`
- [ ] `GolemEmoteParticles.java`
- [ ] `ParticleEngine.java`
- [ ] `PlayerGlitchLayer.java`
- [ ] `PortalChargeFx.java`
- [ ] `PortalWaveFx.java`
- [ ] `SanitySoapFx.java`
- [ ] `ScanRippleFx.java`
- [ ] `StarfieldGeometry.java`
- [ ] `StarfieldShaders.java`
- [ ] `WandFX.java`

### `src\main\java\arcaneresearch\client\fx\beams`

- [ ] `FXArc.java`
- [ ] `FXBeamBore.java`
- [ ] `FXBeamPower.java`
- [ ] `FXBeamWand.java`
- [ ] `FXBolt.java`
- [ ] `FXLightning.java`

### `src\main\java\arcaneresearch\client\fx\other`

- [ ] `FXBoreStream.java`
- [ ] `FXEssentiaStream.java`
- [ ] `FXShieldRunes.java`
- [ ] `FXSonic.java`
- [ ] `FXTimedStream.java`
- [ ] `FXVoidStream.java`
- [ ] `HemisModel.java`
- [ ] `MistEffect.java`

### `src\main\java\arcaneresearch\client\fx\particles`

- [ ] `ArcaneresearchParticle.java`
- [ ] `FXBlockRunes.java`
- [ ] `FXBlockWard.java`
- [ ] `FXBoreParticles.java`
- [ ] `FXBoreSparkle.java`
- [ ] `FXBreakingFade.java`
- [ ] `FXCrucibleBubble.java`
- [ ] `FXDigging.java`
- [ ] `FXEssentiaTrail.java`
- [ ] `FXFireMote.java`
- [ ] `FXGeneric.java`
- [ ] `FXGenericGui.java`
- [ ] `FXGenericP2E.java`
- [ ] `FXGenericP2P.java`
- [ ] `FXPlane.java`
- [ ] `FXSlimyBubble.java`
- [ ] `FXSmokeSpiral.java`
- [ ] `FXSwarm.java`
- [ ] `FXSwarmRunes.java`
- [ ] `FXTaintParticle.java`
- [ ] `FXVent.java`
- [ ] `FXVent2.java`
- [ ] `FXVisSparkle.java`
- [ ] `FXWisp.java`

### `src\main\java\arcaneresearch\client\gui`

- [ ] `BlueprintBlockAccess.java`
- [ ] `GuiRenderHelper.java`
- [ ] `RecipeGroups.java`
- [ ] `RecipeRenderer.java`
- [ ] `ResearchToast.java`

### `src\main\java\arcaneresearch\client\gui\screens`

- [ ] `ArcaneBoreScreen.java`
- [ ] `ArcaneWorkbenchScreen.java`
- [ ] `AuraTotemScreen.java`
- [ ] `DeconstructScreen.java`
- [ ] `FocalManipulatorScreen.java`
- [ ] `FocusPouchScreen.java`
- [ ] `GolemBuilderScreen.java`
- [ ] `HandMirrorScreen.java`
- [ ] `HungryChestScreen.java`
- [ ] `LogisticsScreen.java`
- [ ] `PechScreen.java`
- [ ] `PotionSprayerScreen.java`
- [ ] `ResearchBrowserScreen.java`
- [ ] `ResearchPageScreen.java`
- [ ] `ResearchTableScreen.java`
- [ ] `SealScreen.java`
- [ ] `SmelterScreen.java`
- [ ] `SpaScreen.java`
- [ ] `ThaumatoriumScreen.java`
- [ ] `TurretFocusScreen.java`
- [ ] `TurretScreen.java`
- [ ] `VoidSiphonScreen.java`

### `src\main\java\arcaneresearch\client\gui\widgets`

- [ ] `HoverButton.java`
- [ ] `ImageButton.java`
- [ ] `PlusMinusButton.java`
- [ ] `ScrollButton.java`
- [ ] `SliderWidget.java`
- [ ] `SpinnerWidget.java`
- [ ] `ToggleButton.java`

### `src\main\java\arcaneresearch\client\lib`

- [ ] `AlphaBufferSource.java`
- [ ] `AspectRenderer.java`
- [ ] `GhostItem.java`
- [ ] `NotifyHandler.java`
- [ ] `PlayerNotifications.java`
- [ ] `UtilsFX.java`

### `src\main\java\arcaneresearch\client\lib\events`

- [ ] `AspectTooltipEvents.java`
- [ ] `BlurVisionHandler.java`
- [ ] `ClientEvents.java`
- [ ] `FogHandler.java`
- [ ] `HudHandler.java`
- [ ] `KeyHandler.java`
- [ ] `PlayerGlitchFx.java`
- [ ] `PortalWarpFx.java`
- [ ] `RunicShieldHud.java`
- [ ] `TCShaderHandler.java`
- [ ] `WandHudHandler.java`
- [ ] `WandRenderingHandler.java`
- [ ] `WandTipHelper.java`

### `src\main\java\arcaneresearch\client\lib\events\handler`

- [ ] `ParticleHandler.java`
- [ ] `RadialMenuHandler.java`

### `src\main\java\arcaneresearch\client\lib\obj`

- [x] `Material.java`
- [ ] `MaterialLibrary.java`
- [ ] `MeshLoader.java`
- [ ] `MeshModel.java`
- [x] `MeshPart.java`

### `src\main\java\arcaneresearch\client\models\armor`

- [ ] `CultistPlateArmorModel.java`
- [ ] `CultistRobeArmorModel.java`
- [ ] `FortressArmorModel.java`
- [ ] `GogglesHeadModel.java`
- [ ] `LeaderArmorModel.java`
- [ ] `RobeArmorModel.java`
- [ ] `ThaumiumArmorModel.java`
- [ ] `VoidArmorModel.java`
- [ ] `VoidRobeArmorModel.java`

### `src\main\java\arcaneresearch\client\models\block`

- [ ] `BannerModel.java`
- [ ] `BellowsModel.java`
- [ ] `BellowsNozzleModel.java`
- [ ] `BrainModel.java`
- [ ] `CentrifugeModel.java`
- [ ] `CrystalBakedModel.java`
- [ ] `JarModel.java`
- [ ] `JarNodeModel.java`
- [ ] `ResearchTableModel.java`
- [ ] `TubeValveModel.java`

### `src\main\java\arcaneresearch\client\models\entity`

- [ ] `ArcaneBoreModel.java`
- [ ] `CrossbowModel.java`
- [ ] `EldritchCrabModel.java`
- [ ] `EldritchGolemModel.java`
- [ ] `EldritchGuardianModel.java`
- [ ] `FireBatModel.java`
- [ ] `GolemModel.java`
- [ ] `GrapplerModel.java`
- [ ] `PechModel.java`
- [ ] `PortalModel.java`
- [ ] `SpellBatModel.java`
- [ ] `TaintSeedModel.java`
- [ ] `TaintacleModel.java`

### `src\main\java\arcaneresearch\client\renderers`

- [ ] `ArchitectOverlayRenderer.java`
- [ ] `DamageHealthTextRenderer.java`
- [x] `DeconstructionTablePlacement.java`
- [ ] `JarLabelRenderer.java`
- [ ] `RiftGeometry.java`
- [ ] `RiftRenderTypes.java`
- [ ] `ScanPopupRenderer.java`
- [ ] `SealRenderer.java`
- [ ] `TCRenderTypes.java`
- [ ] `WorldAspectRenderer.java`

### `src\main\java\arcaneresearch\client\renderers\block`

- [ ] `CrystalModel.java`

### `src\main\java\arcaneresearch\client\renderers\entity`

- [ ] `ArcaneBoreRenderer.java`
- [ ] `ArcaneresearchProjectileRenderer.java`
- [ ] `BottleTaintRenderer.java`
- [ ] `BrainyZombieRenderer.java`
- [ ] `CultistLeaderRenderer.java`
- [ ] `CultistPortalGreaterRenderer.java`
- [ ] `CultistPortalRenderer.java`
- [ ] `CultistRenderer.java`
- [ ] `EldritchCrabRenderer.java`
- [ ] `EldritchGolemRenderer.java`
- [ ] `EldritchGuardianRenderer.java`
- [ ] `EldritchOrbRenderer.java`
- [ ] `EldritchWardenRenderer.java`
- [ ] `EmberRenderer.java`
- [ ] `FallingTaintRenderer.java`
- [ ] `FireBatRenderer.java`
- [ ] `FluxRiftRenderer.java`
- [ ] `FocusCloudRenderer.java`
- [ ] `FocusMineRenderer.java`
- [ ] `FrostShardRenderer.java`
- [ ] `GogglesCurioLayer.java`
- [ ] `GolemDartRenderer.java`
- [ ] `GolemObjLayer.java`
- [ ] `GolemOrbRenderer.java`
- [ ] `GolemRenderer.java`
- [ ] `GrappleRenderer.java`
- [ ] `HomingShardRenderer.java`
- [ ] `InhabitedZombieRenderer.java`
- [ ] `MindSpiderRenderer.java`
- [ ] `NoProjectileRenderer.java`
- [ ] `PechRenderer.java`
- [ ] `PortalRenderer.java`
- [ ] `PrimalArrowRenderer.java`
- [ ] `PrimalOrbRenderer.java`
- [ ] `RiftBlastRenderer.java`
- [ ] `RiftJarItemEntityRenderer.java`
- [ ] `ShockOrbRenderer.java`
- [ ] `SpecialItemRenderer.java`
- [ ] `SpellBatRenderer.java`
- [ ] `TaintCrawlerRenderer.java`
- [ ] `TaintSeedRenderer.java`
- [ ] `TaintSwarmRenderer.java`
- [ ] `TaintacleRenderer.java`
- [ ] `ThaumicSlimeRenderer.java`
- [ ] `TurretCrossbowAdvancedRenderer.java`
- [ ] `TurretCrossbowRenderer.java`
- [ ] `TurretEldritchRenderer.java`
- [ ] `TurretFocusRender.java`
- [ ] `TurretFocusRenderer.java`
- [ ] `TurretObjModel.java`
- [ ] `WandProjectileRender.java`
- [ ] `WispRenderer.java`

### `src\main\java\arcaneresearch\client\renderers\entity\golem`

- [ ] `GolemRenderContext.java`
- [ ] `GolemRenderHelper.java`
- [ ] `GolemRenderHooks.java`
- [ ] `ObjModel.java`
- [ ] `PartModelBreakers.java`
- [ ] `PartModelClaws.java`
- [ ] `PartModelDarts.java`
- [ ] `PartModelHauler.java`
- [ ] `PartModelWheel.java`

### `src\main\java\arcaneresearch\client\renderers\entity\mob`

- [ ] `LayerTainted.java`
- [ ] `PechHeldItemLayer.java`

### `src\main\java\arcaneresearch\client\renderers\item`

- [ ] `CasterItemRenderer.java`
- [ ] `CustomRendererItemModel.java`
- [ ] `DeconstructionItemModelEvents.java`
- [ ] `DeconstructionTableItemRenderer.java`
- [ ] `EldritchPortalItemRenderer.java`
- [ ] `EldritchPortalModelEvents.java`
- [ ] `HungryChestItemRenderer.java`
- [x] `JarItemGroundOffset.java`
- [x] `JarItemLabelSide.java`
- [ ] `JarItemModel.java`
- [ ] `JarItemModelEvents.java`
- [ ] `JarItemQuads.java`
- [ ] `JarItemRenderer.java`
- [x] `JarLabelPlacement.java`
- [ ] `NodeDeviceItemRenderer.java`
- [ ] `NodeItemRenderer.java`
- [ ] `NodeModelEvents.java`
- [ ] `RiftJarItemRenderer.java`
- [ ] `RiftMonitorItemModelEvents.java`
- [ ] `RiftMonitorItemRenderer.java`
- [ ] `RiftMoverItemRenderer.java`
- [ ] `SwordBlockAnimation.java`
- [ ] `ThaumometerHandRenderer.java`
- [ ] `WandBoxGeometry.java`
- [ ] `WandDisplayModel.java`
- [ ] `WandItemModelRenderer.java`
- [ ] `WandItemRenderer.java`
- [ ] `WandModelEvents.java`
- [ ] `WandUseAnimation.java`

### `src\main\java\arcaneresearch\client\renderers\model`

- [ ] `ConnectedGlassModel.java`

### `src\main\java\arcaneresearch\client\renderers\tile`

- [ ] `AlembicRenderer.java`
- [ ] `AuraNodeRenderHelper.java`
- [ ] `AuraNodeRenderer.java`
- [ ] `BannerRenderer.java`
- [ ] `BellowsRenderer.java`
- [ ] `CentrifugeRenderer.java`
- [ ] `CrucibleRenderer.java`
- [ ] `DeconstructTileRenderer.java`
- [ ] `DioptraRenderer.java`
- [ ] `EldritchAltarRenderer.java`
- [ ] `EldritchCapRenderer.java`
- [ ] `EldritchCrabRenderer.java`
- [ ] `EldritchLockRenderer.java`
- [ ] `EldritchNothingRenderer.java`
- [ ] `EldritchObeliskRenderer.java`
- [ ] `EldritchPortalRenderer.java`
- [ ] `EnergizedNodeRenderer.java`
- [ ] `EssentiaMirrorRenderer.java`
- [ ] `FocalManipulatorRenderer.java`
- [ ] `FunnelRenderer.java`
- [ ] `GolemBuilderRenderer.java`
- [ ] `HoleRenderer.java`
- [ ] `HungryChestRenderer.java`
- [ ] `InfusionMatrixRenderer.java`
- [ ] `JarBrainRenderer.java`
- [ ] `JarNodeRenderer.java`
- [ ] `JarRenderer.java`
- [ ] `MirrorRenderer.java`
- [ ] `NodeConverterRenderer.java`
- [ ] `ObeliskCapModels.java`
- [ ] `PatternCrafterRenderer.java`
- [ ] `PedestalRenderer.java`
- [ ] `RechargePedestalRenderer.java`
- [ ] `ResearchTableRenderer.java`
- [ ] `RiftJarRenderer.java`
- [ ] `RiftMonitorMeter.java`
- [ ] `RiftMonitorRenderer.java`
- [ ] `RiftMoverModels.java`
- [ ] `RiftMoverOutputRenderer.java`
- [ ] `RiftMoverRenderer.java`
- [ ] `StabilizerRenderer.java`
- [ ] `StarfieldGlassRenderer.java`
- [ ] `ThaumatoriumRenderer.java`
- [ ] `TransducerRenderer.java`
- [ ] `TubeBufferRenderer.java`
- [ ] `TubeOnewayRenderer.java`
- [ ] `TubeValveRenderer.java`
- [ ] `VisRelayRenderer.java`
- [ ] `VoidSiphonRenderer.java`

### `src\main\java\arcaneresearch\client\sounds`

- [ ] `RiftMoverSoundInstance.java`
- [ ] `RiftMoverSounds.java`

### `src\main\java\arcaneresearch\client\wards`

- [ ] `ClientWardOverlay.java`
- [ ] `WardRenderHelper.java`

### `src\main\java\arcaneresearch\client\wards\mixin`

- [x] `WardBlockBreakMixin.java`

### `src\main\java\arcaneresearch\common\blocks`

- [ ] `BlockTC.java`
- [ ] `BlockTCDevice.java`
- [ ] `BlockTCTile.java`
- [x] `IBlockEnabled.java`
- [ ] `IBlockFacing.java`
- [ ] `IBlockFacingHorizontal.java`

### `src\main\java\arcaneresearch\common\blocks\aura`

- [ ] `AuraBlockEntities.java`
- [ ] `AuraBlocks.java`
- [ ] `AuraTotemBlock.java`
- [ ] `BlockAiry.java`
- [ ] `BlockAuraNode.java`
- [ ] `BlockEnergizedNode.java`
- [ ] `BlockJarNode.java`
- [ ] `BlockObsidianTotem.java`
- [ ] `BlockStabilizer.java`
- [ ] `BlockTransducer.java`
- [ ] `BlockVisRelay.java`
- [ ] `EldritchAltarBlock.java`
- [ ] `EldritchCapBlock.java`
- [ ] `EldritchCrabBlock.java`
- [ ] `EldritchLockBlock.java`
- [ ] `EldritchNothingBlock.java`
- [ ] `EldritchObeliskBlock.java`
- [ ] `EldritchObeliskBodyBlock.java`
- [ ] `EldritchPortalBlock.java`
- [ ] `EldritchStairsBlock.java`
- [ ] `EldritchTrapBlock.java`
- [ ] `NodeConverterBlock.java`

### `src\main\java\arcaneresearch\common\blocks\basic`

- [ ] `BannerBlockItem.java`
- [ ] `BlockBannerTC.java`
- [ ] `BlockCandle.java`
- [ ] `BlockConnectedGlass.java`
- [x] `BlockFortifiedGlass.java`
- [ ] `BlockFortifiedGlassPane.java`
- [ ] `BlockLogTC.java`
- [ ] `BlockLogTCKnot.java`
- [ ] `BlockMetalTC.java`
- [ ] `BlockPavingStone.java`
- [ ] `BlockPillarTC.java`
- [ ] `BlockPlanksTC.java`
- [ ] `BlockSignTC.java`
- [ ] `BlockSlabTC.java`
- [ ] `BlockStairsTC.java`
- [x] `BlockStarfieldGlass.java`
- [x] `BlockStonePorous.java`
- [ ] `BlockStoneTC.java`
- [ ] `BlockTranslucent.java`
- [ ] `BlockWallSignTC.java`
- [ ] `StarfieldGlassItem.java`

### `src\main\java\arcaneresearch\common\blocks\crafting`

- [ ] `BlockArcaneWorkbench.java`
- [ ] `BlockArcaneWorkbenchCharger.java`
- [ ] `BlockCrucible.java`
- [ ] `BlockFocalManipulator.java`
- [ ] `BlockGolemBuilder.java`
- [ ] `BlockInfusionMatrix.java`
- [ ] `BlockPatternCrafter.java`
- [ ] `BlockResearchTable.java`
- [ ] `BlockThaumatorium.java`
- [ ] `BlockThaumatoriumTop.java`
- [ ] `DeconstructBlock.java`
- [ ] `DeconstructionTableItem.java`

### `src\main\java\arcaneresearch\common\blocks\devices`

- [ ] `BlockArcaneEar.java`
- [ ] `BlockBellows.java`
- [ ] `BlockBrainBox.java`
- [ ] `BlockCondenser.java`
- [ ] `BlockCondenserLattice.java`
- [ ] `BlockDioptra.java`
- [ ] `BlockFluxScrubber.java`
- [ ] `BlockHungryChest.java`
- [ ] `BlockHungryChestItem.java`
- [ ] `BlockInfernalFurnace.java`
- [ ] `BlockInlay.java`
- [ ] `BlockLamp.java`
- [ ] `BlockLevitator.java`
- [ ] `BlockMirror.java`
- [ ] `BlockPedestal.java`
- [ ] `BlockPotionSprayer.java`
- [ ] `BlockRechargePedestal.java`
- [ ] `BlockRedstoneRelay.java`
- [ ] `BlockRiftMonitor.java`
- [ ] `BlockRiftMover.java`
- [ ] `BlockRiftMoverInput.java`
- [ ] `BlockRiftMoverOutput.java`
- [ ] `BlockSpa.java`
- [ ] `BlockStabilizer.java`
- [ ] `BlockTable.java`
- [ ] `BlockVisBattery.java`
- [ ] `BlockVisGenerator.java`
- [ ] `BlockVoidSiphon.java`
- [ ] `BlockWaterJug.java`
- [ ] `MirrorBlockItem.java`
- [x] `RelayDialGeometry.java`
- [ ] `RiftMonitorItem.java`
- [ ] `RiftMoverBlockItem.java`

### `src\main\java\arcaneresearch\common\blocks\essentia`

- [ ] `BlockAlembic.java`
- [ ] `BlockCentrifuge.java`
- [ ] `BlockEssentiaReservoir.java`
- [ ] `BlockEssentiaTransport.java`
- [ ] `BlockJar.java`
- [ ] `BlockJarBrainItem.java`
- [ ] `BlockJarItem.java`
- [ ] `BlockRiftJar.java`
- [ ] `BlockRiftJarItem.java`
- [ ] `BlockSmelter.java`
- [ ] `BlockSmelterAux.java`
- [ ] `BlockSmelterVent.java`
- [ ] `BlockTube.java`
- [ ] `JarFacing.java`

### `src\main\java\arcaneresearch\common\blocks\misc`

- [ ] `BlockActivatorRailTC.java`
- [ ] `BlockBarrier.java`
- [ ] `BlockEffect.java`
- [ ] `BlockFlesh.java`
- [ ] `BlockFluidDeath.java`
- [ ] `BlockFluidPure.java`
- [ ] `BlockHole.java`
- [ ] `BlockLiquidAspect.java`
- [ ] `BlockNitor.java`
- [ ] `BlockPlaceholder.java`
- [ ] `DarkQuartz.java`
- [ ] `Funnel.java`

### `src\main\java\arcaneresearch\common\blocks\wands`

- [ ] `BlockWandWorkbench.java`

### `src\main\java\arcaneresearch\common\blocks\world`

- [ ] `BlockGlyphedStone.java`
- [ ] `BlockGrassAmbient.java`
- [ ] `BlockLoot.java`

### `src\main\java\arcaneresearch\common\blocks\world\ore`

- [ ] `AspectBlockCrystal.java`
- [ ] `BlockCrystalBase.java`
- [ ] `BlockOreTC.java`
- [ ] `BlockShardCrystal.java`
- [x] `ShardType.java`
- [ ] `VisneriteOreBlock.java`

### `src\main\java\arcaneresearch\common\blocks\world\plants`

- [ ] `BlockCinderpearl.java`
- [ ] `BlockLeavesTC.java`
- [ ] `BlockLumos.java`
- [ ] `BlockNightshadeBush.java`
- [ ] `BlockPlantTC.java`
- [ ] `BlockSaplingTC.java`
- [ ] `BlockShimmerleaf.java`
- [ ] `BlockVishroom.java`
- [ ] `BlockWarpwoodLeaves.java`
- [ ] `BlockWarpwoodLog.java`
- [ ] `BlockWarpwoodLogKnot.java`
- [ ] `BlockWarpwoodPlanks.java`
- [ ] `BlockWarpwoodSapling.java`

### `src\main\java\arcaneresearch\common\blocks\world\taint`

- [ ] `BlockFluxGoo.java`
- [ ] `BlockTaint.java`
- [ ] `BlockTaintFeature.java`
- [ ] `BlockTaintFibre.java`
- [ ] `BlockTaintLog.java`
- [x] `ITaintBlock.java`
- [ ] `TaintHelper.java`

### `src\main\java\arcaneresearch\common\config`

- [ ] `ConfigAspects.java`
- [x] `ConfigBlocks.java`
- [ ] `ConfigEntities.java`
- [ ] `ConfigItems.java`
- [ ] `ConfigMultiblocks.java`
- [ ] `ConfigRecipes.java`
- [ ] `ConfigResearch.java`
- [ ] `ModConfig.java`

### `src\main\java\arcaneresearch\common\container`

- [ ] `ContainerArcaneBore.java`
- [ ] `ContainerArcaneWorkbench.java`
- [ ] `ContainerFocalManipulator.java`
- [ ] `ContainerFocusPouch.java`
- [ ] `ContainerGolemBuilder.java`
- [ ] `ContainerLogistics.java`
- [ ] `ContainerPech.java`
- [ ] `ContainerPotionSprayer.java`
- [ ] `ContainerResearchTable.java`
- [ ] `ContainerSmelter.java`
- [ ] `ContainerTurretAdvanced.java`
- [ ] `ContainerTurretBasic.java`
- [ ] `ContainerVoidSiphon.java`
- [ ] `InventoryArcaneWorkbench.java`
- [x] `InventoryFake.java`
- [ ] `InventoryFocusPouch.java`
- [ ] `InventoryHandMirror.java`
- [ ] `InventoryLogistics.java`
- [ ] `InventoryPech.java`

### `src\main\java\arcaneresearch\common\container\slot`

- [ ] `SlotArcaneBorePickaxe.java`
- [ ] `SlotCraftingArcaneWorkbench.java`
- [ ] `SlotCrystal.java`
- [ ] `SlotFocus.java`
- [ ] `SlotGhost.java`
- [ ] `SlotGhostFluid.java`
- [ ] `SlotGhostFull.java`
- [ ] `SlotLimitedByClass.java`
- [ ] `SlotLimitedByItemstack.java`
- [ ] `SlotLimitedHasAspects.java`
- [ ] `SlotMobEquipment.java`
- [ ] `SlotOutput.java`
- [ ] `SlotPotion.java`
- [x] `SlotTurretBasic.java`

### `src\main\java\arcaneresearch\common\crops`

- [x] `CropKind.java`
- [x] `CropsSetup.java`
- [ ] `InfusedFarmlandBlock.java`
- [ ] `InfusedFarmlandBlockEntity.java`
- [ ] `InfusedGrainBlock.java`
- [ ] `InfusedGrainBlockEntity.java`

### `src\main\java\arcaneresearch\common\entities`

- [ ] `EntityFallingTaint.java`
- [ ] `EntityFluxRift.java`
- [ ] `EntityFollowingItem.java`
- [ ] `EntityPortal.java`
- [ ] `EntityRiftJarItem.java`
- [ ] `EntitySpecialItem.java`
- [ ] `WandEntities.java`

### `src\main\java\arcaneresearch\common\entities\ai\combat`

- [x] `AICultistHurtByTarget.java`
- [ ] `AILongRangeAttack.java`
- [x] `EntityCritterAIAttackMelee.java`

### `src\main\java\arcaneresearch\common\entities\ai\misc`

- [x] `AIAltarFocus.java`

### `src\main\java\arcaneresearch\common\entities\ai\pech`

- [ ] `AINearestAttackableTargetPech.java`
- [ ] `AIPechItemEntityGoto.java`
- [x] `AIPechTradePlayer.java`

### `src\main\java\arcaneresearch\common\entities\ai\wands`

- [ ] `AIAltarFocus.java`

### `src\main\java\arcaneresearch\common\entities\construct`

- [ ] `EntityArcaneBore.java`
- [ ] `EntityOwnedConstruct.java`
- [ ] `EntityTurretCrossbow.java`
- [ ] `EntityTurretCrossbowAdvanced.java`
- [ ] `EntityTurretEldritch.java`
- [ ] `EntityTurretFocus.java`
- [ ] `ItemTurretPlacer.java`

### `src\main\java\arcaneresearch\common\entities\monster`

- [ ] `EntityBrainyZombie.java`
- [ ] `EntityEldritchCrab.java`
- [ ] `EntityEldritchGuardian.java`
- [ ] `EntityFireBat.java`
- [ ] `EntityGiantBrainyZombie.java`
- [ ] `EntityHellbat.java`
- [ ] `EntityInhabitedZombie.java`
- [ ] `EntityMindSpider.java`
- [ ] `EntityPech.java`
- [ ] `EntitySpellBat.java`
- [ ] `EntityThaumicSlime.java`
- [ ] `EntityWisp.java`

### `src\main\java\arcaneresearch\common\entities\monster\boss`

- [ ] `EntityArcaneresearchBoss.java`
- [ ] `EntityCultistLeader.java`
- [ ] `EntityCultistPortalGreater.java`
- [ ] `EntityEldritchGolem.java`
- [ ] `EntityEldritchWarden.java`
- [ ] `EntityTaintacleGiant.java`

### `src\main\java\arcaneresearch\common\entities\monster\cult`

- [ ] `EntityCultist.java`
- [ ] `EntityCultistCleric.java`
- [ ] `EntityCultistKnight.java`
- [ ] `EntityCultistPortalLesser.java`

### `src\main\java\arcaneresearch\common\entities\monster\mods`

- [ ] `ChampionModArmored.java`
- [ ] `ChampionModBold.java`
- [ ] `ChampionModDummy.java`
- [ ] `ChampionModFire.java`
- [ ] `ChampionModGrim.java`
- [ ] `ChampionModInfested.java`
- [ ] `ChampionModMighty.java`
- [ ] `ChampionModPoison.java`
- [ ] `ChampionModSickly.java`
- [ ] `ChampionModSpined.java`
- [ ] `ChampionModTainted.java`
- [ ] `ChampionModUndying.java`
- [ ] `ChampionModVampire.java`
- [ ] `ChampionModWarded.java`
- [ ] `ChampionModWarp.java`
- [ ] `ChampionModifier.java`
- [ ] `IChampionModifierEffect.java`

### `src\main\java\arcaneresearch\common\entities\monster\tainted`

- [ ] `EntityTaintCrawler.java`
- [ ] `EntityTaintSeed.java`
- [ ] `EntityTaintSeedPrime.java`
- [ ] `EntityTaintSwarm.java`
- [ ] `EntityTaintacle.java`
- [ ] `EntityTaintacleSmall.java`

### `src\main\java\arcaneresearch\common\entities\projectile`

- [ ] `EntityAlumentum.java`
- [ ] `EntityBottleTaint.java`
- [ ] `EntityCausalityCollapser.java`
- [ ] `EntityEldritchOrb.java`
- [ ] `EntityEmber.java`
- [ ] `EntityExplosiveOrb.java`
- [ ] `EntityFocusCloud.java`
- [ ] `EntityFocusMine.java`
- [ ] `EntityFocusProjectile.java`
- [ ] `EntityFrostShard.java`
- [ ] `EntityGolemDart.java`
- [ ] `EntityGolemOrb.java`
- [ ] `EntityGrapple.java`
- [ ] `EntityHomingShard.java`
- [ ] `EntityPechBlast.java`
- [ ] `EntityPrimalArrow.java`
- [ ] `EntityPrimalOrb.java`
- [ ] `EntityRiftBlast.java`
- [ ] `EntityShockOrb.java`
- [x] `ProjectileRules.java`

### `src\main\java\arcaneresearch\common\fluids`

- [ ] `FluxGooFluid.java`
- [ ] `LiquidAspectFluid.java`

### `src\main\java\arcaneresearch\common\golems`

- [ ] `EntityArcaneresearchGolem.java`
- [ ] `GolemCarrying.java`
- [ ] `GolemCombat.java`
- [ ] `GolemData.java`
- [x] `GolemDataCodec.java`
- [ ] `GolemDefaults.java`
- [x] `GolemEmotes.java`
- [x] `GolemGoals.java`
- [ ] `GolemHoming.java`
- [ ] `GolemInteractionHelper.java`
- [ ] `GolemInteractions.java`
- [x] `GolemNavigator.java`
- [ ] `GolemPartComponents.java`
- [ ] `GolemProperties.java`
- [x] `GolemRank.java`
- [x] `GolemStats.java`
- [ ] `ItemGolemBell.java`
- [ ] `ItemGolemPlacer.java`

### `src\main\java\arcaneresearch\common\golems\ai`

- [ ] `AIArrowAttack.java`
- [ ] `AIFollowOwner.java`
- [ ] `AIGoto.java`
- [ ] `AIGotoBlock.java`
- [ ] `AIGotoEntity.java`
- [ ] `AIGotoHome.java`
- [ ] `AINearestValidTarget.java`
- [x] `AIOwnerHurtByTarget.java`
- [x] `AIOwnerHurtTarget.java`
- [ ] `FlightMoveHelper.java`
- [x] `FlightNodeProcessor.java`
- [x] `GolemNodeProcessor.java`
- [x] `ITargets.java`
- [x] `PathNavigateGolemAir.java`
- [ ] `PathNavigateGolemGround.java`
- [x] `TargetingRules.java`

### `src\main\java\arcaneresearch\common\golems\client`

- [ ] `PartModelBreakers.java`
- [ ] `PartModelClaws.java`
- [ ] `PartModelDarts.java`
- [ ] `PartModelHauler.java`
- [ ] `PartModelWheel.java`
- [ ] `RenderArcaneresearchGolem.java`

### `src\main\java\arcaneresearch\common\golems\client\gui`

- [ ] `GuiGolemBWListButton.java`
- [ ] `GuiGolemCategoryButton.java`
- [ ] `GuiGolemCraftButton.java`
- [ ] `GuiGolemLockButton.java`
- [ ] `GuiGolemPropButton.java`
- [ ] `GuiGolemRedstoneButton.java`
- [x] `SealBaseContainer.java`
- [ ] `SealBaseGUI.java`

### `src\main\java\arcaneresearch\common\golems\parts`

- [ ] `GolemArmDart.java`
- [ ] `GolemLegLevitator.java`
- [ ] `GolemLegWheels.java`

### `src\main\java\arcaneresearch\common\golems\seals`

- [ ] `ItemSealPlacer.java`
- [ ] `SealBreaker.java`
- [ ] `SealBreakerAdvanced.java`
- [ ] `SealButcher.java`
- [ ] `SealEmpty.java`
- [ ] `SealEmptyAdvanced.java`
- [ ] `SealEntity.java`
- [ ] `SealFill.java`
- [ ] `SealFillAdvanced.java`
- [ ] `SealFiltered.java`
- [ ] `SealGuard.java`
- [ ] `SealGuardAdvanced.java`
- [ ] `SealHandler.java`
- [ ] `SealHarvest.java`
- [ ] `SealLumber.java`
- [ ] `SealPickup.java`
- [ ] `SealPickupAdvanced.java`
- [ ] `SealProvide.java`
- [ ] `SealStock.java`
- [ ] `SealUse.java`

### `src\main\java\arcaneresearch\common\golems\tasks`

- [ ] `TaskHandler.java`

### `src\main\java\arcaneresearch\common\items`

- [x] `FluxGooBucketRules.java`
- [ ] `ItemEssentiaContainer.java`
- [ ] `ItemFluxGooBucket.java`
- [ ] `ItemLiquidAspectBucket.java`
- [ ] `ItemTC.java`
- [ ] `ItemTCBase.java`

### `src\main\java\arcaneresearch\common\items\armor`

- [ ] `ArmorToggle.java`
- [ ] `AwakenedArmor.java`
- [ ] `ItemBootsTraveller.java`
- [ ] `ItemCultistBoots.java`
- [ ] `ItemCultistLeaderArmor.java`
- [ ] `ItemCultistPlateArmor.java`
- [ ] `ItemCultistRobeArmor.java`
- [ ] `ItemFortressArmor.java`
- [ ] `ItemGoggles.java`
- [ ] `ItemRobeArmor.java`
- [ ] `ItemThaumiumArmor.java`
- [ ] `ItemVoidArmor.java`
- [ ] `ItemVoidRobeArmor.java`
- [ ] `SoulHearts.java`
- [ ] `TaintedFortressArmor.java`

### `src\main\java\arcaneresearch\common\items\aura`

- [ ] `EldritchPortalItem.java`
- [ ] `ItemAuraNode.java`
- [ ] `ItemJarNode.java`
- [ ] `ItemNodeDevice.java`

### `src\main\java\arcaneresearch\common\items\casters`

- [x] `CasterAim.java`
- [ ] `FocusInit.java`
- [ ] `ItemCaster.java`
- [ ] `ItemFocus.java`
- [ ] `ItemFocusPouch.java`

### `src\main\java\arcaneresearch\common\items\casters\foci`

- [ ] `FocusEffectAir.java`
- [ ] `FocusEffectBreak.java`
- [ ] `FocusEffectCurse.java`
- [ ] `FocusEffectEarth.java`
- [ ] `FocusEffectExchange.java`
- [ ] `FocusEffectFire.java`
- [ ] `FocusEffectFlux.java`
- [ ] `FocusEffectFrost.java`
- [ ] `FocusEffectHeal.java`
- [ ] `FocusEffectRift.java`
- [ ] `FocusMediumBolt.java`
- [x] `FocusMediumCloud.java`
- [x] `FocusMediumMine.java`
- [x] `FocusMediumPlan.java`
- [x] `FocusMediumProjectile.java`
- [x] `FocusMediumSpellBat.java`
- [ ] `FocusMediumTouch.java`
- [ ] `FocusModScatter.java`
- [x] `FocusModSplitTarget.java`
- [x] `FocusModSplitTrajectory.java`

### `src\main\java\arcaneresearch\common\items\consumables`

- [x] `AlumentumRules.java`
- [ ] `BathSaltsEvents.java`
- [ ] `ItemAlumentum.java`
- [ ] `ItemBathSalts.java`
- [ ] `ItemBottleTaint.java`
- [ ] `ItemCausalityCollapser.java`
- [ ] `ItemChunksBeef.java`
- [ ] `ItemChunksChicken.java`
- [ ] `ItemChunksFish.java`
- [ ] `ItemChunksMutton.java`
- [ ] `ItemChunksPork.java`
- [ ] `ItemChunksRabbit.java`
- [ ] `ItemCreativePlacer.java`
- [ ] `ItemLabel.java`
- [ ] `ItemPhial.java`
- [ ] `ItemSanitySoap.java`
- [ ] `ItemTripleMeatTreat.java`
- [ ] `ItemZombieBrain.java`
- [ ] `KnowledgeCurioItem.java`
- [ ] `KnowledgeFragmentItem.java`
- [ ] `NightshadeBerriesItem.java`
- [x] `SanitySoapRules.java`

### `src\main\java\arcaneresearch\common\items\crops`

- [ ] `InfusedGrainItem.java`
- [ ] `InfusedSeedsItem.java`

### `src\main\java\arcaneresearch\common\items\curios`

- [ ] `AmuletVisItem.java`
- [ ] `CharmUndyingItem.java`
- [ ] `CloudRingItem.java`
- [ ] `CurioItem.java`
- [x] `CurioSlot.java`
- [ ] `CuriosityBandItem.java`
- [x] `EquippableCurioItem.java`
- [ ] `IchorTrinkets.java`
- [ ] `RunicCurioItem.java`
- [ ] `VerdantCharmItem.java`
- [ ] `VoidseerCharmItem.java`

### `src\main\java\arcaneresearch\common\items\misc`

- [ ] `CelestialNotesItem.java`
- [ ] `EnchantmentPlaceholderItem.java`
- [ ] `ItemCreativeFluxSponge.java`
- [ ] `ItemCrimsonRites.java`
- [ ] `ItemEldritchObeliskPlacer.java`
- [ ] `ItemPortalScroll.java`
- [ ] `LootBagItem.java`
- [ ] `ThaumonomiconItem.java`
- [ ] `ThaumonomiconWrittenItem.java`

### `src\main\java\arcaneresearch\common\items\resources`

- [ ] `DimensionShards.java`
- [ ] `EldritchEyeItem.java`
- [ ] `IchorMaterials.java`
- [ ] `ItemAmber.java`
- [ ] `ItemBrassIngot.java`
- [ ] `ItemClusterCinnabar.java`
- [ ] `ItemClusterCopper.java`
- [ ] `ItemClusterGold.java`
- [ ] `ItemClusterIron.java`
- [ ] `ItemCrystalEssence.java`
- [ ] `ItemCuriosity.java`
- [ ] `ItemEnchantedFabric.java`
- [ ] `ItemFilter.java`
- [ ] `ItemLabelFilled.java`
- [ ] `ItemMagicDust.java`
- [ ] `ItemMaterial.java`
- [ ] `ItemMirroredGlass.java`
- [ ] `ItemMorphicResonator.java`
- [ ] `ItemPlateIron.java`
- [ ] `ItemPlateThaumium.java`
- [ ] `ItemPlateVoid.java`
- [ ] `ItemPrimalCharm.java`
- [ ] `ItemQuicksilver.java`
- [ ] `ItemQuicksilverNugget.java`
- [ ] `ItemRunedTablet.java`
- [ ] `ItemTaintSlime.java`
- [ ] `ItemTallow.java`
- [ ] `ItemThaumiumIngot.java`
- [ ] `ItemVisResonator.java`
- [ ] `ItemVisneriteIngot.java`
- [ ] `ItemVisneriteScrap.java`
- [ ] `ItemVoidMetalIngot.java`
- [ ] `ItemVoidSeed.java`
- [ ] `ItemWispEssence.java`
- [ ] `PrimordialPearlItem.java`

### `src\main\java\arcaneresearch\common\items\shields`

- [ ] `ShieldEvents.java`
- [ ] `ThaumiumShieldItem.java`
- [ ] `VoidShieldItem.java`

### `src\main\java\arcaneresearch\common\items\tainted`

- [ ] `HollowDaggerItem.java`
- [ ] `LumosRingItem.java`
- [ ] `TaintedItems.java`
- [ ] `TaintedMaterials.java`

### `src\main\java\arcaneresearch\common\items\tools`

- [ ] `AwakenedTools.java`
- [ ] `GearExtras.java`
- [ ] `IchorGear.java`
- [ ] `ItemBoneBow.java`
- [ ] `ItemCrimsonBlade.java`
- [ ] `ItemCrimsonCultBlade.java`
- [ ] `ItemGrappleGun.java`
- [ ] `ItemHandMirror.java`
- [ ] `ItemPrimalArrow.java`
- [ ] `ItemPrimalCrusher.java`
- [ ] `ItemResonator.java`
- [ ] `ItemSanityChecker.java`
- [ ] `ItemScribingTools.java`
- [ ] `ItemThaumometer.java`
- [ ] `ToolHandler.java`

### `src\main\java\arcaneresearch\common\items\tools\elemental`

- [ ] `ElementalAxeItem.java`
- [ ] `ElementalHoeItem.java`
- [ ] `ElementalPickaxeItem.java`
- [ ] `ElementalShovelItem.java`
- [ ] `ElementalSwordItem.java`
- [ ] `ElementalTool.java`

### `src\main\java\arcaneresearch\common\items\tools\shadowmetal`

- [ ] `ShadowmetalAxeItem.java`
- [ ] `ShadowmetalHoeItem.java`
- [ ] `ShadowmetalPickaxeItem.java`
- [ ] `ShadowmetalShovelItem.java`
- [ ] `ShadowmetalSwordItem.java`
- [ ] `ShadowmetalTool.java`

### `src\main\java\arcaneresearch\common\items\tools\thaumium`

- [ ] `ThaumiumAxeItem.java`
- [ ] `ThaumiumHoeItem.java`
- [ ] `ThaumiumPickaxeItem.java`
- [ ] `ThaumiumShovelItem.java`
- [ ] `ThaumiumSwordItem.java`
- [ ] `ThaumiumTool.java`

### `src\main\java\arcaneresearch\common\items\tools\voidmetal`

- [ ] `VoidAxeItem.java`
- [ ] `VoidHoeItem.java`
- [ ] `VoidPickaxeItem.java`
- [ ] `VoidShovelItem.java`
- [ ] `VoidSwordItem.java`
- [ ] `VoidTool.java`

### `src\main\java\arcaneresearch\common\items\wands`

- [ ] `FocusManager.java`
- [ ] `IchorWand.java`
- [ ] `ItemWand.java`
- [ ] `ItemWandCap.java`
- [ ] `ItemWandRod.java`
- [ ] `PechWandItem.java`
- [ ] `TaintedWands.java`
- [ ] `WandItems.java`
- [x] `WandRodPrimalOnUpdate.java`
- [ ] `WandTriggers.java`

### `src\main\java\arcaneresearch\common\items\wands\foci`

- [ ] `Foci.java`
- [ ] `ItemFocusBuilder.java`
- [ ] `ItemFocusExcavation.java`
- [ ] `ItemFocusFire.java`
- [ ] `ItemFocusFrost.java`
- [ ] `ItemFocusGrapple.java`
- [ ] `ItemFocusHellbat.java`
- [ ] `ItemFocusPech.java`
- [ ] `ItemFocusPortableHole.java`
- [ ] `ItemFocusPrimal.java`
- [ ] `ItemFocusShard.java`
- [ ] `ItemFocusShock.java`
- [ ] `ItemFocusTrade.java`
- [ ] `ItemFocusWarding.java`
- [ ] `Shadowbeam.java`

### `src\main\java\arcaneresearch\common\items\wands\foci\tainted`

- [ ] `TaintedFoci.java`
- [ ] `TaintedFocusUpgrades.java`

### `src\main\java\arcaneresearch\common\lib`

- [ ] `BehaviorDispenseAlumetum.java`
- [ ] `CommandArcaneresearch.java`
- [ ] `CommonInternals.java`
- [x] `CreativeTabArcaneresearch.java`
- [ ] `InternalMethodHandler.java`
- [x] `RefGui.java`
- [ ] `SoundsTC.java`

### `src\main\java\arcaneresearch\common\lib\aura`

- [ ] `AuraFX.java`
- [x] `AuraResearch.java`
- [ ] `EldritchOculusRitual.java`
- [x] `INode.java`
- [ ] `NodeJarRitual.java`
- [x] `NodeModifier.java`
- [x] `NodeNames.java`
- [ ] `NodeStackData.java`
- [ ] `NodeTapHelper.java`
- [x] `NodeType.java`
- [x] `ScanNode.java`
- [ ] `VisNetHandler.java`
- [x] `VisRange.java`

### `src\main\java\arcaneresearch\common\lib\capabilities`

- [ ] `ArcaneresearchCapabilities.java`
- [ ] `CapabilityHandler.java`
- [ ] `PlayerKnowledge.java`
- [ ] `PlayerWarp.java`

### `src\main\java\arcaneresearch\common\lib\compat`

- [ ] `CuriosCompat.java`

### `src\main\java\arcaneresearch\common\lib\crafting`

- [ ] `ArcaneWandDynamicRecipe.java`
- [x] `ArcaneWandRecipe.java`
- [ ] `ArcaneWorkbenchCraftingContainer.java`
- [ ] `ArcaneresearchCraftingManager.java`
- [ ] `AspectTagRules.java`
- [x] `ContainerFake.java`
- [x] `CrucibleMatch.java`
- [ ] `CrucibleRecipeType.java`
- [ ] `CrystalAspectIngredient.java`
- [ ] `DustTriggerMultiblock.java`
- [ ] `DustTriggerOre.java`
- [ ] `DustTriggerSimple.java`
- [x] `EnchantmentAspectRules.java`
- [ ] `InfusedGrainIngredient.java`
- [ ] `InfusionEnchantmentRecipe.java`
- [ ] `InfusionEnchantmentRecipeSerializer.java`
- [ ] `InfusionRecipeType.java`
- [ ] `InfusionRunicAugmentRecipe.java`
- [x] `InfusionStabilityRules.java`
- [x] `InfusionStabilizationRules.java`
- [ ] `LegacyInfusionRecipeAdapter.java`
- [x] `Matrix.java`
- [ ] `RecipeLabelFill.java`
- [ ] `RecipeMagicDust.java`
- [ ] `RecipeTripleMeatTreat.java`
- [ ] `RecipesRobeArmorDyes.java`
- [ ] `RecipesVoidRobeArmorDyes.java`
- [ ] `ShapedArcaneRecipe.java`
- [ ] `ShapedArcaneVoidJar.java`
- [ ] `ShapedArcaneVoidJarRecipe.java`
- [ ] `ShapelessArcaneEssencePhialRecipe.java`
- [ ] `ShapelessArcaneRecipe.java`

### `src\main\java\arcaneresearch\common\lib\enchantment`

- [ ] `EnumInfusionEnchantment.java`

### `src\main\java\arcaneresearch\common\lib\events`

- [ ] `AwakenedArmorEvents.java`
- [ ] `AwakenedSwordEvents.java`
- [ ] `ChunkEvents.java`
- [ ] `CraftingEvents.java`
- [x] `DimensionShardAspects.java`
- [ ] `DimensionShardDrops.java`
- [ ] `EldritchEyeDrops.java`
- [ ] `EntityEvents.java`
- [x] `EssentiaHandler.java`
- [x] `EssentiaRouting.java`
- [ ] `FociEvents.java`
- [ ] `KeyHandler.java`
- [ ] `KnowledgeFragmentLootEvents.java`
- [ ] `PlayerEvents.java`
- [ ] `PrimalArrowEvents.java`
- [ ] `RiftJarEvents.java`
- [ ] `ServerEvents.java`
- [ ] `StoneBlockAspects.java`
- [ ] `TagReloadHandler.java`
- [ ] `ToolEvents.java`
- [ ] `WarpEvents.java`
- [ ] `WorldEvents.java`

### `src\main\java\arcaneresearch\common\lib\liquid`

- [x] `LiquidAspectHelper.java`
- [x] `LiquidAspectRules.java`
- [ ] `LiquidAspectState.java`
- [x] `package-info.java`

### `src\main\java\arcaneresearch\common\lib\loot`

- [ ] `AddItemLootModifier.java`
- [ ] `RefiningLootModifier.java`

### `src\main\java\arcaneresearch\common\lib\network`

- [ ] `EventHandlerNetwork.java`
- [ ] `FakeNetHandlerPlayServer.java`
- [ ] `PacketHandler.java`

### `src\main\java\arcaneresearch\common\lib\network\fx`

- [ ] `PacketCultistRitual.java`
- [ ] `PacketFXBlockArc.java`
- [ ] `PacketFXBlockBamf.java`
- [ ] `PacketFXBlockMist.java`
- [ ] `PacketFXBlockZap.java`
- [ ] `PacketFXBoreDig.java`
- [ ] `PacketFXEssentiaSource.java`
- [ ] `PacketFXFocusEffect.java`
- [ ] `PacketFXFocusPartImpact.java`
- [ ] `PacketFXFocusPartImpactBurst.java`
- [ ] `PacketFXInfusionSource.java`
- [ ] `PacketFXInfusionStream.java`
- [ ] `PacketFXMagicDustSparkles.java`
- [ ] `PacketFXNodeBolt.java`
- [ ] `PacketFXPollute.java`
- [ ] `PacketFXScanSource.java`
- [ ] `PacketFXShield.java`
- [ ] `PacketFXSlash.java`
- [ ] `PacketFXSonic.java`
- [ ] `PacketFXTeleport.java`
- [ ] `PacketFXVisDrain.java`
- [ ] `PacketFXWardSparkle.java`
- [ ] `PacketFXWispZap.java`
- [ ] `PacketFXZap.java`

### `src\main\java\arcaneresearch\common\lib\network\misc`

- [ ] `PacketAuraToClient.java`
- [ ] `PacketBiomeChange.java`
- [ ] `PacketFocusChangeToServer.java`
- [ ] `PacketItemKeyToServer.java`
- [ ] `PacketItemToClientContainer.java`
- [ ] `PacketKnowledgeGain.java`
- [ ] `PacketLogisticsRequestToServer.java`
- [ ] `PacketMiscEvent.java`
- [ ] `PacketMiscStringToServer.java`
- [ ] `PacketNote.java`
- [ ] `PacketNotificationToClient.java`
- [ ] `PacketSealFilterToClient.java`
- [ ] `PacketSealToClient.java`
- [ ] `PacketSelectThaumotoriumRecipeToServer.java`
- [ ] `PacketStartTheoryToServer.java`

### `src\main\java\arcaneresearch\common\lib\network\playerdata`

- [ ] `PacketFocusNameToServer.java`
- [ ] `PacketFocusNodesToServer.java`
- [ ] `PacketPlayerFlagToServer.java`
- [ ] `PacketRunicCharge.java`
- [ ] `PacketSyncKnowledge.java`
- [ ] `PacketSyncProgressToServer.java`
- [ ] `PacketSyncResearchFlagsToServer.java`
- [ ] `PacketSyncWarp.java`
- [ ] `PacketWarpMessage.java`

### `src\main\java\arcaneresearch\common\lib\network\tiles`

- [ ] `PacketTileToClient.java`
- [ ] `PacketTileToServer.java`

### `src\main\java\arcaneresearch\common\lib\network\wand`

- [ ] `PacketWandFocusChangeToServer.java`

### `src\main\java\arcaneresearch\common\lib\network\wards`

- [ ] `PacketWardControlToServer.java`
- [ ] `PacketWardSync.java`

### `src\main\java\arcaneresearch\common\lib\potions`

- [ ] `PotionBlurredVision.java`
- [ ] `PotionDeathGaze.java`
- [ ] `PotionInfectiousVisExhaust.java`
- [ ] `PotionLifeLeach.java`
- [ ] `PotionSunScorned.java`
- [ ] `PotionThaumarhia.java`
- [ ] `PotionUnnaturalHunger.java`
- [ ] `PotionWarpWard.java`

### `src\main\java\arcaneresearch\common\lib\research`

- [x] `KnowledgeFragmentDrops.java`
- [x] `ResearchGraphTraversal.java`
- [x] `ResearchKeyRules.java`
- [ ] `ResearchManager.java`
- [ ] `ScanEnchantment.java`
- [ ] `ScanGeneric.java`
- [ ] `ScanPotion.java`
- [ ] `ScanSky.java`
- [x] `WrittenBookRules.java`

### `src\main\java\arcaneresearch\common\lib\research\theorycraft`

- [x] `AidBasicAlchemy.java`
- [x] `AidBasicArtifice.java`
- [x] `AidBasicAuromancy.java`
- [x] `AidBasicEldritch.java`
- [x] `AidBasicGolemancy.java`
- [x] `AidBasicInfusion.java`
- [x] `AidBeacon.java`
- [x] `AidBookshelf.java`
- [x] `AidBrainInAJar.java`
- [x] `AidDragonEgg.java`
- [x] `AidEnchantmentTable.java`
- [x] `AidGlyphedStone.java`
- [x] `AidPortal.java`
- [x] `AidRiftJar.java`
- [x] `AidRiftMonitor.java`
- [ ] `CardAnalyze.java`
- [x] `CardAwareness.java`
- [x] `CardBalance.java`
- [x] `CardBeacon.java`
- [x] `CardCalibrate.java`
- [ ] `CardCelestial.java`
- [ ] `CardChannel.java`
- [ ] `CardConcentrate.java`
- [ ] `CardCurio.java`
- [x] `CardDarkWhispers.java`
- [x] `CardDragonEgg.java`
- [x] `CardEnchantment.java`
- [x] `CardExperimentation.java`
- [x] `CardFocus.java`
- [x] `CardGlyphs.java`
- [ ] `CardInfuse.java`
- [ ] `CardInspired.java`
- [x] `CardMeasure.java`
- [ ] `CardMindOverMatter.java`
- [ ] `CardNotation.java`
- [x] `CardPonder.java`
- [x] `CardPortal.java`
- [ ] `CardReactions.java`
- [x] `CardRealization.java`
- [x] `CardReject.java`
- [x] `CardRethink.java`
- [x] `CardRevelation.java`
- [x] `CardRiftJar.java`
- [x] `CardRiftMonitor.java`
- [x] `CardScripting.java`
- [x] `CardSculpting.java`
- [x] `CardSpellbinding.java`
- [ ] `CardStudy.java`
- [x] `CardSynergy.java`
- [ ] `CardSynthesis.java`
- [ ] `CardTinker.java`
- [x] `CardTruth.java`
- [x] `TheoryRegistry.java`

### `src\main\java\arcaneresearch\common\lib\utils`

- [ ] `BlockStateUtils.java`
- [ ] `BlockUtils.java`
- [x] `CreativeHelper.java`
- [ ] `CropUtils.java`
- [ ] `EntityUtils.java`
- [x] `HexUtils.java`
- [ ] `InventoryUtils.java`
- [ ] `PlayerItemHelper.java`
- [x] `PosXY.java`
- [x] `RandomItemChooser.java`
- [x] `StreamPathHelper.java`
- [ ] `Utils.java`
- [ ] `WarpRules.java`
- [x] `WarpVisionRules.java`

### `src\main\java\arcaneresearch\common\lib\wands`

- [x] `WandAuraHelper.java`
- [ ] `WandRegistry.java`
- [ ] `WandResearchHelper.java`
- [x] `WandSounds.java`
- [x] `WandTargets.java`

### `src\main\java\arcaneresearch\common\lib\warp`

- [x] `WarpMessages.java`
- [x] `WarpOutcome.java`
- [x] `WarpOutcomeTable.java`
- [ ] `WarpOutcomes.java`
- [x] `WarpRoll.java`
- [ ] `WarpSummons.java`

### `src\main\java\arcaneresearch\common\menu`

- [ ] `ArcaneBoreMenu.java`
- [ ] `ArcaneWorkbenchMenu.java`
- [ ] `AuraTotemMenu.java`
- [ ] `DeconstructMenu.java`
- [ ] `FocalManipulatorMenu.java`
- [ ] `FocusPouchMenu.java`
- [ ] `GolemBuilderMenu.java`
- [ ] `HandMirrorMenu.java`
- [ ] `HungryChestMenu.java`
- [ ] `LogisticsMenu.java`
- [ ] `PechMenu.java`
- [ ] `PotionSprayerMenu.java`
- [ ] `ResearchTableMenu.java`
- [ ] `SealMenu.java`
- [ ] `SmelterMenu.java`
- [ ] `SpaMenu.java`
- [ ] `ThaumatoriumMenu.java`
- [ ] `TurretFocusMenu.java`
- [ ] `TurretMenu.java`
- [ ] `VoidSiphonMenu.java`
- [ ] `WandPouchInventory.java`

### `src\main\java\arcaneresearch\common\menu\slot`

- [ ] `ArcaneWorkbenchResultSlot.java`
- [x] `ArrowSlot.java`
- [ ] `AspectSlot.java`
- [ ] `CrystalSlot.java`
- [ ] `DeconstructSlot.java`
- [ ] `FocusSlot.java`
- [ ] `GhostSlot.java`
- [ ] `LimitedByClassSlot.java`
- [ ] `MobEquipmentSlot.java`
- [ ] `OutputSlot.java`
- [ ] `PickaxeSlot.java`
- [ ] `PotionSlot.java`
- [ ] `SlotLimitedByWand.java`
- [x] `TurretFocusSlot.java`

### `src\main\java\arcaneresearch\common\necromancy`

- [ ] `SoulDrops.java`
- [ ] `Souls.java`

### `src\main\java\arcaneresearch\common\tiles`

- [ ] `TileArcaneresearch.java`
- [ ] `TileArcaneresearchInventory.java`

### `src\main\java\arcaneresearch\common\tiles\aura`

- [ ] `AuraNodeTile.java`
- [x] `AuraTotemPoleTile.java`
- [ ] `AuraTotemPullTile.java`
- [ ] `AuraTotemPushTile.java`
- [ ] `AuraTotemTile.java`
- [ ] `EldritchAltarTile.java`
- [ ] `EldritchCapTile.java`
- [ ] `EldritchCrabTile.java`
- [ ] `EldritchLockTile.java`
- [ ] `EldritchNothingTile.java`
- [ ] `EldritchObeliskTile.java`
- [ ] `EldritchPortalTile.java`
- [ ] `EldritchTrapTile.java`
- [ ] `NodeConverterTile.java`
- [ ] `StabilizerTile.java`
- [ ] `TileJarNode.java`
- [ ] `TileNodeEnergized.java`
- [ ] `TileVisNode.java`
- [ ] `TileWarpwoodLogKnot.java`
- [ ] `TransducerTile.java`
- [ ] `VisRelayTile.java`

### `src\main\java\arcaneresearch\common\tiles\crafting`

- [ ] `CrucibleNbtRules.java`
- [x] `CrucibleRenderRules.java`
- [x] `CrucibleRules.java`
- [ ] `DeconstructTile.java`
- [x] `DeconstructionRules.java`
- [x] `FocalData.java`
- [ ] `FocusElementNode.java`
- [x] `RecipeCatalogResolver.java`
- [x] `ThaumatoriumRules.java`
- [ ] `TileArcaneWorkbench.java`
- [ ] `TileCrucible.java`
- [ ] `TileFocalManipulator.java`
- [ ] `TileGolemBuilder.java`
- [ ] `TileInfusionMatrix.java`
- [ ] `TilePatternCrafter.java`
- [ ] `TilePedestal.java`
- [ ] `TileResearchTable.java`
- [ ] `TileThaumatorium.java`
- [x] `TileThaumatoriumTop.java`
- [ ] `TileVoidSiphon.java`

### `src\main\java\arcaneresearch\common\tiles\devices`

- [ ] `TileArcaneEar.java`
- [ ] `TileBellows.java`
- [ ] `TileCondenser.java`
- [ ] `TileDioptra.java`
- [ ] `TileFluxScrubber.java`
- [ ] `TileHungryChest.java`
- [ ] `TileInfernalFurnace.java`
- [ ] `TileLampArcane.java`
- [ ] `TileLampFertility.java`
- [ ] `TileLampGrowth.java`
- [ ] `TileLevitator.java`
- [ ] `TileMirror.java`
- [ ] `TileMirrorBase.java`
- [x] `TileMirrorEssentia.java`
- [ ] `TilePotionSprayer.java`
- [ ] `TileRechargePedestal.java`
- [ ] `TileRedstoneRelay.java`
- [ ] `TileRiftMonitor.java`
- [ ] `TileRiftMoverInput.java`
- [ ] `TileRiftMoverOutput.java`
- [ ] `TileSpa.java`
- [ ] `TileStabilizer.java`
- [ ] `TileVisGenerator.java`
- [ ] `TileWaterJug.java`

### `src\main\java\arcaneresearch\common\tiles\essentia`

- [ ] `JarBrainRules.java`
- [ ] `TileAlembic.java`
- [ ] `TileCentrifuge.java`
- [ ] `TileEssentiaInput.java`
- [ ] `TileEssentiaOutput.java`
- [ ] `TileEssentiaReservoir.java`
- [x] `TileJar.java`
- [ ] `TileJarBrain.java`
- [ ] `TileJarFillable.java`
- [ ] `TileJarFillableVoid.java`
- [ ] `TileRiftJar.java`
- [ ] `TileSmelter.java`
- [ ] `TileTube.java`
- [ ] `TileTubeBuffer.java`
- [ ] `TileTubeFilter.java`
- [x] `TileTubeOneway.java`
- [x] `TileTubeRestrict.java`
- [ ] `TileTubeValve.java`

### `src\main\java\arcaneresearch\common\tiles\misc`

- [x] `NitorRules.java`
- [ ] `TileBanner.java`
- [ ] `TileBarrierStone.java`
- [ ] `TileHole.java`
- [ ] `TileLiquidAspect.java`
- [ ] `TileMemory.java`
- [ ] `TileNitor.java`
- [x] `TileStarfieldGlass.java`

### `src\main\java\arcaneresearch\common\wards`

- [x] `WardClientRegistry.java`
- [x] `WardControlState.java`
- [ ] `WardData.java`
- [ ] `WardEntry.java`
- [ ] `WardEvents.java`
- [ ] `WardManager.java`
- [ ] `WardStorage.java`

### `src\main\java\arcaneresearch\common\world\aura`

- [ ] `AuraChunk.java`
- [ ] `AuraChunkHandler.java`
- [ ] `AuraHandler.java`
- [ ] `AuraThread.java`
- [ ] `AuraThreadManager.java`
- [x] `AuraWorld.java`

### `src\main\java\arcaneresearch\common\world\biomes`

- [ ] `BiomeHandler.java`

### `src\main\java\arcaneresearch\common\world\features`

- [ ] `ArcaneresearchOreFeature.java`
- [ ] `ArcaneresearchPlantFeature.java`
- [ ] `BigMagicTreeFeature.java`
- [ ] `CrystalClusterFeature.java`
- [ ] `GrassAmbientFeature.java`
- [ ] `GreatwoodTreeFeature.java`
- [x] `LeafDistanceHelper.java`
- [ ] `ObsidianTotemFeature.java`
- [ ] `ShardCrystalClusterFeature.java`
- [ ] `SilverwoodTreeFeature.java`
- [ ] `WarpwoodTreeFeature.java`

### `src\main\java\arcaneresearch\common\world\maze`

- [x] `Cell.java`
- [x] `CellLoc.java`
- [x] `Gen2x2.java`
- [x] `GenBossRoom.java`
- [ ] `GenCommon.java`
- [ ] `GenKeyRoom.java`
- [x] `GenLibraryRoom.java`
- [x] `GenNestRoom.java`
- [ ] `GenPassage.java`
- [ ] `GenPassageRoom.java`
- [x] `GenPortal.java`
- [ ] `GenTurretRoom.java`
- [ ] `MapBossData.java`
- [ ] `MazeArrival.java`
- [ ] `MazeChunkRepair.java`
- [ ] `MazeFeature.java`
- [ ] `MazeGenerator.java`
- [ ] `MazeHandler.java`
- [ ] `MazePersistence.java`
- [ ] `MazeRoomCarver.java`
- [x] `MazeRooms.java`
- [x] `MazeThread.java`
- [ ] `OuterLandsEffects.java`
- [ ] `TeleporterArcaneresearch.java`
- [ ] `WorldProviderOuter.java`

### `src\main\java\arcaneresearch\common\world\structures`

- [ ] `AuraNodeStructure.java`
- [ ] `CultistPortalFeature.java`
- [ ] `EldritchAltarStructure.java`
- [ ] `FeatureStructure.java`
- [ ] `FeatureStructurePiece.java`
- [ ] `HilltopStonesStructure.java`
- [ ] `MoundFeature.java`
- [ ] `PoolStructure.java`
- [ ] `StructureHelper.java`

### `src\main\java\arcaneresearch\compat\jei`

- [ ] `ArcaneresearchJEIPlugin.java`
- [ ] `JeiResearch.java`
- [ ] `ResearchGate.java`
- [ ] `ResearchGateEvents.java`

### `src\main\java\arcaneresearch\compat\jei\arcane`

- [ ] `ArcaneWorkbenchCategory.java`

### `src\main\java\arcaneresearch\compat\jei\aspect`

- [ ] `AspectCompoundCategory.java`
- [ ] `AspectIngredient.java`
- [ ] `AspectIngredientRenderer.java`
- [ ] `AspectSourcesCategory.java`

### `src\main\java\arcaneresearch\compat\jei\crucible`

- [ ] `CrucibleCategory.java`

### `src\main\java\arcaneresearch\compat\jei\gui`

- [ ] `ResearchGuiHandlers.java`

### `src\main\java\arcaneresearch\compat\jei\infusion`

- [ ] `InfusionCategory.java`

### `src\main\java\arcaneresearch\compat\jei\multiblock`

- [ ] `MultiblockCategory.java`

### `src\main\java\arcaneresearch\datagen`

- [ ] `DataGenerators.java`

### `src\main\java\arcaneresearch\debug`

- [x] `ArcaneLogger.java`
- [ ] `DebugCommand.java`
- [x] `DebugSession.java`
- [x] `LogLevel.java`
- [ ] `LogLevelArgument.java`
- [x] `ProfileCategory.java`
- [ ] `ProfileCategoryArgument.java`

### `src\main\java\arcaneresearch\discovered\client`

- [ ] `CognitionNoteTableRenderer.java`
- [ ] `CognitionNoteTableScreen.java`
- [ ] `DiscoveredGuiLines.java`
- [ ] `DiscoveredNoteHandRenderer.java`
- [x] `DiscoveredNoteText.java`
- [ ] `DiscoveredTableClient.java`
- [ ] `HexNoteTableRenderer.java`
- [ ] `HexResearchTableScreen.java`
- [ ] `HexTableDraw.java`
- [ ] `HexTableInput.java`

### `src\main\java\arcaneresearch\discovered\note`

- [ ] `DiscoveredNoteSetup.java`
- [ ] `DiscoveredNotes.java`
- [ ] `ItemDiscoveredResearchNote.java`

### `src\main\java\arcaneresearch\discovered\scan`

- [ ] `MsgStudyComplete.java`
- [ ] `MsgStudyReward.java`
- [ ] `MsgWalletRequest.java`
- [ ] `MsgWalletSync.java`
- [ ] `ScanClient.java`
- [ ] `ScanNetwork.java`
- [ ] `ScanRewards.java`
- [ ] `ScanTargets.java`
- [ ] `ScanWallet.java`
- [x] `WalletMath.java`

### `src\main\java\arcaneresearch\discovered\table`

- [ ] `CognitionNoteTableBlock.java`
- [ ] `CognitionNoteTableMenu.java`
- [ ] `CognitionNoteTableTile.java`
- [ ] `DiscoveredNoteSlot.java`
- [ ] `DiscoveredPaperSlot.java`
- [x] `DiscoveredResearchAspects.java`
- [ ] `DiscoveredTableBlock.java`
- [ ] `DiscoveredTableResearch.java`
- [ ] `DiscoveredTableSetup.java`
- [x] `HexEconomy.java`
- [ ] `HexNoteTableBlock.java`
- [ ] `HexNoteTableTile.java`
- [x] `HexResearchGame.java`
- [ ] `HexResearchNoteData.java`
- [ ] `HexResearchTableMenu.java`
- [x] `HexStages.java`
- [ ] `HexTableFormer.java`
- [ ] `HexTableNetwork.java`
- [ ] `HexTableRegistry.java`
- [x] `HexUtils.java`
- [ ] `MsgCombine.java`
- [ ] `MsgDupe.java`
- [ ] `MsgEnsureHex.java`
- [ ] `MsgPlaceAspect.java`
- [ ] `MsgStudyTable.java`
- [ ] `MsgSyncNote.java`

### `src\main\java\arcaneresearch\helper`

- [ ] `ClientRunHelper.java`
- [ ] `GuiBlitHelper.java`
- [ ] `IDsHelper.java`
- [ ] `MenuHelper.java`
- [ ] `OreColorAnalyzerHelper.java`
- [ ] `RegsHelper.java`
- [ ] `StackNbtHelper.java`
- [ ] `TintHelper.java`

### `src\main\java\arcaneresearch\helper\mixin`

- [ ] `PlayerRendererMixin.java`

### `src\main\java\arcaneresearch\ingametest`

- [ ] `AspectCoverageGameTest.java`
- [ ] `DropSimulationTest.java`
- [ ] `GolemSimulationTest.java`
- [ ] `LifestealSimulationTest.java`
- [ ] `PlayerDeathPersistenceSimulationTest.java`
- [ ] `SealSimulationTest.java`
- [ ] `SignPersistenceSimulationTest.java`
- [ ] `SilverwoodSaplingSimulationTest.java`
- [ ] `VisRelaySimulationTest.java`
- [ ] `WarpSimulationTest.java`
- [ ] `WarpSpawnSimulationTest.java`

### `src\main\java\arcaneresearch\init`

- [ ] `ModBlockEntities.java`
- [ ] `ModBlocks.java`
- [ ] `ModCommands.java`
- [ ] `ModCreativeTabs.java`
- [ ] `ModEffects.java`
- [ ] `ModEntities.java`
- [ ] `ModFeatures.java`
- [ ] `ModFluids.java`
- [ ] `ModItems.java`
- [ ] `ModLootModifiers.java`
- [ ] `ModLore.java`
- [ ] `ModMenuTypes.java`
- [ ] `ModRecipeSerializers.java`
- [ ] `ModRecipeTypes.java`
- [ ] `ModSounds.java`
- [ ] `ModSpawnPlacements.java`
- [ ] `ModStructures.java`
- [ ] `ModWoodTypes.java`

### `src\main\java\arcaneresearch\invscan`

- [ ] `InvScanClient.java`
- [ ] `InvScanNetwork.java`
- [ ] `InvScanServer.java`
- [ ] `MsgScanSelf.java`
- [ ] `MsgScanSlot.java`
- [ ] `MsgScannedSync.java`
- [ ] `ScreenAccess.java`

### `src\main\java\arcaneresearch\invscan\client`

- [ ] `ScanFlightSystem.java`
- [x] `ScanLensMotion.java`

### `src\main\java\arcaneresearch\invscan\mixin`

- [ ] `AbstractContainerScreenInvoker.java`
- [!] `GameRendererAccessor.java`
- [ ] `InventoryScanHighlightMixin.java`
- [ ] `InventoryScanLensMixin.java`
- [x] `PostChainAccessor.java`
- [ ] `ThaumometerItemUsedMixin.java`

### `src\main\java\arcaneresearch\lib`

- [x] `CoreGLE.java`
- [x] `GLE.java`
- [x] `GLEContext.java`
- [ ] `GLEEmitter.java`
- [x] `GLEException.java`

### `src\main\java\arcaneresearch\lib\colour`

- [ ] `Colour.java`
- [x] `ColourARGB.java`
- [x] `ColourRGBA.java`

### `src\main\java\arcaneresearch\lib`

- [x] `intersect.java`

### `src\main\java\arcaneresearch\lib\lighting`

- [x] `LC.java`
- [ ] `LightMatrix.java`
- [x] `LightModel.java`
- [x] `PlanarLightModel.java`

### `src\main\java\arcaneresearch\lib\math`

- [x] `MathHelper.java`

### `src\main\java\arcaneresearch\lib`

- [x] `matrix.java`

### `src\main\java\arcaneresearch\lib\raytracer`

- [x] `ExtendedMOP.java`
- [x] `IndexedCuboid6.java`
- [ ] `RayTracer.java`

### `src\main\java\arcaneresearch\lib\render`

- [ ] `CCModel.java`
- [x] `CCModelLibrary.java`
- [x] `CCRenderPipeline.java`
- [ ] `CCRenderState.java`
- [x] `Vertex5.java`

### `src\main\java\arcaneresearch\lib\render\uv`

- [x] `UV.java`
- [x] `UVRotation.java`
- [x] `UVScale.java`
- [x] `UVTransformation.java`
- [x] `UVTransformationList.java`
- [x] `UVTranslation.java`

### `src\main\java\arcaneresearch\lib\util`

- [x] `Copyable.java`

### `src\main\java\arcaneresearch\lib\vec`

- [x] `AxisCycle.java`
- [x] `BlockCoord.java`
- [x] `Cuboid6.java`
- [x] `CuboidCoord.java`
- [x] `ITransformation.java`
- [x] `IrreversibleTransformationException.java`
- [x] `Line3.java`
- [ ] `Matrix4.java`
- [x] `Quat.java`
- [x] `Rectangle4i.java`
- [ ] `RedundantTransformation.java`
- [ ] `Rotation.java`
- [ ] `Scale.java`
- [x] `SwapYZ.java`
- [ ] `Transformation.java`
- [ ] `TransformationList.java`
- [ ] `Translation.java`
- [ ] `VariableTransformation.java`
- [ ] `Vector3.java`

### `src\main\java\arcaneresearch\message`

- [ ] `StoryTellingInit.java`

### `src\main\java\arcaneresearch\message\api`

- [ ] `ClientStoryMessageSender.java`
- [x] `DeliveryStatus.java`
- [ ] `NetworkClientStoryMessageHandler.java`
- [ ] `PacketStoryMessage.java`
- [ ] `PacketStoryMessageAck.java`
- [ ] `StoryMessage.java`
- [ ] `StoryTelling.java`
- [ ] `StoryTellingAPI.java`
- [ ] `StoryTellingServerEvents.java`

### `src\main\java\arcaneresearch\proxies`

- [ ] `ClientProxy.java`
- [ ] `CommonProxy.java`
- [ ] `IProxy.java`
- [ ] `Proxies.java`
- [ ] `ProxyBlock.java`
- [ ] `ProxyEntities.java`
- [ ] `ProxyGUI.java`
- [ ] `ProxyTESR.java`
- [ ] `ServerProxy.java`

## Ресурсы (main) (4609)


### `src\main\resources\META-INF`

- [!] `tc_at.cfg`

### `src\main\resources`

- [x] `TCLogo.png`
- [ ] `arcaneresearch.crit.mixins.json`
- [ ] `arcaneresearch.helper.mixins.json`
- [ ] `arcaneresearch.lore.mixins.json`
- [ ] `arcaneresearch.mixins.json`
- [ ] `arcaneresearch.wards.mixins.json`

### `src\main\resources\assets\arcaneresearch\blockstates`

- [x] `activator_rail.json`
- [x] `airy.json`
- [x] `alchemical_brass_advanced_block.json`
- [x] `alchemical_brass_block.json`
- [x] `alembic.json`
- [x] `amber_block.json`
- [x] `amber_brick.json`
- [x] `amber_brick_button.json`
- [x] `amber_brick_fence.json`
- [x] `amber_brick_pressure_plate.json`
- [x] `amber_brick_slab.json`
- [x] `amber_brick_stairs.json`
- [x] `amber_button.json`
- [x] `amber_fence.json`
- [x] `amber_ore.json`
- [x] `amber_pressure_plate.json`
- [x] `amber_slab.json`
- [x] `amber_stairs.json`
- [ ] `amulet_vis.json`
- [x] `ancient_pedestal_doorway.json`
- [x] `ancient_pillar.json`
- [x] `ancient_rock.json`
- [x] `ancient_stone.json`
- [x] `ancient_stone_glyphed.json`
- [x] `ancient_stone_slab.json`
- [x] `ancient_stone_stairs.json`
- [x] `ancient_stone_tile.json`
- [x] `arcane_ear.json`
- [x] `arcane_ear_toggle.json`
- [x] `arcane_pillar.json`
- [x] `arcane_stone.json`
- [x] `arcane_stone_brick.json`
- [x] `arcane_stone_brick_slab.json`
- [x] `arcane_stone_brick_stairs.json`
- [x] `arcane_stone_button.json`
- [x] `arcane_stone_fence.json`
- [x] `arcane_stone_pressure_plate.json`
- [x] `arcane_stone_slab.json`
- [x] `arcane_stone_stairs.json`
- [x] `arcane_workbench.json`
- [x] `arcane_workbench_charger.json`
- [x] `aura_node.json`
- [x] `aura_totem.json`
- [x] `banner_black.json`
- [x] `banner_blue.json`
- [x] `banner_brown.json`
- [x] `banner_crimson_cult.json`
- [x] `banner_cyan.json`
- [x] `banner_gray.json`
- [x] `banner_green.json`
- [x] `banner_light_blue.json`
- [x] `banner_light_gray.json`
- [ ] `banner_lightblue.json`
- [x] `banner_lime.json`
- [x] `banner_magenta.json`
- [x] `banner_orange.json`
- [x] `banner_pink.json`
- [x] `banner_purple.json`
- [x] `banner_red.json`
- [ ] `banner_silver.json`
- [x] `banner_white.json`
- [x] `banner_yellow.json`
- [x] `barrier.json`
- [ ] `baubles.json`
- [x] `bellows.json`
- [x] `brain_box.json`
- [x] `brass_block.json`
- [x] `candle_black.json`
- [x] `candle_blue.json`
- [x] `candle_brown.json`
- [x] `candle_cyan.json`
- [x] `candle_gray.json`
- [x] `candle_green.json`
- [x] `candle_light_blue.json`
- [x] `candle_light_gray.json`
- [x] `candle_lime.json`
- [x] `candle_magenta.json`
- [x] `candle_orange.json`
- [x] `candle_pink.json`
- [x] `candle_purple.json`
- [x] `candle_red.json`
- [x] `candle_white.json`
- [x] `candle_yellow.json`
- [ ] `celestial_notes.json`
- [x] `centrifuge.json`
- [x] `chiseled_dark_quartz_block.json`
- [ ] `chunk.json`
- [x] `cinderpearl.json`
- [x] `cinnabar_ore.json`
- [ ] `cluster.json`
- [x] `cognition_note_table.json`
- [x] `condenser.json`
- [x] `condenser_lattice.json`
- [x] `condenser_lattice_dirty.json`
- [x] `crucible.json`
- [x] `crusted_stone.json`
- [ ] `crystal_aer.json`
- [x] `crystal_air.json`
- [ ] `crystal_aqua.json`
- [x] `crystal_earth.json`
- [x] `crystal_ender.json`
- [x] `crystal_entropy.json`
- [ ] `crystal_essence.json`
- [x] `crystal_fire.json`
- [x] `crystal_flux.json`
- [ ] `crystal_ignis.json`
- [x] `crystal_nether.json`
- [x] `crystal_order.json`
- [ ] `crystal_ordo.json`
- [ ] `crystal_perditio.json`
- [ ] `crystal_terra.json`
- [ ] `crystal_vitium.json`
- [x] `crystal_water.json`
- [ ] `curio.json`
- [x] `dark_quartz_block.json`
- [x] `dark_quartz_button.json`
- [x] `dark_quartz_fence.json`
- [x] `dark_quartz_pillar.json`
- [x] `dark_quartz_pressure_plate.json`
- [x] `dark_quartz_slab.json`
- [x] `dark_quartz_stairs.json`
- [x] `deconstruction_table.json`
- [x] `deepslate_amber_ore.json`
- [x] `deepslate_cinnabar_ore.json`
- [x] `deepslate_quartz_ore.json`
- [x] `dioptra.json`
- [x] `discovered_table.json`
- [x] `effect_glimmer.json`
- [x] `effect_sap.json`
- [x] `effect_shock.json`
- [x] `eldritch_altar.json`
- [x] `eldritch_cap.json`
- [x] `eldritch_crab.json`
- [x] `eldritch_lock.json`
- [x] `eldritch_nothing.json`
- [x] `eldritch_obelisk.json`
- [x] `eldritch_obelisk_body.json`
- [x] `eldritch_pillar.json`
- [x] `eldritch_portal.json`
- [x] `eldritch_stairs.json`
- [x] `eldritch_stone.json`
- [x] `eldritch_stone_slab.json`
- [x] `eldritch_stone_tile.json`
- [x] `eldritch_trap.json`
- [ ] `empty.json`
- [x] `energized_node.json`
- [x] `essentia_funnel.json`
- [x] `essentia_input.json`
- [x] `essentia_output.json`
- [x] `essentia_reservoir.json`
- [x] `everfull_urn.json`
- [x] `flesh_block.json`
- [x] `flux_goo.json`
- [x] `flux_scrubber.json`
- [x] `focal_manipulator.json`
- [x] `fortified_glass.json`
- [x] `fortified_glass_pane.json`
- [x] `glowing_crusted_stone.json`
- [x] `golem_builder.json`
- [x] `grass_ambient.json`
- [x] `greatwood_button.json`
- [x] `greatwood_fence.json`
- [x] `greatwood_fence_gate.json`
- [x] `greatwood_leaves.json`
- [x] `greatwood_log.json`
- [x] `greatwood_log_knot.json`
- [x] `greatwood_planks.json`
- [x] `greatwood_pressure_plate.json`
- [x] `greatwood_sapling.json`
- [x] `greatwood_sign.json`
- [x] `greatwood_slab.json`
- [x] `greatwood_stairs.json`
- [x] `greatwood_wall_sign.json`
- [x] `greatwood_wood.json`
- [x] `hex_note_table.json`
- [x] `hole.json`
- [x] `hungry_chest.json`
- [x] `infernal_furnace.json`
- [x] `infused_farmland.json`
- [x] `infused_grain_crop.json`
- [x] `infusion_matrix.json`
- [ ] `ingot.json`
- [x] `inlay.json`
- [x] `jar_brain.json`
- [x] `jar_brass.json`
- [x] `jar_gold.json`
- [x] `jar_node.json`
- [x] `jar_normal.json`
- [x] `jar_thaumium.json`
- [x] `jar_void.json`
- [ ] `label.json`
- [x] `lamp_arcane.json`
- [x] `lamp_fertility.json`
- [x] `lamp_growth.json`
- [ ] `leaves_greatwood.json`
- [ ] `leaves_silverwood.json`
- [x] `levitator.json`
- [x] `liquid_aspect.json`
- [x] `liquid_death.json`
- [ ] `log_greatwood.json`
- [ ] `log_silverwood.json`
- [ ] `loot_bag.json`
- [x] `loot_crate_common.json`
- [x] `loot_crate_rare.json`
- [x] `loot_crate_uncommon.json`
- [x] `loot_urn_common.json`
- [x] `loot_urn_rare.json`
- [x] `loot_urn_uncommon.json`
- [x] `lumos.json`
- [x] `matrix_cost.json`
- [x] `matrix_speed.json`
- [ ] `metal_alchemical.json`
- [ ] `metal_alchemical_advanced.json`
- [ ] `metal_brass.json`
- [ ] `metal_thaumium.json`
- [ ] `metal_void.json`
- [ ] `mind.json`
- [x] `mirror.json`
- [x] `mirror_essentia.json`
- [x] `mirror_item.json`
- [ ] `module.json`
- [x] `necromancy_tablet.json`
- [x] `nightshade_bush.json`
- [x] `nitor_black.json`
- [x] `nitor_blue.json`
- [x] `nitor_brown.json`
- [x] `nitor_cyan.json`
- [x] `nitor_gray.json`
- [x] `nitor_green.json`
- [x] `nitor_light_blue.json`
- [x] `nitor_light_gray.json`
- [ ] `nitor_lightblue.json`
- [x] `nitor_lime.json`
- [x] `nitor_magenta.json`
- [x] `nitor_orange.json`
- [x] `nitor_pink.json`
- [x] `nitor_purple.json`
- [x] `nitor_red.json`
- [ ] `nitor_silver.json`
- [x] `nitor_white.json`
- [x] `nitor_yellow.json`
- [x] `node_converter.json`
- [x] `node_stabilizer.json`
- [x] `node_stabilizer_advanced.json`
- [x] `node_transducer.json`
- [ ] `nugget.json`
- [x] `obsidian_tile.json`
- [x] `obsidian_totem.json`
- [ ] `ore_amber.json`
- [ ] `ore_cinnabar.json`
- [x] `pattern_crafter.json`
- [x] `paving_stone.json`
- [x] `paving_stone_barrier.json`
- [x] `paving_stone_travel.json`
- [x] `pedestal_ancient.json`
- [x] `pedestal_arcane.json`
- [x] `pedestal_eldritch.json`
- [ ] `phial.json`
- [x] `placeholder_anvil.json`
- [x] `placeholder_bars.json`
- [x] `placeholder_brick.json`
- [x] `placeholder_cauldron.json`
- [x] `placeholder_obsidian.json`
- [x] `placeholder_table.json`
- [ ] `plate.json`
- [x] `porous_stone.json`
- [x] `potion_sprayer.json`
- [x] `potted_cinderpearl.json`
- [x] `potted_greatwood_sapling.json`
- [x] `potted_nightshade_bush.json`
- [x] `potted_shimmerleaf.json`
- [x] `potted_silverwood_sapling.json`
- [x] `potted_vishroom.json`
- [x] `potted_warpwood_sapling.json`
- [x] `purifying_fluid.json`
- [x] `quartz_ore.json`
- [x] `recharge_pedestal.json`
- [x] `redstone_relay.json`
- [x] `research_table.json`
- [x] `rift_jar.json`
- [x] `rift_monitor.json`
- [x] `rift_mover_input.json`
- [x] `rift_mover_output.json`
- [ ] `sapling_greatwood.json`
- [ ] `sapling_silverwood.json`
- [x] `shimmerleaf.json`
- [x] `silverwood_button.json`
- [x] `silverwood_fence.json`
- [x] `silverwood_fence_gate.json`
- [x] `silverwood_leaves.json`
- [x] `silverwood_log.json`
- [x] `silverwood_log_knot.json`
- [x] `silverwood_planks.json`
- [x] `silverwood_pressure_plate.json`
- [x] `silverwood_sapling.json`
- [x] `silverwood_sign.json`
- [x] `silverwood_slab.json`
- [x] `silverwood_stairs.json`
- [x] `silverwood_wall_sign.json`
- [x] `silverwood_wood.json`
- [ ] `slab_ancient.json`
- [ ] `slab_arcane_brick.json`
- [ ] `slab_arcane_stone.json`
- [ ] `slab_double_ancient.json`
- [ ] `slab_double_arcane_brick.json`
- [ ] `slab_double_arcane_stone.json`
- [ ] `slab_double_eldritch.json`
- [ ] `slab_double_greatwood.json`
- [ ] `slab_double_silverwood.json`
- [ ] `slab_eldritch.json`
- [ ] `slab_greatwood.json`
- [ ] `slab_silverwood.json`
- [x] `smelter.json`
- [x] `smelter_aux.json`
- [x] `smelter_basic.json`
- [x] `smelter_thaumium.json`
- [x] `smelter_vent.json`
- [x] `smelter_void.json`
- [x] `spa.json`
- [x] `stabilizer.json`
- [x] `stairs_ancient.json`
- [x] `stairs_arcane.json`
- [x] `stairs_arcane_brick.json`
- [x] `stairs_greatwood.json`
- [x] `stairs_silverwood.json`
- [x] `starfield_glass_fracture.json`
- [x] `starfield_glass_mirror.json`
- [x] `starfield_glass_rift.json`
- [x] `stone_ancient.json`
- [ ] `stone_ancient_doorway.json`
- [ ] `stone_ancient_glyphed.json`
- [ ] `stone_ancient_rock.json`
- [ ] `stone_ancient_tile.json`
- [x] `stone_arcane.json`
- [ ] `stone_arcane_brick.json`
- [ ] `stone_eldritch_tile.json`
- [ ] `stone_porous.json`
- [x] `table_stone.json`
- [x] `table_wood.json`
- [x] `taint_crust.json`
- [x] `taint_feature.json`
- [x] `taint_fibre.json`
- [x] `taint_geyser.json`
- [x] `taint_log.json`
- [x] `taint_rock.json`
- [x] `taint_soil.json`
- [x] `thaumatorium.json`
- [x] `thaumatorium_top.json`
- [x] `thaumium_block.json`
- [ ] `thaumometer.json`
- [ ] `thaumonomicon.json`
- [x] `tube.json`
- [x] `tube_buffer.json`
- [x] `tube_filter.json`
- [x] `tube_normal.json`
- [x] `tube_oneway.json`
- [x] `tube_restrict.json`
- [x] `tube_restricted.json`
- [x] `tube_valve.json`
- [ ] `turret.json`
- [x] `vis_battery.json`
- [x] `vis_generator.json`
- [x] `vis_relay.json`
- [x] `vishroom.json`
- [x] `visnerite_ore.json`
- [x] `void_block.json`
- [x] `void_metal_block.json`
- [x] `void_siphon.json`
- [ ] `wand_workbench.json`
- [x] `warpwood_button.json`
- [x] `warpwood_fence.json`
- [x] `warpwood_fence_gate.json`
- [x] `warpwood_leaves.json`
- [x] `warpwood_log.json`
- [x] `warpwood_log_knot.json`
- [x] `warpwood_planks.json`
- [x] `warpwood_pressure_plate.json`
- [x] `warpwood_sapling.json`
- [x] `warpwood_sign.json`
- [x] `warpwood_slab.json`
- [x] `warpwood_stairs.json`
- [x] `warpwood_wall_sign.json`
- [x] `warpwood_wood.json`

### `src\main\resources\assets\arcaneresearch\lang`

- [x] `LICENSE`
- [x] `de_de.json`
- [x] `en_us.json`
- [x] `fr_fr.json`
- [x] `ja_jp.json`
- [x] `ko_kr.json`
- [x] `nl_nl.json`
- [x] `ru_ru.json`
- [x] `zh_cn.json`
- [x] `zh_tw.json`

### `src\main\resources\assets\arcaneresearch\loot_tables`

- [x] `cultist.json`
- [x] `pech.json`

### `src\main\resources\assets\arcaneresearch\models\block`

- [x] `activator_rail_active_flat.json`
- [x] `activator_rail_active_raised_ne.json`
- [x] `activator_rail_active_raised_sw.json`
- [x] `activator_rail_flat.json`
- [x] `activator_rail_raised_ne.json`
- [x] `activator_rail_raised_sw.json`
- [x] `airy.json`
- [x] `alchemical_brass_advanced_block.json`
- [x] `alchemical_brass_block.json`
- [x] `alembic.json`
- [x] `alembic_normal.json`
- [x] `amber_block.json`
- [x] `amber_brick.json`
- [x] `amber_brick_button.json`
- [x] `amber_brick_button_inventory.json`
- [x] `amber_brick_button_pressed.json`
- [x] `amber_brick_fence_inventory.json`
- [x] `amber_brick_fence_post.json`
- [x] `amber_brick_fence_side.json`
- [x] `amber_brick_inner_stairs.json`
- [x] `amber_brick_outer_stairs.json`
- [x] `amber_brick_pressure_plate.json`
- [x] `amber_brick_pressure_plate_down.json`
- [x] `amber_brick_slab.json`
- [x] `amber_brick_slab_top.json`
- [x] `amber_brick_stairs.json`
- [x] `amber_button.json`
- [x] `amber_button_inventory.json`
- [x] `amber_button_pressed.json`
- [x] `amber_fence_inventory.json`
- [x] `amber_fence_post.json`
- [x] `amber_fence_side.json`
- [x] `amber_inner_stairs.json`
- [x] `amber_ore.json`
- [x] `amber_outer_stairs.json`
- [x] `amber_pressure_plate.json`
- [x] `amber_pressure_plate_down.json`
- [x] `amber_slab.json`
- [x] `amber_slab_top.json`
- [x] `amber_stairs.json`
- [x] `ancient_inner_stairs.json`
- [x] `ancient_outer_stairs.json`
- [x] `ancient_pedestal_doorway.json`
- [ ] `ancient_pillar.json`
- [x] `ancient_rock.json`
- [x] `ancient_stairs.json`
- [x] `ancient_stone.json`
- [x] `ancient_stone_glyphed.json`
- [x] `ancient_stone_inner_stairs.json`
- [x] `ancient_stone_outer_stairs.json`
- [x] `ancient_stone_slab.json`
- [x] `ancient_stone_slab_top.json`
- [x] `ancient_stone_stairs.json`
- [x] `ancient_stone_tile.json`
- [x] `arcane_brick_inner_stairs.json`
- [x] `arcane_brick_outer_stairs.json`
- [x] `arcane_brick_stairs.json`
- [x] `arcane_ear_off.json`
- [x] `arcane_ear_on.json`
- [x] `arcane_ear_toggle_off.json`
- [x] `arcane_ear_toggle_on.json`
- [x] `arcane_inner_stairs.json`
- [x] `arcane_outer_stairs.json`
- [ ] `arcane_pillar.json`
- [x] `arcane_stairs.json`
- [x] `arcane_stone.json`
- [x] `arcane_stone_brick.json`
- [x] `arcane_stone_brick_inner_stairs.json`
- [x] `arcane_stone_brick_outer_stairs.json`
- [x] `arcane_stone_brick_slab.json`
- [x] `arcane_stone_brick_slab_top.json`
- [x] `arcane_stone_brick_stairs.json`
- [x] `arcane_stone_button.json`
- [x] `arcane_stone_button_inventory.json`
- [x] `arcane_stone_button_pressed.json`
- [x] `arcane_stone_fence_inventory.json`
- [x] `arcane_stone_fence_post.json`
- [x] `arcane_stone_fence_side.json`
- [x] `arcane_stone_inner_stairs.json`
- [x] `arcane_stone_outer_stairs.json`
- [x] `arcane_stone_pressure_plate.json`
- [x] `arcane_stone_pressure_plate_down.json`
- [x] `arcane_stone_slab.json`
- [x] `arcane_stone_slab_top.json`
- [x] `arcane_stone_stairs.json`
- [x] `arcane_workbench.json`
- [ ] `arcane_workbench_charger.json`
- [x] `arcane_workbench_charger.mtl`
- [x] `arcane_workbench_charger.obj`
- [x] `aura_node.json`
- [x] `aura_totem_pole_inner.json`
- [x] `aura_totem_pole_outer.json`
- [x] `aura_totem_pole_pure.json`
- [x] `aura_totem_pull.json`
- [x] `aura_totem_push.json`
- [x] `banner.json`
- [x] `barrier.json`
- [x] `bellows.json`
- [x] `brain_box.json`
- [x] `brass_block.json`
- [x] `candle.json`
- [x] `centrifuge.json`
- [x] `chest.json`
- [x] `chiseled_dark_quartz_block.json`
- [x] `cinderpearl.json`
- [x] `cinnabar_ore.json`
- [x] `cognition_note_table.json`
- [x] `cognition_note_table_side.json`
- [x] `condenser.json`
- [x] `condenser_lattice.json`
- [x] `condenser_lattice_core.json`
- [x] `condenser_lattice_core_dirty.json`
- [x] `condenser_lattice_side.json`
- [ ] `crabvent.json`
- [x] `crabvent.mtl`
- [x] `crabvent.obj`
- [x] `crucible.json`
- [x] `crusted_stone.json`
- [ ] `crystal_air.json`
- [ ] `crystal_earth.json`
- [ ] `crystal_ender.json`
- [ ] `crystal_entropy.json`
- [ ] `crystal_fire.json`
- [ ] `crystal_flux.json`
- [ ] `crystal_nether.json`
- [ ] `crystal_order.json`
- [ ] `crystal_water.json`
- [x] `dark_quartz_block.json`
- [x] `dark_quartz_button.json`
- [x] `dark_quartz_button_inventory.json`
- [x] `dark_quartz_button_pressed.json`
- [x] `dark_quartz_fence_inventory.json`
- [x] `dark_quartz_fence_post.json`
- [x] `dark_quartz_fence_side.json`
- [x] `dark_quartz_pillar.json`
- [x] `dark_quartz_pressure_plate.json`
- [x] `dark_quartz_pressure_plate_down.json`
- [x] `dark_quartz_slab.json`
- [x] `dark_quartz_slab_top.json`
- [x] `dark_quartz_stairs.json`
- [x] `dark_quartz_stairs_inner.json`
- [x] `dark_quartz_stairs_outer.json`
- [x] `deconstruction_table.json`
- [x] `deepslate_amber_ore.json`
- [x] `deepslate_cinnabar_ore.json`
- [x] `deepslate_quartz_ore.json`
- [x] `dioptra.json`
- [x] `dioptra_off.json`
- [x] `discovered_table.json`
- [x] `effect_glimmer.json`
- [x] `effect_sap.json`
- [x] `effect_shock.json`
- [ ] `eldritch_altar.json`
- [ ] `eldritch_cap.json`
- [x] `eldritch_cap.mtl`
- [x] `eldritch_cap.obj`
- [x] `eldritch_cap_altar.mtl`
- [x] `eldritch_crab.json`
- [x] `eldritch_lock.json`
- [x] `eldritch_nothing.json`
- [x] `eldritch_obelisk.json`
- [x] `eldritch_obelisk_body.json`
- [ ] `eldritch_pillar.json`
- [ ] `eldritch_portal.json`
- [x] `eldritch_stairs.json`
- [x] `eldritch_stone.json`
- [x] `eldritch_stone_inner_stairs.json`
- [x] `eldritch_stone_outer_stairs.json`
- [x] `eldritch_stone_slab.json`
- [x] `eldritch_stone_slab_top.json`
- [x] `eldritch_stone_tile.json`
- [x] `eldritch_trap.json`
- [x] `empty.json`
- [x] `energized_node.json`
- [x] `essentia_funnel.json`
- [x] `essentia_input.json`
- [x] `essentia_output.json`
- [x] `essentia_reservoir.json`
- [x] `everfull_urn.json`
- [x] `flesh_block.json`
- [x] `flux_goo.json`
- [ ] `flux_goo_0.json`
- [ ] `flux_goo_1.json`
- [ ] `flux_goo_2.json`
- [ ] `flux_goo_3.json`
- [ ] `flux_goo_4.json`
- [ ] `flux_goo_5.json`
- [ ] `flux_goo_6.json`
- [ ] `flux_goo_7.json`
- [x] `flux_scrubber.json`
- [x] `focal_manipulator.json`
- [ ] `fortified_glass.json`
- [ ] `fortified_glass_pane_noside.json`
- [ ] `fortified_glass_pane_post.json`
- [ ] `fortified_glass_pane_side.json`
- [x] `glowing_crusted_stone.json`
- [x] `golem_builder.json`
- [x] `golembuilder.mtl`
- [x] `golembuilder.obj`
- [x] `grass_ambient.json`
- [x] `grass_ambient_normal.json`
- [x] `grass_ambient_snowy.json`
- [x] `greatwood.json`
- [x] `greatwood_button.json`
- [x] `greatwood_button_inventory.json`
- [x] `greatwood_button_pressed.json`
- [x] `greatwood_fence_gate.json`
- [x] `greatwood_fence_gate_open.json`
- [x] `greatwood_fence_gate_wall.json`
- [x] `greatwood_fence_gate_wall_open.json`
- [x] `greatwood_fence_inventory.json`
- [x] `greatwood_fence_post.json`
- [x] `greatwood_fence_side.json`
- [x] `greatwood_inner_stairs.json`
- [x] `greatwood_leaves.json`
- [x] `greatwood_log.json`
- [x] `greatwood_log_horizontal.json`
- [x] `greatwood_log_knot.json`
- [x] `greatwood_log_knot_horizontal.json`
- [x] `greatwood_outer_stairs.json`
- [x] `greatwood_planks.json`
- [x] `greatwood_pressure_plate.json`
- [x] `greatwood_pressure_plate_down.json`
- [x] `greatwood_sapling.json`
- [x] `greatwood_sign.json`
- [x] `greatwood_slab.json`
- [x] `greatwood_slab_top.json`
- [x] `greatwood_stairs.json`
- [x] `greatwood_wood.json`
- [x] `hex_note_table.json`
- [x] `hex_note_table_side.json`
- [x] `hole.json`
- [x] `hungry_chest.json`
- [x] `infernal_furnace.json`
- [x] `infused_farmland.json`
- [x] `infused_grain_crop_generic_0.json`
- [x] `infused_grain_crop_generic_1.json`
- [x] `infused_grain_crop_generic_2.json`
- [x] `infused_grain_crop_generic_3.json`
- [x] `infusion_matrix.json`
- [x] `inlay_dot.json`
- [x] `inlay_dot_0.json`
- [x] `inlay_dot_1.json`
- [x] `inlay_dot_2.json`
- [x] `inlay_dot_3.json`
- [x] `inlay_extend.json`
- [x] `inlay_side.json`
- [x] `inlay_side0.json`
- [x] `inlay_side1.json`
- [x] `inlay_side_alt.json`
- [x] `inlay_side_alt0.json`
- [x] `inlay_side_alt1.json`
- [ ] `jar_brain_item.json`
- [ ] `jar_brass.json`
- [x] `jar_brass_100.json`
- [x] `jar_brass_25.json`
- [x] `jar_brass_50.json`
- [x] `jar_brass_75.json`
- [ ] `jar_gold.json`
- [x] `jar_gold_100.json`
- [x] `jar_gold_25.json`
- [x] `jar_gold_50.json`
- [x] `jar_gold_75.json`
- [ ] `jar_node.json`
- [ ] `jar_normal.json`
- [x] `jar_normal_100.json`
- [x] `jar_normal_25.json`
- [x] `jar_normal_50.json`
- [x] `jar_normal_75.json`
- [ ] `jar_thaumium.json`
- [x] `jar_thaumium_100.json`
- [x] `jar_thaumium_25.json`
- [x] `jar_thaumium_50.json`
- [x] `jar_thaumium_75.json`
- [ ] `jar_void.json`
- [x] `jar_void_100.json`
- [x] `jar_void_25.json`
- [x] `jar_void_50.json`
- [x] `jar_void_75.json`
- [x] `lamp.json`
- [x] `lamp_arcane.json`
- [x] `lamp_arcane_on.json`
- [x] `lamp_fertility.json`
- [x] `lamp_fertility_on.json`
- [x] `lamp_growth.json`
- [x] `lamp_growth_on.json`
- [x] `lamp_stand.json`
- [x] `levitator.json`
- [x] `levitator_off.json`
- [x] `levitator_on.json`
- [x] `liquid_aspect.json`
- [ ] `liquid_death.json`
- [x] `log_taintwood.json`
- [x] `loot_crate_common.json`
- [x] `loot_crate_rare.json`
- [x] `loot_crate_uncommon.json`
- [x] `loot_urn_common.json`
- [x] `loot_urn_rare.json`
- [x] `loot_urn_uncommon.json`
- [x] `lumos.json`
- [x] `matrix_cost.json`
- [x] `matrix_speed.json`
- [x] `mirror_essentia.json`
- [x] `mirror_essentia_on.json`
- [x] `mirror_item.json`
- [x] `mirror_on.json`
- [x] `necromancy_tablet.json`
- [x] `nightshade_bush.json`
- [x] `nitor_black.json`
- [x] `nitor_blue.json`
- [x] `nitor_brown.json`
- [x] `nitor_cyan.json`
- [x] `nitor_gray.json`
- [x] `nitor_green.json`
- [x] `nitor_light_blue.json`
- [x] `nitor_light_gray.json`
- [x] `nitor_lime.json`
- [x] `nitor_magenta.json`
- [x] `nitor_orange.json`
- [x] `nitor_pink.json`
- [x] `nitor_purple.json`
- [x] `nitor_red.json`
- [x] `nitor_white.json`
- [x] `nitor_yellow.json`
- [x] `node_converter.json`
- [x] `node_converter.obj`
- [x] `node_stabilizer.json`
- [x] `node_stabilizer_advanced.json`
- [x] `node_transducer.json`
- [x] `obsidian_tile.json`
- [x] `obsidian_totem_base.json`
- [x] `obsidian_totem_pillar_1.json`
- [x] `obsidian_totem_pillar_2.json`
- [x] `obsidian_totem_pillar_3.json`
- [x] `obsidian_totem_pillar_4.json`
- [x] `pattern_crafter.json`
- [x] `pattern_crafter_inv.json`
- [x] `pattern_crafter_on.json`
- [x] `paving_stone.json`
- [x] `paving_stone_barrier.json`
- [x] `paving_stone_travel.json`
- [x] `pedestal_ancient.json`
- [x] `pedestal_arcane.json`
- [x] `pedestal_eldritch.json`
- [x] `pedestal_normal.json`
- [x] `pillar.mtl`
- [x] `pillar.obj`
- [x] `placeholder_anvil.json`
- [x] `placeholder_bars.json`
- [x] `placeholder_brick.json`
- [x] `placeholder_cauldron.json`
- [x] `placeholder_obsidian.json`
- [x] `placeholder_table.json`
- [x] `porous_stone.json`
- [x] `potion_sprayer.json`
- [x] `potted_cinderpearl.json`
- [x] `potted_greatwood_sapling.json`
- [x] `potted_nightshade_bush.json`
- [x] `potted_shimmerleaf.json`
- [x] `potted_silverwood_sapling.json`
- [x] `potted_vishroom.json`
- [x] `potted_warpwood_sapling.json`
- [ ] `purifying_fluid.json`
- [x] `quartz_ore.json`
- [x] `recharge_pedestal.json`
- [x] `redstone_relay_off.json`
- [x] `redstone_relay_on.json`
- [x] `research_table.json`
- [ ] `rift_jar.json`
- [ ] `rift_monitor.json`
- [x] `rift_monitor.mtl`
- [x] `rift_monitor.obj`
- [x] `rift_mover_connector.obj`
- [x] `rift_mover_input.json`
- [x] `rift_mover_input.obj`
- [x] `rift_mover_output.json`
- [x] `rift_mover_output.obj`
- [x] `shimmerleaf.json`
- [x] `silverwood.json`
- [x] `silverwood_button.json`
- [x] `silverwood_button_inventory.json`
- [x] `silverwood_button_pressed.json`
- [x] `silverwood_fence_gate.json`
- [x] `silverwood_fence_gate_open.json`
- [x] `silverwood_fence_gate_wall.json`
- [x] `silverwood_fence_gate_wall_open.json`
- [x] `silverwood_fence_inventory.json`
- [x] `silverwood_fence_post.json`
- [x] `silverwood_fence_side.json`
- [x] `silverwood_inner_stairs.json`
- [x] `silverwood_leaves.json`
- [x] `silverwood_log.json`
- [x] `silverwood_log_horizontal.json`
- [x] `silverwood_log_knot.json`
- [x] `silverwood_log_knot_horizontal.json`
- [x] `silverwood_outer_stairs.json`
- [x] `silverwood_planks.json`
- [x] `silverwood_pressure_plate.json`
- [x] `silverwood_pressure_plate_down.json`
- [x] `silverwood_sapling.json`
- [x] `silverwood_sign.json`
- [x] `silverwood_slab.json`
- [x] `silverwood_slab_top.json`
- [x] `silverwood_stairs.json`
- [x] `silverwood_wood.json`
- [x] `smelter.json`
- [x] `smelter_aux.json`
- [x] `smelter_basic_off.json`
- [x] `smelter_basic_on.json`
- [x] `smelter_thaumium.json`
- [x] `smelter_thaumium_off.json`
- [x] `smelter_thaumium_on.json`
- [x] `smelter_vent.json`
- [x] `smelter_void.json`
- [x] `smelter_void_off.json`
- [x] `smelter_void_on.json`
- [x] `spa.json`
- [x] `stabilizer.json`
- [x] `starfield_glass.json`
- [x] `table_stone.json`
- [x] `table_wood.json`
- [x] `taint_crust.json`
- [x] `taint_crystal.json`
- [x] `taint_fibre.json`
- [x] `taint_geyser.json`
- [x] `taint_growth_1.json`
- [x] `taint_growth_2.json`
- [x] `taint_growth_3.json`
- [x] `taint_growth_4.json`
- [x] `taint_orb_0.json`
- [x] `taint_orb_1.json`
- [x] `taint_orb_2.json`
- [x] `taint_rock.json`
- [x] `taint_soil.json`
- [ ] `thaumatorium.json`
- [x] `thaumatorium.mtl`
- [x] `thaumatorium.obj`
- [x] `thaumatorium_top.json`
- [x] `thaumium_block.json`
- [x] `tube_buffer_core.json`
- [x] `tube_core.json`
- [x] `tube_core_valve.json`
- [x] `tube_filter_core.json`
- [x] `tube_normal.json`
- [x] `tube_restricted.json`
- [x] `tube_side.json`
- [x] `tube_side_restrict.json`
- [x] `vis_battery.json`
- [x] `vis_battery_1.json`
- [x] `vis_battery_2.json`
- [x] `vis_battery_3.json`
- [x] `vis_battery_4.json`
- [x] `vis_generator.json`
- [x] `vis_relay.json`
- [x] `vis_relay.obj`
- [x] `vishroom.json`
- [x] `visnerite_ore.json`
- [x] `void_block.json`
- [x] `void_metal_block.json`
- [x] `void_siphon.json`
- [x] `wand_workbench.json`
- [x] `warpwood_button.json`
- [x] `warpwood_button_inventory.json`
- [x] `warpwood_button_pressed.json`
- [x] `warpwood_fence_gate.json`
- [x] `warpwood_fence_gate_open.json`
- [x] `warpwood_fence_gate_wall.json`
- [x] `warpwood_fence_gate_wall_open.json`
- [x] `warpwood_fence_inventory.json`
- [x] `warpwood_fence_post.json`
- [x] `warpwood_fence_side.json`
- [x] `warpwood_inner_stairs.json`
- [x] `warpwood_leaves.json`
- [x] `warpwood_log.json`
- [x] `warpwood_log_horizontal.json`
- [x] `warpwood_log_knot.json`
- [x] `warpwood_log_knot_horizontal.json`
- [x] `warpwood_outer_stairs.json`
- [x] `warpwood_planks.json`
- [x] `warpwood_pressure_plate.json`
- [x] `warpwood_pressure_plate_down.json`
- [x] `warpwood_sapling.json`
- [x] `warpwood_sign.json`
- [x] `warpwood_slab.json`
- [x] `warpwood_slab_top.json`
- [x] `warpwood_stairs.json`
- [x] `warpwood_wood.json`

### `src\main\resources\assets\arcaneresearch\models\item`

- [x] `activator_rail.json`
- [x] `aer_soul_aspect.json`
- [x] `alchemical_brass_advanced_block.json`
- [x] `alchemical_brass_block.json`
- [x] `alembic.json`
- [x] `alienis_soul_aspect.json`
- [x] `alumentum.json`
- [x] `amber.json`
- [x] `amber_block.json`
- [x] `amber_brick.json`
- [x] `amber_brick_button.json`
- [x] `amber_brick_fence.json`
- [x] `amber_brick_pressure_plate.json`
- [x] `amber_brick_slab.json`
- [x] `amber_brick_stairs.json`
- [x] `amber_button.json`
- [x] `amber_fence.json`
- [x] `amber_ore.json`
- [x] `amber_pressure_plate.json`
- [x] `amber_slab.json`
- [x] `amber_stairs.json`
- [x] `amulet_vis_crafted.json`
- [x] `amulet_vis_found.json`
- [x] `ancient_pedestal_doorway.json`
- [x] `ancient_pillar.json`
- [x] `ancient_rock.json`
- [x] `ancient_stairs.json`
- [x] `ancient_stone.json`
- [x] `ancient_stone_glyphed.json`
- [x] `ancient_stone_slab.json`
- [x] `ancient_stone_stairs.json`
- [x] `ancient_stone_tile.json`
- [x] `aqua_soul_aspect.json`
- [x] `arcane_brick_stairs.json`
- [x] `arcane_ear.json`
- [x] `arcane_ear_toggle.json`
- [x] `arcane_pillar.json`
- [x] `arcane_stairs.json`
- [x] `arcane_stone.json`
- [x] `arcane_stone_brick.json`
- [x] `arcane_stone_brick_slab.json`
- [x] `arcane_stone_brick_stairs.json`
- [x] `arcane_stone_button.json`
- [x] `arcane_stone_fence.json`
- [x] `arcane_stone_pressure_plate.json`
- [x] `arcane_stone_slab.json`
- [x] `arcane_stone_stairs.json`
- [x] `arcane_workbench.json`
- [x] `arcane_workbench_charger.json`
- [x] `aura_node.json`
- [x] `aura_totem.json`
- [x] `awakened_ichorium_axe.json`
- [x] `awakened_ichorium_axe_0.json`
- [x] `awakened_ichorium_axe_1.json`
- [x] `awakened_ichorium_axe_2.json`
- [x] `awakened_ichorium_pickaxe.json`
- [x] `awakened_ichorium_pickaxe_0.json`
- [x] `awakened_ichorium_pickaxe_1.json`
- [x] `awakened_ichorium_pickaxe_2.json`
- [x] `awakened_ichorium_shovel.json`
- [x] `awakened_ichorium_shovel_0.json`
- [x] `awakened_ichorium_shovel_1.json`
- [x] `awakened_ichorium_shovel_2.json`
- [x] `awakened_ichorium_sword.json`
- [x] `awakened_ichorium_sword_0.json`
- [x] `awakened_ichorium_sword_1.json`
- [x] `awakened_ichorium_sword_2.json`
- [x] `banner.json`
- [x] `banner_black.json`
- [x] `banner_blue.json`
- [x] `banner_brown.json`
- [x] `banner_crimson_cult.json`
- [x] `banner_cyan.json`
- [x] `banner_gray.json`
- [x] `banner_green.json`
- [x] `banner_light_blue.json`
- [x] `banner_light_gray.json`
- [x] `banner_lime.json`
- [x] `banner_magenta.json`
- [x] `banner_orange.json`
- [x] `banner_pink.json`
- [x] `banner_purple.json`
- [x] `banner_red.json`
- [x] `banner_white.json`
- [x] `banner_yellow.json`
- [x] `bath_salts.json`
- [x] `bauble_amulet_fancy.json`
- [x] `bauble_amulet_mundane.json`
- [x] `bauble_girdle_fancy.json`
- [x] `bauble_girdle_mundane.json`
- [x] `bauble_ring_apprentice.json`
- [x] `bauble_ring_fancy.json`
- [x] `bauble_ring_mundane.json`
- [x] `bellows.json`
- [x] `bestia_soul_aspect.json`
- [x] `blank_seal.json`
- [x] `block_talisman.json`
- [x] `blood_sword.json`
- [x] `bone_bow.json`
- [x] `bone_bow_pulling_0.json`
- [x] `bone_bow_pulling_1.json`
- [x] `bone_bow_pulling_2.json`
- [x] `boots_of_the_horizontal_shield.json`
- [x] `bottle_taint.json`
- [x] `brain.json`
- [x] `brain_box.json`
- [x] `brain_clockwork.json`
- [x] `brain_curious.json`
- [x] `brainy_zombie_spawn_egg.json`
- [x] `brass_block.json`
- [x] `brass_ingot.json`
- [x] `brass_nugget.json`
- [x] `bucket_death.json`
- [x] `bucket_flux_goo.json`
- [x] `bucket_flux_goo_filled.json`
- [x] `bucket_liquid_aspect.json`
- [x] `bucket_pure.json`
- [x] `candle_black.json`
- [x] `candle_blue.json`
- [x] `candle_brown.json`
- [x] `candle_cyan.json`
- [x] `candle_gray.json`
- [x] `candle_green.json`
- [x] `candle_light_blue.json`
- [x] `candle_light_gray.json`
- [x] `candle_lime.json`
- [x] `candle_magenta.json`
- [x] `candle_orange.json`
- [x] `candle_pink.json`
- [x] `candle_purple.json`
- [x] `candle_red.json`
- [x] `candle_white.json`
- [x] `candle_yellow.json`
- [x] `caster_advanced.json`
- [x] `caster_advanced_focus_model.json`
- [x] `caster_advanced_model.json`
- [x] `caster_basic.json`
- [x] `caster_basic_focus_model.json`
- [x] `caster_basic_model.json`
- [x] `caster_gauntlet.json`
- [x] `caster_gauntlet_focus.json`
- [x] `causality_collapser.json`
- [x] `celestial_notes_moon_1.json`
- [x] `celestial_notes_moon_2.json`
- [x] `celestial_notes_moon_3.json`
- [x] `celestial_notes_moon_4.json`
- [x] `celestial_notes_moon_5.json`
- [x] `celestial_notes_moon_6.json`
- [x] `celestial_notes_moon_7.json`
- [x] `celestial_notes_moon_8.json`
- [x] `celestial_notes_stars_1.json`
- [x] `celestial_notes_stars_2.json`
- [x] `celestial_notes_stars_3.json`
- [x] `celestial_notes_stars_4.json`
- [x] `celestial_notes_sun.json`
- [x] `centrifuge.json`
- [x] `charm_undying.json`
- [x] `chiseled_dark_quartz_block.json`
- [x] `chunks_beef.json`
- [x] `chunks_chicken.json`
- [x] `chunks_fish.json`
- [x] `chunks_mutton.json`
- [x] `chunks_pork.json`
- [x] `chunks_rabbit.json`
- [x] `cinderpearl.json`
- [x] `cinnabar_ore.json`
- [x] `cleansing_talisman.json`
- [x] `cloth_boots.json`
- [x] `cloth_chest.json`
- [x] `cloth_legs.json`
- [x] `cloud_ring.json`
- [x] `cluster_cinnabar.json`
- [x] `cluster_copper.json`
- [x] `cluster_gold.json`
- [x] `cluster_iron.json`
- [x] `cluster_lead.json`
- [x] `cluster_quartz.json`
- [x] `cluster_silver.json`
- [x] `cluster_tin.json`
- [x] `condensed_aer_soul_aspect.json`
- [x] `condensed_alienis_soul_aspect.json`
- [x] `condensed_aqua_soul_aspect.json`
- [x] `condensed_bestia_soul_aspect.json`
- [x] `condensed_exanimis_soul_aspect.json`
- [x] `condensed_gelum_soul_aspect.json`
- [x] `condensed_herba_soul_aspect.json`
- [x] `condensed_humanus_soul_aspect.json`
- [x] `condensed_ignis_soul_aspect.json`
- [x] `condensed_metallum_soul_aspect.json`
- [x] `condensed_motus_soul_aspect.json`
- [x] `condensed_praecantatio_soul_aspect.json`
- [x] `condensed_tenebrae_soul_aspect.json`
- [x] `condensed_terra_soul_aspect.json`
- [x] `condensed_victus_soul_aspect.json`
- [x] `condensed_vitium_soul_aspect.json`
- [x] `condensed_volatus_soul_aspect.json`
- [x] `condenser.json`
- [x] `condenser_lattice.json`
- [x] `condenser_lattice_dirty.json`
- [x] `cowl_of_the_abyssal_depths.json`
- [x] `creative_flux_sponge.json`
- [x] `creative_placer.json`
- [x] `crimson_blade.json`
- [x] `crimson_blood.json`
- [x] `crimson_boots.json`
- [x] `crimson_cult_amulet.json`
- [x] `crimson_cult_blade.json`
- [x] `crimson_plate_chest.json`
- [x] `crimson_plate_helm.json`
- [x] `crimson_plate_legs.json`
- [x] `crimson_plating.json`
- [x] `crimson_praetor_chest.json`
- [x] `crimson_praetor_helm.json`
- [x] `crimson_praetor_legs.json`
- [x] `crimson_rites.json`
- [x] `crimson_robe_chest.json`
- [x] `crimson_robe_helm.json`
- [x] `crimson_robe_legs.json`
- [x] `crimson_stained_cloth.json`
- [x] `crucible.json`
- [x] `crusted_stone.json`
- [x] `crystal_aer.json`
- [x] `crystal_air.json`
- [x] `crystal_aqua.json`
- [x] `crystal_earth.json`
- [x] `crystal_ender.json`
- [x] `crystal_entropy.json`
- [x] `crystal_essence.json`
- [x] `crystal_fire.json`
- [x] `crystal_flux.json`
- [x] `crystal_ignis.json`
- [x] `crystal_nether.json`
- [x] `crystal_order.json`
- [x] `crystal_ordo.json`
- [x] `crystal_perditio.json`
- [x] `crystal_planter.json`
- [x] `crystal_terra.json`
- [x] `crystal_vitium.json`
- [x] `crystal_water.json`
- [x] `cultist_cleric_spawn_egg.json`
- [x] `cultist_knight_spawn_egg.json`
- [x] `cultist_leader_spawn_egg.json`
- [x] `cultist_spawn_egg.json`
- [x] `curio_ancient.json`
- [x] `curio_arcane.json`
- [x] `curio_eldritch.json`
- [x] `curio_knowledge.json`
- [x] `curio_preserved.json`
- [x] `curio_rites.json`
- [x] `curio_twisted.json`
- [x] `curiosity_band.json`
- [x] `dark_quartz.json`
- [x] `dark_quartz_block.json`
- [x] `dark_quartz_button.json`
- [x] `dark_quartz_fence.json`
- [x] `dark_quartz_pillar.json`
- [x] `dark_quartz_pressure_plate.json`
- [x] `dark_quartz_slab.json`
- [x] `dark_quartz_stairs.json`
- [x] `deconstruction_table.json`
- [x] `deepslate_amber_ore.json`
- [x] `deepslate_cinnabar_ore.json`
- [x] `deepslate_quartz_ore.json`
- [x] `dioptra.json`
- [x] `discovered_table.json`
- [x] `discovery.json`
- [x] `eldritch_altar.json`
- [x] `eldritch_cap.json`
- [x] `eldritch_crab.json`
- [x] `eldritch_crab_spawn_egg.json`
- [x] `eldritch_eye.json`
- [x] `eldritch_golem_spawn_egg.json`
- [x] `eldritch_guardian_spawn_egg.json`
- [x] `eldritch_obelisk.json`
- [x] `eldritch_obelisk_placer.json`
- [x] `eldritch_pillar.json`
- [x] `eldritch_portal.json`
- [x] `eldritch_stairs.json`
- [x] `eldritch_stone.json`
- [x] `eldritch_stone_slab.json`
- [x] `eldritch_stone_tile.json`
- [x] `eldritch_trap.json`
- [x] `eldritch_warden_spawn_egg.json`
- [x] `elemental_axe.json`
- [x] `elemental_hoe.json`
- [x] `elemental_pick.json`
- [x] `elemental_shovel.json`
- [x] `elemental_sword.json`
- [x] `enchanted_fabric.json`
- [x] `enchanted_placeholder.json`
- [x] `ender_shard.json`
- [x] `essentia_funnel.json`
- [x] `essentia_input.json`
- [x] `essentia_output.json`
- [x] `essentia_reservoir.json`
- [x] `everfull_urn.json`
- [x] `exanimis_soul_aspect.json`
- [x] `fabric.json`
- [x] `filter.json`
- [x] `fire_bat_spawn_egg.json`
- [x] `flesh_block.json`
- [x] `flux_scrubber.json`
- [x] `focal_manipulator.json`
- [x] `focus_1.json`
- [x] `focus_2.json`
- [x] `focus_3.json`
- [x] `focus_advanced.json`
- [x] `focus_blank.json`
- [x] `focus_lumos.json`
- [x] `focus_mage_mace.json`
- [x] `focus_pouch.json`
- [x] `focus_taint_swarm.json`
- [x] `focus_vis_shard.json`
- [x] `fortified_glass.json`
- [ ] `fortified_glass_pane.json`
- [x] `fortress_chest.json`
- [x] `fortress_helm.json`
- [x] `fortress_legs.json`
- [x] `fragment_of_creation.json`
- [x] `gelum_soul_aspect.json`
- [x] `giant_brainy_zombie_spawn_egg.json`
- [x] `glowing_crusted_stone.json`
- [x] `goggles.json`
- [x] `golem.json`
- [x] `golem_bell.json`
- [ ] `golem_builder.json`
- [x] `golem_module_aggression.json`
- [x] `golem_module_vision.json`
- [x] `golem_placer.json`
- [x] `grapple_gun.json`
- [x] `grapple_gun_1.json`
- [x] `grapple_gun_2.json`
- [x] `grapple_gun_spool.json`
- [x] `grapple_gun_tip.json`
- [x] `grass_ambient.json`
- [x] `greatwood_button.json`
- [x] `greatwood_fence.json`
- [x] `greatwood_fence_gate.json`
- [x] `greatwood_leaves.json`
- [x] `greatwood_log.json`
- [x] `greatwood_log_knot.json`
- [x] `greatwood_planks.json`
- [x] `greatwood_pressure_plate.json`
- [x] `greatwood_sapling.json`
- [x] `greatwood_sign.json`
- [x] `greatwood_slab.json`
- [x] `greatwood_stairs.json`
- [x] `greatwood_wood.json`
- [x] `hand_mirror.json`
- [x] `herba_soul_aspect.json`
- [x] `hollow_dagger.json`
- [x] `humanus_soul_aspect.json`
- [x] `hungry_chest.json`
- [x] `ichor.json`
- [x] `ichor_cloth.json`
- [x] `ichorcloth_boots.json`
- [x] `ichorcloth_cowl.json`
- [x] `ichorcloth_leggings.json`
- [x] `ichorcloth_robe.json`
- [x] `ichorium_axe.json`
- [x] `ichorium_ingot.json`
- [x] `ichorium_nugget.json`
- [x] `ichorium_pickaxe.json`
- [x] `ichorium_shovel.json`
- [x] `ichorium_sword.json`
- [x] `ignis_soul_aspect.json`
- [x] `infernal_furnace.json`
- [x] `infused_aer_soul_aspect.json`
- [x] `infused_alienis_soul_aspect.json`
- [x] `infused_aqua_soul_aspect.json`
- [x] `infused_bestia_soul_aspect.json`
- [x] `infused_exanimis_soul_aspect.json`
- [x] `infused_farmland.json`
- [x] `infused_gelum_soul_aspect.json`
- [x] `infused_grain.json`
- [x] `infused_herba_soul_aspect.json`
- [x] `infused_humanus_soul_aspect.json`
- [x] `infused_ignis_soul_aspect.json`
- [x] `infused_metallum_soul_aspect.json`
- [x] `infused_motus_soul_aspect.json`
- [x] `infused_praecantatio_soul_aspect.json`
- [x] `infused_seeds.json`
- [x] `infused_tenebrae_soul_aspect.json`
- [x] `infused_terra_soul_aspect.json`
- [x] `infused_victus_soul_aspect.json`
- [x] `infused_vitium_soul_aspect.json`
- [x] `infused_volatus_soul_aspect.json`
- [x] `infusion_matrix.json`
- [x] `inhabited_zombie_spawn_egg.json`
- [x] `inlay.json`
- [x] `jar_brace.json`
- [x] `jar_brain.json`
- [x] `jar_brass.json`
- [x] `jar_gold.json`
- [x] `jar_node.json`
- [x] `jar_normal.json`
- [x] `jar_thaumium.json`
- [x] `jar_void.json`
- [x] `knowledge_fragment.json`
- [x] `label_blank.json`
- [x] `label_filled.json`
- [x] `lamp_arcane.json`
- [x] `lamp_fertility.json`
- [x] `lamp_growth.json`
- [x] `leggings_of_the_burning_mantle.json`
- [x] `levitator.json`
- [x] `loot_bag_common.json`
- [x] `loot_bag_rare.json`
- [x] `loot_bag_uncommon.json`
- [x] `loot_crate_common.json`
- [x] `loot_crate_rare.json`
- [x] `loot_crate_uncommon.json`
- [x] `loot_urn_common.json`
- [x] `loot_urn_rare.json`
- [x] `loot_urn_uncommon.json`
- [x] `lumos_ring.json`
- [x] `magic_funguar.json`
- [x] `matrix_cost.json`
- [x] `matrix_speed.json`
- [x] `mechanism_complex.json`
- [x] `mechanism_simple.json`
- [x] `metallum_soul_aspect.json`
- [x] `mind_biothaumic.json`
- [x] `mind_clockwork.json`
- [x] `mind_spider_spawn_egg.json`
- [x] `mirror.json`
- [x] `mirror_essentia.json`
- [x] `mirror_essentia_on.json`
- [x] `mirror_item.json`
- [x] `mirror_on.json`
- [x] `mirrored_glass.json`
- [x] `morphic_resonator.json`
- [x] `motus_soul_aspect.json`
- [x] `necromancy_tablet.json`
- [x] `nether_shard.json`
- [x] `nightshade_berries.json`
- [x] `nightshade_bush.json`
- [x] `nitor_black.json`
- [x] `nitor_blue.json`
- [x] `nitor_brown.json`
- [x] `nitor_cyan.json`
- [x] `nitor_gray.json`
- [x] `nitor_green.json`
- [x] `nitor_light_blue.json`
- [x] `nitor_light_gray.json`
- [x] `nitor_lime.json`
- [x] `nitor_magenta.json`
- [x] `nitor_orange.json`
- [x] `nitor_pink.json`
- [x] `nitor_purple.json`
- [x] `nitor_red.json`
- [x] `nitor_white.json`
- [x] `nitor_yellow.json`
- [ ] `node_converter.json`
- [ ] `node_stabilizer.json`
- [ ] `node_stabilizer_advanced.json`
- [ ] `node_transducer.json`
- [x] `nugget_copper.json`
- [x] `nugget_lead.json`
- [x] `nugget_rareearth.json`
- [x] `nugget_silver.json`
- [x] `nugget_tin.json`
- [x] `obsidian_tile.json`
- [x] `obsidian_totem.json`
- [x] `pattern_crafter.json`
- [x] `paving_stone.json`
- [x] `paving_stone_barrier.json`
- [x] `paving_stone_travel.json`
- [x] `pech_spawn_egg.json`
- [x] `pech_wand.json`
- [x] `pedestal_ancient.json`
- [x] `pedestal_arcane.json`
- [x] `pedestal_eldritch.json`
- [x] `phial_empty.json`
- [x] `phial_filled.json`
- [x] `placeholder_anvil.json`
- [x] `placeholder_bars.json`
- [x] `placeholder_brick.json`
- [x] `placeholder_cauldron.json`
- [x] `placeholder_obsidian.json`
- [x] `placeholder_table.json`
- [x] `plate_brass.json`
- [x] `plate_iron.json`
- [x] `plate_thaumium.json`
- [x] `plate_void.json`
- [x] `porous_stone.json`
- [x] `portal_scroll.json`
- [x] `potion_sprayer.json`
- [x] `praecantatio_soul_aspect.json`
- [x] `primal_arrow_air.json`
- [x] `primal_arrow_earth.json`
- [x] `primal_arrow_entropy.json`
- [x] `primal_arrow_fire.json`
- [x] `primal_arrow_order.json`
- [x] `primal_arrow_water.json`
- [x] `primal_charm.json`

### `src\main\resources\assets\arcaneresearch\models\item\primal_charm`

- [x] `frame_0.json`
- [x] `frame_1.json`
- [x] `frame_10.json`
- [x] `frame_11.json`
- [x] `frame_12.json`
- [x] `frame_13.json`
- [x] `frame_14.json`
- [x] `frame_15.json`
- [x] `frame_16.json`
- [x] `frame_17.json`
- [x] `frame_18.json`
- [x] `frame_19.json`
- [x] `frame_2.json`
- [x] `frame_20.json`
- [x] `frame_21.json`
- [x] `frame_22.json`
- [x] `frame_23.json`
- [x] `frame_24.json`
- [x] `frame_25.json`
- [x] `frame_26.json`
- [x] `frame_27.json`
- [x] `frame_28.json`
- [x] `frame_29.json`
- [x] `frame_3.json`
- [x] `frame_4.json`
- [x] `frame_5.json`
- [x] `frame_6.json`
- [x] `frame_7.json`
- [x] `frame_8.json`
- [x] `frame_9.json`

### `src\main\resources\assets\arcaneresearch\models\item`

- [x] `primal_crusher.json`
- [x] `primordial_mote.json`
- [x] `primordial_nodule.json`
- [x] `primordial_pearl.json`
- [x] `primordial_pearl_0.json`
- [x] `primordial_pearl_1.json`
- [x] `primordial_pearl_2.json`
- [x] `quartz_nugget.json`
- [x] `quartz_ore.json`
- [x] `quicksilver.json`
- [x] `quicksilver_nugget.json`
- [x] `recharge_pedestal.json`
- [x] `redstone_relay.json`
- [x] `research_notes.json`
- [x] `research_table.json`
- [x] `resonator.json`
- [x] `rift_jar.json`
- [x] `rift_monitor.json`
- [ ] `rift_mover_input.json`
- [ ] `rift_mover_output.json`
- [x] `robes_of_the_stratosphere.json`
- [x] `runed_tablet.json`
- [x] `runic_amulet.json`
- [x] `runic_amulet_emergency.json`
- [x] `runic_girdle.json`
- [x] `runic_girdle_kinetic.json`
- [x] `runic_ring.json`
- [x] `runic_ring_charged.json`
- [x] `runic_ring_lesser.json`
- [x] `runic_ring_regen.json`
- [x] `salis_mundus.json`
- [x] `sanity_checker.json`
- [x] `sanity_soap.json`
- [x] `scanner.mtl`
- [x] `scanner.obj`
- [x] `scribing_tools.json`
- [x] `seal_blank.json`
- [x] `seal_breaker.json`
- [x] `seal_breaker_advanced.json`
- [x] `seal_butcher.json`
- [x] `seal_empty.json`
- [x] `seal_empty_advanced.json`
- [x] `seal_fill.json`
- [x] `seal_fill_advanced.json`
- [x] `seal_guard.json`
- [x] `seal_guard_advanced.json`
- [x] `seal_harvest.json`
- [x] `seal_lumber.json`
- [x] `seal_pickup.json`
- [x] `seal_pickup_advanced.json`
- [x] `seal_provide.json`
- [x] `seal_provider.json`
- [x] `seal_stock.json`
- [x] `seal_use.json`
- [x] `shadow_cloth.json`
- [x] `shadowfortress_chestplate.json`
- [x] `shadowfortress_helmet.json`
- [x] `shadowfortress_leggings.json`
- [x] `shadowmetal_axe.json`
- [x] `shadowmetal_hoe.json`
- [x] `shadowmetal_ingot.json`
- [x] `shadowmetal_nugget.json`
- [x] `shadowmetal_pickaxe.json`
- [x] `shadowmetal_shovel.json`
- [x] `shadowmetal_sword.json`
- [x] `shard_of_creation.json`
- [x] `shimmerleaf.json`
- [x] `silverwood_button.json`
- [x] `silverwood_fence.json`
- [x] `silverwood_fence_gate.json`
- [x] `silverwood_leaves.json`
- [x] `silverwood_log.json`
- [x] `silverwood_log_knot.json`
- [x] `silverwood_planks.json`
- [x] `silverwood_pressure_plate.json`
- [x] `silverwood_sapling.json`
- [x] `silverwood_sign.json`
- [x] `silverwood_slab.json`
- [x] `silverwood_stairs.json`
- [x] `silverwood_wood.json`
- [x] `smelter.json`
- [x] `smelter_aux.json`
- [x] `smelter_thaumium.json`
- [x] `smelter_vent.json`
- [x] `smelter_void.json`
- [x] `soul.json`
- [x] `spa.json`
- [x] `spell_bat_spawn_egg.json`
- [x] `stabilizer.json`
- [x] `staff.json`
- [x] `starfield_glass_fracture.json`
- [x] `starfield_glass_mirror.json`
- [x] `starfield_glass_rift.json`
- [x] `table_stone.json`
- [x] `table_wood.json`
- [x] `taint_crawler_spawn_egg.json`
- [x] `taint_crust.json`
- [x] `taint_feature.json`
- [x] `taint_fibre.json`
- [x] `taint_geyser.json`
- [x] `taint_log.json`
- [x] `taint_rock.json`
- [x] `taint_slime.json`
- [x] `taint_soil.json`
- [x] `taint_swarm_spawn_egg.json`
- [x] `taint_tendril.json`
- [x] `taintacle_giant_spawn_egg.json`
- [x] `tainted_unbalanced_shard.json`
- [x] `tallow.json`
- [x] `tenebrae_soul_aspect.json`
- [x] `terra_soul_aspect.json`
- [x] `thaumatorium.json`
- [x] `thaumatorium_top.json`
- [x] `thaumic_alloy_plating.json`
- [x] `thaumic_slime_spawn_egg.json`
- [x] `thaumium_axe.json`
- [x] `thaumium_block.json`
- [x] `thaumium_boots.json`
- [x] `thaumium_chest.json`
- [x] `thaumium_helm.json`
- [x] `thaumium_hoe.json`
- [x] `thaumium_ingot.json`
- [x] `thaumium_legs.json`
- [x] `thaumium_nugget.json`
- [x] `thaumium_pick.json`
- [ ] `thaumium_shield.json`
- [ ] `thaumium_shield_blocking.json`
- [x] `thaumium_shovel.json`
- [x] `thaumium_sword.json`
- [ ] `thaumometer.json`
- [x] `thaumonomicon.json`
- [x] `thaumonomicon_cheat.json`
- [x] `thaumonomicon_creative.json`
- [x] `thaumonomicon_linking.json`
- [x] `thaumonomicon_sharing.json`
- [x] `thaumonomicon_written.json`
- [x] `thaumonomicon_written_filled.json`
- [x] `traveller_boots.json`
- [x] `triple_meat_treat.json`
- [x] `tube.json`
- [x] `tube_buffer.json`
- [x] `tube_filter.json`
- [x] `tube_normal.json`
- [x] `tube_oneway.json`
- [x] `tube_restrict.json`
- [x] `tube_restricted.json`
- [x] `tube_valve.json`
- [x] `turret_placer_advanced.json`
- [x] `turret_placer_basic.json`
- [x] `turret_placer_bore.json`
- [x] `turret_placer_focus.json`
- [x] `verdant_charm.json`
- [x] `verdant_charm_0.json`
- [x] `verdant_charm_1.json`
- [x] `verdant_charm_2.json`
- [x] `verdant_charm_life.json`
- [x] `verdant_charm_sustain.json`
- [x] `victus_soul_aspect.json`
- [x] `vis_battery.json`
- [x] `vis_generator.json`
- [ ] `vis_relay.json`
- [x] `vis_resonator.json`
- [x] `vishroom.json`
- [x] `visnerite_ingot.json`
- [x] `visnerite_ore.json`
- [x] `visnerite_scrap.json`
- [x] `vitium_soul_aspect.json`
- [x] `void_axe.json`
- [x] `void_blood.json`
- [x] `void_boots.json`
- [x] `void_chest.json`
- [x] `void_helm.json`
- [x] `void_hoe.json`
- [x] `void_legs.json`
- [x] `void_metal_block.json`
- [x] `void_metal_ingot.json`
- [x] `void_metal_nugget.json`
- [x] `void_pick.json`
- [x] `void_robe_chest.json`
- [x] `void_robe_helm.json`
- [x] `void_robe_legs.json`
- [x] `void_seed.json`
- [ ] `void_shield.json`
- [ ] `void_shield_blocking.json`
- [x] `void_shovel.json`
- [x] `void_siphon.json`
- [x] `void_sword.json`
- [x] `voidfortress_chestplate.json`
- [x] `voidfortress_helmet.json`
- [x] `voidfortress_leggings.json`
- [x] `voidseer_charm.json`
- [x] `volatus_soul_aspect.json`
- [x] `wand.json`

### `src\main\resources\assets\arcaneresearch\models\item\wand\cap`

- [x] `cap_brass.json`
- [x] `cap_cloth.json`
- [x] `cap_copper.json`
- [x] `cap_crimsoncloth.json`
- [x] `cap_gold.json`
- [x] `cap_ichor.json`
- [x] `cap_iron.json`
- [x] `cap_shadowcloth.json`
- [x] `cap_shadowmetal.json`
- [x] `cap_silver.json`
- [x] `cap_thaumium.json`
- [x] `cap_void.json`

### `src\main\resources\assets\arcaneresearch\models\item\wand\parts`

- [x] `part_cap_brass_mat.json`
- [x] `part_cap_copper_mat.json`
- [x] `part_cap_gold_mat.json`
- [x] `part_cap_iron_mat.json`
- [x] `part_cap_silver_mat.json`
- [x] `part_cap_thaumium_mat.json`
- [x] `part_cap_void_mat.json`
- [x] `part_rod_blaze_mat.json`
- [x] `part_rod_bone_mat.json`
- [x] `part_rod_greatwood_mat.json`
- [x] `part_rod_ice_mat.json`
- [x] `part_rod_obsidian_mat.json`
- [x] `part_rod_primal_mat.json`
- [x] `part_rod_quartz_mat.json`
- [x] `part_rod_reed_mat.json`
- [x] `part_rod_silverwood_mat.json`
- [x] `part_rod_wood_mat.json`

### `src\main\resources\assets\arcaneresearch\models\item\wand`

- [x] `parts_stitch.json`

### `src\main\resources\assets\arcaneresearch\models\item`

- [x] `wand_cap.json`
- [x] `wand_focus_builder.json`
- [x] `wand_focus_deflect.json`
- [x] `wand_focus_dislocation.json`
- [x] `wand_focus_ender_chest.json`
- [x] `wand_focus_excavation.json`
- [x] `wand_focus_fire.json`
- [x] `wand_focus_flight.json`
- [x] `wand_focus_frost.json`
- [x] `wand_focus_grapple.json`
- [x] `wand_focus_heal.json`
- [x] `wand_focus_hellbat.json`
- [x] `wand_focus_hole.json`
- [x] `wand_focus_pech.json`
- [x] `wand_focus_primal.json`
- [x] `wand_focus_shadowbeam.json`
- [x] `wand_focus_shard.json`
- [x] `wand_focus_shock.json`
- [x] `wand_focus_smelt.json`
- [x] `wand_focus_telekinesis.json`
- [x] `wand_focus_trade.json`
- [x] `wand_focus_warding.json`
- [x] `wand_focus_xp_drain.json`
- [x] `wand_pech_blast.json`
- [x] `wand_rod.json`

### `src\main\resources\assets\arcaneresearch\models\item\wand_rod`

- [x] `blaze.json`
- [x] `blaze_staff.json`
- [x] `bone.json`
- [x] `bone_staff.json`
- [x] `greatwood.json`
- [x] `greatwood_staff.json`
- [x] `ice.json`
- [x] `ice_staff.json`
- [x] `ichorcloth.json`
- [x] `obsidian.json`
- [x] `obsidian_staff.json`
- [x] `primal_staff.json`
- [x] `quartz.json`
- [x] `quartz_staff.json`
- [x] `reed.json`
- [x] `reed_staff.json`
- [x] `silverwood.json`
- [x] `silverwood_staff.json`
- [x] `warpwood.json`
- [x] `warpwood_staff.json`

### `src\main\resources\assets\arcaneresearch\models\item`

- [x] `warp_fertilizer.json`
- [x] `warped_unbalanced_shard.json`
- [x] `warpwood_button.json`
- [x] `warpwood_fence.json`
- [x] `warpwood_fence_gate.json`
- [x] `warpwood_leaves.json`
- [x] `warpwood_log.json`
- [x] `warpwood_log_knot.json`
- [x] `warpwood_planks.json`
- [x] `warpwood_pressure_plate.json`
- [x] `warpwood_sapling.json`
- [x] `warpwood_sign.json`
- [x] `warpwood_slab.json`
- [x] `warpwood_stairs.json`
- [x] `warpwood_wood.json`
- [x] `wisp_essence.json`
- [x] `wisp_spawn_egg.json`
- [x] `xp_talisman.json`
- [x] `zombie_brain.json`

### `src\main\resources\assets\arcaneresearch\models\obj`

- [x] `crossbow_advanced.obj`
- [x] `crystal.mtl`
- [x] `crystal.obj`
- [x] `goggles_head.mtl`
- [x] `golem_armor.obj`
- [x] `golem_arms_basic.obj`
- [x] `golem_arms_breakers.obj`
- [x] `golem_arms_claws.obj`
- [x] `golem_arms_darter.obj`
- [x] `golem_arms_fine.obj`
- [x] `golem_base.obj`
- [x] `golem_hauler.obj`
- [x] `golem_head_basic.obj`
- [x] `golem_head_scout.obj`
- [x] `golem_head_scout_smart.obj`
- [x] `golem_head_smart.obj`
- [x] `golem_head_smart_armor.obj`
- [x] `golem_legs_climber.obj`
- [x] `golem_legs_floater.obj`
- [x] `golem_legs_walker.obj`
- [x] `golem_legs_wheel.obj`
- [x] `googles_head.obj`
- [x] `hemis.obj`
- [x] `obelisk_cap.obj`
- [x] `orb.obj`
- [x] `staff.mtl`
- [x] `staff.obj`
- [x] `turret.obj`
- [x] `wand.mtl`
- [x] `wand.obj`
- [x] `wand2.obj`

### `src\main\resources\assets\arcaneresearch\research`

- [x] `alchemy.json`
- [x] `artifice.json`
- [x] `auromancy.json`
- [x] `basics.json`
- [x] `eldritch.json`
- [x] `golemancy.json`
- [x] `infusion.json`
- [x] `legacy.json`
- [x] `research_schema.json`
- [x] `scans.json`

### `src\main\resources\assets\arcaneresearch\shader`

- [x] `ender.frag`
- [x] `ender.vert`
- [x] `sketch.frag`
- [x] `sketch.vert`
- [x] `test.frag`

### `src\main\resources\assets\arcaneresearch\shaders\core`

- [x] `player_glitch.fsh`
- [x] `player_glitch.json`
- [x] `player_glitch.vsh`
- [x] `portal_wave.fsh`
- [x] `portal_wave.json`
- [x] `portal_wave.vsh`
- [x] `scan_ripple.fsh`
- [x] `scan_ripple.json`
- [x] `scan_ripple.vsh`
- [x] `starfield.fsh`
- [x] `starfield.json`
- [x] `starfield.vsh`

### `src\main\resources\assets\arcaneresearch\shaders\post`

- [x] `blurtc.json`
- [x] `desaturatetc.json`
- [x] `hunger.json`
- [x] `sunscorned.json`
- [x] `teleport_warp.json`

### `src\main\resources\assets\arcaneresearch\shaders\program`

- [x] `teleport_warp.fsh`
- [x] `teleport_warp.json`

### `src\main\resources\assets\arcaneresearch`

- [x] `sounds.json`

### `src\main\resources\assets\arcaneresearch\sounds`

- [x] `brain1.ogg`
- [x] `brain2.ogg`
- [x] `brain3.ogg`
- [x] `brain4.ogg`
- [x] `bubble1.ogg`
- [x] `bubble2.ogg`
- [x] `bubble3.ogg`
- [x] `bubble4.ogg`
- [x] `chant1.ogg`
- [x] `chant2.ogg`
- [x] `chant3.ogg`
- [x] `clack1.ogg`
- [x] `clack2.ogg`
- [x] `clack3.ogg`
- [x] `coins.ogg`
- [x] `crabclaw.ogg`
- [x] `crabdeath.ogg`
- [x] `crabtalk1.ogg`
- [x] `crabtalk2.ogg`
- [x] `crabtalk3.ogg`
- [x] `craftfail.ogg`
- [x] `craftstart.ogg`
- [x] `creak1.ogg`
- [x] `creak2.ogg`
- [x] `crystal.ogg`
- [x] `dust.ogg`
- [x] `egattack.ogg`
- [x] `egdeath.ogg`
- [x] `egidle1.ogg`
- [x] `egidle2.ogg`
- [x] `egscreech.ogg`
- [x] `erase.ogg`
- [x] `evilportal.ogg`
- [x] `fly1.ogg`
- [x] `fly2.ogg`
- [x] `gore1.ogg`
- [x] `gore2.ogg`
- [x] `grind.ogg`
- [x] `heartbeat.ogg`
- [x] `hhoff.ogg`
- [x] `hhon.ogg`
- [x] `ice1.ogg`
- [x] `ice2.ogg`
- [x] `ice3.ogg`
- [x] `infuser.ogg`
- [x] `infuserstart.ogg`
- [x] `jacobs.ogg`
- [x] `jar1.ogg`
- [x] `jar2.ogg`
- [x] `jar3.ogg`
- [x] `jar4.ogg`
- [x] `key.ogg`
- [x] `learn.ogg`
- [x] `monolith.ogg`
- [x] `page1.ogg`
- [x] `page2.ogg`
- [x] `pageturn.ogg`
- [x] `pech_charge1.ogg`
- [x] `pech_charge2.ogg`
- [x] `pech_death.ogg`
- [x] `pech_dice.ogg`
- [x] `pech_hit1.ogg`
- [x] `pech_hit2.ogg`
- [x] `pech_idle1.ogg`
- [x] `pech_idle2.ogg`
- [x] `pech_idle3.ogg`
- [x] `pech_trade.ogg`
- [x] `poof1.ogg`
- [x] `poof2.ogg`
- [x] `pump1.ogg`
- [x] `pump2.ogg`
- [x] `pump3.ogg`
- [x] `rift_mover_input_loop.ogg`
- [x] `rift_mover_output_loop.ogg`
- [x] `roots1.ogg`
- [x] `roots2.ogg`
- [x] `roots3.ogg`
- [x] `rumble.ogg`
- [x] `runicshieldcharge.ogg`
- [x] `runicshieldeffect.ogg`
- [x] `scan.ogg`
- [x] `shock1.ogg`
- [x] `shock2.ogg`
- [x] `spill.ogg`
- [x] `squeek1.ogg`
- [x] `squeek2.ogg`
- [x] `swarm1.ogg`
- [x] `swarm2.ogg`
- [x] `swarm3.ogg`
- [x] `swarmattack.ogg`
- [x] `tentacle1.ogg`
- [x] `tentacle2.ogg`
- [x] `tentacle3.ogg`
- [x] `ticks.ogg`
- [x] `tool1.ogg`
- [x] `tool2.ogg`
- [x] `upgrade.ogg`
- [x] `urnbreak.ogg`
- [x] `wand1.ogg`
- [x] `wand2.ogg`
- [x] `wand3.ogg`
- [x] `wandfail.ogg`
- [x] `whispers.ogg`
- [x] `wind1.ogg`
- [x] `wind2.ogg`
- [x] `wispdead.ogg`
- [x] `wisplive1.ogg`
- [x] `wisplive2.ogg`
- [x] `wisplive3.ogg`
- [x] `write1.ogg`
- [x] `write2.ogg`
- [x] `zap1.ogg`
- [x] `zap2.ogg`

### `src\main\resources\assets\arcaneresearch\textures\aspects`

- [x] `_back.png`
- [x] `_unknown.png`
- [x] `aer.png`
- [x] `alienis.png`
- [x] `alkimia.png`
- [x] `aqua.png`
- [x] `auram.png`
- [x] `aversio.png`
- [x] `bestia.png`
- [x] `cognitio.png`
- [x] `desiderium.png`
- [x] `exanimis.png`
- [x] `fabrico.png`
- [x] `gelum.png`
- [x] `herba.png`
- [x] `humanus.png`
- [x] `ignis.png`
- [x] `instrumentum.png`
- [x] `lux.png`
- [x] `machina.png`
- [x] `metallum.png`
- [x] `mortuus.png`
- [x] `motus.png`
- [x] `ordo.png`
- [x] `perditio.png`
- [x] `permutatio.png`
- [x] `potentia.png`
- [x] `praecantatio.png`
- [x] `praemunio.png`
- [x] `sensus.png`
- [x] `spiritus.png`
- [x] `tenebrae.png`
- [x] `terra.png`
- [x] `vacuos.png`
- [x] `victus.png`
- [x] `vinculum.png`
- [x] `vitium.png`
- [x] `vitreus.png`
- [x] `volatus.png`

### `src\main\resources\assets\arcaneresearch\textures\block`

- [x] `activator_rail.png`
- [x] `activator_rail_on.png`
- [x] `alembic_normal.png`
- [x] `amber_brick.png`
- [x] `amber_side.png`
- [x] `amber_top.png`
- [x] `ancient_debris_side.png`
- [x] `ancient_debris_top.png`
- [x] `ancient_glyph.png`
- [x] `ancient_glyph.png.mcmeta`
- [x] `ancient_glyph_ctm.png`
- [x] `ancient_rock_stone_1.png`
- [x] `ancient_rock_stone_2.png`
- [x] `ancient_rock_stone_3.png`
- [x] `ancient_stone_0.png`
- [x] `ancient_stone_1.png`
- [x] `ancient_stone_2.png`
- [x] `ancient_stone_3.png`
- [x] `ancient_stone_4.png`
- [x] `ancient_stone_5.png`
- [x] `ancient_tile.png`
- [x] `ancient_tile.png.mcmeta`
- [x] `ancient_tile_ctm.png`
- [x] `animatedglow.png`
- [x] `animatedglow.png.mcmeta`
- [x] `arcane_brick_stone.png`
- [x] `arcane_ear_off.png`
- [x] `arcane_ear_on.png`
- [x] `arcane_ear_toggle_off.png`
- [x] `arcane_ear_toggle_on.png`
- [x] `arcane_stone_1.png`
- [x] `arcane_stone_2.png`
- [x] `arcane_stone_3.png`
- [x] `arcane_workbench_charger.png`
- [x] `arcane_workbench_side.png`
- [x] `arcane_workbench_top.png`
- [x] `aura_totem_pole_inner.png`
- [x] `aura_totem_pole_outer.png`
- [x] `aura_totem_pole_pure.png`
- [x] `aura_totem_pull.png`
- [x] `aura_totem_push.png`
- [x] `aura_totem_top.png`
- [x] `base_gold.png`
- [x] `base_metal.png`
- [x] `base_stone.png`
- [x] `base_wood.png`
- [x] `base_wood_grain.png`
- [x] `bellows.png`
- [x] `brain_box.png`
- [x] `candle.png`
- [x] `candle.png.mcmeta`
- [x] `candlestub.png`
- [x] `centrifuge.png`
- [x] `chesthungry.png`
- [x] `chiseleddarkquartz0.png`
- [x] `chiseleddarkquartz1.png`
- [x] `cinderpearl.png`
- [x] `condenser.png`
- [x] `condenser_lattice.png`
- [x] `condenser_off.png`
- [x] `crabvent.png`
- [x] `crop_generic_0.png`
- [x] `crop_generic_1.png`
- [x] `crop_generic_2.png`
- [x] `crop_generic_3.png`
- [x] `crucible_bottom.png`
- [x] `crucible_inner.png`
- [x] `crucible_side.png`
- [x] `crucible_top.png`
- [x] `crusted_stone.png`
- [x] `crystal.png`
- [x] `darkquartz0.png`
- [x] `darkquartz1.png`
- [x] `darkquartz2.png`
- [x] `deco_2.png`
- [x] `deco_3.png`
- [x] `deconstruction_table_model.png`
- [x] `deepslate_amber_ore.png`
- [x] `deepslate_cinnabar_ore.png`
- [x] `deepslate_quartz_ore.png`
- [x] `dioptra_side_off.png`
- [x] `dioptra_side_on.png`
- [x] `dioptra_top.png`
- [x] `eldritch_door.png`
- [x] `eldritch_nothing.png`
- [x] `eldritch_stone_1.png`
- [x] `eldritch_stone_2.png`
- [x] `eldritch_stone_3.png`
- [x] `empty.png`
- [x] `es_5.png`
- [x] `es_i_1.png`
- [x] `es_i_1.png.mcmeta`
- [x] `es_i_2.png`
- [x] `essentia_input.png`
- [x] `everfull_urn.png`
- [x] `flesh.png`
- [x] `flux_goo.png`
- [x] `flux_goo.png.mcmeta`
- [x] `fortified_glass.png`
- [x] `fortified_glass_pane_edge.png`
- [x] `funnel0.png`
- [x] `funnel1.png`
- [x] `golembuilder.png`
- [x] `infernal_furnace.png`
- [x] `infused_farmland.png`
- [x] `infuser_ancient.png`
- [x] `infuser_eldritch.png`
- [x] `infuser_normal.png`
- [x] `inlay_connect0.png`
- [x] `inlay_connect1.png`
- [x] `inlay_connect2.png`
- [x] `inlay_connect3.png`
- [x] `inlay_connect_under.png`
- [x] `inlay_connect_under2.png`
- [x] `inlay_rune0.png`
- [x] `inlay_rune1.png`
- [x] `inlay_rune_half.png`
- [x] `inlay_under.png`
- [x] `inlay_under_half.png`
- [x] `jar_bottom.png`
- [x] `jar_brine.png`
- [x] `jar_side.png`
- [x] `jar_side_brass.png`
- [x] `jar_side_gold.png`
- [x] `jar_side_thaumium.png`
- [x] `jar_side_void.png`
- [x] `jar_top.png`
- [x] `jar_top_brass.png`
- [x] `jar_top_gold.png`
- [x] `jar_top_thaumium.png`
- [x] `jar_top_void.png`
- [x] `lamp_fert_off.png`
- [x] `lamp_fert_on.png`
- [x] `lamp_fert_on.png.mcmeta`
- [x] `lamp_grow_off.png`
- [x] `lamp_grow_on.png`
- [x] `lamp_grow_on.png.mcmeta`
- [x] `lamp_off.png`
- [x] `lamp_on.png`
- [x] `lamp_on.png.mcmeta`
- [x] `leaves_greatwood.png`
- [x] `leaves_silverwood.png`
- [x] `levitator_bottom.png`
- [x] `levitator_side_off.png`
- [x] `levitator_side_on.png`
- [x] `levitator_top_off.png`
- [x] `levitator_top_on.png`
- [x] `liquid_aspect_flow.png`
- [x] `liquid_aspect_flow.png.mcmeta`
- [x] `liquid_aspect_still.png`
- [x] `liquid_aspect_still.png.mcmeta`
- [x] `log_greatwood.png`
- [x] `log_greatwood_top.png`
- [x] `log_silverwood.png`
- [x] `log_silverwood_top.png`
- [x] `log_taintwood_0.png`
- [x] `log_taintwood_1.png`
- [x] `log_taintwood_2.png`
- [x] `log_taintwood_top.png`
- [x] `loot_crate_side_0.png`
- [x] `loot_crate_side_1.png`
- [x] `loot_crate_side_2.png`
- [x] `loot_crate_top.png`
- [x] `loot_urn_side_0.png`
- [x] `loot_urn_side_1.png`
- [x] `loot_urn_side_2.png`
- [x] `loot_urn_top.png`
- [x] `matrix_cost.png`
- [x] `matrix_speed.png`
- [x] `metal_alchemical.png`
- [x] `metal_alchemical_advanced.png`
- [x] `metal_brass.png`
- [x] `metal_thaumium.png`
- [x] `metal_void.png`
- [x] `mirrorframe.png`
- [x] `mirrorframe2.png`
- [x] `mirrorpane.png`
- [x] `mirrorpaneopen.png`
- [x] `mirrorpanetrans.png`
- [x] `nightshade_bush.png`
- [x] `nitor.png`
- [x] `nitor_core.png`
- [x] `obelisk_cap.png`
- [x] `obelisk_cap_altar.png`
- [x] `obelisk_side.png`
- [x] `obelisk_side_2.png`
- [x] `obsidiantile.png`
- [x] `obsidiantotem1.png`
- [x] `obsidiantotem2.png`
- [x] `obsidiantotem3.png`
- [x] `obsidiantotem4.png`
- [x] `ore_amber.png`
- [x] `ore_cinnabar.png`
- [x] `ore_quartz.png`
- [x] `parchment.png`
- [x] `pattern_crafter.png`
- [x] `pattern_crafter_modes.png`
- [x] `paving_stone_barrier.png`
- [x] `paving_stone_barrier.png.mcmeta`
- [x] `paving_stone_barrier_ctm.png`
- [x] `paving_stone_travel.png`
- [x] `paving_stone_travel.png.mcmeta`
- [x] `paving_stone_travel_ctm.png`
- [x] `pedestal_ancient_side.png`
- [x] `pedestal_ancient_top.png`
- [x] `pedestal_eldritch_side.png`
- [x] `pedestal_eldritch_top.png`
- [x] `pedestal_side.png`
- [x] `pedestal_top.png`
- [x] `pillar_ancient.png`
- [x] `pillar_eldritch.png`
- [x] `pillar_normal.png`
- [x] `pillardarkquartz0.png`
- [x] `pillardarkquartz1.png`
- [x] `plank_greatwood.png`
- [x] `plank_silverwood.png`
- [x] `plank_silverwood.png.mcmeta`
- [x] `plank_silverwood_ctm.png`
- [x] `porous_stone.png`
- [x] `potion_sprayer_bottom.png`
- [x] `potion_sprayer_side.png`
- [x] `potion_sprayer_top.png`
- [x] `rail_activator.png`
- [x] `rail_activator_powered.png`
- [x] `recharge_pedestal_gem.png`
- [x] `recharge_pedestal_side.png`
- [x] `recharge_pedestal_top.png`
- [x] `redstone_relay_off.png`
- [x] `redstone_relay_on.png`
- [x] `research_table_front.png`
- [x] `research_table_model.png`
- [x] `research_table_side.png`
- [x] `research_table_top.png`
- [x] `restable_model.png`
- [x] `rift_jar_bottom.png`
- [x] `rift_jar_side.png`
- [x] `rift_jar_top.png`
- [x] `rift_monitor.png`
- [x] `rift_mover_connector.png`
- [x] `rift_mover_input.png`
- [x] `rift_mover_output.png`
- [x] `sapling_greatwood.png`
- [x] `sapling_silverwood.png`
- [x] `shimmerleaf.png`
- [x] `smelter_aux.png`
- [x] `smelter_aux_pump.png`
- [x] `smelter_basic_front_off.png`
- [x] `smelter_basic_front_on.png`
- [x] `smelter_basic_side.png`
- [x] `smelter_thaumium_front_off.png`
- [x] `smelter_thaumium_front_on.png`
- [x] `smelter_thaumium_side.png`
- [x] `smelter_top.png`
- [x] `smelter_vent.png`
- [x] `smelter_void_front_off.png`
- [x] `smelter_void_front_on.png`
- [x] `smelter_void_side.png`
- [x] `spa_side.png`
- [x] `spa_top.png`
- [x] `spawner1.png`
- [x] `spawner2.png`
- [x] `stabilizer.png`
- [x] `starfield_glass.png`
- [x] `table_model.png`
- [x] `table_stone_side.png`
- [x] `table_stone_top.png`
- [x] `table_wood_side.png`
- [x] `table_wood_top.png`
- [x] `tablequill.png`
- [x] `taint_crust_0.png`
- [x] `taint_crust_1.png`
- [x] `taint_crust_2.png`
- [x] `taint_fibre.png`
- [x] `taint_fibres.png`
- [x] `taint_geyser_side.png`
- [x] `taint_geyser_top.png`
- [x] `taint_growth_1.png`
- [x] `taint_growth_2.png`
- [x] `taint_growth_3.png`
- [x] `taint_growth_4.png`
- [x] `taint_growth_5.png`
- [x] `taint_log_0.png`
- [x] `taint_log_1.png`
- [x] `taint_log_2.png`
- [x] `taint_log_top.png`
- [x] `taint_rock.png`
- [x] `taint_soil_0.png`
- [x] `taint_soil_1.png`
- [x] `taint_soil_2.png`
- [x] `thaumatorium.png`
- [x] `tube.png`
- [x] `vis_battery_0.png`
- [x] `vis_battery_1.png`
- [x] `vis_battery_2.png`
- [x] `vis_battery_3.png`
- [x] `vis_battery_4.png`
- [x] `vis_generator.png`
- [x] `vishroom.png`
- [x] `void_siphon.png`
- [x] `wand_workbench_side.png`
- [x] `wand_workbench_top.png`
- [x] `warded_glass_1.png`
- [x] `warded_glass_10.png`
- [x] `warded_glass_11.png`
- [x] `warded_glass_12.png`
- [x] `warded_glass_13.png`
- [x] `warded_glass_14.png`
- [x] `warded_glass_15.png`
- [x] `warded_glass_16.png`
- [x] `warded_glass_17.png`
- [x] `warded_glass_18.png`
- [x] `warded_glass_19.png`
- [x] `warded_glass_2.png`
- [x] `warded_glass_20.png`
- [x] `warded_glass_21.png`
- [x] `warded_glass_22.png`
- [x] `warded_glass_23.png`
- [x] `warded_glass_24.png`
- [x] `warded_glass_25.png`
- [x] `warded_glass_26.png`
- [x] `warded_glass_27.png`
- [x] `warded_glass_28.png`
- [x] `warded_glass_29.png`
- [x] `warded_glass_3.png`
- [x] `warded_glass_30.png`
- [x] `warded_glass_31.png`
- [x] `warded_glass_32.png`
- [x] `warded_glass_33.png`
- [x] `warded_glass_34.png`
- [x] `warded_glass_35.png`
- [x] `warded_glass_36.png`
- [x] `warded_glass_37.png`
- [x] `warded_glass_38.png`
- [x] `warded_glass_39.png`
- [x] `warded_glass_4.png`
- [x] `warded_glass_40.png`
- [x] `warded_glass_41.png`
- [x] `warded_glass_42.png`
- [x] `warded_glass_43.png`
- [x] `warded_glass_44.png`
- [x] `warded_glass_45.png`
- [x] `warded_glass_46.png`
- [x] `warded_glass_47.png`
- [x] `warded_glass_5.png`
- [x] `warded_glass_6.png`
- [x] `warded_glass_7.png`
- [x] `warded_glass_8.png`
- [x] `warded_glass_9.png`
- [x] `warpwood_leaves_opaque.png`
- [x] `warpwood_leaves_transparent.png`
- [x] `warpwood_log_knot.png`
- [x] `warpwood_log_side.png`
- [x] `warpwood_log_top.png`
- [x] `warpwood_planks.png`
- [x] `warpwood_sapling.png`
- [x] `woodplain.png`
- [x] `worktable_model.png`

### `src\main\resources\assets\arcaneresearch\textures\enchants`

- [x] `aquaaffinity.png`
- [x] `ascentboost.png`
- [x] `autosmelt.png`
- [x] `baneofawfulturds.png`
- [x] `blastprotection.png`
- [x] `desintegrate.png`
- [x] `dispersedstrikes.png`
- [x] `efficiency.png`
- [x] `featherfalling.png`
- [x] `finalstrike.png`
- [x] `fireaspect.png`
- [x] `fireprotection.png`
- [x] `flame.png`
- [x] `focusedstrikes.png`
- [x] `fortune.png`
- [x] `frugal.png`
- [x] `haste.png`
- [x] `infinity.png`
- [x] `knockback.png`
- [x] `looting.png`
- [x] `luckofthesea.png`
- [x] `lure.png`
- [x] `potency.png`
- [x] `pounce.png`
- [x] `power.png`
- [x] `projectileprotection.png`
- [x] `protection.png`
- [x] `punch.png`
- [x] `quickdraw.png`
- [x] `repair.png`
- [x] `respiration.png`
- [x] `sharpness.png`
- [x] `shatter.png`
- [x] `shockwave.png`
- [x] `silktouch.png`
- [x] `slowfall.png`
- [x] `smite.png`
- [x] `thorns.png`
- [x] `treasure.png`
- [x] `tunnel.png`
- [x] `unbreaking.png`
- [x] `valiance.png`
- [x] `vamprisim.png`

### `src\main\resources\assets\arcaneresearch\textures\entity`

- [x] `arcanebore.png`

### `src\main\resources\assets\arcaneresearch\textures\entity\armor`

- [x] `bootstraveler.png`
- [x] `caster_advanced.png`
- [x] `caster_basic.png`
- [x] `cultist_leader_armor.png`
- [x] `cultist_plate_armor.png`
- [x] `cultist_robe_armor.png`
- [x] `cultistboots.png`
- [x] `fortress_armor.png`
- [x] `goggles.png`
- [x] `googles_obj.png`
- [x] `ichor_1.png`
- [x] `ichor_2.png`
- [x] `ichorgem1.png`
- [x] `ichorgem2.png`
- [x] `robes_1.png`
- [x] `robes_1_overlay.png`
- [x] `robes_2.png`
- [x] `robes_2_overlay.png`
- [x] `robes_hd.png`
- [x] `robes_hd_overlay.png`
- [x] `shadow_fortress_armor.png`
- [x] `thaumium_1.png`
- [x] `thaumium_2.png`
- [x] `void_1.png`
- [x] `void_2.png`
- [x] `void_fortress_armor.png`
- [x] `void_robe_armor.png`
- [x] `void_robe_armor_overlay.png`
- [x] `zombie_plate_armor.png`

### `src\main\resources\assets\arcaneresearch\textures\entity`

- [x] `bzombie.png`
- [x] `bzombievil.png`
- [x] `crab.png`
- [x] `crawler.png`
- [x] `crossbow.png`
- [x] `crossbow_advanced.png`
- [x] `cultist.png`
- [x] `czombie.png`
- [x] `dart.png`
- [x] `eldritch_golem.png`
- [x] `eldritch_guardian.png`
- [x] `eldritch_taintacle.png`
- [x] `eldritch_warden.png`
- [x] `firebat.png`
- [x] `focus_turret.png`
- [x] `focus_turret_eldritch.png`
- [x] `frostshard.png`
- [x] `glowportal.png`

### `src\main\resources\assets\arcaneresearch\textures\entity\golems`

- [x] `golem_arms_breakers.png`
- [x] `golem_arms_claws.png`
- [x] `golem_arms_darter.png`
- [x] `golem_hauler.png`
- [x] `golem_head_other.png`
- [x] `golem_legs_floater.png`
- [x] `golem_legs_wheel.png`
- [x] `mat_brass.png`
- [x] `mat_clay.png`
- [x] `mat_iron.png`
- [x] `mat_thaumium.png`
- [x] `mat_void.png`
- [x] `mat_wood.png`

### `src\main\resources\assets\arcaneresearch\textures\entity`

- [x] `grappler.png`
- [x] `mine.png`
- [x] `orb.png`
- [x] `pech_forage.png`
- [x] `pech_stalker.png`
- [x] `pech_thaum.png`
- [x] `portal.png`

### `src\main\resources\assets\arcaneresearch\textures\entity\signs`

- [x] `greatwood.png`
- [x] `silverwood.png`
- [x] `warpwood.png`

### `src\main\resources\assets\arcaneresearch\textures\entity`

- [x] `spellbat.png`
- [x] `taint_swarm.png`
- [x] `taintacle.png`
- [x] `taintseed.png`
- [x] `tslime.png`

### `src\main\resources\assets\arcaneresearch\textures\foci`

- [x] `[bounce.png`
- [x] `[build.png`
- [x] `[spray.png`
- [x] `[spread.png`
- [x] `[sprite.png`
- [x] `[summon.png`
- [x] `_effect.png`
- [x] `_medium.png`
- [x] `air.png`
- [x] `alchemistsfire.png`
- [x] `alchemistsfrost.png`
- [x] `antibody.png`
- [x] `architect.png`
- [x] `batbombs.png`
- [x] `bolt.png`
- [x] `break.png`
- [x] `burst.png`
- [x] `chain.png`
- [x] `chainlightning.png`
- [x] `charge.png`
- [x] `cloud.png`
- [x] `corrosive.png`
- [x] `curse.png`
- [x] `devilbats.png`
- [x] `diffusion.png`
- [x] `dowsing.png`
- [x] `earth.png`
- [x] `earthshock.png`
- [x] `enlarge.png`
- [x] `exchange.png`
- [x] `extend.png`
- [x] `fire.png`
- [x] `fireball.png`
- [x] `firebeam.png`
- [x] `flux.png`
- [x] `fortune.png`
- [x] `frost.png`
- [x] `frugal.png`
- [x] `heal.png`
- [x] `iceboulder.png`
- [x] `lingering.png`
- [x] `mine.png`
- [x] `nightshade.png`
- [x] `persistant.png`
- [x] `persistent.png`
- [x] `plan.png`
- [x] `potency.png`
- [x] `projectile.png`
- [x] `quicken.png`
- [x] `rift.png`
- [x] `root.png`
- [x] `sanity.png`
- [x] `scatter.png`
- [x] `scattershot.png`
- [x] `seeker.png`
- [x] `silk.png`
- [x] `silktouch.png`
- [x] `spellbat.png`
- [x] `split_target.png`
- [x] `split_trajectory.png`
- [x] `sticky.png`
- [x] `touch.png`
- [x] `treasure.png`
- [x] `vampirebats.png`

### `src\main\resources\assets\arcaneresearch\textures\gui`

- [x] `arcaneworkbench.png`
- [x] `base_hud.png`
- [x] `complex.png`
- [x] `costvis.png`
- [x] `costxp.png`
- [x] `gui_arcanebore.png`
- [x] `gui_auratotem.png`
- [x] `gui_base.png`
- [x] `gui_decontable.png`
- [x] `gui_focuspouch.png`
- [x] `gui_golembuilder.png`
- [x] `gui_handmirror.png`
- [x] `gui_logistics.png`
- [x] `gui_pech.png`
- [x] `gui_potion_sprayer.png`
- [x] `gui_research_back_1.jpg`
- [x] `gui_research_back_2.jpg`
- [x] `gui_research_back_3.jpg`
- [x] `gui_research_back_4.jpg`
- [x] `gui_research_back_5.jpg`
- [x] `gui_research_back_6.jpg`
- [x] `gui_research_back_7.jpg`
- [x] `gui_research_back_over.png`
- [x] `gui_research_browser.png`
- [x] `gui_research_table.png`
- [x] `gui_researchbook.png`
- [x] `gui_researchbook_overlay.png`
- [x] `gui_smelter.png`
- [x] `gui_spa.png`
- [x] `gui_thaumatorium.png`
- [x] `gui_turret_advanced.png`
- [x] `gui_turret_basic.png`
- [x] `gui_turret_focus.png`
- [x] `gui_void_siphon.png`
- [x] `gui_wandtable.png`
- [x] `gui_wandtable2.png`
- [x] `gui_wandtable3.png`
- [x] `guiresearchtable.png`
- [x] `guiresearchtable2.png`
- [x] `hex1.png`
- [x] `hex2.png`
- [x] `hex3.png`
- [x] `hex4.png`
- [x] `hexbonus.png`
- [x] `paper.png`
- [x] `papergilded.png`
- [x] `thaumometer_flask.png`

### `src\main\resources\assets\arcaneresearch\textures\item`

- [x] `alumentum.png`
- [x] `amber.png`
- [x] `amulet_fancy.png`
- [x] `amulet_mundane.png`
- [x] `amulet_vis.png`
- [x] `amulet_vis_stone.png`
- [x] `aspect_liquidbucket.png`
- [x] `banner.png`
- [x] `banner_cultist.png`
- [x] `banner_stand.png`
- [x] `banner_symbol.png`
- [x] `bath_salts.png`
- [x] `bath_salts.png.mcmeta`
- [x] `blocktalisman0.png`
- [x] `blocktalisman1.png`
- [x] `bloodsword0.png`
- [x] `bloodsword1.png`
- [x] `bonebow.png`
- [x] `bonebow_pulling_0.png`
- [x] `bonebow_pulling_1.png`
- [x] `bonebow_pulling_2.png`
- [x] `bottle_taint.png`
- [x] `brain.png`
- [x] `bucket_death.png`
- [x] `bucket_flux_goo.png`
- [x] `bucket_flux_goo_filled.png`
- [x] `bucket_pure.png`
- [x] `caster_advanced.png`
- [x] `caster_basic.png`
- [x] `causality_collapser.png`
- [x] `causality_collapser.png.mcmeta`

### `src\main\resources\assets\arcaneresearch\textures\item\celestial`

- [x] `moon1.png`
- [x] `moon2.png`
- [x] `moon3.png`
- [x] `moon4.png`
- [x] `moon5.png`
- [x] `moon6.png`
- [x] `moon7.png`
- [x] `moon8.png`
- [x] `sheet.png`
- [x] `stars1.png`
- [x] `stars2.png`
- [x] `stars3.png`
- [x] `stars4.png`
- [x] `sun.png`

### `src\main\resources\assets\arcaneresearch\textures\item`

- [x] `charm_undying.png`
- [x] `chunk_beef.png`
- [x] `chunk_chicken.png`
- [x] `chunk_fish.png`
- [x] `chunk_mutton.png`
- [x] `chunk_pork.png`
- [x] `chunk_rabbit.png`
- [x] `cleansingtalisman0.png`
- [x] `cleansingtalisman1.png`
- [x] `cloth_boots.png`
- [x] `cloth_boots_over.png`
- [x] `cloth_chest.png`
- [x] `cloth_chest_over.png`
- [x] `cloth_legs.png`
- [x] `cloth_legs_over.png`
- [x] `cloud_ring.png`
- [x] `cluster_cinnabar.png`
- [x] `cluster_copper.png`
- [x] `cluster_gold.png`
- [x] `cluster_iron.png`
- [x] `cluster_lead.png`
- [x] `cluster_quartz.png`
- [x] `cluster_silver.png`
- [x] `cluster_tin.png`
- [x] `creative_caster.png`
- [x] `crimson_blade.png`
- [x] `crimson_blood.png`
- [x] `crimson_boots.png`
- [x] `crimson_cult_amulet.png`
- [x] `crimson_cult_blade.png`
- [x] `crimson_plate_chest.png`
- [x] `crimson_plate_helm.png`
- [x] `crimson_plate_legs.png`
- [x] `crimson_plating.png`
- [x] `crimson_praetor_chest.png`
- [x] `crimson_praetor_helm.png`
- [x] `crimson_praetor_legs.png`
- [x] `crimson_rites.png`
- [x] `crimson_robe_chest.png`
- [x] `crimson_robe_helm.png`
- [x] `crimson_robe_legs.png`
- [x] `crimson_stained_cloth.png`
- [x] `crystal_essence.png`
- [x] `crystal_planter.png`
- [x] `curio_ancient.png`
- [x] `curio_arcane.png`
- [x] `curio_eldritch.png`
- [x] `curio_knowledge.png`
- [x] `curio_preserved.png`
- [x] `curio_twisted.png`
- [x] `curiosity_band.png`
- [x] `curiosity_band_worn.png`
- [x] `darkquartzitem.png`
- [x] `discovery.png`
- [x] `discovery_overlay.png`
- [x] `el_arrow_air.png`
- [x] `el_arrow_earth.png`
- [x] `el_arrow_entropy.png`
- [x] `el_arrow_fire.png`
- [x] `el_arrow_order.png`
- [x] `el_arrow_water.png`
- [x] `eldritch_eye.png`
- [x] `elemental_axe.png`
- [x] `elemental_hoe.png`
- [x] `elemental_pick.png`
- [x] `elemental_shovel.png`
- [x] `elemental_sword.png`
- [x] `enchanted_placeholder.png`
- [x] `enchanted_placeholder.png.mcmeta`
- [x] `ender_shard.png`
- [x] `fabric.png`
- [x] `filter.png`
- [x] `flux_sponge.png`
- [x] `focus_1.png`
- [x] `focus_2.png`
- [x] `focus_3.png`
- [x] `focus_lumos.png`
- [x] `focus_mage_mace.png`
- [x] `focus_mage_mace_orn.png`
- [x] `focus_pouch.png`
- [x] `fortress_chest.png`
- [x] `fortress_helm.png`
- [x] `fortress_legs.png`
- [x] `fragment_of_creation.png`
- [x] `fragment_of_creation.png.mcmeta`
- [x] `fruit_generic.png`
- [x] `girdle_fancy.png`
- [x] `girdle_hover.png`
- [x] `girdle_mundane.png`
- [x] `goggles.png`
- [x] `goggles_bauble.png`
- [x] `golem.png`
- [x] `golem_bell.png`
- [x] `grapple_gun.png`
- [x] `grapple_gun_spool.png`
- [x] `grapple_gun_tip.png`
- [x] `greatwood_sign.png`
- [x] `hand_mirror.png`
- [x] `hollow_dagger.png`
- [x] `ichor.png`
- [x] `ichoraxe.png`
- [x] `ichoraxegem0.png`
- [x] `ichoraxegem1.png`
- [x] `ichoraxegem2.png`
- [x] `ichorcloth.png`
- [x] `ichorclothboots.png`
- [x] `ichorclothbootsgem.png`
- [x] `ichorclothchest.png`
- [x] `ichorclothchestgem.png`
- [x] `ichorclothhelm.png`
- [x] `ichorclothhelmgem.png`
- [x] `ichorclothlegs.png`
- [x] `ichorclothlegsgem.png`
- [x] `ichorium.png`
- [x] `ichornugget.png`
- [x] `ichorpick.png`
- [x] `ichorpickgem0.png`
- [x] `ichorpickgem1.png`
- [x] `ichorpickgem2.png`
- [x] `ichorshovel.png`
- [x] `ichorshovelgem0.png`
- [x] `ichorshovelgem1.png`
- [x] `ichorshovelgem2.png`
- [x] `ichorsword.png`
- [x] `ichorswordgem0.png`
- [x] `ichorswordgem1.png`
- [x] `ichorswordgem2.png`
- [x] `infused_seeds.png`
- [x] `ingot_brass.png`
- [x] `ingot_thaumium.png`
- [x] `ingot_void.png`
- [x] `jar_brace.png`
- [x] `knowledge_fragment.png`
- [x] `label.png`
- [x] `label_overlay.png`
- [x] `lightningringv.png`
- [x] `liquid_death_bucket.png`
- [x] `loot_bag_common.png`
- [x] `loot_bag_rare.png`
- [x] `loot_bag_uncommon.png`
- [x] `lumos_ring.png`
- [x] `magic_funguar.png`
- [x] `mechanism_complex.png`
- [x] `mechanism_simple.png`
- [x] `mind_biothaumic.png`
- [x] `mind_biothaumic.png.mcmeta`
- [x] `mind_clockwork.png`
- [x] `mind_clockwork.png.mcmeta`
- [x] `mirrored_glass.png`
- [x] `module_aggression.png`
- [x] `module_vision.png`
- [x] `morphic_resonator.png`
- [x] `nether_shard.png`
- [x] `nightshade_berries.png`
- [x] `nugget_brass.png`
- [x] `nugget_copper.png`
- [x] `nugget_lead.png`
- [x] `nugget_quartz.png`
- [x] `nugget_quicksilver.png`
- [x] `nugget_silver.png`
- [x] `nugget_thaumium.png`
- [x] `nugget_tin.png`
- [x] `nugget_void.png`
- [x] `ob_placer.png`
- [x] `pech_wand.png`
- [x] `phial.png`
- [x] `phial_overlay.png`
- [x] `phial_overlay.png.mcmeta`
- [x] `plate_brass.png`
- [x] `plate_iron.png`
- [x] `plate_thaumium.png`
- [x] `plate_void.png`
- [x] `portal_scroll.png`
- [x] `primal_charm.png`

### `src\main\resources\assets\arcaneresearch\textures\item\primal_charm`

- [x] `frame_0.png`
- [x] `frame_1.png`
- [x] `frame_10.png`
- [x] `frame_11.png`
- [x] `frame_12.png`
- [x] `frame_13.png`
- [x] `frame_14.png`
- [x] `frame_15.png`
- [x] `frame_16.png`
- [x] `frame_17.png`
- [x] `frame_18.png`
- [x] `frame_19.png`
- [x] `frame_2.png`
- [x] `frame_20.png`
- [x] `frame_21.png`
- [x] `frame_22.png`
- [x] `frame_23.png`
- [x] `frame_24.png`
- [x] `frame_25.png`
- [x] `frame_26.png`
- [x] `frame_27.png`
- [x] `frame_28.png`
- [x] `frame_29.png`
- [x] `frame_3.png`
- [x] `frame_4.png`
- [x] `frame_5.png`
- [x] `frame_6.png`
- [x] `frame_7.png`
- [x] `frame_8.png`
- [x] `frame_9.png`

### `src\main\resources\assets\arcaneresearch\textures\item`

- [x] `primal_crusher.png`
- [x] `primordial_mote.png`
- [x] `primordial_mote.png.mcmeta`
- [x] `primordial_nodule.png`
- [x] `primordial_nodule.png.mcmeta`
- [x] `primordial_pearl.png`
- [x] `primordial_pearl.png.mcmeta`
- [x] `primordial_pearl_mote.png`
- [x] `primordial_pearl_mote.png.mcmeta`
- [x] `primordial_pearl_nodule.png`
- [x] `primordial_pearl_nodule.png.mcmeta`
- [x] `quicksilver.png`
- [x] `rare_earth.png`
- [x] `researchnotes.png`
- [x] `researchnotesoverlay.png`
- [x] `resonator.png`
- [x] `ring_apprentice.png`
- [x] `ring_fancy.png`
- [x] `ring_mundane.png`
- [x] `runed_tablet.png`
- [x] `runed_tablet.png.mcmeta`
- [x] `runic_amulet.png`
- [x] `runic_amulet.png.mcmeta`
- [x] `runic_amulet_emergency.png`
- [x] `runic_amulet_emergency.png.mcmeta`
- [x] `runic_girdle.png`
- [x] `runic_girdle.png.mcmeta`
- [x] `runic_girdle_kinetic.png`
- [x] `runic_girdle_kinetic.png.mcmeta`
- [x] `runic_ring.png`
- [x] `runic_ring_charged.png`
- [x] `runic_ring_lesser.png`
- [x] `runic_ring_regen.png`
- [x] `salis_mundus.png`
- [x] `salis_mundus.png.mcmeta`
- [x] `sanity_checker.png`
- [x] `sanity_soap.png`
- [x] `scanner.png`
- [x] `scanscreen.png`
- [x] `scanscreen.png.mcmeta`
- [x] `scribing_tools.png`

### `src\main\resources\assets\arcaneresearch\textures\item\seals`

- [x] `seal_blank.png`
- [x] `seal_breaker.png`
- [x] `seal_breaker.png.mcmeta`
- [x] `seal_breaker_advanced.png`
- [x] `seal_breaker_advanced.png.mcmeta`
- [x] `seal_butcher.png`
- [x] `seal_butcher.png.mcmeta`
- [x] `seal_empty.png`
- [x] `seal_empty.png.mcmeta`
- [x] `seal_empty_advanced.png`
- [x] `seal_empty_advanced.png.mcmeta`
- [x] `seal_fill.png`
- [x] `seal_fill.png.mcmeta`
- [x] `seal_fill_advanced.png`
- [x] `seal_fill_advanced.png.mcmeta`
- [x] `seal_guard.png`
- [x] `seal_guard.png.mcmeta`
- [x] `seal_guard_advanced.png`
- [x] `seal_guard_advanced.png.mcmeta`
- [x] `seal_harvest.png`
- [x] `seal_harvest.png.mcmeta`
- [x] `seal_lumber.png`
- [x] `seal_lumber.png.mcmeta`
- [x] `seal_pickup.png`
- [x] `seal_pickup.png.mcmeta`
- [x] `seal_pickup_advanced.png`
- [x] `seal_pickup_advanced.png.mcmeta`
- [x] `seal_provider.png`
- [x] `seal_provider.png.mcmeta`
- [x] `seal_stock.png`
- [x] `seal_stock.png.mcmeta`
- [x] `seal_use.png`
- [x] `seal_use.png.mcmeta`

### `src\main\resources\assets\arcaneresearch\textures\item`

- [x] `shadow_cloth.png`
- [x] `shadowfortress_chestplate.png`
- [x] `shadowfortress_helmet.png`
- [x] `shadowfortress_leggings.png`
- [x] `shadowmetal_axe.png`
- [x] `shadowmetal_hoe.png`
- [x] `shadowmetal_ingot.png`
- [x] `shadowmetal_nugget.png`
- [x] `shadowmetal_pickaxe.png`
- [x] `shadowmetal_shovel.png`
- [x] `shadowmetal_sword.png`
- [x] `shard_of_creation.png`
- [x] `shard_of_creation.png.mcmeta`
- [x] `silverwood_sign.png`
- [x] `soul.png`
- [x] `staff_rod_blaze.png`
- [x] `staff_rod_bone.png`
- [x] `staff_rod_greatwood.png`
- [x] `staff_rod_ice.png`
- [x] `staff_rod_obsidian.png`
- [x] `staff_rod_primal.png`
- [x] `staff_rod_quartz.png`
- [x] `staff_rod_reed.png`
- [x] `staff_rod_silverwood.png`
- [x] `taint_slime.png`
- [x] `taint_tendril.png`
- [x] `tainted_unbalanced_shard.png`
- [x] `tallow.png`
- [x] `thaumic_alloy_plating.png`
- [x] `thaumium_axe.png`
- [x] `thaumium_boots.png`
- [x] `thaumium_chest.png`
- [x] `thaumium_helm.png`
- [x] `thaumium_hoe.png`
- [x] `thaumium_legs.png`
- [x] `thaumium_pick.png`
- [x] `thaumium_shield.png`
- [x] `thaumium_shovel.png`
- [x] `thaumium_sword.png`
- [x] `thaumonomicon.png`
- [x] `thaumonomicon_cheat.png`
- [x] `thaumonomicon_linking.png`
- [x] `thaumonomicon_sharing.png`
- [x] `tm1.png`
- [x] `tm2.png`
- [x] `traveller_boots.png`
- [x] `tripletreat.png`
- [x] `tripletreat.png.mcmeta`
- [x] `tube.png`
- [x] `tube_buffer.png`
- [x] `tube_filter.png`
- [x] `tube_normal.png`
- [x] `tube_oneway.png`
- [x] `tube_restrict.png`
- [x] `tube_valve.png`
- [x] `turret_advanced.png`
- [x] `turret_basic.png`
- [x] `turret_bore.png`
- [x] `turret_focus.png`
- [x] `verdant_charm.png`
- [x] `verdant_charm_over_0.png`
- [x] `verdant_charm_over_0.png.mcmeta`
- [x] `verdant_charm_over_1.png`
- [x] `verdant_charm_over_1.png.mcmeta`
- [x] `verdant_charm_over_2.png`
- [x] `verdant_charm_over_2.png.mcmeta`
- [x] `vis_resonator.png`
- [x] `visnerite_ingot.png`
- [x] `visnerite_scrap.png`
- [x] `void_axe.png`
- [x] `void_blood.png`
- [x] `void_boots.png`
- [x] `void_chest.png`
- [x] `void_helm.png`
- [x] `void_hoe.png`
- [x] `void_legs.png`
- [x] `void_pick.png`
- [x] `void_robe_chest.png`
- [x] `void_robe_chest_over.png`
- [x] `void_robe_helm.png`
- [x] `void_robe_helm_over.png`
- [x] `void_robe_legs.png`
- [x] `void_robe_legs_over.png`
- [x] `void_seed.png`
- [x] `void_shield.png`
- [x] `void_shovel.png`
- [x] `void_sword.png`
- [x] `voidfortress_chestplate.png`
- [x] `voidfortress_helmet.png`
- [x] `voidfortress_leggings.png`
- [x] `voidseer_charm.png`
- [x] `voidseer_charm.png.mcmeta`

### `src\main\resources\assets\arcaneresearch\textures\item\wand`

- [x] `cap_brass.png`
- [x] `cap_brass_mat.png`
- [x] `cap_cloth_mat.png`
- [x] `cap_copper.png`
- [x] `cap_copper_mat.png`
- [x] `cap_crimsoncloth_mat.png`
- [x] `cap_gold.png`
- [x] `cap_gold_mat.png`
- [x] `cap_ichor.png`
- [x] `cap_ichor.png.mcmeta`
- [x] `cap_ichor_mat.png`
- [x] `cap_iron.png`
- [x] `cap_iron_mat.png`
- [x] `cap_shadowcloth_mat.png`
- [x] `cap_shadowmetal_mat.png`
- [x] `cap_shadowmetal_mat.png.mcmeta`
- [x] `cap_silver.png`
- [x] `cap_silver_mat.png`
- [x] `cap_thaumium.png`
- [x] `cap_thaumium.png.mcmeta`
- [x] `cap_thaumium_inert.png`
- [x] `cap_thaumium_mat.png`
- [x] `cap_void.png`
- [x] `cap_void.png.mcmeta`
- [x] `cap_void_inert.png`
- [x] `cap_void_mat.png`
- [x] `focus.png`
- [x] `focus_builder.png`
- [x] `focus_deflect.png`
- [x] `focus_dislocation.png`
- [x] `focus_dislocation_orn.png`
- [x] `focus_ender_chest.png`
- [x] `focus_ender_chest_depth.png`
- [x] `focus_excavation.png`
- [x] `focus_fire.png`
- [x] `focus_flight.png`
- [x] `focus_flight_orn.png`
- [x] `focus_frost.png`
- [x] `focus_grapple.png`
- [x] `focus_heal.png`
- [x] `focus_heal_depth.png`
- [x] `focus_heal_depth.png.mcmeta`
- [x] `focus_hellbat.png`
- [x] `focus_hellbat_orn.png`
- [x] `focus_mat.png`
- [x] `focus_pech.png`
- [x] `focus_pech.png.mcmeta`
- [x] `focus_portablehole.png`
- [x] `focus_portablehole.png.mcmeta`
- [x] `focus_primal.png`
- [x] `focus_primal.png.mcmeta`
- [x] `focus_primal_depth.png`
- [x] `focus_shadowbeam.png`
- [x] `focus_shadowbeam_orn.png`
- [x] `focus_shard.png`
- [x] `focus_shard.png.mcmeta`
- [x] `focus_shock.png`
- [x] `focus_smelt.png`
- [x] `focus_smelt_orn.png`
- [x] `focus_taint_swarm.png`
- [x] `focus_taint_swarm.png.mcmeta`
- [x] `focus_taint_swarm_depth.png`
- [x] `focus_taint_swarm_depth.png.mcmeta`
- [x] `focus_telekinesis.png`
- [x] `focus_telekinesis_orn.png`
- [x] `focus_trade.png`
- [x] `focus_vis_shard.png`
- [x] `focus_vis_shard.png.mcmeta`
- [x] `focus_warding.png`
- [x] `focus_warding.png.mcmeta`
- [x] `focus_warding_depth.png`
- [x] `focus_warding_orn.png`
- [x] `focus_xp_drain.png`
- [x] `rod_blaze.png`
- [x] `rod_blaze_mat.png`
- [x] `rod_bone.png`
- [x] `rod_bone_mat.png`
- [x] `rod_greatwood.png`
- [x] `rod_greatwood_mat.png`
- [x] `rod_ice.png`
- [x] `rod_ice_mat.png`
- [x] `rod_ichorcloth.png`
- [x] `rod_ichorcloth_mat.png`
- [x] `rod_obsidian.png`
- [x] `rod_obsidian_mat.png`
- [x] `rod_primal_mat.png`
- [x] `rod_quartz.png`
- [x] `rod_quartz_mat.png`
- [x] `rod_reed.png`
- [x] `rod_reed_mat.png`
- [x] `rod_silverwood.png`
- [x] `rod_silverwood_mat.png`
- [x] `rod_warpwood_mat.png`
- [x] `rod_warpwood_staff_mat.png`
- [x] `rod_wood_mat.png`
- [x] `staff_rod_blaze.png`
- [x] `staff_rod_bone.png`
- [x] `staff_rod_greatwood.png`
- [x] `staff_rod_ice.png`
- [x] `staff_rod_obsidian.png`
- [x] `staff_rod_primal.png`
- [x] `staff_rod_quartz.png`
- [x] `staff_rod_reed.png`
- [x] `staff_rod_silverwood.png`

### `src\main\resources\assets\arcaneresearch\textures\item`

- [x] `wand_rod_blaze.png`
- [x] `wand_rod_bone.png`
- [x] `wand_rod_greatwood.png`
- [x] `wand_rod_ice.png`
- [x] `wand_rod_obsidian.png`
- [x] `wand_rod_quartz.png`
- [x] `wand_rod_reed.png`
- [x] `wand_rod_silverwood.png`
- [x] `warp_fertilizer.png`
- [x] `warped_unbalanced_shard.png`
- [x] `warpwood_sign.png`
- [x] `wispessence.png`
- [x] `xptalisman0.png`
- [x] `xptalisman1.png`

### `src\main\resources\assets\arcaneresearch\textures\misc`

- [x] `architect_arrows.png`
- [x] `auranodes.png`
- [x] `base_particles.png`
- [x] `base_particles.png.mcmeta`
- [x] `beam.png`
- [x] `beam1.png`
- [x] `beam2.png`
- [x] `beam3.png`
- [x] `beamh.png`
- [x] `beaml.png`
- [x] `blank.png`
- [x] `cultist_portal.png`
- [x] `eldritch_portal.png`
- [x] `eldritchajor1.png`
- [x] `eldritchajor2.png`
- [x] `emptiness_sky.png`
- [x] `essentia.png`
- [x] `frame_corner.png`
- [x] `frame_side.png`
- [x] `gear_brass.png`

### `src\main\resources\assets\arcaneresearch\textures\misc\golem`

- [x] `addon_armored.png`
- [x] `addon_fighter.png`
- [x] `addon_hauler.png`
- [x] `arms_basic.png`
- [x] `arms_breakers.png`
- [x] `arms_claws.png`
- [x] `arms_darts.png`
- [x] `arms_fine.png`
- [x] `head_basic.png`
- [x] `head_scout.png`
- [x] `head_smart.png`
- [x] `head_smartarmor.png`
- [x] `head_smartscout.png`
- [x] `legs_climber.png`
- [x] `legs_flyer.png`
- [x] `legs_roller.png`
- [x] `legs_walker.png`
- [x] `tag_armored.png`
- [x] `tag_blastproof.png`
- [x] `tag_breaker.png`
- [x] `tag_brutal.png`
- [x] `tag_climber.png`
- [x] `tag_clumsy.png`
- [x] `tag_cutter.png`
- [x] `tag_deft.png`
- [x] `tag_fighter.png`
- [x] `tag_fireproof.png`
- [x] `tag_flyer.png`
- [x] `tag_fragile.png`
- [x] `tag_hauler.png`
- [x] `tag_heavy.png`
- [x] `tag_light.png`
- [x] `tag_ranged.png`
- [x] `tag_repair.png`
- [x] `tag_scout.png`
- [x] `tag_smart.png`
- [x] `tag_wheeled.png`

### `src\main\resources\assets\arcaneresearch\textures\misc`

- [x] `gridblock.png`
- [x] `mirror_field.png`
- [x] `node_bubble.png`
- [x] `nodes.png`
- [x] `nodes.png.mcmeta`
- [x] `p_large.png`
- [x] `p_small.png`
- [x] `p_taintedmagic.png`
- [x] `parchment.png`
- [x] `parchment3.png`
- [x] `particlefield.png`
- [x] `particlefield.png.mcmeta`
- [x] `particlefield32.png`
- [x] `particles.png`
- [x] `r_enchanting.png`
- [x] `radial.png`
- [x] `radial2.png`
- [x] `rope.png`
- [x] `script.png`
- [x] `seal_area.png`
- [x] `sparkle.png`
- [x] `sparkle2.png`
- [x] `tunnel.png`
- [x] `vignette.png`
- [x] `vignette.png.mcmeta`
- [x] `wispy.png`
- [x] `wispy.png.mcmeta`

### `src\main\resources\assets\arcaneresearch\textures\mob_effect`

- [x] `blurred_vision.png`
- [x] `death_gaze.png`
- [x] `flux_taint.png`
- [x] `infectious_vis_exhaust.png`
- [x] `life_leach.png`
- [x] `sun_scorned.png`
- [x] `thaumarhia.png`
- [x] `unnatural_hunger.png`
- [x] `vis_exhaust.png`
- [x] `warp_ward.png`

### `src\main\resources\assets\arcaneresearch\textures\models`

- [x] `banner_blank.png`
- [x] `banner_cultist.png`
- [x] `bore.png`
- [x] `brain2.png`
- [x] `centrifuge.png`
- [x] `dioptra_side.png`
- [x] `eldritch_cube.png`
- [x] `hemis0.png`
- [x] `hemis1.png`
- [x] `hemis1.png.mcmeta`
- [x] `hemis10.png`
- [x] `hemis10.png.mcmeta`
- [x] `hemis11.png`
- [x] `hemis11.png.mcmeta`
- [x] `hemis12.png`
- [x] `hemis12.png.mcmeta`
- [x] `hemis13.png`
- [x] `hemis13.png.mcmeta`
- [x] `hemis14.png`
- [x] `hemis14.png.mcmeta`
- [x] `hemis15.png`
- [x] `hemis15.png.mcmeta`
- [x] `hemis2.png`
- [x] `hemis2.png.mcmeta`
- [x] `hemis3.png`
- [x] `hemis3.png.mcmeta`
- [x] `hemis4.png`
- [x] `hemis4.png.mcmeta`
- [x] `hemis5.png`
- [x] `hemis5.png.mcmeta`
- [x] `hemis6.png`
- [x] `hemis6.png.mcmeta`
- [x] `hemis7.png`
- [x] `hemis7.png.mcmeta`
- [x] `hemis8.png`
- [x] `hemis8.png.mcmeta`
- [x] `hemis9.png`
- [x] `hemis9.png.mcmeta`
- [x] `jar.png`
- [x] `jarbrine.png`
- [x] `label.png`
- [x] `node_converter.png`
- [x] `node_converter_over.png`
- [x] `node_stabilizer.png`
- [x] `node_stabilizer_over.png`
- [x] `obelisk_cap.png`
- [x] `obelisk_cap_2.png`
- [x] `obelisk_side.png`
- [x] `obelisk_side_2.png`
- [x] `ripple1.png`
- [x] `ripple1.png.mcmeta`
- [x] `ripple10.png`
- [x] `ripple10.png.mcmeta`
- [x] `ripple11.png`
- [x] `ripple11.png.mcmeta`
- [x] `ripple12.png`
- [x] `ripple12.png.mcmeta`
- [x] `ripple13.png`
- [x] `ripple13.png.mcmeta`
- [x] `ripple14.png`
- [x] `ripple14.png.mcmeta`
- [x] `ripple15.png`
- [x] `ripple15.png.mcmeta`
- [x] `ripple2.png`
- [x] `ripple2.png.mcmeta`
- [x] `ripple3.png`
- [x] `ripple3.png.mcmeta`
- [x] `ripple4.png`
- [x] `ripple4.png.mcmeta`
- [x] `ripple5.png`
- [x] `ripple5.png.mcmeta`
- [x] `ripple6.png`
- [x] `ripple6.png.mcmeta`
- [x] `ripple7.png`
- [x] `ripple7.png.mcmeta`
- [x] `ripple8.png`
- [x] `ripple8.png.mcmeta`
- [x] `ripple9.png`
- [x] `ripple9.png.mcmeta`
- [x] `taint_fibres.png`
- [x] `valve.png`
- [x] `vis_relay.png`

### `src\main\resources\assets\arcaneresearch\textures`

- [x] `placeholder.png`

### `src\main\resources\assets\arcaneresearch\textures\research`

- [x] `cat_alchemy.png`
- [x] `cat_artifice.png`
- [x] `cat_auromancy.png`
- [x] `cat_eldritch.png`
- [x] `cat_golemancy.png`
- [x] `cat_infusion.png`
- [x] `golem_logistics.png`
- [x] `knowledge_observation.png`
- [x] `knowledge_theory.png`
- [x] `quill.png`
- [x] `r_angryzombie.png`
- [x] `r_celestial.png`
- [x] `r_crab.png`
- [x] `r_cultist.png`
- [x] `r_eldritchguardian.png`
- [x] `r_eldritchmajor.png`
- [x] `r_eldritchminor.png`
- [x] `r_enchant.png`
- [x] `r_firebat.png`
- [x] `r_flux.png`
- [x] `r_fluxrift.png`
- [x] `r_inf_enchant.png`
- [x] `r_inf_heart.png`
- [x] `r_infernalfurnace.png`
- [x] `r_legacyknowledges.png`
- [x] `r_mask0.png`
- [x] `r_mask1.png`
- [x] `r_mask2.png`
- [x] `r_nodes.png`
- [x] `r_nodes_2.png`
- [x] `r_outer.png`
- [x] `r_pech.png`
- [x] `r_runicupg.png`
- [x] `r_taintacle.png`
- [x] `r_taintcrawler.png`
- [x] `r_taintseed.png`
- [x] `r_taintswarm.png`
- [x] `r_thaumslime.png`
- [x] `r_warp.png`
- [x] `r_wisp.png`
- [x] `rd_chest.png`
- [x] `rd_flask.png`
- [x] `rd_map.png`
- [x] `research1.png`
- [x] `research3.png`
- [x] `research4.png`
- [x] `research5.png`

### `src\main\resources\assets\arcaneresearch\textures\wand`

- [x] `cap_brass.png`
- [x] `cap_cloth.png`
- [x] `cap_copper.png`
- [x] `cap_crimsoncloth.png`
- [x] `cap_gold.png`
- [x] `cap_ichor.png`
- [x] `cap_iron.png`
- [x] `cap_shadowcloth.png`
- [x] `cap_shadowmetal.png`
- [x] `cap_silver.png`
- [x] `cap_thaumium.png`
- [x] `cap_void.png`
- [x] `rod_blaze.png`
- [x] `rod_bone.png`
- [x] `rod_greatwood.png`
- [x] `rod_ice.png`
- [x] `rod_ichorcloth.png`
- [x] `rod_obsidian.png`
- [x] `rod_primal.png`
- [x] `rod_quartz.png`
- [x] `rod_reed.png`
- [x] `rod_silverwood.png`
- [x] `rod_warpwood.png`
- [x] `rod_wood.png`
- [x] `wand.png`

### `src\main\resources\assets\minecraft\shaders\program`

- [x] `bloom2.fsh`
- [x] `bloom2.json`
- [x] `bloomcolor.fsh`
- [x] `bloomcolor.json`

### `src\main\resources\data\arcaneresearch\curios\entities`

- [x] `baubles.json`

### `src\main\resources\data\arcaneresearch\damage_type`

- [x] `dissolve.json`
- [x] `swarm.json`
- [x] `taint.json`
- [x] `tentacle.json`

### `src\main\resources\data\arcaneresearch\dimension`

- [ ] `outer_lands.json`

### `src\main\resources\data\arcaneresearch\dimension_type`

- [ ] `outer_lands.json`

### `src\main\resources\data\arcaneresearch\forge\biome_modifier`

- [!] `add_brainy_zombie_spawns.json`
- [!] `add_cinderpearl.json`
- [!] `add_crystal_clusters.json`
- [!] `add_crystal_ender.json`
- [!] `add_crystal_nether.json`
- [!] `add_grass_ambient.json`
- [!] `add_greatwood_trees.json`
- [!] `add_greatwood_trees_plains.json`
- [!] `add_magical_mushrooms.json`
- [!] `add_mossy_cobble.json`
- [!] `add_nether_spawns.json`
- [!] `add_nightshade.json`
- [!] `add_obsidian_totems.json`
- [!] `add_pech_spawns.json`
- [!] `add_silverwood_trees.json`
- [!] `add_thaumcraft_ores.json`
- [!] `add_vishroom.json`
- [!] `add_vishroom_magical.json`
- [!] `add_visnerite_ore.json`
- [!] `add_warpwood_trees.json`

### `src\main\resources\data\arcaneresearch\loot_modifiers`

- [ ] `ender_shard_enderman.json`
- [ ] `ender_shard_endermite.json`
- [ ] `ender_shard_shulker.json`
- [ ] `nether_shard_blaze.json`
- [ ] `nether_shard_ghast.json`
- [ ] `nether_shard_hoglin.json`
- [ ] `nether_shard_magma_cube.json`
- [ ] `nether_shard_piglin.json`
- [ ] `nether_shard_piglin_brute.json`
- [ ] `nether_shard_strider.json`
- [ ] `nether_shard_wither_skeleton.json`
- [ ] `nether_shard_zoglin.json`
- [ ] `nether_shard_zombified_piglin.json`
- [ ] `refining.json`

### `src\main\resources\data\arcaneresearch\loot_tables\blocks`

- [!] `activator_rail.json`
- [!] `alchemical_brass_advanced_block.json`
- [!] `alchemical_brass_block.json`
- [!] `alembic.json`
- [!] `amber_block.json`
- [!] `amber_brick.json`
- [!] `amber_brick_button.json`
- [!] `amber_brick_fence.json`
- [!] `amber_brick_pressure_plate.json`
- [!] `amber_brick_slab.json`
- [!] `amber_brick_stairs.json`
- [!] `amber_button.json`
- [!] `amber_fence.json`
- [!] `amber_ore.json`
- [!] `amber_pressure_plate.json`
- [!] `amber_slab.json`
- [!] `amber_stairs.json`
- [!] `ancient_pedestal_doorway.json`
- [!] `ancient_rock.json`
- [!] `ancient_stone.json`
- [!] `ancient_stone_glyphed.json`
- [!] `ancient_stone_slab.json`
- [!] `ancient_stone_stairs.json`
- [!] `ancient_stone_tile.json`
- [!] `arcane_ear.json`
- [!] `arcane_ear_toggle.json`
- [!] `arcane_stone.json`
- [!] `arcane_stone_brick.json`
- [!] `arcane_stone_brick_slab.json`
- [!] `arcane_stone_brick_stairs.json`
- [!] `arcane_stone_button.json`
- [!] `arcane_stone_fence.json`
- [!] `arcane_stone_pressure_plate.json`
- [!] `arcane_stone_slab.json`
- [!] `arcane_stone_stairs.json`
- [!] `arcane_workbench.json`
- [!] `arcane_workbench_charger.json`
- [!] `aura_totem.json`
- [!] `bellows.json`
- [!] `brain_box.json`
- [!] `brass_block.json`
- [!] `candle_black.json`
- [!] `candle_blue.json`
- [!] `candle_brown.json`
- [!] `candle_cyan.json`
- [!] `candle_gray.json`
- [!] `candle_green.json`
- [!] `candle_light_blue.json`
- [!] `candle_light_gray.json`
- [!] `candle_lime.json`
- [!] `candle_magenta.json`
- [!] `candle_orange.json`
- [!] `candle_pink.json`
- [!] `candle_purple.json`
- [!] `candle_red.json`
- [!] `candle_white.json`
- [!] `candle_yellow.json`
- [!] `centrifuge.json`
- [!] `chiseled_dark_quartz_block.json`
- [!] `cinderpearl.json`
- [!] `cinnabar_ore.json`
- [!] `cognition_note_table.json`
- [!] `condenser.json`
- [!] `condenser_lattice.json`
- [!] `condenser_lattice_dirty.json`
- [!] `crucible.json`
- [!] `crusted_stone.json`
- [!] `crystal_air.json`
- [!] `crystal_earth.json`
- [!] `crystal_ender.json`
- [!] `crystal_entropy.json`
- [!] `crystal_fire.json`
- [!] `crystal_flux.json`
- [!] `crystal_nether.json`
- [!] `crystal_order.json`
- [!] `crystal_water.json`
- [!] `dark_quartz_block.json`
- [!] `dark_quartz_button.json`
- [!] `dark_quartz_fence.json`
- [!] `dark_quartz_pillar.json`
- [!] `dark_quartz_pressure_plate.json`
- [!] `dark_quartz_slab.json`
- [!] `dark_quartz_stairs.json`
- [!] `deconstruction_table.json`
- [!] `deepslate_amber_ore.json`
- [!] `deepslate_cinnabar_ore.json`
- [!] `deepslate_quartz_ore.json`
- [!] `dioptra.json`
- [!] `discovered_table.json`
- [!] `eldritch_stone.json`
- [!] `eldritch_stone_slab.json`
- [!] `eldritch_stone_tile.json`
- [!] `essentia_funnel.json`
- [!] `essentia_input.json`
- [!] `essentia_output.json`
- [!] `essentia_reservoir.json`
- [!] `everfull_urn.json`
- [!] `flesh_block.json`
- [!] `flux_goo.json`
- [!] `flux_scrubber.json`
- [!] `focal_manipulator.json`
- [!] `fortified_glass.json`
- [!] `fortified_glass_pane.json`
- [!] `glowing_crusted_stone.json`
- [!] `golem_builder.json`
- [!] `grass_ambient.json`
- [!] `greatwood_button.json`
- [!] `greatwood_fence.json`
- [!] `greatwood_fence_gate.json`
- [!] `greatwood_leaves.json`
- [!] `greatwood_log.json`
- [!] `greatwood_log_knot.json`
- [!] `greatwood_planks.json`
- [!] `greatwood_pressure_plate.json`
- [!] `greatwood_sapling.json`
- [!] `greatwood_sign.json`
- [!] `greatwood_slab.json`
- [!] `greatwood_stairs.json`
- [!] `greatwood_wall_sign.json`
- [!] `greatwood_wood.json`
- [!] `hex_note_table.json`
- [!] `hungry_chest.json`
- [!] `infused_farmland.json`
- [!] `infused_grain_crop.json`
- [!] `infusion_matrix.json`
- [!] `jar_brain.json`
- [!] `jar_brass.json`
- [!] `jar_gold.json`
- [!] `jar_node.json`
- [!] `jar_normal.json`
- [!] `jar_thaumium.json`
- [!] `jar_void.json`
- [!] `lamp_arcane.json`
- [!] `lamp_fertility.json`
- [!] `lamp_growth.json`
- [!] `levitator.json`
- [!] `matrix_cost.json`
- [!] `matrix_speed.json`
- [!] `necromancy_tablet.json`
- [!] `nightshade_bush.json`
- [!] `nitor_black.json`
- [!] `nitor_blue.json`
- [!] `nitor_brown.json`
- [!] `nitor_cyan.json`
- [!] `nitor_gray.json`
- [!] `nitor_green.json`
- [!] `nitor_light_blue.json`
- [!] `nitor_light_gray.json`
- [!] `nitor_lime.json`
- [!] `nitor_magenta.json`
- [!] `nitor_orange.json`
- [!] `nitor_pink.json`
- [!] `nitor_purple.json`
- [!] `nitor_red.json`
- [!] `nitor_white.json`
- [!] `nitor_yellow.json`
- [!] `node_converter.json`
- [!] `node_stabilizer.json`
- [!] `node_stabilizer_advanced.json`
- [!] `node_transducer.json`
- [!] `obsidian_totem.json`
- [!] `pattern_crafter.json`
- [!] `paving_stone.json`
- [!] `paving_stone_barrier.json`
- [!] `paving_stone_travel.json`
- [!] `pedestal_ancient.json`
- [!] `pedestal_arcane.json`
- [!] `pedestal_eldritch.json`
- [!] `porous_stone.json`
- [!] `potion_sprayer.json`
- [!] `potted_cinderpearl.json`
- [!] `potted_greatwood_sapling.json`
- [!] `potted_nightshade_bush.json`
- [!] `potted_shimmerleaf.json`
- [!] `potted_silverwood_sapling.json`
- [!] `potted_vishroom.json`
- [!] `potted_warpwood_sapling.json`
- [!] `quartz_ore.json`
- [!] `recharge_pedestal.json`
- [!] `redstone_relay.json`
- [!] `research_table.json`
- [!] `rift_jar.json`
- [!] `rift_monitor.json`
- [!] `shimmerleaf.json`
- [!] `silverwood_button.json`
- [!] `silverwood_fence.json`
- [!] `silverwood_fence_gate.json`
- [!] `silverwood_leaves.json`
- [!] `silverwood_log.json`
- [!] `silverwood_log_knot.json`
- [!] `silverwood_planks.json`
- [!] `silverwood_pressure_plate.json`
- [!] `silverwood_sapling.json`
- [!] `silverwood_sign.json`
- [!] `silverwood_slab.json`
- [!] `silverwood_stairs.json`
- [!] `silverwood_wall_sign.json`
- [!] `silverwood_wood.json`
- [!] `smelter.json`
- [!] `smelter_aux.json`
- [!] `smelter_thaumium.json`
- [!] `smelter_vent.json`
- [!] `smelter_void.json`
- [!] `spa.json`
- [!] `stabilizer.json`
- [!] `starfield_glass_fracture.json`
- [!] `starfield_glass_mirror.json`
- [!] `starfield_glass_rift.json`
- [!] `table_stone.json`
- [!] `table_wood.json`
- [!] `taint_crust.json`
- [!] `taint_feature.json`
- [!] `taint_fibre.json`
- [!] `taint_geyser.json`
- [!] `taint_log.json`
- [!] `taint_rock.json`
- [!] `taint_soil.json`
- [!] `thaumatorium.json`
- [!] `thaumium_block.json`
- [!] `tube_buffer.json`
- [!] `tube_filter.json`
- [!] `tube_normal.json`
- [!] `tube_oneway.json`
- [!] `tube_restricted.json`
- [!] `tube_valve.json`
- [!] `vis_battery.json`
- [!] `vis_generator.json`
- [!] `vis_relay.json`
- [!] `vishroom.json`
- [!] `visnerite_ore.json`
- [!] `void_metal_block.json`
- [!] `void_siphon.json`
- [!] `warpwood_button.json`
- [!] `warpwood_fence.json`
- [!] `warpwood_fence_gate.json`
- [!] `warpwood_leaves.json`
- [!] `warpwood_log.json`
- [!] `warpwood_log_knot.json`
- [!] `warpwood_planks.json`
- [!] `warpwood_pressure_plate.json`
- [!] `warpwood_sapling.json`
- [!] `warpwood_sign.json`
- [!] `warpwood_slab.json`
- [!] `warpwood_stairs.json`
- [!] `warpwood_wall_sign.json`
- [!] `warpwood_wood.json`

### `src\main\resources\data\arcaneresearch\recipes\arcane_workbench`

- [!] `activatorrail.json`
- [!] `alembic.json`
- [!] `arcane_ear.json`
- [!] `arcane_lamp.json`
- [!] `arcane_workbench.json`
- [!] `aura_totem.json`
- [!] `banner_black.json`
- [!] `banner_blue.json`
- [!] `banner_brown.json`
- [!] `banner_cyan.json`
- [!] `banner_gray.json`
- [!] `banner_green.json`
- [!] `banner_light_blue.json`
- [!] `banner_light_gray.json`
- [!] `banner_lime.json`
- [!] `banner_magenta.json`
- [!] `banner_orange.json`
- [!] `banner_pink.json`
- [!] `banner_purple.json`
- [!] `banner_red.json`
- [!] `banner_white.json`
- [!] `banner_yellow.json`
- [!] `bellows.json`
- [!] `bone_bow.json`
- [!] `brain_box.json`
- [!] `cap_ichor.json`
- [!] `caster_basic.json`
- [!] `centrifuge.json`
- [!] `cloth_boots.json`
- [!] `cloth_chest.json`
- [!] `cloth_legs.json`
- [!] `condenser.json`
- [!] `condenser_lattice.json`
- [!] `crimson_plating.json`
- [!] `crimson_praetor_helm.json`
- [!] `crimson_stained_cloth.json`
- [!] `crucible.json`
- [!] `deconstruction_table.json`
- [!] `dioptra.json`
- [!] `eldritch_eye.json`
- [!] `eldritch_stone.json`
- [!] `enchanted_fabric.json`
- [!] `essentia_transport_input.json`
- [!] `essentia_transport_output.json`
- [!] `filter.json`
- [!] `focus_ender_chest.json`
- [!] `focus_pouch.json`
- [!] `focus_smelt.json`
- [!] `fragment_of_creation.json`
- [!] `funnel.json`
- [!] `goggles.json`
- [!] `golem_module_aggression.json`
- [!] `golem_module_vision.json`
- [!] `grapple_gun.json`
- [!] `grapple_gun_spool.json`
- [!] `grapple_gun_tip.json`
- [!] `hungry_chest.json`
- [!] `ichor_axe.json`
- [!] `ichor_cloth.json`
- [!] `ichor_pick.json`
- [!] `ichor_shovel.json`
- [!] `ichor_sword.json`
- [!] `ichorcloth_boots.json`
- [!] `ichorcloth_chest.json`
- [!] `ichorcloth_helm.json`
- [!] `ichorcloth_legs.json`
- [!] `ichorium.json`
- [!] `infused_seeds_aer.json`
- [!] `infused_seeds_alienis.json`
- [!] `infused_seeds_alkimia.json`
- [!] `infused_seeds_aqua.json`
- [!] `infused_seeds_auram.json`
- [!] `infused_seeds_aversio.json`
- [!] `infused_seeds_bestia.json`
- [!] `infused_seeds_cognitio.json`
- [!] `infused_seeds_desiderium.json`
- [!] `infused_seeds_exanimis.json`
- [!] `infused_seeds_fabrico.json`
- [!] `infused_seeds_gelum.json`
- [!] `infused_seeds_herba.json`
- [!] `infused_seeds_humanus.json`
- [!] `infused_seeds_ignis.json`
- [!] `infused_seeds_instrumentum.json`
- [!] `infused_seeds_lux.json`
- [!] `infused_seeds_machina.json`
- [!] `infused_seeds_metallum.json`
- [!] `infused_seeds_mortuus.json`
- [!] `infused_seeds_motus.json`
- [!] `infused_seeds_ordo.json`
- [!] `infused_seeds_perditio.json`
- [!] `infused_seeds_permutatio.json`
- [!] `infused_seeds_potentia.json`
- [!] `infused_seeds_praecantatio.json`
- [!] `infused_seeds_praemunio.json`
- [!] `infused_seeds_sensus.json`
- [!] `infused_seeds_spiritus.json`
- [!] `infused_seeds_tenebrae.json`
- [!] `infused_seeds_terra.json`
- [!] `infused_seeds_vacuos.json`
- [!] `infused_seeds_victus.json`
- [!] `infused_seeds_vinculum.json`
- [!] `infused_seeds_vitium.json`
- [!] `infused_seeds_vitreus.json`
- [!] `infused_seeds_volatus.json`
- [!] `infusion_matrix.json`
- [!] `inlay.json`
- [!] `jar_brass.json`
- [!] `jar_gold.json`
- [!] `jar_thaumium.json`
- [!] `jar_void.json`
- [!] `levitator.json`
- [!] `magic_funguar.json`
- [!] `matrix_cost.json`
- [!] `matrix_speed.json`
- [!] `mechanism_complex.json`
- [!] `mechanism_simple.json`
- [!] `metal_alchemical.json`
- [!] `metal_alchemical_advanced.json`
- [!] `mind_clockwork.json`
- [!] `mirrored_glass.json`
- [!] `mnemonic_matrix.json`
- [!] `morphic_resonator.json`
- [!] `node_converter.json`
- [!] `node_stabilizer.json`
- [!] `node_transducer.json`
- [!] `pattern_crafter.json`
- [!] `paving_barrier.json`
- [!] `paving_travel.json`
- [!] `pedestal_ancient.json`
- [!] `pedestal_arcane.json`
- [!] `pedestal_eldritch.json`
- [!] `phial_essence.json`
- [!] `portal_scroll.json`
- [!] `potion_sprayer.json`
- [!] `primal_arrow_air.json`
- [!] `primal_arrow_earth.json`
- [!] `primal_arrow_entropy.json`
- [!] `primal_arrow_fire.json`
- [!] `primal_arrow_order.json`
- [!] `primal_arrow_water.json`
- [!] `primal_charm.json`
- [!] `primordial_mote.json`
- [!] `primordial_nodule.json`
- [!] `recharge_pedestal.json`
- [!] `redstone_inlay.json`
- [!] `redstone_relay.json`
- [!] `research_table.json`
- [!] `resonator.json`
- [!] `rift_jar.json`
- [!] `rift_monitor.json`
- [!] `robe_boots.json`
- [!] `robe_chest.json`
- [!] `robe_legs.json`
- [!] `sanity_checker.json`
- [!] `seal_blank.json`
- [!] `shadow_cloth.json`
- [!] `smelter_aux.json`
- [!] `smelter_basic.json`
- [!] `smelter_thaumium.json`
- [!] `smelter_vent.json`
- [!] `smelter_void.json`
- [!] `spa.json`
- [!] `stabilizer.json`
- [!] `summon0.json`
- [!] `thaumic_alloy_plating.json`
- [!] `thaumium_shield.json`
- [!] `thaumometer.json`
- [!] `thaumonomicon_written.json`
- [!] `tube.json`
- [!] `tube_buffer.json`
- [!] `tube_filter.json`
- [!] `tube_oneway.json`
- [!] `tube_restrict.json`
- [!] `tube_valve.json`
- [!] `turret_crossbow.json`
- [!] `turret_crossbow_advanced.json`
- [!] `vis_battery.json`
- [!] `vis_generator.json`
- [!] `vis_relay.json`
- [!] `vis_resonator.json`
- [!] `visnerite_ingot.json`
- [!] `void_blood.json`
- [!] `wand_cap_brass.json`
- [!] `wand_cap_cloth.json`
- [!] `wand_cap_copper.json`
- [!] `wand_cap_crimsoncloth.json`
- [!] `wand_cap_gold.json`
- [!] `wand_cap_iron.json`
- [!] `wand_cap_shadowcloth.json`
- [!] `wand_cap_silver.json`
- [!] `wand_cap_thaumium.json`
- [!] `wand_cap_void.json`
- [!] `wand_rod_blaze_staff.json`
- [!] `wand_rod_bone_staff.json`
- [!] `wand_rod_greatwood.json`
- [!] `wand_rod_greatwood_staff.json`
- [!] `wand_rod_ice_staff.json`
- [!] `wand_rod_obsidian_staff.json`
- [!] `wand_rod_quartz_staff.json`
- [!] `wand_rod_reed_staff.json`
- [!] `wand_rod_silverwood_staff.json`
- [!] `wand_wood_iron.json`
- [!] `wand_workbench.json`
- [!] `warded_jar.json`
- [!] `warp_fertilizer.json`
- [!] `warpwood_staff_core.json`
- [!] `wisp_essence_from_fruit_aer.json`
- [!] `wisp_essence_from_fruit_alienis.json`
- [!] `wisp_essence_from_fruit_alkimia.json`
- [!] `wisp_essence_from_fruit_aqua.json`
- [!] `wisp_essence_from_fruit_auram.json`
- [!] `wisp_essence_from_fruit_aversio.json`
- [!] `wisp_essence_from_fruit_bestia.json`
- [!] `wisp_essence_from_fruit_cognitio.json`
- [!] `wisp_essence_from_fruit_desiderium.json`
- [!] `wisp_essence_from_fruit_exanimis.json`
- [!] `wisp_essence_from_fruit_fabrico.json`
- [!] `wisp_essence_from_fruit_gelum.json`
- [!] `wisp_essence_from_fruit_herba.json`
- [!] `wisp_essence_from_fruit_humanus.json`
- [!] `wisp_essence_from_fruit_ignis.json`
- [!] `wisp_essence_from_fruit_instrumentum.json`
- [!] `wisp_essence_from_fruit_lux.json`
- [!] `wisp_essence_from_fruit_machina.json`
- [!] `wisp_essence_from_fruit_metallum.json`
- [!] `wisp_essence_from_fruit_mortuus.json`
- [!] `wisp_essence_from_fruit_motus.json`
- [!] `wisp_essence_from_fruit_ordo.json`
- [!] `wisp_essence_from_fruit_perditio.json`
- [!] `wisp_essence_from_fruit_permutatio.json`
- [!] `wisp_essence_from_fruit_potentia.json`
- [!] `wisp_essence_from_fruit_praecantatio.json`
- [!] `wisp_essence_from_fruit_praemunio.json`
- [!] `wisp_essence_from_fruit_sensus.json`
- [!] `wisp_essence_from_fruit_spiritus.json`
- [!] `wisp_essence_from_fruit_tenebrae.json`
- [!] `wisp_essence_from_fruit_terra.json`
- [!] `wisp_essence_from_fruit_vacuos.json`
- [!] `wisp_essence_from_fruit_victus.json`
- [!] `wisp_essence_from_fruit_vinculum.json`
- [!] `wisp_essence_from_fruit_vitium.json`
- [!] `wisp_essence_from_fruit_vitreus.json`
- [!] `wisp_essence_from_fruit_volatus.json`
- [!] `workbench_charger.json`

### `src\main\resources\data\arcaneresearch\recipes`

- [!] `chiseled_dark_quartz_block.json`
- [!] `condensed_aer_soul_aspect.json`
- [!] `condensed_alienis_soul_aspect.json`
- [!] `condensed_aqua_soul_aspect.json`
- [!] `condensed_bestia_soul_aspect.json`
- [!] `condensed_exanimis_soul_aspect.json`
- [!] `condensed_gelum_soul_aspect.json`
- [!] `condensed_herba_soul_aspect.json`
- [!] `condensed_humanus_soul_aspect.json`
- [!] `condensed_ignis_soul_aspect.json`
- [!] `condensed_metallum_soul_aspect.json`
- [!] `condensed_motus_soul_aspect.json`
- [!] `condensed_praecantatio_soul_aspect.json`
- [!] `condensed_tenebrae_soul_aspect.json`
- [!] `condensed_terra_soul_aspect.json`
- [!] `condensed_victus_soul_aspect.json`
- [!] `condensed_vitium_soul_aspect.json`
- [!] `condensed_volatus_soul_aspect.json`

### `src\main\resources\data\arcaneresearch\recipes\crafting`

- [!] `amber_block.json`
- [!] `amber_block_from_brick.json`
- [!] `amber_brick.json`
- [!] `amber_brick_button.json`
- [!] `amber_brick_fence.json`
- [!] `amber_brick_pressure_plate.json`
- [!] `amber_brick_slab.json`
- [!] `amber_brick_stairs.json`
- [!] `amber_button.json`
- [!] `amber_fence.json`
- [!] `amber_from_block.json`
- [!] `amber_pressure_plate.json`
- [!] `amber_slab.json`
- [!] `amber_stairs.json`
- [!] `ancient_stone_slab.json`
- [!] `ancient_stone_stairs.json`
- [!] `arcane_ear_toggle.json`
- [!] `arcane_stone.json`
- [!] `arcane_stone_brick.json`
- [!] `arcane_stone_brick_slab.json`
- [!] `arcane_stone_brick_stairs.json`
- [!] `arcane_stone_button.json`
- [!] `arcane_stone_fence.json`
- [!] `arcane_stone_pressure_plate.json`
- [!] `arcane_stone_slab.json`
- [!] `arcane_stone_stairs.json`
- [!] `bauble_amulet.json`
- [!] `bauble_amulet_fancy.json`
- [!] `bauble_girdle.json`
- [!] `bauble_girdle_fancy.json`
- [!] `bauble_ring.json`
- [!] `bauble_ring_fancy.json`
- [!] `brass_block.json`
- [!] `brass_ingot_to_nuggets.json`
- [!] `brass_ingots_from_block.json`
- [!] `brass_nuggets_to_ingot.json`
- [!] `bucket_flux_goo.json`
- [!] `candle_black.json`
- [!] `candle_blue.json`
- [!] `candle_brown.json`
- [!] `candle_cyan.json`
- [!] `candle_gray.json`
- [!] `candle_green.json`
- [!] `candle_light_blue.json`
- [!] `candle_light_gray.json`
- [!] `candle_lime.json`
- [!] `candle_magenta.json`
- [!] `candle_orange.json`
- [!] `candle_pink.json`
- [!] `candle_purple.json`
- [!] `candle_red.json`
- [!] `candle_white.json`
- [!] `candle_white_dye.json`
- [!] `candle_yellow.json`
- [!] `cinderpearl_to_blazepowder.json`
- [!] `copper_ingot_to_nuggets.json`
- [!] `eldritch_stone_slab.json`
- [!] `eldritch_stone_tile.json`
- [!] `flesh_block.json`
- [!] `golem_bell.json`
- [!] `greatwood_button.json`
- [!] `greatwood_fence.json`
- [!] `greatwood_fence_gate.json`
- [!] `greatwood_planks.json`
- [!] `greatwood_pressure_plate.json`
- [!] `greatwood_sign.json`
- [!] `greatwood_slab.json`
- [!] `greatwood_stairs.json`
- [!] `greatwood_wood.json`
- [!] `hollow_dagger.json`
- [!] `jar_brace.json`
- [!] `jar_label.json`
- [!] `jar_label_essentia.json`
- [!] `jar_label_null.json`
- [!] `lead_ingot_to_nuggets.json`
- [!] `nitor_black.json`
- [!] `nitor_blue.json`
- [!] `nitor_brown.json`
- [!] `nitor_cyan.json`
- [!] `nitor_gray.json`
- [!] `nitor_green.json`
- [!] `nitor_light_blue.json`
- [!] `nitor_light_gray.json`
- [!] `nitor_lime.json`
- [!] `nitor_magenta.json`
- [!] `nitor_orange.json`
- [!] `nitor_pink.json`
- [!] `nitor_purple.json`
- [!] `nitor_red.json`
- [!] `nitor_white.json`
- [!] `nitor_yellow.json`
- [!] `phial.json`
- [!] `plate_brass.json`
- [!] `plate_iron.json`
- [!] `plate_thaumium.json`
- [!] `plate_void.json`
- [!] `quartz_nuggets_to_quartz.json`
- [!] `quartz_to_nuggets.json`
- [!] `quicksilver_nuggets_to_quicksilver.json`
- [!] `quicksilver_to_nuggets.json`
- [!] `rotten_flesh_from_block.json`
- [!] `scribing_tools.json`
- [!] `scribing_tools_bottle.json`
- [!] `scribing_tools_refill.json`
- [!] `shadowmetal_axe.json`
- [!] `shadowmetal_hoe.json`
- [!] `shadowmetal_ingot_to_nuggets.json`
- [!] `shadowmetal_nuggets_to_ingot.json`
- [!] `shadowmetal_pickaxe.json`
- [!] `shadowmetal_shovel.json`
- [!] `shadowmetal_sword.json`
- [!] `shimmerleaf_to_quicksilver.json`
- [!] `silver_ingot_to_nuggets.json`
- [!] `silverwood_button.json`
- [!] `silverwood_fence.json`
- [!] `silverwood_fence_gate.json`
- [!] `silverwood_planks.json`
- [!] `silverwood_pressure_plate.json`
- [!] `silverwood_sign.json`
- [!] `silverwood_slab.json`
- [!] `silverwood_stairs.json`
- [!] `silverwood_wood.json`
- [!] `table_stone.json`
- [!] `table_wood.json`
- [!] `thaumium_axe.json`
- [!] `thaumium_block.json`
- [!] `thaumium_boots.json`
- [!] `thaumium_chest.json`
- [!] `thaumium_helm.json`
- [!] `thaumium_hoe.json`
- [!] `thaumium_ingot_to_nuggets.json`
- [!] `thaumium_ingots_from_block.json`
- [!] `thaumium_legs.json`
- [!] `thaumium_nuggets_to_ingot.json`
- [!] `thaumium_pick.json`
- [!] `thaumium_shovel.json`
- [!] `thaumium_sword.json`
- [!] `tin_ingot_to_nuggets.json`
- [!] `triple_meat_treat.json`
- [!] `void_axe.json`
- [!] `void_block.json`
- [!] `void_boots.json`
- [!] `void_chest.json`
- [!] `void_helm.json`
- [!] `void_hoe.json`
- [!] `void_ingot_to_nuggets.json`
- [!] `void_ingots_from_block.json`
- [!] `void_legs.json`
- [!] `void_nuggets_to_ingot.json`
- [!] `void_pick.json`
- [!] `void_shovel.json`
- [!] `void_sword.json`
- [!] `warpwood_button.json`
- [!] `warpwood_fence.json`
- [!] `warpwood_fence_gate.json`
- [!] `warpwood_pressure_plate.json`
- [!] `warpwood_sign.json`
- [!] `warpwood_wand_rod.json`
- [!] `warpwood_wood.json`

### `src\main\resources\data\arcaneresearch\recipes\crucible`

- [!] `alumentum.json`
- [!] `amber.json`
- [!] `bath_salts.json`
- [!] `bottle_taint.json`
- [!] `brass_ingot.json`
- [!] `cluster_cinnabar.json`
- [!] `cluster_copper.json`
- [!] `cluster_gold.json`
- [!] `cluster_iron.json`
- [!] `cluster_lead.json`
- [!] `cluster_silver.json`
- [!] `cluster_tin.json`
- [!] `everfull_urn.json`
- [!] `focus_basic.json`
- [!] `hedge_clay.json`
- [!] `hedge_cobweb.json`
- [!] `hedge_dye.json`
- [!] `hedge_glowstone.json`
- [!] `hedge_gunpowder.json`
- [!] `hedge_lava.json`
- [!] `hedge_slime.json`
- [!] `hedge_string.json`
- [!] `leather.json`
- [!] `liquid_death.json`
- [!] `nitor.json`
- [!] `phial_empty.json`
- [!] `quicksilver.json`
- [!] `sanity_soap.json`
- [!] `seal_breaker_advanced.json`
- [!] `seal_empty.json`
- [!] `seal_empty_advanced.json`
- [!] `seal_fill.json`
- [!] `seal_fill_advanced.json`
- [!] `seal_guard.json`
- [!] `seal_guard_advanced.json`
- [!] `seal_lumber.json`
- [!] `seal_pickup.json`
- [!] `seal_pickup_advanced.json`
- [!] `seal_provider.json`
- [!] `seal_stock.json`
- [!] `seal_use.json`
- [!] `shadowmetal_ingot.json`
- [!] `tainted_unbalanced_shard.json`
- [!] `tallow.json`
- [!] `tallow_candles.json`
- [!] `thaumium_ingot.json`
- [!] `vis_crystal_aer.json`
- [!] `vis_crystal_alienis.json`
- [!] `vis_crystal_alkimia.json`
- [!] `vis_crystal_aqua.json`
- [!] `vis_crystal_auram.json`
- [!] `vis_crystal_aversio.json`
- [!] `vis_crystal_bestia.json`
- [!] `vis_crystal_cognitio.json`
- [!] `vis_crystal_desiderium.json`
- [!] `vis_crystal_exanimis.json`
- [!] `vis_crystal_fabrico.json`
- [!] `vis_crystal_gelum.json`
- [!] `vis_crystal_herba.json`
- [!] `vis_crystal_humanus.json`
- [!] `vis_crystal_ignis.json`
- [!] `vis_crystal_instrumentum.json`
- [!] `vis_crystal_lux.json`
- [!] `vis_crystal_machina.json`
- [!] `vis_crystal_metallum.json`
- [!] `vis_crystal_mortuus.json`
- [!] `vis_crystal_motus.json`
- [!] `vis_crystal_ordo.json`
- [!] `vis_crystal_perditio.json`
- [!] `vis_crystal_permutatio.json`
- [!] `vis_crystal_potentia.json`
- [!] `vis_crystal_praecantatio.json`
- [!] `vis_crystal_praemunio.json`
- [!] `vis_crystal_sensus.json`
- [!] `vis_crystal_spiritus.json`
- [!] `vis_crystal_tenebrae.json`
- [!] `vis_crystal_terra.json`
- [!] `vis_crystal_vacuos.json`
- [!] `vis_crystal_victus.json`
- [!] `vis_crystal_vinculum.json`
- [!] `vis_crystal_vitium.json`
- [!] `vis_crystal_vitreus.json`
- [!] `vis_crystal_volatus.json`
- [!] `vishroom_brown.json`
- [!] `vishroom_red.json`
- [!] `void_ingot.json`
- [!] `void_seed.json`
- [!] `warped_unbalanced_shard.json`
- [!] `zombie_brain.json`

### `src\main\resources\data\arcaneresearch\recipes`

- [!] `dark_quartz_block.json`
- [!] `dark_quartz_button.json`
- [!] `dark_quartz_fence.json`
- [!] `dark_quartz_from_charcoal.json`
- [!] `dark_quartz_from_coal.json`
- [!] `dark_quartz_pillar.json`
- [!] `dark_quartz_pressure_plate.json`
- [!] `dark_quartz_slab.json`
- [!] `dark_quartz_stairs.json`
- [!] `discovered_table.json`
- [!] `fortified_glass.json`
- [!] `fortified_glass_pane.json`

### `src\main\resources\data\arcaneresearch\recipes\infusion`

- [!] `arcane_bore.json`
- [!] `autocaster.json`
- [!] `biothaumic_mind.json`
- [!] `block_talisman.json`
- [!] `blood_sword.json`
- [!] `causality_collapser.json`
- [!] `charm_undying.json`
- [!] `cleansing_talisman.json`
- [!] `cloud_ring.json`
- [!] `crimson_cult_blade.json`
- [!] `crystal_cluster_air.json`
- [!] `crystal_cluster_earth.json`
- [!] `crystal_cluster_entropy.json`
- [!] `crystal_cluster_fire.json`
- [!] `crystal_cluster_flux.json`
- [!] `crystal_cluster_order.json`
- [!] `crystal_cluster_water.json`
- [!] `curiosity_band.json`
- [!] `elemental_axe.json`
- [!] `elemental_hoe.json`
- [!] `elemental_pick.json`
- [!] `elemental_shovel.json`
- [!] `elemental_sword.json`
- [!] `focus_advanced.json`
- [!] `focus_deflect.json`
- [!] `focus_dislocation.json`
- [!] `focus_flight.json`
- [!] `focus_greater.json`
- [!] `focus_heal.json`
- [!] `focus_lumos.json`
- [!] `focus_mage_mace.json`
- [!] `focus_shadowbeam.json`
- [!] `focus_taint_swarm.json`
- [!] `focus_telekinesis.json`
- [!] `focus_vis_shard.json`
- [!] `focus_xp_drain.json`
- [!] `fortress_chest.json`
- [!] `fortress_helm.json`
- [!] `fortress_legs.json`
- [!] `hand_mirror.json`
- [!] `helm_goggles.json`
- [!] `ichor.json`
- [!] `ichor_axe_gem.json`
- [!] `ichor_pick_gem.json`
- [!] `ichor_shovel_gem.json`
- [!] `ichor_sword_gem.json`
- [!] `ichorcloth_boots_gem.json`
- [!] `ichorcloth_chest_gem.json`
- [!] `ichorcloth_helm_gem.json`
- [!] `ichorcloth_legs_gem.json`
- [!] `infused_seeds_aer.json`
- [!] `infused_seeds_alienis.json`
- [!] `infused_seeds_alkimia.json`
- [!] `infused_seeds_aqua.json`
- [!] `infused_seeds_auram.json`
- [!] `infused_seeds_aversio.json`
- [!] `infused_seeds_bestia.json`
- [!] `infused_seeds_cognitio.json`
- [!] `infused_seeds_desiderium.json`
- [!] `infused_seeds_exanimis.json`
- [!] `infused_seeds_fabrico.json`
- [!] `infused_seeds_gelum.json`
- [!] `infused_seeds_herba.json`
- [!] `infused_seeds_humanus.json`
- [!] `infused_seeds_ignis.json`
- [!] `infused_seeds_instrumentum.json`
- [!] `infused_seeds_lux.json`
- [!] `infused_seeds_machina.json`
- [!] `infused_seeds_metallum.json`
- [!] `infused_seeds_mortuus.json`
- [!] `infused_seeds_motus.json`
- [!] `infused_seeds_ordo.json`
- [!] `infused_seeds_perditio.json`
- [!] `infused_seeds_permutatio.json`
- [!] `infused_seeds_potentia.json`
- [!] `infused_seeds_praecantatio.json`
- [!] `infused_seeds_praemunio.json`
- [!] `infused_seeds_sensus.json`
- [!] `infused_seeds_spiritus.json`
- [!] `infused_seeds_tenebrae.json`
- [!] `infused_seeds_terra.json`
- [!] `infused_seeds_vacuos.json`
- [!] `infused_seeds_victus.json`
- [!] `infused_seeds_vinculum.json`
- [!] `infused_seeds_vitium.json`
- [!] `infused_seeds_vitreus.json`
- [!] `infused_seeds_volatus.json`
- [!] `jar_brain.json`
- [!] `lamp_fertility.json`
- [!] `lamp_growth.json`
- [!] `lumos_ring.json`
- [!] `mask_angry_ghost.json`
- [!] `mask_grinning_devil.json`
- [!] `mask_sipping_fiend.json`
- [!] `mirror.json`
- [!] `mirror_essentia.json`
- [!] `node_stabilizer_advanced.json`
- [!] `primal_crusher.json`
- [!] `rift_mover_input.json`
- [!] `rift_mover_output.json`
- [!] `rod_ichorcloth.json`
- [!] `rod_warpwood.json`
- [!] `rod_warpwood_staff.json`
- [!] `runic_amulet.json`
- [!] `runic_amulet_emergency.json`
- [!] `runic_girdle.json`
- [!] `runic_girdle_kinetic.json`
- [!] `runic_ring.json`
- [!] `runic_ring_charged.json`
- [!] `runic_ring_regen.json`
- [!] `seal_breaker.json`
- [!] `seal_butcher.json`
- [!] `seal_harvest.json`
- [!] `shadowfortress_chestplate.json`
- [!] `shadowfortress_helmet.json`
- [!] `shadowfortress_leggings.json`
- [!] `shard_of_creation.json`
- [!] `summon_infused_aer.json`
- [!] `summon_infused_alienis.json`
- [!] `summon_infused_aqua.json`
- [!] `summon_infused_bestia.json`
- [!] `summon_infused_corpus.json`
- [!] `summon_infused_exanimis.json`
- [!] `summon_infused_humanus.json`
- [!] `summon_infused_ignis.json`
- [!] `summon_infused_iter.json`
- [!] `summon_infused_limus.json`
- [!] `summon_infused_messis.json`
- [!] `summon_infused_metallum.json`
- [!] `summon_infused_pannus.json`
- [!] `summon_infused_praecantatio.json`
- [!] `summon_infused_terra.json`
- [!] `summon_infused_venenum.json`
- [!] `summon_infused_volatus.json`
- [!] `thaumium_boots.json`
- [!] `thaumium_chest.json`
- [!] `thaumium_helm.json`
- [!] `thaumium_legs.json`
- [!] `thaumium_sword.json`
- [!] `traveller_boots.json`
- [!] `verdant_charm.json`
- [!] `verdant_charm_life.json`
- [!] `verdant_charm_sustain.json`
- [!] `verdant_heart.json`
- [!] `verdant_heart_life.json`
- [!] `verdant_heart_sustain.json`
- [!] `vis_amulet.json`
- [!] `void_axe.json`
- [!] `void_boots.json`
- [!] `void_chest.json`
- [!] `void_helm.json`
- [!] `void_hoe.json`
- [!] `void_legs.json`
- [!] `void_pick.json`
- [!] `void_robe_chest.json`
- [!] `void_robe_helm.json`
- [!] `void_robe_legs.json`
- [!] `void_shield.json`
- [!] `void_shovel.json`
- [!] `void_siphon.json`
- [!] `void_sword.json`
- [!] `voidfortress_chestplate.json`
- [!] `voidfortress_helmet.json`
- [!] `voidfortress_leggings.json`
- [!] `voidseer_charm.json`
- [!] `voidseer_pearl.json`
- [!] `wand_cap_shadowmetal.json`
- [!] `wand_focus_builder.json`
- [!] `wand_focus_excavation.json`
- [!] `wand_focus_fire.json`
- [!] `wand_focus_frost.json`
- [!] `wand_focus_grapple.json`
- [!] `wand_focus_hellbat.json`
- [!] `wand_focus_hole.json`
- [!] `wand_focus_pech.json`
- [!] `wand_focus_primal.json`
- [!] `wand_focus_shard.json`
- [!] `wand_focus_shock.json`
- [!] `wand_focus_trade.json`
- [!] `wand_focus_warding.json`
- [!] `wand_rod_blaze.json`
- [!] `wand_rod_bone.json`
- [!] `wand_rod_ice.json`
- [!] `wand_rod_obsidian.json`
- [!] `wand_rod_primal_staff.json`
- [!] `wand_rod_quartz.json`
- [!] `wand_rod_reed.json`
- [!] `wand_rod_silverwood.json`
- [!] `xp_talisman.json`

### `src\main\resources\data\arcaneresearch\recipes\infusion_enchantment`

- [!] `ie_arcing.json`
- [!] `ie_burrowing.json`
- [!] `ie_collector.json`
- [!] `ie_destructive.json`
- [!] `ie_essence.json`
- [!] `ie_lamplight.json`
- [!] `ie_refining.json`
- [!] `ie_sounding.json`

### `src\main\resources\data\arcaneresearch\recipes`

- [!] `salis_mundus.json`

### `src\main\resources\data\arcaneresearch\recipes\smelting`

- [!] `log_greatwood.json`
- [!] `log_silverwood.json`
- [!] `ore_amber.json`
- [!] `ore_amber_deepslate.json`
- [!] `ore_cinnabar.json`
- [!] `ore_cinnabar_deepslate.json`
- [!] `ore_quartz.json`
- [!] `ore_quartz_deepslate.json`

### `src\main\resources\data\arcaneresearch\recipes`

- [!] `starfield_glass_fracture.json`
- [!] `starfield_glass_mirror.json`
- [!] `starfield_glass_rift.json`

### `src\main\resources\data\arcaneresearch\recipes\stonecutting`

- [!] `amber_brick_slab_from_amber_brick_stonecutting.json`
- [!] `amber_brick_stairs_from_amber_brick_stonecutting.json`
- [!] `amber_slab_from_amber_block_stonecutting.json`
- [!] `amber_stairs_from_amber_block_stonecutting.json`
- [!] `ancient_stone_slab_from_ancient_stone_stonecutting.json`
- [!] `ancient_stone_stairs_from_ancient_stone_stonecutting.json`
- [!] `arcane_stone_brick_from_arcane_stone_stonecutting.json`
- [!] `arcane_stone_brick_slab_from_arcane_stone_brick_stonecutting.json`
- [!] `arcane_stone_brick_slab_from_arcane_stone_stonecutting.json`
- [!] `arcane_stone_brick_stairs_from_arcane_stone_brick_stonecutting.json`
- [!] `arcane_stone_brick_stairs_from_arcane_stone_stonecutting.json`
- [!] `arcane_stone_slab_from_arcane_stone_stonecutting.json`
- [!] `arcane_stone_stairs_from_arcane_stone_stonecutting.json`
- [!] `chiseled_dark_quartz_block_from_dark_quartz_block_stonecutting.json`
- [!] `dark_quartz_pillar_from_dark_quartz_block_stonecutting.json`
- [!] `dark_quartz_slab_from_dark_quartz_block_stonecutting.json`
- [!] `dark_quartz_stairs_from_dark_quartz_block_stonecutting.json`
- [!] `eldritch_stone_slab_from_eldritch_stone_tile_stonecutting.json`
- [!] `eldritch_stone_tile_from_eldritch_stone_stonecutting.json`

### `src\main\resources\data\arcaneresearch\structures`

- [!] `eldritch_altar_structure.nbt`
- [!] `mound.nbt`
- [!] `tower.nbt`

### `src\main\resources\data\arcaneresearch\tags\blocks`

- [!] `ancient_stone.json`
- [!] `arcane_stone.json`
- [!] `banners.json`
- [!] `candles.json`
- [!] `crystals.json`
- [!] `jars.json`
- [!] `lamps.json`
- [!] `leaves.json`
- [!] `logs.json`
- [!] `metal_blocks.json`
- [!] `nitor.json`
- [!] `no_crystal_support.json`
- [!] `ores.json`
- [!] `pedestals.json`
- [!] `planks.json`
- [!] `saplings.json`
- [!] `tubes.json`

### `src\main\resources\data\arcaneresearch\tags\items`

- [!] `candles.json`
- [!] `clusters.json`
- [!] `dimension_shards.json`
- [!] `ingots.json`
- [!] `nitor.json`
- [!] `nuggets.json`
- [!] `plates.json`

### `src\main\resources\data\arcaneresearch\tags\items\tools`

- [!] `axes.json`
- [!] `hoes.json`
- [!] `pickaxes.json`
- [!] `shovels.json`
- [!] `swords.json`

### `src\main\resources\data\arcaneresearch\tags\worldgen\biome`

- [x] `biome_blacklist.json`
- [x] `dimension_blacklist.json`
- [x] `greatwood_common.json`
- [x] `greatwood_nest.json`

### `src\main\resources\data\arcaneresearch\tags\worldgen\biome\has_structure`

- [x] `eldritch_altar.json`

### `src\main\resources\data\arcaneresearch\tags\worldgen\biome`

- [x] `is_arcaneresearch.json`
- [x] `is_magical.json`
- [x] `is_spooky.json`
- [x] `is_tainted.json`

### `src\main\resources\data\arcaneresearch\worldgen\biome`

- [ ] `eerie.json`
- [ ] `eldritch.json`
- [ ] `magical_forest.json`
- [ ] `outer_lands.json`
- [ ] `taint.json`

### `src\main\resources\data\arcaneresearch\worldgen\configured_feature`

- [!] `aura_node.json`
- [!] `big_greatwood_tree.json`
- [!] `big_magic_tree.json`
- [!] `big_silverwood_tree.json`
- [!] `cinderpearl_patch.json`
- [!] `crystal.json`
- [!] `crystal_ender.json`
- [!] `crystal_nether.json`
- [!] `cultist_portal.json`
- [!] `eldritch_altar.json`
- [!] `grass_ambient_patch.json`
- [!] `greatwood_nest.json`
- [!] `greatwood_tree.json`
- [!] `hilltop_stones.json`
- [!] `magic_trees.json`
- [!] `maze_room.json`
- [!] `mossy_cobble_blob.json`
- [!] `mound.json`
- [!] `nightshade_patch.json`
- [!] `no_op.json`
- [!] `obsidian_totem.json`
- [!] `ore_amber.json`
- [!] `ore_cinnabar.json`
- [!] `ore_quartz.json`
- [!] `ore_visnerite.json`
- [!] `silverwood_tree.json`
- [!] `silverwood_tree_from_sapling.json`
- [!] `vishroom_patch.json`
- [!] `vishroom_patch_sparse.json`
- [!] `warpwood_tree.json`

### `src\main\resources\data\arcaneresearch\worldgen\placed_feature`

- [x] `aura_node.json`
- [x] `big_magic_tree.json`
- [x] `big_silverwood_tree.json`
- [ ] `brown_mushroom_magical.json`
- [x] `cinderpearl_patch.json`
- [x] `crystal.json`
- [ ] `crystal_ender.json`
- [ ] `crystal_nether.json`
- [x] `cultist_portal.json`
- [x] `eldritch_altar.json`
- [x] `flowers_eerie.json`
- [x] `flowers_eldritch.json`
- [x] `flowers_magical.json`
- [x] `grass_ambient_patch.json`
- [ ] `grass_eerie.json`
- [ ] `grass_eldritch.json`
- [ ] `grass_magical.json`
- [x] `greatwood_nest.json`
- [ ] `greatwood_tree.json`
- [ ] `greatwood_tree_common.json`
- [ ] `greatwood_tree_magical.json`
- [x] `hilltop_stones.json`
- [x] `huge_brown_mushroom.json`
- [x] `huge_red_mushroom.json`
- [ ] `magic_trees.json`
- [x] `maze_room.json`
- [x] `mossy_cobble_blob.json`
- [x] `mound.json`
- [ ] `nightshade_patch.json`
- [x] `obsidian_totem.json`
- [x] `ore_amber.json`
- [x] `ore_cinnabar.json`
- [x] `ore_quartz.json`
- [x] `ore_visnerite.json`
- [ ] `red_mushroom_magical.json`
- [ ] `silverwood_tree.json`
- [ ] `trees_eerie.json`
- [ ] `trees_normal_magical.json`
- [x] `vishroom_patch.json`
- [x] `vishroom_patch_magical.json`
- [x] `vishroom_surface_patch.json`
- [x] `vishroom_surface_patch_magical.json`
- [ ] `warpwood_tree.json`

### `src\main\resources\data\arcaneresearch\worldgen\structure`

- [x] `aura_node.json`
- [x] `barrow.json`
- [x] `big_silverwood_tree.json`
- [x] `cultist_portal.json`
- [x] `eldritch_altar.json`
- [x] `greatwood_nest.json`
- [x] `hilltop_stones.json`
- [x] `maze_room.json`
- [x] `ruined_tower.json`

### `src\main\resources\data\arcaneresearch\worldgen\structure_set`

- [x] `aura_nodes.json`
- [x] `barrow.json`
- [x] `cultist_portal.json`
- [x] `eldritch_altar.json`
- [x] `greatwood_nest.json`
- [x] `hilltop_stones.json`
- [x] `magical_trees.json`
- [x] `maze_room.json`
- [x] `ruined_tower.json`

### `src\main\resources\data\arcaneresearch\worldgen\template_pool`

- [x] `ruined_tower.json`

### `src\main\resources\data\curios\tags\items`

- [!] `belt.json`
- [!] `charm.json`
- [!] `head.json`
- [!] `necklace.json`
- [!] `ring.json`

### `src\main\resources\data\forge\loot_modifiers`

- [!] `global_loot_modifiers.json`

### `src\main\resources\data\forge\tags\blocks`

- [!] `bookshelves.json`
- [!] `glass.json`
- [!] `glass_panes.json`
- [!] `ores.json`

### `src\main\resources\data\forge\tags\blocks\ores`

- [!] `amber.json`
- [!] `cinnabar.json`
- [!] `quartz.json`
- [!] `visnerite.json`

### `src\main\resources\data\forge\tags\blocks\ores_in_ground`

- [!] `deepslate.json`
- [!] `netherrack.json`
- [!] `stone.json`

### `src\main\resources\data\forge\tags\blocks`

- [!] `storage_blocks.json`

### `src\main\resources\data\forge\tags\blocks\storage_blocks`

- [!] `brass.json`
- [!] `thaumium.json`
- [!] `void_metal.json`

### `src\main\resources\data\forge\tags\blocks`

- [!] `workbench.json`

### `src\main\resources\data\forge\tags\items\clusters`

- [!] `cinnabar.json`
- [!] `copper.json`
- [!] `gold.json`
- [!] `iron.json`
- [!] `lead.json`
- [!] `quartz.json`
- [!] `silver.json`
- [!] `tin.json`

### `src\main\resources\data\forge\tags\items\gems`

- [!] `amber.json`

### `src\main\resources\data\forge\tags\items`

- [!] `glass.json`
- [!] `glass_panes.json`
- [!] `ingots.json`

### `src\main\resources\data\forge\tags\items\ingots`

- [!] `brass.json`
- [!] `thaumium.json`
- [!] `void_metal.json`

### `src\main\resources\data\forge\tags\items`

- [!] `nuggets.json`

### `src\main\resources\data\forge\tags\items\nuggets`

- [!] `brass.json`
- [!] `copper.json`
- [!] `iron.json`
- [!] `lead.json`
- [!] `meat.json`
- [!] `quartz.json`
- [!] `quicksilver.json`
- [!] `rareearth.json`
- [!] `silver.json`
- [!] `thaumium.json`
- [!] `tin.json`
- [!] `void_metal.json`

### `src\main\resources\data\forge\tags\items`

- [!] `ores.json`

### `src\main\resources\data\forge\tags\items\ores`

- [!] `amber.json`
- [!] `cinnabar.json`
- [!] `quartz.json`
- [!] `visnerite.json`

### `src\main\resources\data\forge\tags\items\ores_in_ground`

- [!] `deepslate.json`
- [!] `netherrack.json`
- [!] `stone.json`

### `src\main\resources\data\forge\tags\items`

- [!] `plates.json`

### `src\main\resources\data\forge\tags\items\plates`

- [!] `brass.json`
- [!] `iron.json`
- [!] `thaumium.json`
- [!] `void.json`

### `src\main\resources\data\forge\tags\items\storage_blocks`

- [!] `brass.json`
- [!] `thaumium.json`
- [!] `void_metal.json`

### `src\main\resources\data\forge\tags\items\tools`

- [!] `shields.json`

### `src\main\resources\data\minecraft\recipes`

- [!] `amber_ore_smelting.json`
- [!] `cinnabar_ore_smelting.json`
- [!] `cluster_cinnabar_smelting.json`
- [!] `cluster_gold_smelting.json`
- [!] `cluster_iron_smelting.json`
- [!] `cluster_quartz_smelting.json`
- [!] `deepslate_amber_ore_smelting.json`
- [!] `deepslate_cinnabar_ore_smelting.json`
- [!] `deepslate_quartz_ore_smelting.json`
- [!] `quartz_ore_smelting.json`

### `src\main\resources\data\minecraft\tags\blocks`

- [!] `beacon_base_blocks.json`
- [!] `buttons.json`
- [!] `fence_gates.json`
- [!] `fences.json`
- [!] `flowers.json`
- [!] `leaves.json`
- [!] `logs.json`
- [!] `logs_that_burn.json`

### `src\main\resources\data\minecraft\tags\blocks\mineable`

- [!] `axe.json`
- [!] `hoe.json`
- [!] `pickaxe.json`
- [!] `shovel.json`

### `src\main\resources\data\minecraft\tags\blocks`

- [!] `needs_iron_tool.json`
- [!] `needs_stone_tool.json`

### `src\main\resources\data\minecraft\tags\blocks\ores_in_ground`

- [!] `deepslate.json`
- [!] `netherrack.json`
- [!] `stone.json`

### `src\main\resources\data\minecraft\tags\blocks`

- [!] `planks.json`
- [!] `pressure_plates.json`
- [!] `rails.json`
- [!] `saplings.json`
- [!] `slabs.json`
- [!] `small_flowers.json`
- [!] `stairs.json`
- [!] `standing_signs.json`
- [!] `stone_buttons.json`
- [!] `stone_pressure_plates.json`
- [!] `wall_signs.json`
- [!] `wooden_buttons.json`
- [!] `wooden_fences.json`
- [!] `wooden_pressure_plates.json`
- [!] `wooden_slabs.json`
- [!] `wooden_stairs.json`

### `src\main\resources\data\minecraft\tags\damage_type`

- [x] `bypasses_armor.json`
- [x] `witch_resistant_to.json`

### `src\main\resources\data\minecraft\tags\items`

- [!] `buttons.json`
- [!] `fence_gates.json`
- [!] `fences.json`
- [!] `flowers.json`
- [!] `leaves.json`
- [!] `logs.json`
- [!] `logs_that_burn.json`
- [!] `planks.json`
- [!] `pressure_plates.json`
- [!] `rails.json`
- [!] `saplings.json`
- [!] `signs.json`
- [!] `slabs.json`
- [!] `small_flowers.json`
- [!] `stairs.json`
- [!] `stone_buttons.json`
- [!] `stone_pressure_plates.json`
- [!] `wooden_buttons.json`
- [!] `wooden_fences.json`
- [!] `wooden_pressure_plates.json`
- [!] `wooden_slabs.json`
- [!] `wooden_stairs.json`

### `src\main\resources\data\minecraft\tags\worldgen\biome`

- [x] `is_overworld.json`

### `src\main\resources\data\minecraft\worldgen\noise_settings`

- [ ] `overworld.json`

### `src\main\resources\data\minecraft\worldgen\world_preset`

- [!] `amplified.json`
- [!] `large_biomes.json`
- [!] `normal.json`

### `src\main\resources`

- [!] `mcmod.info`
- [ ] `pack.mcmeta`

## Шаблоны (main) (1)


### `src\main\templates\META-INF`

- [!] `mods.toml`

## Тесты (123)


### `src\test\java\arcaneresearch\api\aspects`

- [x] `AspectHelperCapAndCullTest.java`
- [x] `AspectListCodecTest.java`
- [x] `AspectListTest.java`
- [ ] `AspectLookupRulesTest.java`
- [x] `AspectRegistryTest.java`
- [x] `EntityTagRulesTest.java`

### `src\test\java\arcaneresearch\api\capabilities`

- [x] `RiftJarTest.java`

### `src\test\java\arcaneresearch\api\crit`

- [x] `CriticalStatsTest.java`

### `src\test\java\arcaneresearch\api\golems\parts`

- [x] `GolemPartRegistryTest.java`

### `src\test\java\arcaneresearch\api\lifesteal`

- [x] `LifestealStatsTest.java`

### `src\test\java\arcaneresearch\api\research\knowledge`

- [ ] `KnowledgeDataSerializerTest.java`
- [x] `KnowledgeKeyTest.java`
- [x] `PlayerKnowledgeDataTest.java`

### `src\test\java\arcaneresearch\api\wands`

- [ ] `WandContractTest.java`

### `src\test\java\arcaneresearch\client\renderers`

- [x] `DeconstructionTablePlacementTest.java`
- [x] `JarLabelPoseTest.java`

### `src\test\java\arcaneresearch\client\renderers\item`

- [x] `JarItemLabelSideTest.java`
- [ ] `JarItemQuadsTest.java`
- [x] `JarLabelPlacementTest.java`

### `src\test\java\arcaneresearch\common\blocks\essentia`

- [x] `JarFacingTest.java`

### `src\test\java\arcaneresearch\common\config`

- [x] `ConfigDefaultsTest.java`

### `src\test\java\arcaneresearch\common\golems`

- [x] `GolemDataCodecTest.java`

### `src\test\java\arcaneresearch\common\golems\ai`

- [x] `TargetingRulesTest.java`

### `src\test\java\arcaneresearch\common\items`

- [x] `FluxGooBucketRulesTest.java`

### `src\test\java\arcaneresearch\common\items\consumables`

- [x] `AlumentumRulesTest.java`
- [x] `SanitySoapRulesTest.java`

### `src\test\java\arcaneresearch\common\lib\crafting`

- [x] `ArcaneWandRecipeTest.java`
- [x] `AspectTagRulesTest.java`
- [x] `CrucibleMatchTest.java`
- [x] `EnchantmentAspectRulesTest.java`
- [x] `InfusionStabilityRulesTest.java`
- [x] `JeiAspectSourcesSimulationBenchmarkTest.java`
- [x] `JeiAspectSourcesSimulationTest.java`

### `src\test\java\arcaneresearch\common\lib\events`

- [x] `EssentiaRoutingTest.java`

### `src\test\java\arcaneresearch\common\lib\liquid`

- [x] `LiquidAspectRulesTest.java`

### `src\test\java\arcaneresearch\common\lib\potions`

- [ ] `PotionLifeLeachTest.java`

### `src\test\java\arcaneresearch\common\lib\research`

- [x] `KnowledgeFragmentDropsTest.java`
- [x] `ResearchGraphTraversalTest.java`
- [x] `ResearchKeyRulesTest.java`
- [x] `WrittenBookRulesTest.java`

### `src\test\java\arcaneresearch\common\lib\utils`

- [x] `CreativeHelperTest.java`
- [x] `HexUtilsTest.java`
- [x] `RandomItemChooserTest.java`
- [x] `WarpRulesTest.java`
- [x] `WarpVisionRulesTest.java`

### `src\test\java\arcaneresearch\common\lib\warp`

- [x] `WarpOutcomeTableTest.java`

### `src\test\java\arcaneresearch\common\tiles\aura`

- [ ] `TileJarNodeTest.java`

### `src\test\java\arcaneresearch\common\tiles\crafting`

- [ ] `CrucibleNbtRulesTest.java`
- [x] `CrucibleRenderRulesTest.java`
- [x] `CrucibleRulesTest.java`
- [x] `CrucibleSimulationTest.java`
- [ ] `CrucibleWiringTest.java`
- [x] `DeconstructionRulesTest.java`
- [x] `RecipeCatalogResolverTest.java`
- [x] `ThaumatoriumFlowTest.java`
- [ ] `ThaumatoriumPacketTest.java`
- [x] `ThaumatoriumRulesTest.java`
- [ ] `ThaumatoriumWiringTest.java`

### `src\test\java\arcaneresearch\common\tiles\devices`

- [x] `RechargePedestalTest.java`

### `src\test\java\arcaneresearch\common\tiles\essentia`

- [ ] `JarAndPhialTest.java`
- [x] `JarBrainRobustnessTest.java`
- [x] `JarBrainRulesTest.java`
- [x] `JarBrainSimulationTest.java`
- [x] `JarBrainTickLogicTest.java`
- [ ] `JarBrainWiringTest.java`
- [ ] `TileJarBrainTest.java`
- [ ] `TubeLogicTest.java`

### `src\test\java\arcaneresearch\common\tiles\misc`

- [ ] `NitorRulesTest.java`

### `src\test\java\arcaneresearch\common\world\aura`

- [x] `AuraStateTest.java`

### `src\test\java\arcaneresearch\common\world\maze`

- [x] `CellLocTest.java`
- [x] `CellTest.java`
- [x] `MazeGeneratorTest.java`
- [x] `OuterLandsGenerationTest.java`

### `src\test\java\arcaneresearch\compat\jei\aspect`

- [ ] `AspectSourcesCategoryWiringTest.java`

### `src\test\java\arcaneresearch\debug`

- [x] `ArcaneLoggerTest.java`
- [x] `DebugSessionTest.java`
- [x] `LogLevelTest.java`
- [x] `ProfileCategoryTest.java`

### `src\test\java\arcaneresearch\discovered\scan`

- [x] `MsgStudyRewardTest.java`
- [x] `ScanTargetsTest.java`
- [x] `WalletMathTest.java`

### `src\test\java\arcaneresearch\discovered\table`

- [x] `HexResearchGameTest.java`
- [x] `HexUtilsTest.java`

### `src\test\java\arcaneresearch\gui`

- [ ] `GuiBlockEntityWiringTest.java`
- [ ] `GuiSources.java`
- [ ] `RecipeTooltipTest.java`
- [ ] `ResearchBrowserRenderTest.java`
- [x] `ResearchPageOverlayOrderTest.java`

### `src\test\java\arcaneresearch\lib`

- [x] `IntersectTest.java`
- [x] `MatrixMeasurementsTest.java`

### `src\test\java\arcaneresearch\lib\math`

- [x] `MathHelperTest.java`

### `src\test\java\arcaneresearch\lib\render\uv`

- [x] `UVTransformationsTest.java`

### `src\test\java\arcaneresearch\lib\vec`

- [x] `CuboidMeasurementsTest.java`
- [x] `QuatTest.java`
- [ ] `Rectangle4iTest.java`

### `src\test\java\arcaneresearch\message\api`

- [x] `StoryMessageTest.java`

### `src\test\java\arcaneresearch\nbt`

- [ ] `EnergizedNodeSyncTest.java`
- [ ] `NbtWiringTest.java`

### `src\test\java\arcaneresearch\network`

- [ ] `PacketSerializationTest.java`

### `src\test\java\arcaneresearch\render`

- [ ] `RenderSources.java`
- [ ] `RendererWiringTest.java`
- [ ] `ShaderResourcesTest.java`

### `src\test\java\arcaneresearch\resources`

- [x] `AspectsResourcesTest.java`
- [ ] `CrucibleResourcesTest.java`
- [ ] `DataResourcesTest.java`
- [ ] `InfusedGrainIngredientResourcesTest.java`
- [ ] `InfusionRecipeResourcesTest.java`
- [ ] `JsonResourcesTest.java`
- [x] `LangResourcesTest.java`
- [x] `LocalizationResourcesTest.java`
- [ ] `MixinConfigTest.java`
- [ ] `ModelResourcesTest.java`
- [ ] `RecipeResourcesDetailTest.java`
- [x] `ResearchGraphResourcesTest.java`
- [x] `ResourceFiles.java`
- [x] `SoundResourcesTest.java`
- [ ] `ThaumatoriumResourcesTest.java`
- [ ] `ThaumonomiconResourcesTest.java`
- [x] `TheorycraftRegistryTest.java`
- [ ] `WardingPortResourcesTest.java`
- [ ] `WorldgenResourcesTest.java`

### `src\test\java\arcaneresearch\wards`

- [x] `WardDataTest.java`
- [x] `WardRenderMappingTest.java`

## Конфигурация (11)


### ``

- [ ] `.gitignore`
- [!] `.project`
- [ ] `build.gradle`
- [ ] `gradle.properties`

### `gradle\wrapper`

- [ ] `gradle-wrapper.jar`
- [ ] `gradle-wrapper.properties`

### ``

- [ ] `gradlew`
- [ ] `gradlew.bat`

### `ingametest`

- [!] `default_3x3x3.snbt`
- [!] `warp_arena.snbt`

### ``

- [ ] `settings.gradle`

## Файлы только в 26.4 (2291)

Этих файлов нет в 1.20.1. Каждый нужно проверить: оставить (порт добавил необходимое) или убрать (лишний).


### ``

- [-] `.gitattributes`

### `ingametest\data\arcaneresearch\structure`

- [-] `default_3x3x3.snbt`
- [-] `warp_arena.snbt`

### `src\main\java\arcaneresearch\api\event`

- [-] `ModEventBus.java`

### `src\main\java\arcaneresearch\client`

- [-] `ClientModEntrypoint.java`

### `src\main\java\arcaneresearch\client\fx`

- [-] `LegacyVertexAdapter.java`
- [-] `LegacyVertexConsumer.java`
- [-] `ParticleRenderType.java`

### `src\main\java\arcaneresearch\client\itemmodel`

- [-] `ItemModelProperties.java`
- [-] `ItemModelPropertyTypes.java`

### `src\main\java\arcaneresearch\client\renderers\compat`

- [-] `ARBlockEntityRenderState.java`
- [-] `AREntityModel.java`
- [-] `AREntityRenderState.java`
- [-] `ARHumanoidRenderState.java`
- [-] `ARItemRenderHelper.java`
- [-] `ARLivingEntityRenderState.java`
- [-] `MultiBufferSource.java`
- [-] `RecordingVertexConsumer.java`

### `src\main\java\arcaneresearch\client\renderers\model`

- [-] `ConnectedGlassModelEvents.java`

### `src\main\java\arcaneresearch\client\tint`

- [-] `ItemTintSourceTypes.java`
- [-] `ItemTints.java`

### `src\main\java\arcaneresearch\common\blocks`

- [-] `ClientBlockExtensions.java`

### `src\main\java\arcaneresearch\common\blocks\crafting`

- [-] `ResearchTableClientFx.java`

### `src\main\java\arcaneresearch\common\items`

- [-] `EquipmentHelper.java`

### `src\main\java\arcaneresearch\common\items\armor`

- [-] `ArcaneArmorItem.java`
- [-] `ArcaneArmorMaterials.java`
- [-] `ArmorClientExtensions.java`
- [-] `ArmorEquipmentComponents.java`
- [-] `ArmorToggleClient.java`

### `src\main\java\arcaneresearch\common\items\misc`

- [-] `ThaumonomiconClientEvents.java`

### `src\main\java\arcaneresearch\common\lib\client`

- [-] `ClientFx.java`
- [-] `ClientFxHandler.java`
- [-] `GenericParticleData.java`
- [-] `IClientFxHandler.java`

### `src\main\java\arcaneresearch\common\lib\compat`

- [-] `RegistryObject.java`

### `src\main\java\arcaneresearch\common\lib\crafting`

- [-] `JsonRecipeCodec.java`

### `src\main\java\arcaneresearch\common\lib\events`

- [-] `ServerRecipeEvents.java`

### `src\main\java\arcaneresearch\common\lib\network\client`

- [-] `ClientPacketSender.java`

### `src\main\java\arcaneresearch\common\lib\utils`

- [-] `LateComponents.java`
- [-] `RegistrationId.java`
- [-] `WholeTagCodec.java`

### `src\main\java\arcaneresearch\common\tiles`

- [-] `MenuDataProvider.java`
- [-] `TileCapabilities.java`

### `src\main\java\arcaneresearch\common\world\aura`

- [-] `AuraSavedData.java`

### `src\main\java\arcaneresearch\discovered\client`

- [-] `HexNoteTableClientFx.java`

### `src\main\java\arcaneresearch\helper\client`

- [-] `OreColorAnalyzerClient.java`

### `src\main\java\arcaneresearch\init`

- [-] `ModGameTests.java`

### `src\main\java\arcaneresearch\lib\lighting`

- [-] `LightMatrixClient.java`

### `src\main\java\arcaneresearch\lib\render`

- [-] `CCModelClient.java`

### `src\main\java\arcaneresearch\proxies`

- [-] `ClientProxyGUI.java`

### `src\main\resources\assets\arcaneresearch\equipment`

- [-] `awakened.json`
- [-] `cultist_boots.json`
- [-] `cultist_leader.json`
- [-] `cultist_plate.json`
- [-] `cultist_robe.json`
- [-] `fortress.json`
- [-] `goggles.json`
- [-] `ichorcloth.json`
- [-] `robe.json`
- [-] `shadow_fortress.json`
- [-] `thaumium.json`
- [-] `traveller.json`
- [-] `void.json`
- [-] `void_fortress.json`
- [-] `void_robe.json`

### `src\main\resources\assets\arcaneresearch\items`

- [-] `activator_rail.json`
- [-] `aer_soul_aspect.json`
- [-] `airy.json`
- [-] `alchemical_brass_advanced_block.json`
- [-] `alchemical_brass_block.json`
- [-] `alembic.json`
- [-] `alienis_soul_aspect.json`
- [-] `alumentum.json`
- [-] `amber.json`
- [-] `amber_block.json`
- [-] `amber_brick.json`
- [-] `amber_brick_button.json`
- [-] `amber_brick_fence.json`
- [-] `amber_brick_pressure_plate.json`
- [-] `amber_brick_slab.json`
- [-] `amber_brick_stairs.json`
- [-] `amber_button.json`
- [-] `amber_fence.json`
- [-] `amber_ore.json`
- [-] `amber_pressure_plate.json`
- [-] `amber_slab.json`
- [-] `amber_stairs.json`
- [-] `amulet_vis.json`
- [-] `amulet_vis_crafted.json`
- [-] `amulet_vis_found.json`
- [-] `ancient_pedestal_doorway.json`
- [-] `ancient_pillar.json`
- [-] `ancient_rock.json`
- [-] `ancient_stairs.json`
- [-] `ancient_stone.json`
- [-] `ancient_stone_glyphed.json`
- [-] `ancient_stone_slab.json`
- [-] `ancient_stone_stairs.json`
- [-] `ancient_stone_tile.json`
- [-] `aqua_soul_aspect.json`
- [-] `arcane_brick_stairs.json`
- [-] `arcane_ear.json`
- [-] `arcane_ear_toggle.json`
- [-] `arcane_pillar.json`
- [-] `arcane_stairs.json`
- [-] `arcane_stone.json`
- [-] `arcane_stone_brick.json`
- [-] `arcane_stone_brick_slab.json`
- [-] `arcane_stone_brick_stairs.json`
- [-] `arcane_stone_button.json`
- [-] `arcane_stone_fence.json`
- [-] `arcane_stone_pressure_plate.json`
- [-] `arcane_stone_slab.json`
- [-] `arcane_stone_stairs.json`
- [-] `arcane_workbench.json`
- [-] `arcane_workbench_charger.json`
- [-] `aura_node.json`
- [-] `aura_totem.json`
- [-] `awakened_ichorium_axe.json`
- [-] `awakened_ichorium_axe_0.json`
- [-] `awakened_ichorium_axe_1.json`
- [-] `awakened_ichorium_axe_2.json`
- [-] `awakened_ichorium_pickaxe.json`
- [-] `awakened_ichorium_pickaxe_0.json`
- [-] `awakened_ichorium_pickaxe_1.json`
- [-] `awakened_ichorium_pickaxe_2.json`
- [-] `awakened_ichorium_shovel.json`
- [-] `awakened_ichorium_shovel_0.json`
- [-] `awakened_ichorium_shovel_1.json`
- [-] `awakened_ichorium_shovel_2.json`
- [-] `awakened_ichorium_sword.json`
- [-] `awakened_ichorium_sword_0.json`
- [-] `awakened_ichorium_sword_1.json`
- [-] `awakened_ichorium_sword_2.json`
- [-] `banner.json`
- [-] `banner_black.json`
- [-] `banner_blue.json`
- [-] `banner_brown.json`
- [-] `banner_crimson_cult.json`
- [-] `banner_cyan.json`
- [-] `banner_gray.json`
- [-] `banner_green.json`
- [-] `banner_light_blue.json`
- [-] `banner_light_gray.json`
- [-] `banner_lightblue.json`
- [-] `banner_lime.json`
- [-] `banner_magenta.json`
- [-] `banner_orange.json`
- [-] `banner_pink.json`
- [-] `banner_purple.json`
- [-] `banner_red.json`
- [-] `banner_silver.json`
- [-] `banner_white.json`
- [-] `banner_yellow.json`
- [-] `bath_salts.json`
- [-] `bauble_amulet_fancy.json`
- [-] `bauble_amulet_mundane.json`
- [-] `bauble_girdle_fancy.json`
- [-] `bauble_girdle_mundane.json`
- [-] `bauble_ring_apprentice.json`
- [-] `bauble_ring_fancy.json`
- [-] `bauble_ring_mundane.json`
- [-] `baubles.json`
- [-] `bellows.json`
- [-] `bestia_soul_aspect.json`
- [-] `blank_seal.json`
- [-] `block_talisman.json`
- [-] `blood_sword.json`
- [-] `bone_bow.json`
- [-] `bone_bow_pulling_0.json`
- [-] `bone_bow_pulling_1.json`
- [-] `bone_bow_pulling_2.json`
- [-] `boots_of_the_horizontal_shield.json`
- [-] `bottle_taint.json`
- [-] `brain.json`
- [-] `brain_box.json`
- [-] `brain_clockwork.json`
- [-] `brain_curious.json`
- [-] `brainy_zombie_spawn_egg.json`
- [-] `brass_block.json`
- [-] `brass_ingot.json`
- [-] `brass_nugget.json`
- [-] `bucket_death.json`
- [-] `bucket_flux_goo.json`
- [-] `bucket_flux_goo_filled.json`
- [-] `bucket_liquid_aspect.json`
- [-] `bucket_pure.json`
- [-] `candle_black.json`
- [-] `candle_blue.json`
- [-] `candle_brown.json`
- [-] `candle_cyan.json`
- [-] `candle_gray.json`
- [-] `candle_green.json`
- [-] `candle_light_blue.json`
- [-] `candle_light_gray.json`
- [-] `candle_lime.json`
- [-] `candle_magenta.json`
- [-] `candle_orange.json`
- [-] `candle_pink.json`
- [-] `candle_purple.json`
- [-] `candle_red.json`
- [-] `candle_white.json`
- [-] `candle_yellow.json`
- [-] `caster_advanced.json`
- [-] `caster_advanced_focus_model.json`
- [-] `caster_advanced_model.json`
- [-] `caster_basic.json`
- [-] `caster_basic_focus_model.json`
- [-] `caster_basic_model.json`
- [-] `caster_gauntlet.json`
- [-] `caster_gauntlet_focus.json`
- [-] `causality_collapser.json`
- [-] `celestial_notes.json`
- [-] `celestial_notes_moon_1.json`
- [-] `celestial_notes_moon_2.json`
- [-] `celestial_notes_moon_3.json`
- [-] `celestial_notes_moon_4.json`
- [-] `celestial_notes_moon_5.json`
- [-] `celestial_notes_moon_6.json`
- [-] `celestial_notes_moon_7.json`
- [-] `celestial_notes_moon_8.json`
- [-] `celestial_notes_stars_1.json`
- [-] `celestial_notes_stars_2.json`
- [-] `celestial_notes_stars_3.json`
- [-] `celestial_notes_stars_4.json`
- [-] `celestial_notes_sun.json`
- [-] `centrifuge.json`
- [-] `charm_undying.json`
- [-] `chiseled_dark_quartz_block.json`
- [-] `chunk.json`
- [-] `chunks_beef.json`
- [-] `chunks_chicken.json`
- [-] `chunks_fish.json`
- [-] `chunks_mutton.json`
- [-] `chunks_pork.json`
- [-] `chunks_rabbit.json`
- [-] `cinderpearl.json`
- [-] `cinnabar_ore.json`
- [-] `cleansing_talisman.json`
- [-] `cloth_boots.json`
- [-] `cloth_chest.json`
- [-] `cloth_legs.json`
- [-] `cloud_ring.json`
- [-] `cluster.json`
- [-] `cluster_cinnabar.json`
- [-] `cluster_copper.json`
- [-] `cluster_gold.json`
- [-] `cluster_iron.json`
- [-] `cluster_lead.json`
- [-] `cluster_quartz.json`
- [-] `cluster_silver.json`
- [-] `cluster_tin.json`
- [-] `cognition_note_table.json`
- [-] `condensed_aer_soul_aspect.json`
- [-] `condensed_alienis_soul_aspect.json`
- [-] `condensed_aqua_soul_aspect.json`
- [-] `condensed_bestia_soul_aspect.json`
- [-] `condensed_exanimis_soul_aspect.json`
- [-] `condensed_gelum_soul_aspect.json`
- [-] `condensed_herba_soul_aspect.json`
- [-] `condensed_humanus_soul_aspect.json`
- [-] `condensed_ignis_soul_aspect.json`
- [-] `condensed_metallum_soul_aspect.json`
- [-] `condensed_motus_soul_aspect.json`
- [-] `condensed_praecantatio_soul_aspect.json`
- [-] `condensed_tenebrae_soul_aspect.json`
- [-] `condensed_terra_soul_aspect.json`
- [-] `condensed_victus_soul_aspect.json`
- [-] `condensed_vitium_soul_aspect.json`
- [-] `condensed_volatus_soul_aspect.json`
- [-] `condenser.json`
- [-] `condenser_lattice.json`
- [-] `condenser_lattice_dirty.json`
- [-] `cowl_of_the_abyssal_depths.json`
- [-] `creative_flux_sponge.json`
- [-] `creative_placer.json`
- [-] `crimson_blade.json`
- [-] `crimson_blood.json`
- [-] `crimson_boots.json`
- [-] `crimson_cult_amulet.json`
- [-] `crimson_cult_blade.json`
- [-] `crimson_plate_chest.json`
- [-] `crimson_plate_helm.json`
- [-] `crimson_plate_legs.json`
- [-] `crimson_plating.json`
- [-] `crimson_praetor_chest.json`
- [-] `crimson_praetor_helm.json`
- [-] `crimson_praetor_legs.json`
- [-] `crimson_rites.json`
- [-] `crimson_robe_chest.json`
- [-] `crimson_robe_helm.json`
- [-] `crimson_robe_legs.json`
- [-] `crimson_stained_cloth.json`
- [-] `crucible.json`
- [-] `crusted_stone.json`
- [-] `crystal_aer.json`
- [-] `crystal_air.json`
- [-] `crystal_aqua.json`
- [-] `crystal_earth.json`
- [-] `crystal_ender.json`
- [-] `crystal_entropy.json`
- [-] `crystal_essence.json`
- [-] `crystal_fire.json`
- [-] `crystal_flux.json`
- [-] `crystal_ignis.json`
- [-] `crystal_nether.json`
- [-] `crystal_order.json`
- [-] `crystal_ordo.json`
- [-] `crystal_perditio.json`
- [-] `crystal_planter.json`
- [-] `crystal_terra.json`
- [-] `crystal_vitium.json`
- [-] `crystal_water.json`
- [-] `cultist_cleric_spawn_egg.json`
- [-] `cultist_knight_spawn_egg.json`
- [-] `cultist_leader_spawn_egg.json`
- [-] `cultist_spawn_egg.json`
- [-] `curio.json`
- [-] `curio_ancient.json`
- [-] `curio_arcane.json`
- [-] `curio_eldritch.json`
- [-] `curio_knowledge.json`
- [-] `curio_preserved.json`
- [-] `curio_rites.json`
- [-] `curio_twisted.json`
- [-] `curiosity_band.json`
- [-] `dark_quartz.json`
- [-] `dark_quartz_block.json`
- [-] `dark_quartz_button.json`
- [-] `dark_quartz_fence.json`
- [-] `dark_quartz_pillar.json`
- [-] `dark_quartz_pressure_plate.json`
- [-] `dark_quartz_slab.json`
- [-] `dark_quartz_stairs.json`
- [-] `deconstruction_table.json`
- [-] `deepslate_amber_ore.json`
- [-] `deepslate_cinnabar_ore.json`
- [-] `deepslate_quartz_ore.json`
- [-] `dioptra.json`
- [-] `discovered_table.json`
- [-] `discovery.json`
- [-] `eldritch_altar.json`
- [-] `eldritch_cap.json`
- [-] `eldritch_crab.json`
- [-] `eldritch_crab_spawn_egg.json`
- [-] `eldritch_eye.json`
- [-] `eldritch_golem_spawn_egg.json`
- [-] `eldritch_guardian_spawn_egg.json`
- [-] `eldritch_lock.json`
- [-] `eldritch_obelisk.json`
- [-] `eldritch_obelisk_body.json`
- [-] `eldritch_obelisk_placer.json`
- [-] `eldritch_pillar.json`
- [-] `eldritch_portal.json`
- [-] `eldritch_stairs.json`
- [-] `eldritch_stone.json`
- [-] `eldritch_stone_slab.json`
- [-] `eldritch_stone_tile.json`
- [-] `eldritch_trap.json`
- [-] `eldritch_warden_spawn_egg.json`
- [-] `elemental_axe.json`
- [-] `elemental_hoe.json`
- [-] `elemental_pick.json`
- [-] `elemental_shovel.json`
- [-] `elemental_sword.json`
- [-] `empty.json`
- [-] `enchanted_fabric.json`
- [-] `enchanted_placeholder.json`
- [-] `ender_shard.json`
- [-] `energized_node.json`
- [-] `essentia_funnel.json`
- [-] `essentia_input.json`
- [-] `essentia_output.json`
- [-] `essentia_reservoir.json`
- [-] `everfull_urn.json`
- [-] `exanimis_soul_aspect.json`
- [-] `fabric.json`
- [-] `filter.json`
- [-] `fire_bat_spawn_egg.json`
- [-] `flesh_block.json`
- [-] `flux_scrubber.json`
- [-] `focal_manipulator.json`
- [-] `focus_1.json`
- [-] `focus_2.json`
- [-] `focus_3.json`
- [-] `focus_advanced.json`
- [-] `focus_blank.json`
- [-] `focus_lumos.json`
- [-] `focus_mage_mace.json`
- [-] `focus_pouch.json`
- [-] `focus_taint_swarm.json`
- [-] `focus_vis_shard.json`
- [-] `fortified_glass.json`
- [-] `fortified_glass_pane.json`
- [-] `fortress_chest.json`
- [-] `fortress_helm.json`
- [-] `fortress_legs.json`
- [-] `fragment_of_creation.json`
- [-] `gelum_soul_aspect.json`
- [-] `giant_brainy_zombie_spawn_egg.json`
- [-] `glowing_crusted_stone.json`
- [-] `goggles.json`
- [-] `golem.json`
- [-] `golem_bell.json`
- [-] `golem_builder.json`
- [-] `golem_module_aggression.json`
- [-] `golem_module_vision.json`
- [-] `golem_placer.json`
- [-] `grapple_gun.json`
- [-] `grapple_gun_1.json`
- [-] `grapple_gun_2.json`
- [-] `grapple_gun_spool.json`
- [-] `grapple_gun_tip.json`
- [-] `grass_ambient.json`
- [-] `greatwood_button.json`
- [-] `greatwood_fence.json`
- [-] `greatwood_fence_gate.json`
- [-] `greatwood_leaves.json`
- [-] `greatwood_log.json`
- [-] `greatwood_log_knot.json`
- [-] `greatwood_planks.json`
- [-] `greatwood_pressure_plate.json`
- [-] `greatwood_sapling.json`
- [-] `greatwood_sign.json`
- [-] `greatwood_slab.json`
- [-] `greatwood_stairs.json`
- [-] `greatwood_wood.json`
- [-] `hand_mirror.json`
- [-] `herba_soul_aspect.json`
- [-] `hex_note_table.json`
- [-] `hollow_dagger.json`
- [-] `humanus_soul_aspect.json`
- [-] `hungry_chest.json`
- [-] `ichor.json`
- [-] `ichor_cloth.json`
- [-] `ichorcloth_boots.json`
- [-] `ichorcloth_cowl.json`
- [-] `ichorcloth_leggings.json`
- [-] `ichorcloth_robe.json`
- [-] `ichorium_axe.json`
- [-] `ichorium_ingot.json`
- [-] `ichorium_nugget.json`
- [-] `ichorium_pickaxe.json`
- [-] `ichorium_shovel.json`
- [-] `ichorium_sword.json`
- [-] `ignis_soul_aspect.json`
- [-] `infernal_furnace.json`
- [-] `infused_aer_soul_aspect.json`
- [-] `infused_alienis_soul_aspect.json`
- [-] `infused_aqua_soul_aspect.json`
- [-] `infused_bestia_soul_aspect.json`
- [-] `infused_exanimis_soul_aspect.json`
- [-] `infused_farmland.json`
- [-] `infused_gelum_soul_aspect.json`
- [-] `infused_grain.json`
- [-] `infused_grain_crop.json`
- [-] `infused_herba_soul_aspect.json`
- [-] `infused_humanus_soul_aspect.json`
- [-] `infused_ignis_soul_aspect.json`
- [-] `infused_metallum_soul_aspect.json`
- [-] `infused_motus_soul_aspect.json`
- [-] `infused_praecantatio_soul_aspect.json`
- [-] `infused_seeds.json`
- [-] `infused_tenebrae_soul_aspect.json`
- [-] `infused_terra_soul_aspect.json`
- [-] `infused_victus_soul_aspect.json`
- [-] `infused_vitium_soul_aspect.json`
- [-] `infused_volatus_soul_aspect.json`
- [-] `infusion_matrix.json`
- [-] `ingot.json`
- [-] `inhabited_zombie_spawn_egg.json`
- [-] `inlay.json`
- [-] `jar_brace.json`
- [-] `jar_brain.json`
- [-] `jar_brass.json`
- [-] `jar_gold.json`
- [-] `jar_node.json`
- [-] `jar_normal.json`
- [-] `jar_thaumium.json`
- [-] `jar_void.json`
- [-] `knowledge_fragment.json`
- [-] `label.json`
- [-] `label_blank.json`
- [-] `label_filled.json`
- [-] `lamp_arcane.json`
- [-] `lamp_fertility.json`
- [-] `lamp_growth.json`
- [-] `leaves_greatwood.json`
- [-] `leaves_silverwood.json`
- [-] `leggings_of_the_burning_mantle.json`
- [-] `levitator.json`
- [-] `log_greatwood.json`
- [-] `log_silverwood.json`
- [-] `loot_bag.json`
- [-] `loot_bag_common.json`
- [-] `loot_bag_rare.json`
- [-] `loot_bag_uncommon.json`
- [-] `loot_crate_common.json`
- [-] `loot_crate_rare.json`
- [-] `loot_crate_uncommon.json`
- [-] `loot_urn_common.json`
- [-] `loot_urn_rare.json`
- [-] `loot_urn_uncommon.json`
- [-] `lumos_ring.json`
- [-] `magic_funguar.json`
- [-] `matrix_cost.json`
- [-] `matrix_speed.json`
- [-] `mechanism_complex.json`
- [-] `mechanism_simple.json`
- [-] `metal_alchemical.json`
- [-] `metal_alchemical_advanced.json`
- [-] `metal_brass.json`
- [-] `metal_thaumium.json`
- [-] `metal_void.json`
- [-] `metallum_soul_aspect.json`
- [-] `mind.json`
- [-] `mind_biothaumic.json`
- [-] `mind_clockwork.json`
- [-] `mind_spider_spawn_egg.json`
- [-] `mirror.json`
- [-] `mirror_essentia.json`
- [-] `mirror_essentia_on.json`
- [-] `mirror_item.json`
- [-] `mirror_on.json`
- [-] `mirrored_glass.json`
- [-] `module.json`
- [-] `morphic_resonator.json`
- [-] `motus_soul_aspect.json`
- [-] `necromancy_tablet.json`
- [-] `nether_shard.json`
- [-] `nightshade_berries.json`
- [-] `nightshade_bush.json`
- [-] `nitor_black.json`
- [-] `nitor_blue.json`
- [-] `nitor_brown.json`
- [-] `nitor_cyan.json`
- [-] `nitor_gray.json`
- [-] `nitor_green.json`
- [-] `nitor_light_blue.json`
- [-] `nitor_light_gray.json`
- [-] `nitor_lightblue.json`
- [-] `nitor_lime.json`
- [-] `nitor_magenta.json`
- [-] `nitor_orange.json`
- [-] `nitor_pink.json`
- [-] `nitor_purple.json`
- [-] `nitor_red.json`
- [-] `nitor_silver.json`
- [-] `nitor_white.json`
- [-] `nitor_yellow.json`
- [-] `node_converter.json`
- [-] `node_stabilizer.json`
- [-] `node_stabilizer_advanced.json`
- [-] `node_transducer.json`
- [-] `nugget.json`
- [-] `nugget_copper.json`
- [-] `nugget_lead.json`
- [-] `nugget_rareearth.json`
- [-] `nugget_silver.json`
- [-] `nugget_tin.json`
- [-] `obsidian_tile.json`
- [-] `obsidian_totem.json`
- [-] `ore_amber.json`
- [-] `ore_cinnabar.json`
- [-] `pattern_crafter.json`
- [-] `paving_stone.json`
- [-] `paving_stone_barrier.json`
- [-] `paving_stone_travel.json`
- [-] `pech_spawn_egg.json`
- [-] `pech_wand.json`
- [-] `pedestal_ancient.json`
- [-] `pedestal_arcane.json`
- [-] `pedestal_eldritch.json`
- [-] `phial.json`
- [-] `phial_empty.json`
- [-] `phial_filled.json`
- [-] `placeholder_anvil.json`
- [-] `placeholder_bars.json`
- [-] `placeholder_brick.json`
- [-] `placeholder_cauldron.json`
- [-] `placeholder_obsidian.json`
- [-] `placeholder_table.json`
- [-] `plate.json`
- [-] `plate_brass.json`
- [-] `plate_iron.json`
- [-] `plate_thaumium.json`
- [-] `plate_void.json`
- [-] `porous_stone.json`
- [-] `portal_scroll.json`
- [-] `potion_sprayer.json`
- [-] `praecantatio_soul_aspect.json`
- [-] `primal_arrow_air.json`
- [-] `primal_arrow_earth.json`
- [-] `primal_arrow_entropy.json`
- [-] `primal_arrow_fire.json`
- [-] `primal_arrow_order.json`
- [-] `primal_arrow_water.json`
- [-] `primal_charm.json`
- [-] `primal_crusher.json`
- [-] `primordial_mote.json`
- [-] `primordial_nodule.json`
- [-] `primordial_pearl.json`
- [-] `primordial_pearl_0.json`
- [-] `primordial_pearl_1.json`
- [-] `primordial_pearl_2.json`
- [-] `quartz_nugget.json`
- [-] `quartz_ore.json`
- [-] `quicksilver.json`
- [-] `quicksilver_nugget.json`
- [-] `recharge_pedestal.json`
- [-] `redstone_relay.json`
- [-] `research_notes.json`
- [-] `research_table.json`
- [-] `resonator.json`
- [-] `rift_jar.json`
- [-] `rift_monitor.json`
- [-] `rift_mover_input.json`
- [-] `rift_mover_output.json`
- [-] `robes_of_the_stratosphere.json`
- [-] `runed_tablet.json`
- [-] `runic_amulet.json`
- [-] `runic_amulet_emergency.json`
- [-] `runic_girdle.json`
- [-] `runic_girdle_kinetic.json`
- [-] `runic_ring.json`
- [-] `runic_ring_charged.json`
- [-] `runic_ring_lesser.json`
- [-] `runic_ring_regen.json`
- [-] `salis_mundus.json`
- [-] `sanity_checker.json`
- [-] `sanity_soap.json`
- [-] `sapling_greatwood.json`
- [-] `sapling_silverwood.json`
- [-] `scribing_tools.json`
- [-] `seal_blank.json`
- [-] `seal_breaker.json`
- [-] `seal_breaker_advanced.json`
- [-] `seal_butcher.json`
- [-] `seal_empty.json`
- [-] `seal_empty_advanced.json`
- [-] `seal_fill.json`
- [-] `seal_fill_advanced.json`
- [-] `seal_guard.json`
- [-] `seal_guard_advanced.json`
- [-] `seal_harvest.json`
- [-] `seal_lumber.json`
- [-] `seal_pickup.json`
- [-] `seal_pickup_advanced.json`
- [-] `seal_provide.json`
- [-] `seal_provider.json`
- [-] `seal_stock.json`
- [-] `seal_use.json`
- [-] `shadow_cloth.json`
- [-] `shadowfortress_chestplate.json`
- [-] `shadowfortress_helmet.json`
- [-] `shadowfortress_leggings.json`
- [-] `shadowmetal_axe.json`
- [-] `shadowmetal_hoe.json`
- [-] `shadowmetal_ingot.json`
- [-] `shadowmetal_nugget.json`
- [-] `shadowmetal_pickaxe.json`
- [-] `shadowmetal_shovel.json`
- [-] `shadowmetal_sword.json`
- [-] `shard_of_creation.json`
- [-] `shimmerleaf.json`
- [-] `silverwood_button.json`
- [-] `silverwood_fence.json`
- [-] `silverwood_fence_gate.json`
- [-] `silverwood_leaves.json`
- [-] `silverwood_log.json`
- [-] `silverwood_log_knot.json`
- [-] `silverwood_planks.json`
- [-] `silverwood_pressure_plate.json`
- [-] `silverwood_sapling.json`
- [-] `silverwood_sign.json`
- [-] `silverwood_slab.json`
- [-] `silverwood_stairs.json`
- [-] `silverwood_wood.json`
- [-] `slab_ancient.json`
- [-] `slab_arcane_brick.json`
- [-] `slab_arcane_stone.json`
- [-] `slab_double_ancient.json`
- [-] `slab_double_arcane_brick.json`
- [-] `slab_double_arcane_stone.json`
- [-] `slab_double_eldritch.json`
- [-] `slab_double_greatwood.json`
- [-] `slab_double_silverwood.json`
- [-] `slab_eldritch.json`
- [-] `slab_greatwood.json`
- [-] `slab_silverwood.json`
- [-] `smelter.json`
- [-] `smelter_aux.json`
- [-] `smelter_basic.json`
- [-] `smelter_thaumium.json`
- [-] `smelter_vent.json`
- [-] `smelter_void.json`
- [-] `soul.json`
- [-] `spa.json`
- [-] `spell_bat_spawn_egg.json`
- [-] `stabilizer.json`
- [-] `staff.json`
- [-] `stairs_ancient.json`
- [-] `stairs_arcane.json`
- [-] `stairs_arcane_brick.json`
- [-] `stairs_greatwood.json`
- [-] `stairs_silverwood.json`
- [-] `starfield_glass_fracture.json`
- [-] `starfield_glass_mirror.json`
- [-] `starfield_glass_rift.json`
- [-] `stone_ancient.json`
- [-] `stone_ancient_doorway.json`
- [-] `stone_ancient_glyphed.json`
- [-] `stone_ancient_rock.json`
- [-] `stone_ancient_tile.json`
- [-] `stone_arcane.json`
- [-] `stone_arcane_brick.json`
- [-] `stone_eldritch_tile.json`
- [-] `stone_porous.json`
- [-] `table_stone.json`
- [-] `table_wood.json`
- [-] `taint_crawler_spawn_egg.json`
- [-] `taint_crust.json`
- [-] `taint_feature.json`
- [-] `taint_fibre.json`
- [-] `taint_geyser.json`
- [-] `taint_log.json`
- [-] `taint_rock.json`
- [-] `taint_slime.json`
- [-] `taint_soil.json`
- [-] `taint_swarm_spawn_egg.json`
- [-] `taint_tendril.json`
- [-] `taintacle_giant_spawn_egg.json`
- [-] `tainted_unbalanced_shard.json`
- [-] `tallow.json`
- [-] `tenebrae_soul_aspect.json`
- [-] `terra_soul_aspect.json`
- [-] `thaumatorium.json`
- [-] `thaumatorium_top.json`
- [-] `thaumic_alloy_plating.json`
- [-] `thaumic_slime_spawn_egg.json`
- [-] `thaumium_axe.json`
- [-] `thaumium_block.json`
- [-] `thaumium_boots.json`
- [-] `thaumium_chest.json`
- [-] `thaumium_helm.json`
- [-] `thaumium_hoe.json`
- [-] `thaumium_ingot.json`
- [-] `thaumium_legs.json`
- [-] `thaumium_nugget.json`
- [-] `thaumium_pick.json`
- [-] `thaumium_shield.json`
- [-] `thaumium_shield_blocking.json`
- [-] `thaumium_shovel.json`
- [-] `thaumium_sword.json`
- [-] `thaumometer.json`
- [-] `thaumonomicon.json`
- [-] `thaumonomicon_cheat.json`
- [-] `thaumonomicon_creative.json`
- [-] `thaumonomicon_linking.json`
- [-] `thaumonomicon_sharing.json`
- [-] `thaumonomicon_written.json`
- [-] `thaumonomicon_written_filled.json`
- [-] `traveller_boots.json`
- [-] `triple_meat_treat.json`
- [-] `tube.json`
- [-] `tube_buffer.json`
- [-] `tube_filter.json`
- [-] `tube_normal.json`
- [-] `tube_oneway.json`
- [-] `tube_restrict.json`
- [-] `tube_restricted.json`
- [-] `tube_valve.json`
- [-] `turret.json`
- [-] `turret_placer_advanced.json`
- [-] `turret_placer_basic.json`
- [-] `turret_placer_bore.json`
- [-] `turret_placer_focus.json`
- [-] `verdant_charm.json`
- [-] `verdant_charm_0.json`
- [-] `verdant_charm_1.json`
- [-] `verdant_charm_2.json`
- [-] `verdant_charm_life.json`
- [-] `verdant_charm_sustain.json`
- [-] `victus_soul_aspect.json`
- [-] `vis_battery.json`
- [-] `vis_generator.json`
- [-] `vis_relay.json`
- [-] `vis_resonator.json`
- [-] `vishroom.json`
- [-] `visnerite_ingot.json`
- [-] `visnerite_ore.json`
- [-] `visnerite_scrap.json`
- [-] `vitium_soul_aspect.json`
- [-] `void_axe.json`
- [-] `void_block.json`
- [-] `void_blood.json`
- [-] `void_boots.json`
- [-] `void_chest.json`
- [-] `void_helm.json`
- [-] `void_hoe.json`
- [-] `void_legs.json`
- [-] `void_metal_block.json`
- [-] `void_metal_ingot.json`
- [-] `void_metal_nugget.json`
- [-] `void_pick.json`
- [-] `void_robe_chest.json`
- [-] `void_robe_helm.json`
- [-] `void_robe_legs.json`
- [-] `void_seed.json`
- [-] `void_shield.json`
- [-] `void_shield_blocking.json`
- [-] `void_shovel.json`
- [-] `void_siphon.json`
- [-] `void_sword.json`
- [-] `voidfortress_chestplate.json`
- [-] `voidfortress_helmet.json`
- [-] `voidfortress_leggings.json`
- [-] `voidseer_charm.json`
- [-] `volatus_soul_aspect.json`
- [-] `wand.json`
- [-] `wand_cap.json`
- [-] `wand_focus_builder.json`
- [-] `wand_focus_deflect.json`
- [-] `wand_focus_dislocation.json`
- [-] `wand_focus_ender_chest.json`
- [-] `wand_focus_excavation.json`
- [-] `wand_focus_fire.json`
- [-] `wand_focus_flight.json`
- [-] `wand_focus_frost.json`
- [-] `wand_focus_grapple.json`
- [-] `wand_focus_heal.json`
- [-] `wand_focus_hellbat.json`
- [-] `wand_focus_hole.json`
- [-] `wand_focus_pech.json`
- [-] `wand_focus_primal.json`
- [-] `wand_focus_shadowbeam.json`
- [-] `wand_focus_shard.json`
- [-] `wand_focus_shock.json`
- [-] `wand_focus_smelt.json`
- [-] `wand_focus_telekinesis.json`
- [-] `wand_focus_trade.json`
- [-] `wand_focus_warding.json`
- [-] `wand_focus_xp_drain.json`
- [-] `wand_pech_blast.json`
- [-] `wand_rod.json`
- [-] `wand_workbench.json`
- [-] `warp_fertilizer.json`
- [-] `warped_unbalanced_shard.json`
- [-] `warpwood_button.json`
- [-] `warpwood_fence.json`
- [-] `warpwood_fence_gate.json`
- [-] `warpwood_leaves.json`
- [-] `warpwood_log.json`
- [-] `warpwood_log_knot.json`
- [-] `warpwood_planks.json`
- [-] `warpwood_pressure_plate.json`
- [-] `warpwood_sapling.json`
- [-] `warpwood_sign.json`
- [-] `warpwood_slab.json`
- [-] `warpwood_stairs.json`
- [-] `warpwood_wood.json`
- [-] `wisp_essence.json`
- [-] `wisp_spawn_egg.json`
- [-] `xp_talisman.json`
- [-] `zombie_brain.json`

### `src\main\resources\assets\arcaneresearch\models\block\legacy`

- [-] `amulet_vis_1.json`
- [-] `baubles_2.json`
- [-] `celestial_notes_3.json`
- [-] `chunk_4.json`
- [-] `cluster_5.json`
- [-] `crystal_aer_10.json`
- [-] `crystal_aer_11.json`
- [-] `crystal_aer_12.json`
- [-] `crystal_aer_13.json`
- [-] `crystal_aer_14.json`
- [-] `crystal_aer_15.json`
- [-] `crystal_aer_16.json`
- [-] `crystal_aer_17.json`
- [-] `crystal_aer_18.json`
- [-] `crystal_aer_19.json`
- [-] `crystal_aer_20.json`
- [-] `crystal_aer_21.json`
- [-] `crystal_aer_6.json`
- [-] `crystal_aer_7.json`
- [-] `crystal_aer_8.json`
- [-] `crystal_aer_9.json`
- [-] `crystal_aqua_22.json`
- [-] `crystal_aqua_23.json`
- [-] `crystal_aqua_24.json`
- [-] `crystal_aqua_25.json`
- [-] `crystal_aqua_26.json`
- [-] `crystal_aqua_27.json`
- [-] `crystal_aqua_28.json`
- [-] `crystal_aqua_29.json`
- [-] `crystal_aqua_30.json`
- [-] `crystal_aqua_31.json`
- [-] `crystal_aqua_32.json`
- [-] `crystal_aqua_33.json`
- [-] `crystal_aqua_34.json`
- [-] `crystal_aqua_35.json`
- [-] `crystal_aqua_36.json`
- [-] `crystal_aqua_37.json`
- [-] `crystal_essence_38.json`
- [-] `crystal_ignis_39.json`
- [-] `crystal_ignis_40.json`
- [-] `crystal_ignis_41.json`
- [-] `crystal_ignis_42.json`
- [-] `crystal_ignis_43.json`
- [-] `crystal_ignis_44.json`
- [-] `crystal_ignis_45.json`
- [-] `crystal_ignis_46.json`
- [-] `crystal_ignis_47.json`
- [-] `crystal_ignis_48.json`
- [-] `crystal_ignis_49.json`
- [-] `crystal_ignis_50.json`
- [-] `crystal_ignis_51.json`
- [-] `crystal_ignis_52.json`
- [-] `crystal_ignis_53.json`
- [-] `crystal_ignis_54.json`
- [-] `crystal_ordo_55.json`
- [-] `crystal_ordo_56.json`
- [-] `crystal_ordo_57.json`
- [-] `crystal_ordo_58.json`
- [-] `crystal_ordo_59.json`
- [-] `crystal_ordo_60.json`
- [-] `crystal_ordo_61.json`
- [-] `crystal_ordo_62.json`
- [-] `crystal_ordo_63.json`
- [-] `crystal_ordo_64.json`
- [-] `crystal_ordo_65.json`
- [-] `crystal_ordo_66.json`
- [-] `crystal_ordo_67.json`
- [-] `crystal_ordo_68.json`
- [-] `crystal_ordo_69.json`
- [-] `crystal_ordo_70.json`
- [-] `crystal_perditio_71.json`
- [-] `crystal_perditio_72.json`
- [-] `crystal_perditio_73.json`
- [-] `crystal_perditio_74.json`
- [-] `crystal_perditio_75.json`
- [-] `crystal_perditio_76.json`
- [-] `crystal_perditio_77.json`
- [-] `crystal_perditio_78.json`
- [-] `crystal_perditio_79.json`
- [-] `crystal_perditio_80.json`
- [-] `crystal_perditio_81.json`
- [-] `crystal_perditio_82.json`
- [-] `crystal_perditio_83.json`
- [-] `crystal_perditio_84.json`
- [-] `crystal_perditio_85.json`
- [-] `crystal_perditio_86.json`
- [-] `crystal_terra_100.json`
- [-] `crystal_terra_101.json`
- [-] `crystal_terra_102.json`
- [-] `crystal_terra_87.json`
- [-] `crystal_terra_88.json`
- [-] `crystal_terra_89.json`
- [-] `crystal_terra_90.json`
- [-] `crystal_terra_91.json`
- [-] `crystal_terra_92.json`
- [-] `crystal_terra_93.json`
- [-] `crystal_terra_94.json`
- [-] `crystal_terra_95.json`
- [-] `crystal_terra_96.json`
- [-] `crystal_terra_97.json`
- [-] `crystal_terra_98.json`
- [-] `crystal_terra_99.json`
- [-] `crystal_vitium_103.json`
- [-] `crystal_vitium_104.json`
- [-] `crystal_vitium_105.json`
- [-] `crystal_vitium_106.json`
- [-] `crystal_vitium_107.json`
- [-] `crystal_vitium_108.json`
- [-] `crystal_vitium_109.json`
- [-] `crystal_vitium_110.json`
- [-] `crystal_vitium_111.json`
- [-] `crystal_vitium_112.json`
- [-] `crystal_vitium_113.json`
- [-] `crystal_vitium_114.json`
- [-] `crystal_vitium_115.json`
- [-] `crystal_vitium_116.json`
- [-] `crystal_vitium_117.json`
- [-] `crystal_vitium_118.json`
- [-] `curio_119.json`
- [-] `empty_120.json`
- [-] `ingot_121.json`
- [-] `label_122.json`
- [-] `leaves_greatwood_123.json`
- [-] `leaves_greatwood_124.json`
- [-] `leaves_greatwood_125.json`
- [-] `leaves_greatwood_126.json`
- [-] `leaves_silverwood_127.json`
- [-] `leaves_silverwood_128.json`
- [-] `leaves_silverwood_129.json`
- [-] `leaves_silverwood_130.json`
- [-] `log_greatwood_131.json`
- [-] `log_greatwood_132.json`
- [-] `log_greatwood_133.json`
- [-] `log_silverwood_134.json`
- [-] `log_silverwood_135.json`
- [-] `log_silverwood_136.json`
- [-] `loot_bag_137.json`
- [-] `metal_alchemical_138.json`
- [-] `metal_alchemical_advanced_139.json`
- [-] `metal_brass_140.json`
- [-] `metal_thaumium_141.json`
- [-] `metal_void_142.json`
- [-] `mind_143.json`
- [-] `module_144.json`
- [-] `nitor_lightblue_145.json`
- [-] `nitor_silver_146.json`
- [-] `nugget_147.json`
- [-] `ore_amber_148.json`
- [-] `ore_cinnabar_149.json`
- [-] `phial_150.json`
- [-] `plate_151.json`
- [-] `sapling_greatwood_152.json`
- [-] `sapling_greatwood_153.json`
- [-] `sapling_silverwood_154.json`
- [-] `sapling_silverwood_155.json`
- [-] `slab_ancient_156.json`
- [-] `slab_ancient_157.json`
- [-] `slab_arcane_brick_158.json`
- [-] `slab_arcane_brick_159.json`
- [-] `slab_arcane_stone_160.json`
- [-] `slab_arcane_stone_161.json`
- [-] `slab_double_arcane_brick_162.json`
- [-] `slab_double_greatwood_163.json`
- [-] `slab_double_silverwood_164.json`
- [-] `slab_eldritch_165.json`
- [-] `slab_eldritch_166.json`
- [-] `slab_greatwood_167.json`
- [-] `slab_greatwood_168.json`
- [-] `slab_silverwood_169.json`
- [-] `slab_silverwood_170.json`
- [-] `stone_ancient_doorway_171.json`
- [-] `stone_ancient_glyphed_172.json`
- [-] `stone_ancient_rock_173.json`
- [-] `stone_ancient_rock_174.json`
- [-] `stone_ancient_rock_175.json`
- [-] `stone_ancient_tile_176.json`
- [-] `stone_arcane_brick_177.json`
- [-] `stone_porous_178.json`
- [-] `thaumometer_179.json`
- [-] `thaumonomicon_180.json`
- [-] `turret_181.json`

### `src\main\resources\assets\arcaneresearch\post_effect`

- [-] `blurtc.json`
- [-] `desaturatetc.json`
- [-] `hunger.json`
- [-] `sunscorned.json`

### `src\main\resources\data\arcaneresearch\dispense_behavior`

- [-] `alumentum.json`

### `src\main\resources\data\arcaneresearch\loot_table\blocks`

- [-] `activator_rail.json`
- [-] `alchemical_brass_advanced_block.json`
- [-] `alchemical_brass_block.json`
- [-] `alembic.json`
- [-] `amber_block.json`
- [-] `amber_brick.json`
- [-] `amber_brick_button.json`
- [-] `amber_brick_fence.json`
- [-] `amber_brick_pressure_plate.json`
- [-] `amber_brick_slab.json`
- [-] `amber_brick_stairs.json`
- [-] `amber_button.json`
- [-] `amber_fence.json`
- [-] `amber_ore.json`
- [-] `amber_pressure_plate.json`
- [-] `amber_slab.json`
- [-] `amber_stairs.json`
- [-] `ancient_pedestal_doorway.json`
- [-] `ancient_rock.json`
- [-] `ancient_stone.json`
- [-] `ancient_stone_glyphed.json`
- [-] `ancient_stone_slab.json`
- [-] `ancient_stone_stairs.json`
- [-] `ancient_stone_tile.json`
- [-] `arcane_ear.json`
- [-] `arcane_ear_toggle.json`
- [-] `arcane_stone.json`
- [-] `arcane_stone_brick.json`
- [-] `arcane_stone_brick_slab.json`
- [-] `arcane_stone_brick_stairs.json`
- [-] `arcane_stone_button.json`
- [-] `arcane_stone_fence.json`
- [-] `arcane_stone_pressure_plate.json`
- [-] `arcane_stone_slab.json`
- [-] `arcane_stone_stairs.json`
- [-] `arcane_workbench.json`
- [-] `arcane_workbench_charger.json`
- [-] `aura_totem.json`
- [-] `bellows.json`
- [-] `brain_box.json`
- [-] `brass_block.json`
- [-] `candle_black.json`
- [-] `candle_blue.json`
- [-] `candle_brown.json`
- [-] `candle_cyan.json`
- [-] `candle_gray.json`
- [-] `candle_green.json`
- [-] `candle_light_blue.json`
- [-] `candle_light_gray.json`
- [-] `candle_lime.json`
- [-] `candle_magenta.json`
- [-] `candle_orange.json`
- [-] `candle_pink.json`
- [-] `candle_purple.json`
- [-] `candle_red.json`
- [-] `candle_white.json`
- [-] `candle_yellow.json`
- [-] `centrifuge.json`
- [-] `chiseled_dark_quartz_block.json`
- [-] `cinderpearl.json`
- [-] `cinnabar_ore.json`
- [-] `cognition_note_table.json`
- [-] `condenser.json`
- [-] `condenser_lattice.json`
- [-] `condenser_lattice_dirty.json`
- [-] `crucible.json`
- [-] `crusted_stone.json`
- [-] `crystal_air.json`
- [-] `crystal_earth.json`
- [-] `crystal_ender.json`
- [-] `crystal_entropy.json`
- [-] `crystal_fire.json`
- [-] `crystal_flux.json`
- [-] `crystal_nether.json`
- [-] `crystal_order.json`
- [-] `crystal_water.json`
- [-] `dark_quartz_block.json`
- [-] `dark_quartz_button.json`
- [-] `dark_quartz_fence.json`
- [-] `dark_quartz_pillar.json`
- [-] `dark_quartz_pressure_plate.json`
- [-] `dark_quartz_slab.json`
- [-] `dark_quartz_stairs.json`
- [-] `deconstruction_table.json`
- [-] `deepslate_amber_ore.json`
- [-] `deepslate_cinnabar_ore.json`
- [-] `deepslate_quartz_ore.json`
- [-] `dioptra.json`
- [-] `discovered_table.json`
- [-] `eldritch_stone.json`
- [-] `eldritch_stone_slab.json`
- [-] `eldritch_stone_tile.json`
- [-] `essentia_funnel.json`
- [-] `essentia_input.json`
- [-] `essentia_output.json`
- [-] `essentia_reservoir.json`
- [-] `everfull_urn.json`
- [-] `flesh_block.json`
- [-] `flux_goo.json`
- [-] `flux_scrubber.json`
- [-] `focal_manipulator.json`
- [-] `fortified_glass.json`
- [-] `fortified_glass_pane.json`
- [-] `glowing_crusted_stone.json`
- [-] `golem_builder.json`
- [-] `grass_ambient.json`
- [-] `greatwood_button.json`
- [-] `greatwood_fence.json`
- [-] `greatwood_fence_gate.json`
- [-] `greatwood_leaves.json`
- [-] `greatwood_log.json`
- [-] `greatwood_log_knot.json`
- [-] `greatwood_planks.json`
- [-] `greatwood_pressure_plate.json`
- [-] `greatwood_sapling.json`
- [-] `greatwood_sign.json`
- [-] `greatwood_slab.json`
- [-] `greatwood_stairs.json`
- [-] `greatwood_wall_sign.json`
- [-] `greatwood_wood.json`
- [-] `hex_note_table.json`
- [-] `hungry_chest.json`
- [-] `infused_farmland.json`
- [-] `infused_grain_crop.json`
- [-] `infusion_matrix.json`
- [-] `jar_brain.json`
- [-] `jar_brass.json`
- [-] `jar_gold.json`
- [-] `jar_node.json`
- [-] `jar_normal.json`
- [-] `jar_thaumium.json`
- [-] `jar_void.json`
- [-] `lamp_arcane.json`
- [-] `lamp_fertility.json`
- [-] `lamp_growth.json`
- [-] `levitator.json`
- [-] `matrix_cost.json`
- [-] `matrix_speed.json`
- [-] `necromancy_tablet.json`
- [-] `nightshade_bush.json`
- [-] `nitor_black.json`
- [-] `nitor_blue.json`
- [-] `nitor_brown.json`
- [-] `nitor_cyan.json`
- [-] `nitor_gray.json`
- [-] `nitor_green.json`
- [-] `nitor_light_blue.json`
- [-] `nitor_light_gray.json`
- [-] `nitor_lime.json`
- [-] `nitor_magenta.json`
- [-] `nitor_orange.json`
- [-] `nitor_pink.json`
- [-] `nitor_purple.json`
- [-] `nitor_red.json`
- [-] `nitor_white.json`
- [-] `nitor_yellow.json`
- [-] `node_converter.json`
- [-] `node_stabilizer.json`
- [-] `node_stabilizer_advanced.json`
- [-] `node_transducer.json`
- [-] `obsidian_totem.json`
- [-] `pattern_crafter.json`
- [-] `paving_stone.json`
- [-] `paving_stone_barrier.json`
- [-] `paving_stone_travel.json`
- [-] `pedestal_ancient.json`
- [-] `pedestal_arcane.json`
- [-] `pedestal_eldritch.json`
- [-] `porous_stone.json`
- [-] `potion_sprayer.json`
- [-] `potted_cinderpearl.json`
- [-] `potted_greatwood_sapling.json`
- [-] `potted_nightshade_bush.json`
- [-] `potted_shimmerleaf.json`
- [-] `potted_silverwood_sapling.json`
- [-] `potted_vishroom.json`
- [-] `potted_warpwood_sapling.json`
- [-] `quartz_ore.json`
- [-] `recharge_pedestal.json`
- [-] `redstone_relay.json`
- [-] `research_table.json`
- [-] `rift_jar.json`
- [-] `rift_monitor.json`
- [-] `shimmerleaf.json`
- [-] `silverwood_button.json`
- [-] `silverwood_fence.json`
- [-] `silverwood_fence_gate.json`
- [-] `silverwood_leaves.json`
- [-] `silverwood_log.json`
- [-] `silverwood_log_knot.json`
- [-] `silverwood_planks.json`
- [-] `silverwood_pressure_plate.json`
- [-] `silverwood_sapling.json`
- [-] `silverwood_sign.json`
- [-] `silverwood_slab.json`
- [-] `silverwood_stairs.json`
- [-] `silverwood_wall_sign.json`
- [-] `silverwood_wood.json`
- [-] `smelter.json`
- [-] `smelter_aux.json`
- [-] `smelter_thaumium.json`
- [-] `smelter_vent.json`
- [-] `smelter_void.json`
- [-] `spa.json`
- [-] `stabilizer.json`
- [-] `starfield_glass_fracture.json`
- [-] `starfield_glass_mirror.json`
- [-] `starfield_glass_rift.json`
- [-] `table_stone.json`
- [-] `table_wood.json`
- [-] `taint_crust.json`
- [-] `taint_feature.json`
- [-] `taint_fibre.json`
- [-] `taint_geyser.json`
- [-] `taint_log.json`
- [-] `taint_rock.json`
- [-] `taint_soil.json`
- [-] `thaumatorium.json`
- [-] `thaumium_block.json`
- [-] `tube_buffer.json`
- [-] `tube_filter.json`
- [-] `tube_normal.json`
- [-] `tube_oneway.json`
- [-] `tube_restricted.json`
- [-] `tube_valve.json`
- [-] `vis_battery.json`
- [-] `vis_generator.json`
- [-] `vis_relay.json`
- [-] `vishroom.json`
- [-] `visnerite_ore.json`
- [-] `void_metal_block.json`
- [-] `void_siphon.json`
- [-] `warpwood_button.json`
- [-] `warpwood_fence.json`
- [-] `warpwood_fence_gate.json`
- [-] `warpwood_leaves.json`
- [-] `warpwood_log.json`
- [-] `warpwood_log_knot.json`
- [-] `warpwood_planks.json`
- [-] `warpwood_pressure_plate.json`
- [-] `warpwood_sapling.json`
- [-] `warpwood_sign.json`
- [-] `warpwood_slab.json`
- [-] `warpwood_stairs.json`
- [-] `warpwood_wall_sign.json`
- [-] `warpwood_wood.json`

### `src\main\resources\data\arcaneresearch\neoforge\biome_modifier`

- [-] `add_brainy_zombie_spawns.json`
- [-] `add_cinderpearl.json`
- [-] `add_crystal_clusters.json`
- [-] `add_crystal_ender.json`
- [-] `add_crystal_nether.json`
- [-] `add_grass_ambient.json`
- [-] `add_greatwood_trees.json`
- [-] `add_greatwood_trees_plains.json`
- [-] `add_magical_mushrooms.json`
- [-] `add_mossy_cobble.json`
- [-] `add_nether_spawns.json`
- [-] `add_nightshade.json`
- [-] `add_obsidian_totems.json`
- [-] `add_pech_spawns.json`
- [-] `add_silverwood_trees.json`
- [-] `add_thaumcraft_ores.json`
- [-] `add_vishroom.json`
- [-] `add_vishroom_magical.json`
- [-] `add_visnerite_ore.json`
- [-] `add_warpwood_trees.json`

### `src\main\resources\data\arcaneresearch\recipe\arcane_workbench`

- [-] `activatorrail.json`
- [-] `alembic.json`
- [-] `arcane_ear.json`
- [-] `arcane_lamp.json`
- [-] `arcane_workbench.json`
- [-] `aura_totem.json`
- [-] `banner_black.json`
- [-] `banner_blue.json`
- [-] `banner_brown.json`
- [-] `banner_cyan.json`
- [-] `banner_gray.json`
- [-] `banner_green.json`
- [-] `banner_light_blue.json`
- [-] `banner_light_gray.json`
- [-] `banner_lime.json`
- [-] `banner_magenta.json`
- [-] `banner_orange.json`
- [-] `banner_pink.json`
- [-] `banner_purple.json`
- [-] `banner_red.json`
- [-] `banner_white.json`
- [-] `banner_yellow.json`
- [-] `bellows.json`
- [-] `bone_bow.json`
- [-] `brain_box.json`
- [-] `cap_ichor.json`
- [-] `caster_basic.json`
- [-] `centrifuge.json`
- [-] `cloth_boots.json`
- [-] `cloth_chest.json`
- [-] `cloth_legs.json`
- [-] `condenser.json`
- [-] `condenser_lattice.json`
- [-] `crimson_plating.json`
- [-] `crimson_praetor_helm.json`
- [-] `crimson_stained_cloth.json`
- [-] `crucible.json`
- [-] `deconstruction_table.json`
- [-] `dioptra.json`
- [-] `eldritch_eye.json`
- [-] `eldritch_stone.json`
- [-] `enchanted_fabric.json`
- [-] `essentia_transport_input.json`
- [-] `essentia_transport_output.json`
- [-] `filter.json`
- [-] `focus_ender_chest.json`
- [-] `focus_pouch.json`
- [-] `focus_smelt.json`
- [-] `fragment_of_creation.json`
- [-] `funnel.json`
- [-] `goggles.json`
- [-] `golem_module_aggression.json`
- [-] `golem_module_vision.json`
- [-] `grapple_gun.json`
- [-] `grapple_gun_spool.json`
- [-] `grapple_gun_tip.json`
- [-] `hungry_chest.json`
- [-] `ichor_axe.json`
- [-] `ichor_cloth.json`
- [-] `ichor_pick.json`
- [-] `ichor_shovel.json`
- [-] `ichor_sword.json`
- [-] `ichorcloth_boots.json`
- [-] `ichorcloth_chest.json`
- [-] `ichorcloth_helm.json`
- [-] `ichorcloth_legs.json`
- [-] `ichorium.json`
- [-] `infused_seeds_aer.json`
- [-] `infused_seeds_alienis.json`
- [-] `infused_seeds_alkimia.json`
- [-] `infused_seeds_aqua.json`
- [-] `infused_seeds_auram.json`
- [-] `infused_seeds_aversio.json`
- [-] `infused_seeds_bestia.json`
- [-] `infused_seeds_cognitio.json`
- [-] `infused_seeds_desiderium.json`
- [-] `infused_seeds_exanimis.json`
- [-] `infused_seeds_fabrico.json`
- [-] `infused_seeds_gelum.json`
- [-] `infused_seeds_herba.json`
- [-] `infused_seeds_humanus.json`
- [-] `infused_seeds_ignis.json`
- [-] `infused_seeds_instrumentum.json`
- [-] `infused_seeds_lux.json`
- [-] `infused_seeds_machina.json`
- [-] `infused_seeds_metallum.json`
- [-] `infused_seeds_mortuus.json`
- [-] `infused_seeds_motus.json`
- [-] `infused_seeds_ordo.json`
- [-] `infused_seeds_perditio.json`
- [-] `infused_seeds_permutatio.json`
- [-] `infused_seeds_potentia.json`
- [-] `infused_seeds_praecantatio.json`
- [-] `infused_seeds_praemunio.json`
- [-] `infused_seeds_sensus.json`
- [-] `infused_seeds_spiritus.json`
- [-] `infused_seeds_tenebrae.json`
- [-] `infused_seeds_terra.json`
- [-] `infused_seeds_vacuos.json`
- [-] `infused_seeds_victus.json`
- [-] `infused_seeds_vinculum.json`
- [-] `infused_seeds_vitium.json`
- [-] `infused_seeds_vitreus.json`
- [-] `infused_seeds_volatus.json`
- [-] `infusion_matrix.json`
- [-] `inlay.json`
- [-] `jar_brass.json`
- [-] `jar_gold.json`
- [-] `jar_thaumium.json`
- [-] `jar_void.json`
- [-] `levitator.json`
- [-] `magic_funguar.json`
- [-] `matrix_cost.json`
- [-] `matrix_speed.json`
- [-] `mechanism_complex.json`
- [-] `mechanism_simple.json`
- [-] `metal_alchemical.json`
- [-] `metal_alchemical_advanced.json`
- [-] `mind_clockwork.json`
- [-] `mirrored_glass.json`
- [-] `mnemonic_matrix.json`
- [-] `morphic_resonator.json`
- [-] `node_converter.json`
- [-] `node_stabilizer.json`
- [-] `node_transducer.json`
- [-] `pattern_crafter.json`
- [-] `paving_barrier.json`
- [-] `paving_travel.json`
- [-] `pedestal_ancient.json`
- [-] `pedestal_arcane.json`
- [-] `pedestal_eldritch.json`
- [-] `phial_essence.json`
- [-] `portal_scroll.json`
- [-] `potion_sprayer.json`
- [-] `primal_arrow_air.json`
- [-] `primal_arrow_earth.json`
- [-] `primal_arrow_entropy.json`
- [-] `primal_arrow_fire.json`
- [-] `primal_arrow_order.json`
- [-] `primal_arrow_water.json`
- [-] `primal_charm.json`
- [-] `primordial_mote.json`
- [-] `primordial_nodule.json`
- [-] `recharge_pedestal.json`
- [-] `redstone_inlay.json`
- [-] `redstone_relay.json`
- [-] `research_table.json`
- [-] `resonator.json`
- [-] `rift_jar.json`
- [-] `rift_monitor.json`
- [-] `robe_boots.json`
- [-] `robe_chest.json`
- [-] `robe_legs.json`
- [-] `sanity_checker.json`
- [-] `seal_blank.json`
- [-] `shadow_cloth.json`
- [-] `smelter_aux.json`
- [-] `smelter_basic.json`
- [-] `smelter_thaumium.json`
- [-] `smelter_vent.json`
- [-] `smelter_void.json`
- [-] `spa.json`
- [-] `stabilizer.json`
- [-] `summon0.json`
- [-] `thaumic_alloy_plating.json`
- [-] `thaumium_shield.json`
- [-] `thaumometer.json`
- [-] `thaumonomicon_written.json`
- [-] `tube.json`
- [-] `tube_buffer.json`
- [-] `tube_filter.json`
- [-] `tube_oneway.json`
- [-] `tube_restrict.json`
- [-] `tube_valve.json`
- [-] `turret_crossbow.json`
- [-] `turret_crossbow_advanced.json`
- [-] `vis_battery.json`
- [-] `vis_generator.json`
- [-] `vis_relay.json`
- [-] `vis_resonator.json`
- [-] `visnerite_ingot.json`
- [-] `void_blood.json`
- [-] `wand_cap_brass.json`
- [-] `wand_cap_cloth.json`
- [-] `wand_cap_copper.json`
- [-] `wand_cap_crimsoncloth.json`
- [-] `wand_cap_gold.json`
- [-] `wand_cap_iron.json`
- [-] `wand_cap_shadowcloth.json`
- [-] `wand_cap_silver.json`
- [-] `wand_cap_thaumium.json`
- [-] `wand_cap_void.json`
- [-] `wand_rod_blaze_staff.json`
- [-] `wand_rod_bone_staff.json`
- [-] `wand_rod_greatwood.json`
- [-] `wand_rod_greatwood_staff.json`
- [-] `wand_rod_ice_staff.json`
- [-] `wand_rod_obsidian_staff.json`
- [-] `wand_rod_quartz_staff.json`
- [-] `wand_rod_reed_staff.json`
- [-] `wand_rod_silverwood_staff.json`
- [-] `wand_wood_iron.json`
- [-] `wand_workbench.json`
- [-] `warded_jar.json`
- [-] `warp_fertilizer.json`
- [-] `warpwood_staff_core.json`
- [-] `wisp_essence_from_fruit_aer.json`
- [-] `wisp_essence_from_fruit_alienis.json`
- [-] `wisp_essence_from_fruit_alkimia.json`
- [-] `wisp_essence_from_fruit_aqua.json`
- [-] `wisp_essence_from_fruit_auram.json`
- [-] `wisp_essence_from_fruit_aversio.json`
- [-] `wisp_essence_from_fruit_bestia.json`
- [-] `wisp_essence_from_fruit_cognitio.json`
- [-] `wisp_essence_from_fruit_desiderium.json`
- [-] `wisp_essence_from_fruit_exanimis.json`
- [-] `wisp_essence_from_fruit_fabrico.json`
- [-] `wisp_essence_from_fruit_gelum.json`
- [-] `wisp_essence_from_fruit_herba.json`
- [-] `wisp_essence_from_fruit_humanus.json`
- [-] `wisp_essence_from_fruit_ignis.json`
- [-] `wisp_essence_from_fruit_instrumentum.json`
- [-] `wisp_essence_from_fruit_lux.json`
- [-] `wisp_essence_from_fruit_machina.json`
- [-] `wisp_essence_from_fruit_metallum.json`
- [-] `wisp_essence_from_fruit_mortuus.json`
- [-] `wisp_essence_from_fruit_motus.json`
- [-] `wisp_essence_from_fruit_ordo.json`
- [-] `wisp_essence_from_fruit_perditio.json`
- [-] `wisp_essence_from_fruit_permutatio.json`
- [-] `wisp_essence_from_fruit_potentia.json`
- [-] `wisp_essence_from_fruit_praecantatio.json`
- [-] `wisp_essence_from_fruit_praemunio.json`
- [-] `wisp_essence_from_fruit_sensus.json`
- [-] `wisp_essence_from_fruit_spiritus.json`
- [-] `wisp_essence_from_fruit_tenebrae.json`
- [-] `wisp_essence_from_fruit_terra.json`
- [-] `wisp_essence_from_fruit_vacuos.json`
- [-] `wisp_essence_from_fruit_victus.json`
- [-] `wisp_essence_from_fruit_vinculum.json`
- [-] `wisp_essence_from_fruit_vitium.json`
- [-] `wisp_essence_from_fruit_vitreus.json`
- [-] `wisp_essence_from_fruit_volatus.json`
- [-] `workbench_charger.json`

### `src\main\resources\data\arcaneresearch\recipe`

- [-] `chiseled_dark_quartz_block.json`
- [-] `condensed_aer_soul_aspect.json`
- [-] `condensed_alienis_soul_aspect.json`
- [-] `condensed_aqua_soul_aspect.json`
- [-] `condensed_bestia_soul_aspect.json`
- [-] `condensed_exanimis_soul_aspect.json`
- [-] `condensed_gelum_soul_aspect.json`
- [-] `condensed_herba_soul_aspect.json`
- [-] `condensed_humanus_soul_aspect.json`
- [-] `condensed_ignis_soul_aspect.json`
- [-] `condensed_metallum_soul_aspect.json`
- [-] `condensed_motus_soul_aspect.json`
- [-] `condensed_praecantatio_soul_aspect.json`
- [-] `condensed_tenebrae_soul_aspect.json`
- [-] `condensed_terra_soul_aspect.json`
- [-] `condensed_victus_soul_aspect.json`
- [-] `condensed_vitium_soul_aspect.json`
- [-] `condensed_volatus_soul_aspect.json`

### `src\main\resources\data\arcaneresearch\recipe\crafting`

- [-] `amber_block.json`
- [-] `amber_block_from_brick.json`
- [-] `amber_brick.json`
- [-] `amber_brick_button.json`
- [-] `amber_brick_fence.json`
- [-] `amber_brick_pressure_plate.json`
- [-] `amber_brick_slab.json`
- [-] `amber_brick_stairs.json`
- [-] `amber_button.json`
- [-] `amber_fence.json`
- [-] `amber_from_block.json`
- [-] `amber_pressure_plate.json`
- [-] `amber_slab.json`
- [-] `amber_stairs.json`
- [-] `ancient_stone_slab.json`
- [-] `ancient_stone_stairs.json`
- [-] `arcane_ear_toggle.json`
- [-] `arcane_stone.json`
- [-] `arcane_stone_brick.json`
- [-] `arcane_stone_brick_slab.json`
- [-] `arcane_stone_brick_stairs.json`
- [-] `arcane_stone_button.json`
- [-] `arcane_stone_fence.json`
- [-] `arcane_stone_pressure_plate.json`
- [-] `arcane_stone_slab.json`
- [-] `arcane_stone_stairs.json`
- [-] `bauble_amulet.json`
- [-] `bauble_amulet_fancy.json`
- [-] `bauble_girdle.json`
- [-] `bauble_girdle_fancy.json`
- [-] `bauble_ring.json`
- [-] `bauble_ring_fancy.json`
- [-] `brass_block.json`
- [-] `brass_ingot_to_nuggets.json`
- [-] `brass_ingots_from_block.json`
- [-] `brass_nuggets_to_ingot.json`
- [-] `bucket_flux_goo.json`
- [-] `candle_black.json`
- [-] `candle_blue.json`
- [-] `candle_brown.json`
- [-] `candle_cyan.json`
- [-] `candle_gray.json`
- [-] `candle_green.json`
- [-] `candle_light_blue.json`
- [-] `candle_light_gray.json`
- [-] `candle_lime.json`
- [-] `candle_magenta.json`
- [-] `candle_orange.json`
- [-] `candle_pink.json`
- [-] `candle_purple.json`
- [-] `candle_red.json`
- [-] `candle_white.json`
- [-] `candle_white_dye.json`
- [-] `candle_yellow.json`
- [-] `cinderpearl_to_blazepowder.json`
- [-] `copper_ingot_to_nuggets.json`
- [-] `eldritch_stone_slab.json`
- [-] `eldritch_stone_tile.json`
- [-] `flesh_block.json`
- [-] `golem_bell.json`
- [-] `greatwood_button.json`
- [-] `greatwood_fence.json`
- [-] `greatwood_fence_gate.json`
- [-] `greatwood_planks.json`
- [-] `greatwood_pressure_plate.json`
- [-] `greatwood_sign.json`
- [-] `greatwood_slab.json`
- [-] `greatwood_stairs.json`
- [-] `greatwood_wood.json`
- [-] `hollow_dagger.json`
- [-] `jar_brace.json`
- [-] `jar_label.json`
- [-] `jar_label_essentia.json`
- [-] `jar_label_null.json`
- [-] `nitor_black.json`
- [-] `nitor_blue.json`
- [-] `nitor_brown.json`
- [-] `nitor_cyan.json`
- [-] `nitor_gray.json`
- [-] `nitor_green.json`
- [-] `nitor_light_blue.json`
- [-] `nitor_light_gray.json`
- [-] `nitor_lime.json`
- [-] `nitor_magenta.json`
- [-] `nitor_orange.json`
- [-] `nitor_pink.json`
- [-] `nitor_purple.json`
- [-] `nitor_red.json`
- [-] `nitor_white.json`
- [-] `nitor_yellow.json`
- [-] `phial.json`
- [-] `plate_brass.json`
- [-] `plate_iron.json`
- [-] `plate_thaumium.json`
- [-] `plate_void.json`
- [-] `quartz_nuggets_to_quartz.json`
- [-] `quartz_to_nuggets.json`
- [-] `quicksilver_nuggets_to_quicksilver.json`
- [-] `quicksilver_to_nuggets.json`
- [-] `rotten_flesh_from_block.json`
- [-] `scribing_tools.json`
- [-] `scribing_tools_bottle.json`
- [-] `scribing_tools_refill.json`
- [-] `shadowmetal_axe.json`
- [-] `shadowmetal_hoe.json`
- [-] `shadowmetal_ingot_to_nuggets.json`
- [-] `shadowmetal_nuggets_to_ingot.json`
- [-] `shadowmetal_pickaxe.json`
- [-] `shadowmetal_shovel.json`
- [-] `shadowmetal_sword.json`
- [-] `shimmerleaf_to_quicksilver.json`
- [-] `silverwood_button.json`
- [-] `silverwood_fence.json`
- [-] `silverwood_fence_gate.json`
- [-] `silverwood_planks.json`
- [-] `silverwood_pressure_plate.json`
- [-] `silverwood_sign.json`
- [-] `silverwood_slab.json`
- [-] `silverwood_stairs.json`
- [-] `silverwood_wood.json`
- [-] `table_stone.json`
- [-] `table_wood.json`
- [-] `thaumium_axe.json`
- [-] `thaumium_block.json`
- [-] `thaumium_boots.json`
- [-] `thaumium_chest.json`
- [-] `thaumium_helm.json`
- [-] `thaumium_hoe.json`
- [-] `thaumium_ingot_to_nuggets.json`
- [-] `thaumium_ingots_from_block.json`
- [-] `thaumium_legs.json`
- [-] `thaumium_nuggets_to_ingot.json`
- [-] `thaumium_pick.json`
- [-] `thaumium_shovel.json`
- [-] `thaumium_sword.json`
- [-] `triple_meat_treat.json`
- [-] `void_axe.json`
- [-] `void_block.json`
- [-] `void_boots.json`
- [-] `void_chest.json`
- [-] `void_helm.json`
- [-] `void_hoe.json`
- [-] `void_ingot_to_nuggets.json`
- [-] `void_ingots_from_block.json`
- [-] `void_legs.json`
- [-] `void_nuggets_to_ingot.json`
- [-] `void_pick.json`
- [-] `void_shovel.json`
- [-] `void_sword.json`
- [-] `warpwood_button.json`
- [-] `warpwood_fence.json`
- [-] `warpwood_fence_gate.json`
- [-] `warpwood_pressure_plate.json`
- [-] `warpwood_sign.json`
- [-] `warpwood_wand_rod.json`
- [-] `warpwood_wood.json`

### `src\main\resources\data\arcaneresearch\recipe\crucible`

- [-] `alumentum.json`
- [-] `amber.json`
- [-] `bath_salts.json`
- [-] `bottle_taint.json`
- [-] `brass_ingot.json`
- [-] `cluster_cinnabar.json`
- [-] `cluster_copper.json`
- [-] `cluster_gold.json`
- [-] `cluster_iron.json`
- [-] `everfull_urn.json`
- [-] `focus_basic.json`
- [-] `hedge_clay.json`
- [-] `hedge_cobweb.json`
- [-] `hedge_dye.json`
- [-] `hedge_glowstone.json`
- [-] `hedge_gunpowder.json`
- [-] `hedge_lava.json`
- [-] `hedge_slime.json`
- [-] `hedge_string.json`
- [-] `leather.json`
- [-] `liquid_death.json`
- [-] `nitor.json`
- [-] `phial_empty.json`
- [-] `quicksilver.json`
- [-] `sanity_soap.json`
- [-] `seal_breaker_advanced.json`
- [-] `seal_empty.json`
- [-] `seal_empty_advanced.json`
- [-] `seal_fill.json`
- [-] `seal_fill_advanced.json`
- [-] `seal_guard.json`
- [-] `seal_guard_advanced.json`
- [-] `seal_lumber.json`
- [-] `seal_pickup.json`
- [-] `seal_pickup_advanced.json`
- [-] `seal_provider.json`
- [-] `seal_stock.json`
- [-] `seal_use.json`
- [-] `shadowmetal_ingot.json`
- [-] `tainted_unbalanced_shard.json`
- [-] `tallow.json`
- [-] `tallow_candles.json`
- [-] `thaumium_ingot.json`
- [-] `vis_crystal_aer.json`
- [-] `vis_crystal_alienis.json`
- [-] `vis_crystal_alkimia.json`
- [-] `vis_crystal_aqua.json`
- [-] `vis_crystal_auram.json`
- [-] `vis_crystal_aversio.json`
- [-] `vis_crystal_bestia.json`
- [-] `vis_crystal_cognitio.json`
- [-] `vis_crystal_desiderium.json`
- [-] `vis_crystal_exanimis.json`
- [-] `vis_crystal_fabrico.json`
- [-] `vis_crystal_gelum.json`
- [-] `vis_crystal_herba.json`
- [-] `vis_crystal_humanus.json`
- [-] `vis_crystal_ignis.json`
- [-] `vis_crystal_instrumentum.json`
- [-] `vis_crystal_lux.json`
- [-] `vis_crystal_machina.json`
- [-] `vis_crystal_metallum.json`
- [-] `vis_crystal_mortuus.json`
- [-] `vis_crystal_motus.json`
- [-] `vis_crystal_ordo.json`
- [-] `vis_crystal_perditio.json`
- [-] `vis_crystal_permutatio.json`
- [-] `vis_crystal_potentia.json`
- [-] `vis_crystal_praecantatio.json`
- [-] `vis_crystal_praemunio.json`
- [-] `vis_crystal_sensus.json`
- [-] `vis_crystal_spiritus.json`
- [-] `vis_crystal_tenebrae.json`
- [-] `vis_crystal_terra.json`
- [-] `vis_crystal_vacuos.json`
- [-] `vis_crystal_victus.json`
- [-] `vis_crystal_vinculum.json`
- [-] `vis_crystal_vitium.json`
- [-] `vis_crystal_vitreus.json`
- [-] `vis_crystal_volatus.json`
- [-] `vishroom_brown.json`
- [-] `vishroom_red.json`
- [-] `void_ingot.json`
- [-] `void_seed.json`
- [-] `warped_unbalanced_shard.json`
- [-] `zombie_brain.json`

### `src\main\resources\data\arcaneresearch\recipe`

- [-] `dark_quartz_block.json`
- [-] `dark_quartz_button.json`
- [-] `dark_quartz_fence.json`
- [-] `dark_quartz_from_charcoal.json`
- [-] `dark_quartz_from_coal.json`
- [-] `dark_quartz_pillar.json`
- [-] `dark_quartz_pressure_plate.json`
- [-] `dark_quartz_slab.json`
- [-] `dark_quartz_stairs.json`
- [-] `discovered_table.json`
- [-] `fortified_glass.json`
- [-] `fortified_glass_pane.json`

### `src\main\resources\data\arcaneresearch\recipe\infusion`

- [-] `arcane_bore.json`
- [-] `autocaster.json`
- [-] `biothaumic_mind.json`
- [-] `block_talisman.json`
- [-] `blood_sword.json`
- [-] `causality_collapser.json`
- [-] `charm_undying.json`
- [-] `cleansing_talisman.json`
- [-] `cloud_ring.json`
- [-] `crimson_cult_blade.json`
- [-] `crystal_cluster_air.json`
- [-] `crystal_cluster_earth.json`
- [-] `crystal_cluster_entropy.json`
- [-] `crystal_cluster_fire.json`
- [-] `crystal_cluster_flux.json`
- [-] `crystal_cluster_order.json`
- [-] `crystal_cluster_water.json`
- [-] `curiosity_band.json`
- [-] `elemental_axe.json`
- [-] `elemental_hoe.json`
- [-] `elemental_pick.json`
- [-] `elemental_shovel.json`
- [-] `elemental_sword.json`
- [-] `focus_advanced.json`
- [-] `focus_deflect.json`
- [-] `focus_dislocation.json`
- [-] `focus_flight.json`
- [-] `focus_greater.json`
- [-] `focus_heal.json`
- [-] `focus_lumos.json`
- [-] `focus_mage_mace.json`
- [-] `focus_shadowbeam.json`
- [-] `focus_taint_swarm.json`
- [-] `focus_telekinesis.json`
- [-] `focus_vis_shard.json`
- [-] `focus_xp_drain.json`
- [-] `fortress_chest.json`
- [-] `fortress_helm.json`
- [-] `fortress_legs.json`
- [-] `hand_mirror.json`
- [-] `helm_goggles.json`
- [-] `ichor.json`
- [-] `ichor_axe_gem.json`
- [-] `ichor_pick_gem.json`
- [-] `ichor_shovel_gem.json`
- [-] `ichor_sword_gem.json`
- [-] `ichorcloth_boots_gem.json`
- [-] `ichorcloth_chest_gem.json`
- [-] `ichorcloth_helm_gem.json`
- [-] `ichorcloth_legs_gem.json`
- [-] `infused_seeds_aer.json`
- [-] `infused_seeds_alienis.json`
- [-] `infused_seeds_alkimia.json`
- [-] `infused_seeds_aqua.json`
- [-] `infused_seeds_auram.json`
- [-] `infused_seeds_aversio.json`
- [-] `infused_seeds_bestia.json`
- [-] `infused_seeds_cognitio.json`
- [-] `infused_seeds_desiderium.json`
- [-] `infused_seeds_exanimis.json`
- [-] `infused_seeds_fabrico.json`
- [-] `infused_seeds_gelum.json`
- [-] `infused_seeds_herba.json`
- [-] `infused_seeds_humanus.json`
- [-] `infused_seeds_ignis.json`
- [-] `infused_seeds_instrumentum.json`
- [-] `infused_seeds_lux.json`
- [-] `infused_seeds_machina.json`
- [-] `infused_seeds_metallum.json`
- [-] `infused_seeds_mortuus.json`
- [-] `infused_seeds_motus.json`
- [-] `infused_seeds_ordo.json`
- [-] `infused_seeds_perditio.json`
- [-] `infused_seeds_permutatio.json`
- [-] `infused_seeds_potentia.json`
- [-] `infused_seeds_praecantatio.json`
- [-] `infused_seeds_praemunio.json`
- [-] `infused_seeds_sensus.json`
- [-] `infused_seeds_spiritus.json`
- [-] `infused_seeds_tenebrae.json`
- [-] `infused_seeds_terra.json`
- [-] `infused_seeds_vacuos.json`
- [-] `infused_seeds_victus.json`
- [-] `infused_seeds_vinculum.json`
- [-] `infused_seeds_vitium.json`
- [-] `infused_seeds_vitreus.json`
- [-] `infused_seeds_volatus.json`
- [-] `jar_brain.json`
- [-] `lamp_fertility.json`
- [-] `lamp_growth.json`
- [-] `lumos_ring.json`
- [-] `mask_angry_ghost.json`
- [-] `mask_grinning_devil.json`
- [-] `mask_sipping_fiend.json`
- [-] `mirror.json`
- [-] `mirror_essentia.json`
- [-] `node_stabilizer_advanced.json`
- [-] `primal_crusher.json`
- [-] `rift_mover_input.json`
- [-] `rift_mover_output.json`
- [-] `rod_ichorcloth.json`
- [-] `rod_warpwood.json`
- [-] `rod_warpwood_staff.json`
- [-] `runic_amulet.json`
- [-] `runic_amulet_emergency.json`
- [-] `runic_girdle.json`
- [-] `runic_girdle_kinetic.json`
- [-] `runic_ring.json`
- [-] `runic_ring_charged.json`
- [-] `runic_ring_regen.json`
- [-] `seal_breaker.json`
- [-] `seal_butcher.json`
- [-] `seal_harvest.json`
- [-] `shadowfortress_chestplate.json`
- [-] `shadowfortress_helmet.json`
- [-] `shadowfortress_leggings.json`
- [-] `shard_of_creation.json`
- [-] `summon_infused_aer.json`
- [-] `summon_infused_alienis.json`
- [-] `summon_infused_aqua.json`
- [-] `summon_infused_bestia.json`
- [-] `summon_infused_corpus.json`
- [-] `summon_infused_exanimis.json`
- [-] `summon_infused_humanus.json`
- [-] `summon_infused_ignis.json`
- [-] `summon_infused_iter.json`
- [-] `summon_infused_limus.json`
- [-] `summon_infused_messis.json`
- [-] `summon_infused_metallum.json`
- [-] `summon_infused_pannus.json`
- [-] `summon_infused_praecantatio.json`
- [-] `summon_infused_terra.json`
- [-] `summon_infused_venenum.json`
- [-] `summon_infused_volatus.json`
- [-] `thaumium_boots.json`
- [-] `thaumium_chest.json`
- [-] `thaumium_helm.json`
- [-] `thaumium_legs.json`
- [-] `thaumium_sword.json`
- [-] `traveller_boots.json`
- [-] `verdant_charm.json`
- [-] `verdant_charm_life.json`
- [-] `verdant_charm_sustain.json`
- [-] `verdant_heart.json`
- [-] `verdant_heart_life.json`
- [-] `verdant_heart_sustain.json`
- [-] `vis_amulet.json`
- [-] `void_axe.json`
- [-] `void_boots.json`
- [-] `void_chest.json`
- [-] `void_helm.json`
- [-] `void_hoe.json`
- [-] `void_legs.json`
- [-] `void_pick.json`
- [-] `void_robe_chest.json`
- [-] `void_robe_helm.json`
- [-] `void_robe_legs.json`
- [-] `void_shield.json`
- [-] `void_shovel.json`
- [-] `void_siphon.json`
- [-] `void_sword.json`
- [-] `voidfortress_chestplate.json`
- [-] `voidfortress_helmet.json`
- [-] `voidfortress_leggings.json`
- [-] `voidseer_charm.json`
- [-] `voidseer_pearl.json`
- [-] `wand_cap_shadowmetal.json`
- [-] `wand_focus_builder.json`
- [-] `wand_focus_excavation.json`
- [-] `wand_focus_fire.json`
- [-] `wand_focus_frost.json`
- [-] `wand_focus_grapple.json`
- [-] `wand_focus_hellbat.json`
- [-] `wand_focus_hole.json`
- [-] `wand_focus_pech.json`
- [-] `wand_focus_primal.json`
- [-] `wand_focus_shard.json`
- [-] `wand_focus_shock.json`
- [-] `wand_focus_trade.json`
- [-] `wand_focus_warding.json`
- [-] `wand_rod_blaze.json`
- [-] `wand_rod_bone.json`
- [-] `wand_rod_ice.json`
- [-] `wand_rod_obsidian.json`
- [-] `wand_rod_primal_staff.json`
- [-] `wand_rod_quartz.json`
- [-] `wand_rod_reed.json`
- [-] `wand_rod_silverwood.json`
- [-] `xp_talisman.json`

### `src\main\resources\data\arcaneresearch\recipe\infusion_enchantment`

- [-] `ie_arcing.json`
- [-] `ie_burrowing.json`
- [-] `ie_collector.json`
- [-] `ie_destructive.json`
- [-] `ie_essence.json`
- [-] `ie_lamplight.json`
- [-] `ie_refining.json`
- [-] `ie_sounding.json`

### `src\main\resources\data\arcaneresearch\recipe`

- [-] `salis_mundus.json`

### `src\main\resources\data\arcaneresearch\recipe\smelting`

- [-] `log_greatwood.json`
- [-] `log_silverwood.json`
- [-] `ore_amber.json`
- [-] `ore_amber_deepslate.json`
- [-] `ore_cinnabar.json`
- [-] `ore_cinnabar_deepslate.json`
- [-] `ore_quartz.json`
- [-] `ore_quartz_deepslate.json`

### `src\main\resources\data\arcaneresearch\recipe`

- [-] `starfield_glass_fracture.json`
- [-] `starfield_glass_mirror.json`
- [-] `starfield_glass_rift.json`

### `src\main\resources\data\arcaneresearch\recipe\stonecutting`

- [-] `amber_brick_slab_from_amber_brick_stonecutting.json`
- [-] `amber_brick_stairs_from_amber_brick_stonecutting.json`
- [-] `amber_slab_from_amber_block_stonecutting.json`
- [-] `amber_stairs_from_amber_block_stonecutting.json`
- [-] `ancient_stone_slab_from_ancient_stone_stonecutting.json`
- [-] `ancient_stone_stairs_from_ancient_stone_stonecutting.json`
- [-] `arcane_stone_brick_from_arcane_stone_stonecutting.json`
- [-] `arcane_stone_brick_slab_from_arcane_stone_brick_stonecutting.json`
- [-] `arcane_stone_brick_slab_from_arcane_stone_stonecutting.json`
- [-] `arcane_stone_brick_stairs_from_arcane_stone_brick_stonecutting.json`
- [-] `arcane_stone_brick_stairs_from_arcane_stone_stonecutting.json`
- [-] `arcane_stone_slab_from_arcane_stone_stonecutting.json`
- [-] `arcane_stone_stairs_from_arcane_stone_stonecutting.json`
- [-] `chiseled_dark_quartz_block_from_dark_quartz_block_stonecutting.json`
- [-] `dark_quartz_pillar_from_dark_quartz_block_stonecutting.json`
- [-] `dark_quartz_slab_from_dark_quartz_block_stonecutting.json`
- [-] `dark_quartz_stairs_from_dark_quartz_block_stonecutting.json`
- [-] `eldritch_stone_slab_from_eldritch_stone_tile_stonecutting.json`
- [-] `eldritch_stone_tile_from_eldritch_stone_stonecutting.json`

### `src\main\resources\data\arcaneresearch\structure`

- [-] `eldritch_altar_structure.nbt`
- [-] `mound.nbt`
- [-] `tower.nbt`

### `src\main\resources\data\arcaneresearch\tags\block`

- [-] `ancient_stone.json`
- [-] `arcane_stone.json`
- [-] `banners.json`
- [-] `candles.json`
- [-] `crystals.json`
- [-] `jars.json`
- [-] `lamps.json`
- [-] `leaves.json`
- [-] `logs.json`
- [-] `metal_blocks.json`
- [-] `nitor.json`
- [-] `no_crystal_support.json`
- [-] `ores.json`
- [-] `pedestals.json`
- [-] `planks.json`
- [-] `saplings.json`
- [-] `tubes.json`

### `src\main\resources\data\arcaneresearch\tags\item`

- [-] `candles.json`
- [-] `clusters.json`
- [-] `dimension_shards.json`
- [-] `ingots.json`
- [-] `nitor.json`
- [-] `nuggets.json`
- [-] `plates.json`

### `src\main\resources\data\arcaneresearch\tags\item\tools`

- [-] `axes.json`
- [-] `hoes.json`
- [-] `pickaxes.json`
- [-] `shovels.json`
- [-] `swords.json`

### `src\main\resources\data\arcaneresearch\test_environment`

- [-] `default.json`

### `src\main\resources\data\arcaneresearch\test_instance`

- [-] `collect_entities_without_aspects.json`
- [-] `collect_vanilla_items_without_aspects.json`
- [-] `drops_seal_with_missing_logic.json`
- [-] `entity_drop_simulation.json`
- [-] `hauler_storage.json`
- [-] `life_leech_heals_on_attack.json`
- [-] `melee_attack_kills_and_grants_xp.json`
- [-] `mod_item_aspects.json`
- [-] `navigation_follows_movement_traits.json`
- [-] `ore_drop_simulation.json`
- [-] `placer_spawns_configured_golem.json`
- [-] `rank_progression.json`
- [-] `relay_sees_node_through_transducer.json`
- [-] `research_wallet_aspects_and_knowledge_survive_death_clone.json`
- [-] `save_load_round_trip.json`
- [-] `sign_text_survives_nbt_reload.json`
- [-] `silverwood_feature_generates_tree.json`
- [-] `silverwood_leaves_persist.json`
- [-] `silverwood_sapling_grows_on_random_tick.json`
- [-] `silverwood_sapling_grows_with_bonemeal.json`
- [-] `silverwood_worldgen_spawns_shimmerleaf.json`
- [-] `stats_follow_parts.json`
- [-] `stranger_cannot_dismantle.json`
- [-] `teleports_back_to_restriction.json`
- [-] `warp_event_roll_spawns_someone.json`
- [-] `warp_event_spawns_cultist_portal.json`
- [-] `warp_event_spawns_deep_mist_guardians.json`
- [-] `warp_event_spawns_guardian.json`
- [-] `warp_event_spawns_hostile_spiders.json`
- [-] `warp_event_spawns_illusory_spiders.json`
- [-] `warp_rules.json`

### `src\main\resources\data\arcaneresearch\worldgen\feature`

- [-] `aura_node.json`
- [-] `big_greatwood_tree.json`
- [-] `big_magic_tree.json`
- [-] `big_silverwood_tree.json`
- [-] `cinderpearl_patch.json`
- [-] `crystal.json`
- [-] `crystal_ender.json`
- [-] `crystal_nether.json`
- [-] `cultist_portal.json`
- [-] `eldritch_altar.json`
- [-] `grass_ambient_patch.json`
- [-] `greatwood_nest.json`
- [-] `greatwood_tree.json`
- [-] `hilltop_stones.json`
- [-] `magic_trees.json`
- [-] `maze_room.json`
- [-] `mossy_cobble_blob.json`
- [-] `mound.json`
- [-] `nightshade_patch.json`
- [-] `no_op.json`
- [-] `obsidian_totem.json`
- [-] `ore_amber.json`
- [-] `ore_cinnabar.json`
- [-] `ore_quartz.json`
- [-] `ore_visnerite.json`
- [-] `silverwood_tree.json`
- [-] `silverwood_tree_from_sapling.json`
- [-] `vishroom_patch.json`
- [-] `vishroom_patch_sparse.json`
- [-] `warpwood_tree.json`

### `src\main\resources\data\c\tags\block`

- [-] `bookshelves.json`
- [-] `glass_blocks.json`
- [-] `glass_panes.json`
- [-] `ores.json`

### `src\main\resources\data\c\tags\block\ores`

- [-] `amber.json`
- [-] `cinnabar.json`
- [-] `quartz.json`
- [-] `visnerite.json`

### `src\main\resources\data\c\tags\block\ores_in_ground`

- [-] `deepslate.json`
- [-] `netherrack.json`
- [-] `stone.json`

### `src\main\resources\data\c\tags\block\player_workstations`

- [-] `crafting_tables.json`

### `src\main\resources\data\c\tags\block`

- [-] `storage_blocks.json`

### `src\main\resources\data\c\tags\block\storage_blocks`

- [-] `brass.json`
- [-] `thaumium.json`
- [-] `void_metal.json`

### `src\main\resources\data\c\tags\item\clusters`

- [-] `cinnabar.json`
- [-] `copper.json`
- [-] `gold.json`
- [-] `iron.json`
- [-] `lead.json`
- [-] `quartz.json`
- [-] `silver.json`
- [-] `tin.json`

### `src\main\resources\data\c\tags\item\gems`

- [-] `amber.json`

### `src\main\resources\data\c\tags\item`

- [-] `glass_blocks.json`
- [-] `glass_panes.json`
- [-] `ingots.json`

### `src\main\resources\data\c\tags\item\ingots`

- [-] `brass.json`
- [-] `thaumium.json`
- [-] `void_metal.json`

### `src\main\resources\data\c\tags\item`

- [-] `nuggets.json`

### `src\main\resources\data\c\tags\item\nuggets`

- [-] `brass.json`
- [-] `copper.json`
- [-] `iron.json`
- [-] `lead.json`
- [-] `meat.json`
- [-] `quartz.json`
- [-] `quicksilver.json`
- [-] `rareearth.json`
- [-] `silver.json`
- [-] `thaumium.json`
- [-] `tin.json`
- [-] `void_metal.json`

### `src\main\resources\data\c\tags\item`

- [-] `ores.json`

### `src\main\resources\data\c\tags\item\ores`

- [-] `amber.json`
- [-] `cinnabar.json`
- [-] `quartz.json`
- [-] `visnerite.json`

### `src\main\resources\data\c\tags\item\ores_in_ground`

- [-] `deepslate.json`
- [-] `netherrack.json`
- [-] `stone.json`

### `src\main\resources\data\c\tags\item`

- [-] `plates.json`

### `src\main\resources\data\c\tags\item\plates`

- [-] `brass.json`
- [-] `iron.json`
- [-] `thaumium.json`
- [-] `void.json`

### `src\main\resources\data\c\tags\item\storage_blocks`

- [-] `brass.json`
- [-] `thaumium.json`
- [-] `void_metal.json`

### `src\main\resources\data\c\tags\item\tools`

- [-] `shield.json`

### `src\main\resources\data\curios\tags\item`

- [-] `belt.json`
- [-] `charm.json`
- [-] `head.json`
- [-] `necklace.json`
- [-] `ring.json`

### `src\main\resources\data\minecraft\recipe`

- [-] `amber_ore_smelting.json`
- [-] `cinnabar_ore_smelting.json`
- [-] `cluster_cinnabar_smelting.json`
- [-] `cluster_gold_smelting.json`
- [-] `cluster_iron_smelting.json`
- [-] `cluster_quartz_smelting.json`
- [-] `deepslate_amber_ore_smelting.json`
- [-] `deepslate_cinnabar_ore_smelting.json`
- [-] `deepslate_quartz_ore_smelting.json`
- [-] `quartz_ore_smelting.json`

### `src\main\resources\data\minecraft\tags\block`

- [-] `beacon_base_blocks.json`
- [-] `buttons.json`
- [-] `fence_gates.json`
- [-] `fences.json`
- [-] `flowers.json`
- [-] `leaves.json`
- [-] `logs.json`
- [-] `logs_that_burn.json`

### `src\main\resources\data\minecraft\tags\block\mineable`

- [-] `axe.json`
- [-] `hoe.json`
- [-] `pickaxe.json`
- [-] `shovel.json`

### `src\main\resources\data\minecraft\tags\block`

- [-] `needs_iron_tool.json`
- [-] `needs_stone_tool.json`

### `src\main\resources\data\minecraft\tags\block\ores_in_ground`

- [-] `deepslate.json`
- [-] `netherrack.json`
- [-] `stone.json`

### `src\main\resources\data\minecraft\tags\block`

- [-] `planks.json`
- [-] `pressure_plates.json`
- [-] `rails.json`
- [-] `saplings.json`
- [-] `slabs.json`
- [-] `small_flowers.json`
- [-] `stairs.json`
- [-] `standing_signs.json`
- [-] `stone_buttons.json`
- [-] `stone_pressure_plates.json`
- [-] `wall_signs.json`
- [-] `wooden_buttons.json`
- [-] `wooden_fences.json`
- [-] `wooden_pressure_plates.json`
- [-] `wooden_slabs.json`
- [-] `wooden_stairs.json`

### `src\main\resources\data\minecraft\tags\item`

- [-] `buttons.json`
- [-] `fence_gates.json`
- [-] `fences.json`
- [-] `flowers.json`
- [-] `leaves.json`
- [-] `logs.json`
- [-] `logs_that_burn.json`
- [-] `planks.json`
- [-] `pressure_plates.json`
- [-] `rails.json`
- [-] `saplings.json`
- [-] `signs.json`
- [-] `slabs.json`
- [-] `small_flowers.json`
- [-] `stairs.json`
- [-] `stone_buttons.json`
- [-] `stone_pressure_plates.json`
- [-] `wooden_buttons.json`
- [-] `wooden_fences.json`
- [-] `wooden_pressure_plates.json`
- [-] `wooden_slabs.json`
- [-] `wooden_stairs.json`

### `src\main\resources\data\minecraft\worldgen\material_rule\overworld\biome_surface`

- [-] `default.json`

### `src\main\templates\META-INF`

- [-] `neoforge.mods.toml`

### `src\test\java\arcaneresearch\testutil`

- [-] `FmlTestRuntime.java`
- [-] `NbtSync.java`
- [-] `TestGame.java`
