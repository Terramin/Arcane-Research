package arcaneresearch.init;

import java.nio.file.Path;
import java.util.function.Consumer;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.ingametest.AspectCoverageGameTest;
import arcaneresearch.ingametest.AspectSystemGameTest;
import arcaneresearch.ingametest.AuraNodeDropSimulationTest;
import arcaneresearch.ingametest.DeviceSimulationTest;
import arcaneresearch.ingametest.DropSimulationTest;
import arcaneresearch.ingametest.GolemSimulationTest;
import arcaneresearch.ingametest.GuiAuditRegressionGameTest;
import arcaneresearch.ingametest.LifestealSimulationTest;
import arcaneresearch.ingametest.PlayerDeathPersistenceSimulationTest;
import arcaneresearch.ingametest.SealSimulationTest;
import arcaneresearch.ingametest.SignPersistenceSimulationTest;
import arcaneresearch.ingametest.SilverwoodSaplingSimulationTest;
import arcaneresearch.ingametest.StructureFeaturesGameTest;
import arcaneresearch.ingametest.StructuresGameTest;
import arcaneresearch.ingametest.VisRelaySimulationTest;
import arcaneresearch.ingametest.WarpSimulationTest;
import arcaneresearch.ingametest.WarpSpawnSimulationTest;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;










@EventBusSubscriber(modid = Arcaneresearch.MODID)
public final class ModGameTests {

    private ModGameTests() {
    }

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.TEST_FUNCTION)) {
            return;
        }

        StructureUtils.testStructuresSourceDir = Path.of("ingametest");


        test(event, "collect_vanilla_items_without_aspects", AspectCoverageGameTest::collectVanillaItemsWithoutAspects);
        test(event, "collect_entities_without_aspects", AspectCoverageGameTest::collectEntitiesWithoutAspects);
        test(event, "mod_item_aspects", AspectCoverageGameTest::modItemAspects);
        test(event, "aspect_scan_identity_is_component_aware",
                AspectSystemGameTest::scanIdentityIsComponentAware);
        test(event, "aspect_empty_exact_does_not_shadow",
                AspectSystemGameTest::emptyExactDoesNotShadow);
        test(event, "aspect_cosmetic_components_are_ignored",
                AspectSystemGameTest::cosmeticComponentsAreIgnored);
        test(event, "aspect_reload_drops_derived_only",
                AspectSystemGameTest::reloadDropsDerivedOnly);

        test(event, "knot_drops_each_aspect_once", AuraNodeDropSimulationTest::knotDropsEachAspectOnce);


        test(event, "entity_drop_simulation", DropSimulationTest::entityDropSimulation);
        test(event, "ore_drop_simulation", DropSimulationTest::oreDropSimulation);

        test(event, "relay_gates_and_strengthens", DeviceSimulationTest::relayGatesAndStrengthens);
        test(event, "ear_detects_note_and_toggles", DeviceSimulationTest::earDetectsNoteAndToggles);
        test(event, "pattern_crafter_crafts_from_chests", DeviceSimulationTest::patternCrafterCraftsFromChests);


        test(event, "stats_follow_parts", GolemSimulationTest::statsFollowParts);
        test(event, "rank_progression", GolemSimulationTest::rankProgression);
        test(event, "hauler_storage", GolemSimulationTest::haulerStorage);
        test(event, "navigation_follows_movement_traits", GolemSimulationTest::navigationFollowsMovementTraits);
        test(event, "save_load_round_trip", GolemSimulationTest::saveLoadRoundTrip);
        test(event, "melee_attack_kills_and_grants_xp", GolemSimulationTest::meleeAttackKillsAndGrantsXp);
        test(event, "placer_spawns_configured_golem", GolemSimulationTest::placerSpawnsConfiguredGolem);
        test(event, "stranger_cannot_dismantle", GolemSimulationTest::strangerCannotDismantle);
        test(event, "teleports_back_to_restriction", GolemSimulationTest::teleportsBackToRestriction);


        test(event, "life_leech_heals_on_attack", LifestealSimulationTest::lifeLeechHealsOnAttack);


        test(event, "research_wallet_aspects_and_knowledge_survive_death_clone",
                PlayerDeathPersistenceSimulationTest::researchWalletAspectsAndKnowledgeSurviveDeathClone);


        test(event, "drops_seal_with_missing_logic", SealSimulationTest::dropsSealWithMissingLogic);


        test(event, "sign_text_survives_nbt_reload", SignPersistenceSimulationTest::signTextSurvivesNbtReload);


        test(event, "silverwood_sapling_grows_with_bonemeal", SilverwoodSaplingSimulationTest::silverwoodSaplingGrowsWithBonemeal);
        test(event, "silverwood_feature_generates_tree", SilverwoodSaplingSimulationTest::silverwoodFeatureGeneratesTree);
        test(event, "silverwood_sapling_grows_on_random_tick", SilverwoodSaplingSimulationTest::silverwoodSaplingGrowsOnRandomTick);
        test(event, "silverwood_leaves_persist", SilverwoodSaplingSimulationTest::silverwoodLeavesPersist);
        test(event, "silverwood_worldgen_spawns_shimmerleaf", SilverwoodSaplingSimulationTest::silverwoodWorldgenSpawnsShimmerleaf);


        test(event, "relay_sees_node_through_transducer", VisRelaySimulationTest::relaySeesNodeThroughTransducer);


        test(event, "warp_rules", WarpSimulationTest::warpRules);


        test(event, "warp_event_spawns_guardian", WarpSpawnSimulationTest::warpEventSpawnsGuardian);
        test(event, "warp_event_spawns_illusory_spiders", WarpSpawnSimulationTest::warpEventSpawnsIllusorySpiders);
        test(event, "warp_event_spawns_hostile_spiders", WarpSpawnSimulationTest::warpEventSpawnsHostileSpiders);
        test(event, "warp_event_spawns_cultist_portal", WarpSpawnSimulationTest::warpEventSpawnsCultistPortal);
        test(event, "warp_event_spawns_deep_mist_guardians", WarpSpawnSimulationTest::warpEventSpawnsDeepMistGuardians);
        test(event, "warp_event_roll_spawns_someone", WarpSpawnSimulationTest::warpEventRollSpawnsSomeone);


        test(event, "gui_audit_research_shift_click",
                GuiAuditRegressionGameTest::researchShiftClickDamageableItem);
        test(event, "gui_audit_research_card_activation",
                GuiAuditRegressionGameTest::researchCardActivationGuards);
        test(event, "gui_audit_research_menu_client_factory",
                GuiAuditRegressionGameTest::researchMenuClientFactory);
        test(event, "gui_audit_hex_menu_binding",
                GuiAuditRegressionGameTest::hexMenuBindingAndOwnership);
        test(event, "gui_audit_hex_economy_wallet",
                GuiAuditRegressionGameTest::hexEconomyWalletFailure);
        test(event, "gui_audit_focus_pouch_identity",
                GuiAuditRegressionGameTest::focusPouchIdentity);

        test(event, "structures_and_templates_are_wired", StructuresGameTest::structuresAndTemplatesAreWired);
        test(event, "altar_feature_places_template_and_spawns_cultists",
                StructureFeaturesGameTest::altarFeaturePlacesTemplateAndSpawnsCultists);
        test(event, "totem_feature_places_totem_with_node",
                StructureFeaturesGameTest::totemFeaturePlacesTotemWithNode);
    }

    private static void test(RegisterEvent event, String name, Consumer<GameTestHelper> function) {
        event.register(Registries.TEST_FUNCTION,
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, name),
                () -> function);
    }
}
