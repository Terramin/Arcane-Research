package arcaneresearch.common.lib.events;

import arcaneresearch.common.items.curios.CuriosityBandItem;
import arcaneresearch.common.items.curios.RunicCurioItem;
import arcaneresearch.common.items.wands.FocusManager;
import arcaneresearch.message.api.StoryMessage;
import arcaneresearch.message.api.StoryTellingAPI;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.capabilities.IPlayerKnowledge;
import arcaneresearch.api.capabilities.IPlayerWarp;
import arcaneresearch.api.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.api.items.RechargeHelper;
import arcaneresearch.common.config.ConfigResearch;
import arcaneresearch.common.items.armor.ItemBootsTraveller;
import arcaneresearch.common.items.resources.DimensionShards;
import arcaneresearch.common.items.resources.ItemCrystalEssence;
import arcaneresearch.common.lib.research.ResearchManager;
import arcaneresearch.common.lib.utils.CreativeHelper;
import arcaneresearch.common.lib.utils.PlayerItemHelper;
import arcaneresearch.common.lib.utils.WarpRules;
import arcaneresearch.discovered.scan.ScanWallet;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModItems;

import java.util.HashMap;
import java.util.Map;

@EventBusSubscriber(modid = Arcaneresearch.MODID)
public class PlayerEvents {
    static final Map<Integer, Integer> runicCharge = new HashMap<>();
    static final Map<Integer, Integer[]> runicInfo = new HashMap<>();
    private static final Map<Integer, Integer> lastCharge = new HashMap<>();
    private static final Map<Integer, Long> nextCycle = new HashMap<>();
    static final Map<String, Long> upgradeCooldown = new HashMap<>();
    static boolean runicDirty = true;
    static final java.util.Map<Integer, Integer> rechargeDelay = new java.util.HashMap<>();

    @SubscribeEvent
    public static void cloneCapabilitiesEvent(PlayerEvent.Clone event) {
        try {
            IPlayerKnowledge oldKnowledge = ArcaneresearchCapabilities.getKnowledge(event.getOriginal());
            IPlayerKnowledge newKnowledge = ArcaneresearchCapabilities.getKnowledge(event.getEntity());
            if (oldKnowledge != null && newKnowledge != null) {
                CompoundTag nbtKnowledge = oldKnowledge.serializeNBT();
                newKnowledge.deserializeNBT(nbtKnowledge);
            }
            IPlayerWarp oldWarp = ArcaneresearchCapabilities.getWarp(event.getOriginal());
            IPlayerWarp newWarp = ArcaneresearchCapabilities.getWarp(event.getEntity());
            if (oldWarp != null && newWarp != null) {
                CompoundTag nbtWarp = oldWarp.serializeNBT();
                newWarp.deserializeNBT(nbtWarp);
            }
        } catch (Exception e) {
            Arcaneresearch.LOGGER.error("Could not clone player [{}] knowledge when respawning/changing dimensions",
                    event.getOriginal().getName().getString(), e);
        }


        try {
            ScanWallet.copyAcrossClone(event.getOriginal(), event.getEntity());
        } catch (Exception e) {
            Arcaneresearch.LOGGER.error("Could not clone player [{}] scan wallet when respawning/changing dimensions",
                    event.getOriginal().getName().getString(), e);
        }

        try {
            transferRunicState(event.getOriginal(), event.getEntity());
        } catch (Exception e) {
            Arcaneresearch.LOGGER.error("Could not clone player [{}] runic shield state when respawning/changing dimensions",
                    event.getOriginal().getName().getString(), e);
        }
    }

     
    public static void transferRunicState(Player oldPlayer, Player newPlayer) {
        int oldId = oldPlayer.getId();
        int newId = newPlayer.getId();
        if (oldId == newId) {
            return;
        }
        Integer charge = runicCharge.remove(oldId);
        if (charge != null) runicCharge.put(newId, charge);
        Integer[] info = runicInfo.remove(oldId);
        if (info != null) runicInfo.put(newId, info);
        Integer last = lastCharge.remove(oldId);
        if (last != null) lastCharge.put(newId, last);
        Long cycle = nextCycle.remove(oldId);
        if (cycle != null) nextCycle.put(newId, cycle);
        Integer delay = rechargeDelay.remove(oldId);
        if (delay != null) rechargeDelay.put(newId, delay);
        for (int suffix = 2; suffix <= 4; suffix++) {
            Long ready = upgradeCooldown.remove(oldId + ":" + suffix);
            if (ready != null) upgradeCooldown.put(newId + ":" + suffix, ready);
        }
        Integer newCharge = runicCharge.get(newId);
        if (newCharge != null && newPlayer instanceof ServerPlayer serverPlayer) {
            serverPlayer.getPersistentData().putInt("TC.RunicCharge", newCharge);
        }
        runicDirty = true;
    }

    @SubscribeEvent
    public static void playerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            int id = player.getId();
            player.getPersistentData().putInt("TC.RunicCharge",
                    runicCharge.getOrDefault(id, 0));
        }
    }

    @SubscribeEvent
    public static void playerJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof ServerPlayer player) {
            IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
            IPlayerWarp warp = ArcaneresearchCapabilities.getWarp(player);
            if (knowledge != null) {
                knowledge.sync(player);
            }
            if (warp != null) {
                warp.sync(player);
            }
            int id = player.getId();
            CompoundTag persistent = player.getPersistentData();
            if (persistent.contains("TC.RunicCharge")) {
                runicCharge.put(id, persistent.getIntOr("TC.RunicCharge", 0));
            }
            runicDirty = true;
            Arcaneresearch.LOGGER.debug("Synced Arcaneresearch data for player: {}", player.getName().getString());
        }
    }

    @SubscribeEvent
    public static void livingTick(net.neoforged.neoforge.event.tick.EntityTickEvent.Post event) {
        if (event.getEntity() instanceof Player player) {
            handleMisc(player);
            if (!player.level().isClientSide()) {
                handleRunicArmor(player);
                if (player.tickCount % 20 == 0 && player instanceof ServerPlayer serverPlayer) {
                    String playerName = player.getName().getString();
                    if (arcaneresearch.common.lib.research.ResearchManager.syncList.remove(playerName) != null) {
                        IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
                        if (knowledge != null) {
                            knowledge.sync(serverPlayer);
                        }
                    }
                }
                if (player.tickCount % 200 == 0) {
                    ConfigResearch.checkPeriodicResearch(player);
                }
                if (player.tickCount > 0 && player.tickCount % 2000 == 0) {


                    WarpEvents.checkWarpResearch(player);
                    if (!arcaneresearch.common.config.ModConfig.wussMode
                            && !player.hasEffect(arcaneresearch.init.ModEffects.WARP_WARD.holder())) {
                        WarpEvents.checkWarpEvent(player);
                    }
                }
                if (player.tickCount % 20 == 0) {
                    WarpEvents.checkDeathGaze(player);
                }
            }
        }
    }

    private static void handleMisc(Player player) {
        if (player.tickCount % 20 == 0 && !player.isSpectator()
                && !CreativeHelper.isCreative(player) && player.getAbilities().flying
                && player.level().dimension().identifier().getPath().equals("outer_lands")) {
            player.getAbilities().flying = false;
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.onUpdateAbilities();
            }
            Component msg = Component.translatable("arcaneresearch.break.fly")
                    .withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY);
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendSystemMessage(msg, true);
            } else {
                player.sendSystemMessage(msg);
            }
        }
    }

    @SubscribeEvent
    public static void playerJumps(LivingEvent.LivingJumpEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
        if (!boots.isEmpty() && boots.getItem() instanceof ItemBootsTraveller
                && RechargeHelper.getCharge(boots) > 0) {
            Vec3 motion = player.getDeltaMovement();
            player.setDeltaMovement(motion.x, motion.y + 0.275D, motion.z);
        }
    }

    public static boolean isRunicShieldActive(Player player) {
        Integer id = player.getId();
        return runicInfo.containsKey(id) && runicCharge.getOrDefault(id, 0) > 0;
    }

    private static void sendRunicCharge(Player player, int charge, int max) {
        if (player instanceof ServerPlayer sp) {
            arcaneresearch.common.lib.network.PacketHandler.sendToPlayer(
                    new arcaneresearch.common.lib.network.playerdata.PacketRunicCharge(
                            player.getId(), charge, max),
                    sp);
        }
    }

    private static void handleRunicArmor(Player player) {
        if (player.level().isClientSide()) {
            return;
        }
        Integer id = player.getId();
        if (runicDirty || player.tickCount % 40 == 0) {
            int max = 0;
            int charged = 0;
            int kinetic = 0;
            int healing = 0;
            int emergency = 0;
            runicDirty = false;
            for (net.minecraft.world.entity.EquipmentSlot equipmentSlot :
                    new net.minecraft.world.entity.EquipmentSlot[]{
                            net.minecraft.world.entity.EquipmentSlot.HEAD,
                            net.minecraft.world.entity.EquipmentSlot.CHEST,
                            net.minecraft.world.entity.EquipmentSlot.LEGS,
                            net.minecraft.world.entity.EquipmentSlot.FEET}) {
                max += getRunicCharge(player.getItemBySlot(equipmentSlot));
            }
            final int[] curiosMax = {0};
            arcaneresearch.common.lib.compat.CuriosCompat.forEachCuriosItem(player,
                    stack -> curiosMax[0] += getRunicCharge(stack));
            max += curiosMax[0];
            int[] procs = countRunicProcs(player);
            charged = procs[0];
            kinetic = procs[1];
            healing = procs[2];
            emergency = procs[3];
            if (max > 0) {
                runicInfo.put(id, new Integer[]{max, charged, kinetic, healing, emergency});
                if (runicCharge.containsKey(id)) {
                    int charge = runicCharge.get(id);
                    if (charge > max) {
                        runicCharge.put(id, max);
                        sendRunicCharge(player, max, max);
                    }
                }
            } else {
                runicInfo.remove(id);
                runicCharge.put(id, 0);
                sendRunicCharge(player, 0, 0);
            }
        }
        int delay = rechargeDelay.getOrDefault(id, 0);
        if (delay > 0) {
            rechargeDelay.put(id, delay - 1);
        } else if (runicInfo.containsKey(id)) {
            lastCharge.putIfAbsent(id, -1);
            runicCharge.putIfAbsent(id, 0);
            nextCycle.putIfAbsent(id, 0L);
            long time = System.currentTimeMillis();
            int charge = runicCharge.get(id);
            if (charge > runicInfo.get(id)[0]) {
                charge = runicInfo.get(id)[0];
            } else if (charge < runicInfo.get(id)[0] && nextCycle.get(id) < time
                    && FocusManager.consumeVisFromInventory(player,
                    new arcaneresearch.api.aspects.AspectList()
                            .add(arcaneresearch.api.aspects.Aspect.AIR,
                                    arcaneresearch.common.config.ModConfig.shieldCost)
                            .add(arcaneresearch.api.aspects.Aspect.EARTH,
                                    arcaneresearch.common.config.ModConfig.shieldCost))) {
                long interval = arcaneresearch.common.config.ModConfig.shieldRecharge
                        - (long) runicInfo.get(id)[1] * 500L;
                nextCycle.put(id, time + interval);
                charge++;
                runicCharge.put(id, charge);
            }
            if (lastCharge.get(id) != charge) {
                sendRunicCharge(player, charge, runicInfo.get(id)[0]);
                lastCharge.put(id, charge);
            }
            if (player instanceof ServerPlayer serverPlayer && runicCharge.containsKey(id)) {
                serverPlayer.getPersistentData().putInt("TC.RunicCharge", runicCharge.get(id));
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerWakeUp(PlayerWakeUpEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
        if (knowledge == null) return;
        boolean hasPickedCrystal = knowledge.isResearchKnown("!gotcrystal");
        boolean hasDream = knowledge.isResearchKnown("!gotdream");
        if (hasPickedCrystal && !hasDream) {
            giveDreamJournal(serverPlayer);
            Arcaneresearch.LOGGER.info("Player {} received the Arcaneresearch dream", player.getName().getString());
        }
    }

    private static void sendStoryMessage(Player player, Component text) {
        if (player instanceof ServerPlayer serverPlayer) {
            int duration = Math.max(300, text.getString().length() * 5);
            StoryTellingAPI.send(new StoryMessage(StoryMessage.NO_TITLE, text, StoryMessage.NONE,
                    0xFFFFFF, 0xFFFFFF, duration, 100, false, true), serverPlayer);
        }
    }

    private static void giveDreamJournal(ServerPlayer player) {
        IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
        if (knowledge == null) {
            return;
        }
        knowledge.addResearch("!gotdream");
        knowledge.sync(player);
        ItemStack book = new ItemStack(net.minecraft.world.item.Items.WRITTEN_BOOK);
        book.set(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT,
                new net.minecraft.world.item.component.WrittenBookContent(
                        net.minecraft.server.network.Filterable.passThrough(
                                Component.translatable("book.start.title").getString()),
                        player.getName().getString(),
                        3,
                        java.util.List.of(
                                net.minecraft.server.network.Filterable.passThrough(
                                        Component.translatable("book.start.1")),
                                net.minecraft.server.network.Filterable.passThrough(
                                        Component.translatable("book.start.2")),
                                net.minecraft.server.network.Filterable.passThrough(
                                        Component.translatable("book.start.3"))),
                        true));
        PlayerItemHelper.give(player, book);
        Component msg = Component.literal("§5" + Component.translatable("got.dream").getString());
        StoryTellingAPI.send(new StoryMessage(StoryMessage.NO_TITLE, msg, StoryMessage.NONE,
                0xFFFFFF, 0xFFFFFF, Math.max(300, msg.getString().length() * 5), 100, false, true), player);
    }

    @SubscribeEvent
    public static void onItemPickup(net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent.Post event) {
        Player player = event.getPlayer();
        if (player == null || player.level().isClientSide()) {
            return;
        }
        ItemStack stack = event.getOriginalStack();
        if (stack.isEmpty()) return;
        Item item = stack.getItem();
        boolean isCrystal = false;
        if (item instanceof ItemCrystalEssence) {
            isCrystal = true;
        } else if (item == ModBlocks.CRYSTAL_AIR.get().asItem() ||
                item == ModBlocks.CRYSTAL_FIRE.get().asItem() ||
                item == ModBlocks.CRYSTAL_WATER.get().asItem() ||
                item == ModBlocks.CRYSTAL_EARTH.get().asItem() ||
                item == ModBlocks.CRYSTAL_ORDER.get().asItem() ||
                item == ModBlocks.CRYSTAL_ENTROPY.get().asItem() ||
                item == ModBlocks.CRYSTAL_FLUX.get().asItem()) {
            isCrystal = true;
        }
        if (isCrystal) {
            IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
            if (knowledge != null && !knowledge.isResearchKnown("!gotcrystal")) {
                knowledge.addResearch("!gotcrystal");
                if (player instanceof ServerPlayer serverPlayer) {
                    knowledge.sync(serverPlayer);
                }
                sendStoryMessage(player, Component.translatable("arcaneresearch.crystal.pickup"));
                if (arcaneresearch.common.config.ModConfig.noSleep
                        && !knowledge.isResearchKnown("!gotdream")
                        && player instanceof ServerPlayer serverPlayer2) {
                    giveDreamJournal(serverPlayer2);
                }
                Arcaneresearch.LOGGER.info("Player {} picked up first crystal - sleep to receive dream!",
                        player.getName().getString());
            }
        }
        if (item == DimensionShards.netherShard() || item == DimensionShards.enderShard()) {
            IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
            if (knowledge != null && !knowledge.isResearchKnown("DIMENSION_SHARDS")) {
                ResearchManager.startResearchWithPopup(player, "DIMENSION_SHARDS");
                Arcaneresearch.LOGGER.info("Player {} picked up a dimensional shard - shard research unlocked!",
                        player.getName().getString());
            }
        }
        if (item == ModItems.THAUMONOMICON.get()) {
            IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
            if (knowledge != null && !knowledge.isResearchKnown("!gotthaumonomicon")) {
                knowledge.addResearch("!gotthaumonomicon");
                if (player instanceof ServerPlayer serverPlayer) {
                    knowledge.sync(serverPlayer);
                }
                Arcaneresearch.LOGGER.info("Player {} picked up Thaumonomicon - research unlocked!",
                        player.getName().getString());
            }
        }
        if (item == ModItems.CRIMSON_CULT_AMULET.get()) {
            IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
            if (knowledge != null && !knowledge.isResearchKnown("!gotcrimsonamulet")) {
                knowledge.addResearch("!gotcrimsonamulet");
                if (player instanceof ServerPlayer serverPlayer) {
                    knowledge.sync(serverPlayer);
                }
                Arcaneresearch.LOGGER.info("Player {} picked up first Crimson Cult Amulet.",
                        player.getName().getString());
            }
        }
    }

    @SubscribeEvent
    public static void droppedItem(ItemTossEvent event) {
        ItemEntity itemEntity = event.getEntity();
        CompoundTag itemData = itemEntity.getPersistentData();
        itemData.putString("thrower", event.getPlayer().getName().getString());
    }

    @SubscribeEvent
    public static void pickupXP(net.neoforged.neoforge.event.entity.player.PlayerXpEvent.PickupXp event) {
        Player player = event.getEntity();
        if (player == null || player.level().isClientSide()) {
            return;
        }
        net.minecraft.world.entity.ExperienceOrb orb = event.getOrb();
        if (orb == null || orb.getValue() <= 1) {
            return;
        }
        if (!CuriosityBandItem.isWearingBand(player)) {
            return;
        }
        int d = orb.getValue() / 2;
        orb.setValue(orb.getValue() - d);
        float r = player.getRandom().nextFloat();
        String[] cats = arcaneresearch.api.research.ResearchCategories.researchCategories.keySet()
                .toArray(new String[0]);
        if (cats.length == 0) {
            return;
        }
        String cat = cats[player.getRandom().nextInt(cats.length)];
        if (r < 0.05 * d) {
            arcaneresearch.api.ArcaneresearchApi.internalMethods.addKnowledge(player,
                    IPlayerKnowledge.EnumKnowledgeType.THEORY,
                    arcaneresearch.api.research.ResearchCategories.getResearchCategory(cat), 1);
        } else if (r < 0.2 * d) {
            arcaneresearch.api.ArcaneresearchApi.internalMethods.addKnowledge(player,
                    IPlayerKnowledge.EnumKnowledgeType.OBSERVATION,
                    arcaneresearch.api.research.ResearchCategories.getResearchCategory(cat), 1);
        }
    }

    @SubscribeEvent
    public static void finishedUsingItem(net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity().level().isClientSide()
                || !(event.getEntity() instanceof Player player)) {
            return;
        }
        var effectHolder = arcaneresearch.init.ModEffects.UNNATURAL_HUNGER;
        if (effectHolder == null || !player.hasEffect(effectHolder.holder())) {
            return;
        }
        var eaten = event.getItem();
        boolean isRemedy = eaten.is(net.minecraft.world.item.Items.ROTTEN_FLESH)
                || (ModItems.ZOMBIE_BRAIN != null && eaten.is(ModItems.ZOMBIE_BRAIN.get()));
        if (!isRemedy) {
            sendStoryMessage(player, Component.translatable("warp.text.hunger.1"));
            return;
        }
        var active = player.getEffect(effectHolder.holder());
        if (active == null) {
            return;
        }
        int amp = active.getAmplifier() - 1;
        int duration = active.getDuration() - 600;
        player.removeEffect(effectHolder.holder());
        if (duration > 0 && amp >= 0) {
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    effectHolder.holder(), duration, amp, true, false));
        }
        sendStoryMessage(player, Component.translatable("warp.text.hunger.2"));
    }

    @SubscribeEvent
    public static void onEffectRemoved(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (!player.getUseItem().is(net.minecraft.world.item.Items.MILK_BUCKET)) {
            return;
        }
        if (WarpRules.isMilkImmune(event.getEffect())) {
            event.setCanceled(true);
        }
    }

    private static int[] countRunicProcs(Player player) {
        int[] out = new int[4];
        try {
            arcaneresearch.common.lib.compat.CuriosCompat.forEachCuriosItem(player, stack -> {
                if (!stack.isEmpty()
                        && stack.getItem() instanceof RunicCurioItem curio) {
                    switch (curio.getProc(stack)) {
                        case CHARGED -> out[0]++;
                        case KINETIC -> out[1]++;
                        case HEALING -> out[2]++;
                        case EMERGENCY -> out[3]++;
                        default -> {
                        }
                    }
                }
            });
        } catch (Exception ignored) {
        }
        return out;
    }

    public static void markForSync(Player player) {
        arcaneresearch.common.lib.research.ResearchManager.syncList.put(player.getName().getString(), true);
    }

    @javax.annotation.Nullable
    private static CompoundTag customTag(net.minecraft.world.item.ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(
                net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        return tag.isEmpty() ? null : tag;
    }

    public static int getRunicCharge(net.minecraft.world.item.ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof arcaneresearch.api.items.IRunicArmor armor)) {
            return 0;
        }
        int base = armor.getRunicCharge(stack);
        CompoundTag tag = customTag(stack);
        if (tag != null && tag.contains("TC.RUNIC")) {
            base += tag.getByteOr("TC.RUNIC", (byte)0);
        }
        return base;
    }

    public static int getFinalWarp(net.minecraft.world.item.ItemStack stack, Player player) {
        if (stack.isEmpty()) {
            return 0;
        }
        int warp = 0;
        if (stack.getItem() instanceof arcaneresearch.api.items.IWarpingGear warpingGear) {
            warp += warpingGear.getWarp(stack, player);
        }
        CompoundTag tag = customTag(stack);
        if (tag != null && tag.contains("TC.WARP")) {
            warp += tag.getByteOr("TC.WARP", (byte)0);
        }
        return warp;
    }

    public static int getFinalDiscount(net.minecraft.world.item.ItemStack stack, Player player) {
        if (stack.isEmpty() || !(stack.getItem() instanceof arcaneresearch.api.items.IVisDiscountGear gear)) {
            return 0;
        }
        return gear.getVisDiscount(stack, player);
    }
}
