package arcaneresearch.ingametest;

import java.util.LinkedHashMap;
import java.util.Map;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.api.capabilities.IPlayerKnowledge;
import arcaneresearch.api.capabilities.IPlayerWarp;
import arcaneresearch.discovered.scan.ScanWallet;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

 




public final class PlayerDeathPersistenceSimulationTest {
    private static final String TEST_RESEARCH = "ARCANERESEARCH_DEATH_SIM";
    private static final String TEST_CATEGORY = "death_sim";
    private static final String TEST_DISCOVERY = "ARCANERESEARCH_DEATH_SIM_DISCOVERY";
    private static final String SCANNED_DIRT = "B:minecraft:dirt";
    private static final String SCANNED_SELF = "S:self";

    static {
        StructureUtils.testStructuresSourceDir = java.nio.file.Path.of("ingametest");
    }

    private PlayerDeathPersistenceSimulationTest() {
    }

    public static void researchWalletAspectsAndKnowledgeSurviveDeathClone(GameTestHelper helper) {
        Player original = helper.makeMockServerPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        Player respawned = helper.makeMockServerPlayer(net.minecraft.world.level.GameType.SURVIVAL);

        
        ScanWallet.add(original, Aspect.AIR, 5);
        ScanWallet.add(original, Aspect.FIRE, 3);
        ScanWallet.add(original, Aspect.WATER, 2);
        ScanWallet.markScanned(original, SCANNED_DIRT);
        ScanWallet.markScanned(original, SCANNED_SELF);

        
        IPlayerKnowledge originalKnowledge = ArcaneresearchCapabilities.getKnowledge(original);
        if (originalKnowledge == null) {
            helper.fail("Original player has no IPlayerKnowledge capability");
            return;
        }
        originalKnowledge.addResearch(TEST_RESEARCH);
        originalKnowledge.setResearchStage(TEST_RESEARCH, 2);
        originalKnowledge.addKnowledge(IPlayerKnowledge.EnumKnowledgeType.THEORY, TEST_CATEGORY, 32);
        originalKnowledge.addKnowledge(IPlayerKnowledge.EnumKnowledgeType.OBSERVATION, TEST_CATEGORY, 16);
        originalKnowledge.setResearchFlag(TEST_RESEARCH, IPlayerKnowledge.EnumResearchFlag.RESEARCH);
        originalKnowledge.addPresentedDiscovery(TEST_DISCOVERY);

        
        IPlayerWarp originalWarp = ArcaneresearchCapabilities.getWarp(original);
        if (originalWarp == null) {
            helper.fail("Original player has no IPlayerWarp capability");
            return;
        }
        originalWarp.set(IPlayerWarp.EnumWarpType.PERMANENT, 7);
        originalWarp.set(IPlayerWarp.EnumWarpType.NORMAL, 4);
        originalWarp.set(IPlayerWarp.EnumWarpType.TEMPORARY, 2);
        originalWarp.setCounter(123);

        
        original.getPersistentData().putInt("TC.RunicCharge", 7);
        original.getPersistentData().putBoolean("arcaneresearch_armor_disabled", true);

        
        
        
        NeoForge.EVENT_BUS.post(new LivingDeathEvent(original, original.damageSources().generic()));
        CompoundTag oldPersisted = original.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        respawned.getPersistentData().put(Player.PERSISTED_NBT_TAG, oldPersisted.copy());
        NeoForge.EVENT_BUS.post(new PlayerEvent.Clone(
                (net.minecraft.server.level.ServerPlayer) respawned,
                (net.minecraft.server.level.ServerPlayer) original, true));

        
        if (ScanWallet.getAmount(respawned, Aspect.AIR) != 5) {
            helper.fail("Aer wallet lost on death: " + ScanWallet.getAmount(respawned, Aspect.AIR));
            return;
        }
        if (ScanWallet.getAmount(respawned, Aspect.FIRE) != 3) {
            helper.fail("Ignis wallet lost on death: " + ScanWallet.getAmount(respawned, Aspect.FIRE));
            return;
        }
        if (ScanWallet.getAmount(respawned, Aspect.WATER) != 2) {
            helper.fail("Aqua wallet lost on death: " + ScanWallet.getAmount(respawned, Aspect.WATER));
            return;
        }

        Map<String, Integer> expectedWallet = new LinkedHashMap<>();
        expectedWallet.put(Aspect.AIR.getTag(), 5);
        expectedWallet.put(Aspect.FIRE.getTag(), 3);
        expectedWallet.put(Aspect.WATER.getTag(), 2);
        Map<String, Integer> actualWallet = ScanWallet.snapshot(respawned);
        if (!expectedWallet.equals(actualWallet)) {
            helper.fail("Wallet snapshot mismatch after death. expected=" + expectedWallet + " actual=" + actualWallet);
            return;
        }

        if (!ScanWallet.hasScanned(respawned, SCANNED_DIRT)) {
            helper.fail("Scanned key lost on death: " + SCANNED_DIRT);
            return;
        }
        if (!ScanWallet.hasScanned(respawned, SCANNED_SELF)) {
            helper.fail("Scanned key lost on death: " + SCANNED_SELF);
            return;
        }
        if (respawned.getPersistentData().getIntOr("TC.RunicCharge", 0) != 7) {
            helper.fail("Runic shield charge lost on death: "
                    + respawned.getPersistentData().getIntOr("TC.RunicCharge", 0));
            return;
        }
        if (!respawned.getPersistentData().getBooleanOr("arcaneresearch_armor_disabled", false)) {
            helper.fail("Awakened armor toggle lost on death");
            return;
        }

        
        IPlayerKnowledge respawnedKnowledge = ArcaneresearchCapabilities.getKnowledge(respawned);
        if (respawnedKnowledge == null) {
            helper.fail("Respawned player has no IPlayerKnowledge capability");
            return;
        }
        if (!respawnedKnowledge.isResearchKnown(TEST_RESEARCH)) {
            helper.fail("Research lost on death: " + TEST_RESEARCH);
            return;
        }
        if (respawnedKnowledge.getResearchStage(TEST_RESEARCH) != 2) {
            helper.fail("Research stage lost on death: " + respawnedKnowledge.getResearchStage(TEST_RESEARCH));
            return;
        }
        if (respawnedKnowledge.getKnowledge(IPlayerKnowledge.EnumKnowledgeType.THEORY, TEST_CATEGORY) != 1) {
            helper.fail("Theory points lost on death");
            return;
        }
        if (respawnedKnowledge.getKnowledge(IPlayerKnowledge.EnumKnowledgeType.OBSERVATION, TEST_CATEGORY) != 1) {
            helper.fail("Observation points lost on death");
            return;
        }
        if (respawnedKnowledge.getKnowledgeRaw(IPlayerKnowledge.EnumKnowledgeType.THEORY, TEST_CATEGORY) != 32) {
            helper.fail("Raw theory points lost on death");
            return;
        }
        if (respawnedKnowledge.getKnowledgeRaw(IPlayerKnowledge.EnumKnowledgeType.OBSERVATION, TEST_CATEGORY) != 16) {
            helper.fail("Raw observation points lost on death");
            return;
        }
        if (!respawnedKnowledge.hasResearchFlag(TEST_RESEARCH, IPlayerKnowledge.EnumResearchFlag.RESEARCH)) {
            helper.fail("Research flag lost on death");
            return;
        }
        if (!respawnedKnowledge.hasPresentedDiscovery(TEST_DISCOVERY)) {
            helper.fail("Presented discovery lost on death: " + TEST_DISCOVERY);
            return;
        }

        
        IPlayerWarp respawnedWarp = ArcaneresearchCapabilities.getWarp(respawned);
        if (respawnedWarp == null) {
            helper.fail("Respawned player has no IPlayerWarp capability");
            return;
        }
        if (respawnedWarp.get(IPlayerWarp.EnumWarpType.PERMANENT) != 7
                || respawnedWarp.get(IPlayerWarp.EnumWarpType.NORMAL) != 4
                || respawnedWarp.get(IPlayerWarp.EnumWarpType.TEMPORARY) != 2
                || respawnedWarp.getCounter() != 123) {
            helper.fail("Warp data lost on death. perm=" + respawnedWarp.get(IPlayerWarp.EnumWarpType.PERMANENT)
                    + " norm=" + respawnedWarp.get(IPlayerWarp.EnumWarpType.NORMAL)
                    + " temp=" + respawnedWarp.get(IPlayerWarp.EnumWarpType.TEMPORARY)
                    + " counter=" + respawnedWarp.getCounter());
            return;
        }

        helper.succeed();
    }
}
