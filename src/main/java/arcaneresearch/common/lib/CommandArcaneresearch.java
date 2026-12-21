package arcaneresearch.common.lib;

import arcaneresearch.discovered.scan.ScanNetwork;
import arcaneresearch.discovered.scan.ScanTargets;
import arcaneresearch.discovered.scan.ScanWallet;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import arcaneresearch.api.capabilities.IPlayerKnowledge;
import arcaneresearch.api.capabilities.IPlayerWarp;
import arcaneresearch.api.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.api.research.ResearchAddendum;
import arcaneresearch.api.research.ResearchCategories;
import arcaneresearch.api.research.ResearchCategory;
import arcaneresearch.api.research.ResearchEntry;
import arcaneresearch.api.research.ResearchStage;
import arcaneresearch.common.config.ConfigResearch;
import arcaneresearch.common.entities.EntityFluxRift;
import arcaneresearch.common.lib.events.WarpEvents;
import arcaneresearch.common.lib.research.ResearchGraphTraversal;
import arcaneresearch.common.lib.research.ResearchManager;
import arcaneresearch.common.world.aura.AuraHandler;
import arcaneresearch.init.ModBlocks;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CommandArcaneresearch {
    private static final SuggestionProvider<CommandSourceStack> RESEARCH_SUGGESTIONS = SuggestionProviders.serverOnly((server, context, builder) -> {
        List<String> keys = new ArrayList<>();
        for (ResearchCategory cat : ResearchCategories.researchCategories.values()) {
            for (ResearchEntry ri : cat.research.values()) {
                keys.add(ri.getKey());
            }
        }
        for (String key : keys) {
            builder.suggest(key);
        }
        return builder.buildFuture();
    });

     
    private static List<String> collectTriggerKeys() {
        List<String> keys = new ArrayList<>();
        for (ResearchCategory cat : ResearchCategories.researchCategories.values()) {
            for (ResearchEntry ri : cat.research.values()) {
                addFlagKeys(keys, ri.getParents());
                addFlagKeys(keys, ri.getSiblings());
                if (ri.getStages() != null) {
                    for (ResearchStage stage : ri.getStages()) {
                        addFlagKeys(keys, stage.getResearch());
                    }
                }
                if (ri.getAddenda() != null) {
                    for (ResearchAddendum addendum : ri.getAddenda()) {
                        addFlagKeys(keys, addendum.getResearch());
                    }
                }
            }
        }
        return keys;
    }

    private static final SuggestionProvider<CommandSourceStack> TRIGGER_SUGGESTIONS = SuggestionProviders.serverOnly((server, context, builder) -> {
        for (String key : collectTriggerKeys().stream()
                .map(k -> k.startsWith("!") ? k.substring(1) : k)
                .distinct()
                .toList()) {
            builder.suggest(key);
        }
        return builder.buildFuture();
    });

    private static void addFlagKeys(List<String> keys, String[] candidates) {
        if (candidates == null) return;
        for (String candidate : candidates) {
            if (candidate == null) continue;
            String key = candidate.contains("@") ? candidate.substring(0, candidate.indexOf('@')) : candidate;
            if (key.startsWith("!") && !keys.contains(key)) {
                keys.add(key);
            }
        }
    }

    private static final SuggestionProvider<CommandSourceStack> ASPECT_SUGGESTIONS = SuggestionProviders.serverOnly((server, context, builder) -> {
        List<String> tags = new ArrayList<>();
        tags.add("all");
        for (arcaneresearch.api.aspects.Aspect aspect : arcaneresearch.api.aspects.Aspect.aspects.values()) {
            if (aspect != null) {
                tags.add(aspect.getTag());
            }
        }
        for (String tag : tags) {
            builder.suggest(tag);
        }
        return builder.buildFuture();
    });

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> builder = Commands.literal("arcaneresearch")
                .requires(new net.minecraft.server.permissions.PermissionProviderCheck<>(new net.minecraft.server.permissions.PermissionCheck.Require(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)));
        builder.then(Commands.literal("help")
                .executes(context -> help(context.getSource())));
        builder.then(Commands.literal("reload")
                .executes(context -> reload(context.getSource())));
        builder.then(Commands.literal("spawnaura")
                .then(Commands.argument("vis", net.minecraft.commands.arguments.FloatArgument.floatArg(0))
                        .executes(context -> spawnAura(context.getSource(),
                                net.minecraft.commands.arguments.FloatArgument.getFloat(context, "vis"), 0.0f))
                        .then(Commands.argument("flux", net.minecraft.commands.arguments.FloatArgument.floatArg(0))
                                .executes(context -> spawnAura(context.getSource(),
                                        net.minecraft.commands.arguments.FloatArgument.getFloat(context, "vis"),
                                        net.minecraft.commands.arguments.FloatArgument.getFloat(context, "flux"))))));
        builder.then(Commands.literal("removerift")
                .executes(context -> removeRift(context.getSource())));
        builder.then(Commands.literal("research")
                .then(Commands.literal("list")
                        .executes(context -> listResearch(context.getSource())))
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.literal("list")
                                .executes(context -> listPlayerResearch(context.getSource(), EntityArgument.getPlayer(context, "player"))))
                        .then(Commands.literal("all")
                                .executes(context -> giveAllResearch(context.getSource(), EntityArgument.getPlayer(context, "player"))))
                        .then(Commands.literal("reset")
                                .executes(context -> resetResearch(context.getSource(), EntityArgument.getPlayer(context, "player"))))
                        .then(Commands.argument("research", net.minecraft.commands.arguments.StringArgument.string())
                                .suggests(RESEARCH_SUGGESTIONS)
                                .executes(context -> giveResearch(context.getSource(), EntityArgument.getPlayer(context, "player"), net.minecraft.commands.arguments.StringArgument.getString(context, "research")))
                                .then(Commands.literal("revoke")
                                        .executes(context -> revokeResearch(context.getSource(), EntityArgument.getPlayer(context, "player"), net.minecraft.commands.arguments.StringArgument.getString(context, "research"))))
                        )
                )
        );
        builder.then(Commands.literal("trigger")
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("trigger", net.minecraft.commands.arguments.StringArgument.string())
                                .suggests(TRIGGER_SUGGESTIONS)
                                .executes(context -> changeTrigger(context.getSource(),
                                        EntityArgument.getPlayer(context, "player"),
                                        net.minecraft.commands.arguments.StringArgument.getString(context, "trigger"), false))
                                .then(Commands.literal("revoke")
                                        .executes(context -> changeTrigger(context.getSource(),
                                                EntityArgument.getPlayer(context, "player"),
                                                net.minecraft.commands.arguments.StringArgument.getString(context, "trigger"), true))))));
        builder.then(Commands.literal("aspect")
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("aspect", net.minecraft.commands.arguments.StringArgument.string())
                                .suggests(ASPECT_SUGGESTIONS)
                                .executes(context -> giveAspect(context.getSource(),
                                        EntityArgument.getPlayer(context, "player"),
                                        net.minecraft.commands.arguments.StringArgument.getString(context, "aspect"), 8))
                                .then(Commands.argument("amount", net.minecraft.commands.arguments.IntegerArgument.integer(1))
                                        .executes(context -> giveAspect(context.getSource(),
                                                EntityArgument.getPlayer(context, "player"),
                                                net.minecraft.commands.arguments.StringArgument.getString(context, "aspect"),
                                                net.minecraft.commands.arguments.IntegerArgument.getInteger(context, "amount"))))))
        );
        builder.then(Commands.literal("warp").then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.literal("add")
                                .then(Commands.argument("amount", net.minecraft.commands.arguments.IntegerArgument.integer())
                                        .executes(context -> addWarp(context.getSource(), EntityArgument.getPlayer(context, "player"), net.minecraft.commands.arguments.IntegerArgument.getInteger(context, "amount"), ""))
                                        .then(Commands.literal("PERM")
                                                .executes(context -> addWarp(context.getSource(), EntityArgument.getPlayer(context, "player"), net.minecraft.commands.arguments.IntegerArgument.getInteger(context, "amount"), "PERM")))
                                        .then(Commands.literal("TEMP")
                                                .executes(context -> addWarp(context.getSource(), EntityArgument.getPlayer(context, "player"), net.minecraft.commands.arguments.IntegerArgument.getInteger(context, "amount"), "TEMP")))
                                )
                        )
                        .then(Commands.literal("set")
                                .then(Commands.argument("amount", net.minecraft.commands.arguments.IntegerArgument.integer(0))
                                        .executes(context -> setWarp(context.getSource(), EntityArgument.getPlayer(context, "player"), net.minecraft.commands.arguments.IntegerArgument.getInteger(context, "amount"), ""))
                                        .then(Commands.literal("PERM")
                                                .executes(context -> setWarp(context.getSource(), EntityArgument.getPlayer(context, "player"), net.minecraft.commands.arguments.IntegerArgument.getInteger(context, "amount"), "PERM")))
                                        .then(Commands.literal("TEMP")
                                                .executes(context -> setWarp(context.getSource(), EntityArgument.getPlayer(context, "player"), net.minecraft.commands.arguments.IntegerArgument.getInteger(context, "amount"), "TEMP")))
                                )
                        )
                        .then(Commands.literal("event")
                                .then(Commands.argument("strength", net.minecraft.commands.arguments.IntegerArgument.integer(1))
                                        .executes(context -> forceWarpEvent(context.getSource(),
                                                EntityArgument.getPlayer(context, "player"),
                                                net.minecraft.commands.arguments.IntegerArgument.getInteger(context, "strength")))))
                )
        );
        dispatcher.register(builder);
    }

    private static int help(CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal("§3Use this to give research to a player."), false);
        source.sendSuccess(() -> Component.literal("  /arcaneresearch research <list|player> <list|all|reset|<research>>"), false);
        source.sendSuccess(() -> Component.literal("§3Use this to give or remove a trigger flag (!key)."), false);
        source.sendSuccess(() -> Component.literal("  /arcaneresearch trigger <player> <trigger> [revoke]"), false);
        source.sendSuccess(() -> Component.literal("  (trigger without ! is accepted, or quote it: \"!flag\")"), false);
        source.sendSuccess(() -> Component.literal("§3Use this to remove research from a player."), false);
        source.sendSuccess(() -> Component.literal("  /arcaneresearch research <player> <research> revoke"), false);
        source.sendSuccess(() -> Component.literal("§3Use this to give hex-table aspects to a player."), false);
        source.sendSuccess(() -> Component.literal("  /arcaneresearch aspect <player> <tag|all> [amount]"), false);
        source.sendSuccess(() -> Component.literal("§3Use this to set a player's warp level."), false);
        source.sendSuccess(() -> Component.literal("  /arcaneresearch warp <player> <add|set> <amount> [PERM|TEMP]"), false);
        source.sendSuccess(() -> Component.literal("  not specifying perm or temp will just add normal warp"), false);
        source.sendSuccess(() -> Component.literal("  /arcaneresearch warp <player> event <strength>   (forces one warp effect)"), false);
        source.sendSuccess(() -> Component.literal("§3Use this to reload json research data"), false);
        source.sendSuccess(() -> Component.literal("  /arcaneresearch reload"), false);
        source.sendSuccess(() -> Component.literal("§3Use this to add aura vis/flux to your chunk."), false);
        source.sendSuccess(() -> Component.literal("  /arcaneresearch spawnaura <vis> [flux]"), false);
        source.sendSuccess(() -> Component.literal("§3Use this to close every flux rift and clean its chunk of flux."), false);
        source.sendSuccess(() -> Component.literal("  /arcaneresearch removerift"), false);
        source.sendSuccess(() -> Component.literal("§3Use this to control client-side debug logging (works on any server)."), false);
        source.sendSuccess(() -> Component.literal("  /arcaneresearch debug <levels> [type]   (type defaults to ALL)"), false);
        source.sendSuccess(() -> Component.literal("  /arcaneresearch debug status | reset | writefile | stop | help"), false);
        return 1;
    }

    private static int reload(CommandSourceStack source) {
        ConfigResearch.init();
        source.sendSuccess(() -> Component.literal("§5Reloaded research data."), true);
        return 1;
    }

    private static int spawnAura(CommandSourceStack source, float vis, float flux) {
        ServerLevel level = source.getLevel();
        BlockPos pos = BlockPos.containing(source.getPosition());
        if (vis > 0) {
            AuraHandler.addVis(level, pos, vis);
        }
        if (flux > 0) {
            AuraHandler.addFlux(level, pos, flux);
        }
        source.sendSuccess(() -> Component.literal("§5Added aura: "
                + AuraHandler.getVis(level, pos) + " vis, "
                + AuraHandler.getFlux(level, pos) + " flux in this chunk."), true);
        return 1;
    }

     
    private static int removeRift(CommandSourceStack source) {
        int riftsRemoved = 0;
        int gooRemoved = 0;
        int chunksCleaned = 0;
        for (ServerLevel level : source.getServer().getAllLevels()) {
            List<EntityFluxRift> rifts = new ArrayList<>();
            for (Entity entity : level.getEntities().getAll()) {
                if (entity instanceof EntityFluxRift rift) {
                    rifts.add(rift);
                }
            }
            Set<ChunkPos> chunks = new HashSet<>();
            for (EntityFluxRift rift : rifts) {
                ChunkPos riftChunk = ChunkPos.containing(rift.blockPosition());
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        ChunkPos chunkPos = new ChunkPos(riftChunk.x() + dx, riftChunk.z() + dz);
                        if (level.hasChunk(chunkPos.x(), chunkPos.z())) {
                            chunks.add(chunkPos);
                        }
                    }
                }
                rift.discard();
                riftsRemoved++;
            }
            for (ChunkPos chunkPos : chunks) {
                gooRemoved += clearFluxGoo(level, chunkPos);
                BlockPos center = chunkPos.getMiddleBlockPosition(level.getMinY());
                float flux = AuraHandler.getFlux(level, center);
                if (flux > 0) {
                    AuraHandler.drainFlux(level, center, flux, false);
                }
                chunksCleaned++;
            }
        }
        final int rifts = riftsRemoved;
        final int goo = gooRemoved;
        final int chunks = chunksCleaned;
        source.sendSuccess(() -> Component.literal("§5Removed " + rifts + " flux rift(s), cleared "
                + goo + " flux goo block(s) and drained flux in " + chunks + " chunk(s)."), true);
        return riftsRemoved;
    }

    private static int clearFluxGoo(ServerLevel level, ChunkPos chunkPos) {
        Block goo = ModBlocks.FLUX_GOO.get();
        LevelChunk chunk = level.getChunk(chunkPos.x(), chunkPos.z());
        int cleared = 0;
        LevelChunkSection[] sections = chunk.getSections();
        for (int index = 0; index < sections.length; index++) {
            LevelChunkSection section = sections[index];
            if (section == null || section.hasOnlyAir() || !section.maybeHas(state -> state.is(goo))) {
                continue;
            }
            int baseY = chunk.getSectionYFromSectionIndex(index) << 4;
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        BlockPos pos = new BlockPos(chunkPos.getMinBlockX() + x, baseY + y,
                                chunkPos.getMinBlockZ() + z);
                        if (level.getBlockState(pos).is(goo)) {
                            level.removeBlock(pos, false);
                            cleared++;
                        }
                    }
                }
            }
        }
        return cleared;
    }

    private static int listResearch(CommandSourceStack source) {
        for (ResearchCategory cat : ResearchCategories.researchCategories.values()) {
            for (ResearchEntry ri : cat.research.values()) {
                source.sendSuccess(() -> Component.literal("§5" + ri.getKey()), false);
            }
        }
        return 1;
    }

    private static int listPlayerResearch(CommandSourceStack source, ServerPlayer player) {
        IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
        if (knowledge != null) {
            String ss = String.join(", ", knowledge.getResearchList());
            source.sendSuccess(() -> Component.literal("§5Research for " + player.getName().getString()), false);
            source.sendSuccess(() -> Component.literal("§5" + ss), false);
        }
        return 1;
    }

    private static int giveAllResearch(CommandSourceStack source, ServerPlayer player) {
        for (ResearchCategory cat : ResearchCategories.researchCategories.values()) {
            for (ResearchEntry ri : cat.research.values()) {
                giveRecursiveResearch(player, ri.getKey());
            }
        }
        IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
        if (knowledge != null) {
            knowledge.sync(player);
        }
        source.sendSuccess(() -> Component.literal("§5Gave all research to " + player.getName().getString()), true);
        return 1;
    }

    public static void giveAllResearchQuiet(ServerPlayer player) {
        for (ResearchCategory cat : ResearchCategories.researchCategories.values()) {
            for (ResearchEntry ri : cat.research.values()) {
                giveRecursiveResearch(player, ri.getKey());
            }
        }
        IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
        if (knowledge != null) {
            for (String key : knowledge.getResearchList()) {
                knowledge.clearResearchFlag(key, IPlayerKnowledge.EnumResearchFlag.POPUP);
            }
        }
    }

    private static int resetResearch(CommandSourceStack source, ServerPlayer player) {
        IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
        if (knowledge != null) {
            knowledge.clear();
            for (ResearchCategory cat : ResearchCategories.researchCategories.values()) {
                for (ResearchEntry ri : cat.research.values()) {
                    if (ri.hasMeta(ResearchEntry.EnumResearchMeta.AUTOUNLOCK)) {
                        ResearchManager.completeResearch(player, ri.getKey(), false);
                    }
                }
            }
            knowledge.sync(player);
        }
        source.sendSuccess(() -> Component.literal("§5Reset research for " + player.getName().getString()), true);
        return 1;
    }

     
    private static int changeTrigger(CommandSourceStack source, ServerPlayer player, String trigger, boolean revoke) {
        String key = trigger.startsWith("!") ? trigger : "!" + trigger;
        IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
        if (knowledge == null) {
            source.sendFailure(Component.literal("§cPlayer has no research capability."));
            return 0;
        }
        if (revoke) {
            knowledge.removeResearch(key);
            knowledge.clearPresentedDiscoveries();
            source.sendSuccess(() -> Component.literal("§5Removed trigger " + key + " from "
                    + player.getName().getString()), true);
        } else {
            ResearchManager.completeResearch(player, key);
            source.sendSuccess(() -> Component.literal("§5Gave trigger " + key + " to "
                    + player.getName().getString()), true);
        }
        knowledge.sync(player);
        return 1;
    }

    private static int giveResearch(CommandSourceStack source, ServerPlayer player, String research) {
        if (ResearchCategories.getResearch(research) != null) {
            giveRecursiveResearch(player, research);
            IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
            if (knowledge != null) {
                knowledge.sync(player);
            }
            source.sendSuccess(() -> Component.literal("§5Gave research " + research + " to " + player.getName().getString()), true);
        } else {
            source.sendFailure(Component.literal("§cResearch does not exist. Use /arcaneresearch trigger for !flags."));
        }
        return 1;
    }

    public static void giveRecursiveResearch(ServerPlayer player, String research) {
        IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
        if (knowledge == null) {
            return;
        }
        List<String> order = ResearchGraphTraversal.plan(research, key -> {
            ResearchEntry entry = ResearchCategories.getResearch(key);
            if (entry == null) {
                return null;
            }
            List<String> parents = entry.getParentsStripped() == null
                    ? List.of() : Arrays.asList(entry.getParentsStripped());
            List<String> siblings = entry.getSiblings() == null
                    ? List.of() : Arrays.asList(entry.getSiblings());
            List<String> required = new ArrayList<>();
            if (entry.getStages() != null) {
                for (ResearchStage stage : entry.getStages()) {
                    if (stage.getResearch() != null) {
                        required.addAll(Arrays.asList(stage.getResearch()));
                    }
                }
            }
            return new ResearchGraphTraversal.Node(parents, siblings, required);
        }, key -> !knowledge.isResearchComplete(key));

        for (String key : order) {
            if (knowledge.isResearchComplete(key)) {
                continue;
            }
            ResearchManager.completeResearch(player, key);
            for (ResearchCategory category : ResearchCategories.researchCategories.values()) {
                for (ResearchEntry ri : category.research.values()) {
                    if (ri.getStages() == null || ri.getKey() == null) {
                        continue;
                    }
                    for (ResearchStage stage : ri.getStages()) {
                        if (stage.getResearch() != null
                                && Arrays.asList(stage.getResearch()).contains(key)) {
                            knowledge.setResearchFlag(ri.getKey(), IPlayerKnowledge.EnumResearchFlag.PAGE);
                            break;
                        }
                    }
                }
            }
        }
    }

    private static int revokeResearch(CommandSourceStack source, ServerPlayer player, String research) {
        if (ResearchCategories.getResearch(research) != null) {
            revokeRecursiveResearch(player, research);
            IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
            if (knowledge != null) {
                knowledge.clearPresentedDiscoveries();
                knowledge.sync(player);
            }
            source.sendSuccess(() -> Component.literal("§5Revoked research " + research + " from " + player.getName().getString()), true);
        } else {
            source.sendFailure(Component.literal("§cResearch does not exist. Use /arcaneresearch trigger for !flags."));
        }
        return 1;
    }

    public static void revokeRecursiveResearch(ServerPlayer player, String research) {
        if (research.contains("@")) {
            research = research.substring(0, research.indexOf("@"));
        }
        String finalResearch = research;
        IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
        if (knowledge != null && knowledge.isResearchComplete(finalResearch)) {
            for (String rc : ResearchCategories.researchCategories.keySet()) {
                for (ResearchEntry ri : ResearchCategories.getResearchCategory(rc).research.values()) {
                    if (ri != null && ri.getParents() != null && knowledge.isResearchComplete(ri.getKey())) {
                        for (String rsi : ri.getParentsStripped()) {
                            if (rsi.equals(finalResearch)) {
                                revokeRecursiveResearch(player, ri.getKey());
                            }
                        }
                    }
                }
            }
            knowledge.removeResearch(finalResearch);
        }
    }

    private static int giveAspect(CommandSourceStack source, ServerPlayer player, String tag, int amount) {
        List<arcaneresearch.api.aspects.Aspect> targets = new ArrayList<>();
        if ("all".equalsIgnoreCase(tag)) {
            for (arcaneresearch.api.aspects.Aspect aspect : arcaneresearch.api.aspects.Aspect.aspects.values()) {
                if (aspect != null) {
                    targets.add(aspect);
                }
            }
        } else {
            arcaneresearch.api.aspects.Aspect aspect = arcaneresearch.api.aspects.Aspect.getAspect(tag);
            if (aspect == null) {
                source.sendFailure(Component.literal("§cUnknown aspect: " + tag));
                return 0;
            }
            targets.add(aspect);
        }
        arcaneresearch.api.aspects.AspectList granted = new arcaneresearch.api.aspects.AspectList();
        for (arcaneresearch.api.aspects.Aspect aspect : targets) {
            try {
                if (!ScanTargets.known(player, aspect)) {
                    ArcaneresearchApi.internalMethods.progressResearch(player,
                            arcaneresearch.common.lib.scan.ScanAspects.aspectResearchKey(aspect));
                }
            } catch (Exception ignored) {
            }
            ScanWallet.add(player, aspect, amount);
            granted.add(aspect, amount);
        }
        try {
            arcaneresearch.discovered.scan.MsgWalletRequest.push(player);
            ScanNetwork.sendToPlayer(new arcaneresearch.discovered.scan.MsgStudyReward(granted), player);
        } catch (Exception ignored) {
        }
        source.sendSuccess(() -> Component.literal("§5Gave " + amount + "x " + tag
                + " aspect to " + player.getName().getString()), true);
        return 1;
    }

    private static int addWarp(CommandSourceStack source, ServerPlayer player, int amount, String type) {
        IPlayerWarp.EnumWarpType warpType = IPlayerWarp.EnumWarpType.NORMAL;
        if (type.equalsIgnoreCase("PERM")) warpType = IPlayerWarp.EnumWarpType.PERMANENT;
        else if (type.equalsIgnoreCase("TEMP")) warpType = IPlayerWarp.EnumWarpType.TEMPORARY;
        final IPlayerWarp.EnumWarpType finalWarpType = warpType;


        ArcaneresearchApi.internalMethods.addWarpToPlayer(player, amount, finalWarpType);
        source.sendSuccess(() -> Component.literal("§5Added " + amount + " " + finalWarpType.name() + " warp to " + player.getName().getString()), true);
        return 1;
    }

    private static int setWarp(CommandSourceStack source, ServerPlayer player, int amount, String type) {
        IPlayerWarp.EnumWarpType warpType = IPlayerWarp.EnumWarpType.NORMAL;
        if (type.equalsIgnoreCase("PERM")) warpType = IPlayerWarp.EnumWarpType.PERMANENT;
        else if (type.equalsIgnoreCase("TEMP")) warpType = IPlayerWarp.EnumWarpType.TEMPORARY;
        final IPlayerWarp.EnumWarpType finalWarpType = warpType;
        IPlayerWarp warp = ArcaneresearchCapabilities.getWarp(player);
        if (warp != null) {
            warp.set(finalWarpType, amount);

            warp.setCounter(warp.getTotalWarp());
            warp.sync(player);
        }
        source.sendSuccess(() -> Component.literal("§5Set " + finalWarpType.name() + " warp to " + amount + " for " + player.getName().getString()), true);
        return 1;
    }

    private static int forceWarpEvent(CommandSourceStack source, ServerPlayer player, int strength) {
        WarpEvents.forceWarpEffect(player, strength);
        source.sendSuccess(() -> Component.literal("§5Forced warp effect " + strength + " for " + player.getName().getString()), true);
        return 1;
    }
}
