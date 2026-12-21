package arcaneresearch.discovered.note;

import arcaneresearch.common.lib.utils.CreativeHelper;

import arcaneresearch.api.research.notes.NoteData;
import arcaneresearch.api.research.notes.Notes;
import arcaneresearch.helper.StackNbtHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.items.IScribeTools;
import arcaneresearch.api.research.ResearchCategories;
import arcaneresearch.api.research.ResearchEntry;
import arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.init.ModSounds;
import arcaneresearch.message.api.StoryMessage;
import arcaneresearch.message.api.StoryTellingAPI;

public final class DiscoveredNotes {
    private DiscoveredNotes() {
    }

    public static ItemStack createNote(String key, AspectList required) {
        if (DiscoveredNoteSetup.getNoteItem() == null) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(DiscoveredNoteSetup.getNoteItem());
        NoteData.write(stack, NoteData.create(key, required));
        return stack;
    }

    public static boolean isNoteFor(ItemStack stack, String key) {
        if (key == null || stack == null || stack.isEmpty()) {
            return false;
        }
        if (!(stack.getItem() instanceof ItemDiscoveredResearchNote)) {
            return false;
        }
        return key.equals(NoteData.read(stack).key);
    }

    @Deprecated
    public static int findNoteSlot(Player player, String key) {
        if (player == null || key == null) {
            return -1;
        }
        var items = player.getInventory().getNonEquipmentItems();
        int size = items.size();
        for (int slot = 0; slot < size; slot++) {
            if (isNoteFor(items.get(slot), key)) {
                return slot;
            }
        }
        return -1;
    }

    public static InteractionResult tryCompleteFromNote(Level level, Player player, ItemStack stack) {
        if (level == null || player == null || stack == null) {
            return InteractionResult.PASS;
        }
        NoteData data = NoteData.read(stack);
        if (data.key == null || !data.isComplete()
                || ArcaneresearchCapabilities.isResearchComplete(player, data.key)) {
            return InteractionResult.PASS;
        }
        boolean client = level.isClientSide();
        if (!client) {
            
            
            
            arcaneresearch.api.capabilities.IPlayerKnowledge knowledge =
                    ArcaneresearchCapabilities.getKnowledge(player);
            if (knowledge != null) {
                knowledge.addPresentedDiscovery(data.key);
                if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                    knowledge.sync(serverPlayer);
                    Component title = researchName(data.key);
                    StoryTellingAPI.send(new StoryMessage(
                            title != null ? title : Component.literal(data.key),
                            Component.translatable("message.arcaneresearch.discovery"),
                            StoryMessage.NONE,
                            0xFFFFD700, 0xFFFFFFFF,
                            180, 900, false, true), serverPlayer);
                }
            }
            // 1.20.1 restored the stack count in ServerPlayerGameMode.useItem for
            // creative players; 26.4 no longer does that and expects the item to
            // call consume, which skips the shrink when the owner has infinite
            // materials. Keep the note in creative exactly like 1.20.1 did.
            stack.consume(1, player);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.LEARN.get(), SoundSource.PLAYERS, 0.75F, 1.0F);
        }
        return InteractionResult.SUCCESS;
    }

    public static Component researchName(String key) {
        return Notes.researchName(key);
    }

    public static Component researchText(String key) {
        return Notes.researchText(key);
    }

    public static Component researchPopup(String key) {
        return Notes.researchPopup(key);
    }

    public static ItemStack toDiscovery(ItemStack note) {
        if (note == null || DiscoveredNoteSetup.getDiscoveryItem() == null) {
            return note == null ? ItemStack.EMPTY : note;
        }
        ItemStack out = new ItemStack(DiscoveredNoteSetup.getDiscoveryItem(), note.getCount());
        StackNbtHelper.copyStackTag(note, out);
        out.set(net.minecraft.core.component.DataComponents.RARITY,
                net.minecraft.world.item.Rarity.RARE);
        return out;
    }

    public static boolean isDiscoveryFor(ItemStack stack, String key) {
        if (stack == null || stack.isEmpty() || key == null
                || DiscoveredNoteSetup.getDiscoveryItem() == null) {
            return false;
        }
        if (stack.getItem() != DiscoveredNoteSetup.getDiscoveryItem()) {
            return false;
        }
        return key.equals(NoteData.read(stack).key);
    }

    public static boolean hasDiscovery(Player player, String key) {
        if (player == null || key == null) {
            return false;
        }
        arcaneresearch.api.capabilities.IPlayerKnowledge knowledge =
                arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities.getKnowledge(player);
        return knowledge != null && knowledge.hasPresentedDiscovery(key);
    }

    public static boolean presentDiscovery(Player player, String key) {
        if (player == null || key == null) {
            return false;
        }
        arcaneresearch.api.capabilities.IPlayerKnowledge knowledge =
                arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities.getKnowledge(player);
        boolean added = knowledge != null && knowledge.addPresentedDiscovery(key);
        if (added && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            if (knowledge != null) {
                String target = arcaneresearch.api.research.ResearchCategories.getResearch(key) != null
                        ? key
                        : null;
                if (target == null) {
                    arcaneresearch.api.research.ResearchEntry req =
                            arcaneresearch.discovered.table.DiscoveredTableResearch.requiringResearch(key);
                    target = req == null ? null : req.getKey();
                }
                if (target != null && knowledge.isResearchKnown(target)) {
                    knowledge.setResearchFlag(target,
                            arcaneresearch.api.capabilities.IPlayerKnowledge.EnumResearchFlag.DISCOVERY);
                }
                knowledge.sync(serverPlayer);
            }
        }
        return added;
    }

    @Deprecated
    public static boolean isCompleteNoteFor(ItemStack stack, String key) {
        if (stack == null || stack.isEmpty() || key == null
                || DiscoveredNoteSetup.getNoteItem() == null) {
            return false;
        }
        if (stack.getItem() != DiscoveredNoteSetup.getNoteItem()) {
            return false;
        }
        NoteData data = NoteData.read(stack);
        return key.equals(data.key) && data.isComplete();
    }

    public static boolean consumeDiscovery(Player player, String key) {
        if (player == null || key == null) {
            return false;
        }
        arcaneresearch.api.capabilities.IPlayerKnowledge knowledge =
                arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities.getKnowledge(player);
        return knowledge != null && knowledge.consumePresentedDiscovery(key);
    }

    public static ItemStack discoveryStack(String key) {
        if (DiscoveredNoteSetup.getDiscoveryItem() == null || key == null) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(DiscoveredNoteSetup.getDiscoveryItem());
        NoteData.write(stack, NoteData.create(key, new AspectList()));
        return stack;
    }

    @Deprecated
    public static int clearNotes(Player player) {
        if (player == null) {
            return 0;
        }
        Inventory inv = player.getInventory();
        int removed = 0;
        int size = inv.getNonEquipmentItems().size();
        for (int i = 0; i < size; i++) {
            ItemStack stack = inv.getNonEquipmentItems().get(i);
            if (!stack.isEmpty() && stack.getItem() instanceof ItemDiscoveredResearchNote) {
                inv.getNonEquipmentItems().set(i, ItemStack.EMPTY);
                removed++;
            }
        }
        ItemStack off = player.getOffhandItem();
        if (!off.isEmpty() && off.getItem() instanceof ItemDiscoveredResearchNote) {
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            removed++;
        }
        return removed;
    }

    @Deprecated
    public static boolean consumeInk(Player player, boolean doIt) {
        if (player == null) {
            return false;
        }
        Inventory inv = player.getInventory();
        for (ItemStack stack : inv.getNonEquipmentItems()) {
            if (stack != null && stack.getItem() instanceof IScribeTools
                    && stack.getDamageValue() < stack.getMaxDamage()) {
                if (doIt && CreativeHelper.consumesItems(player)) {
                    stack.setDamageValue(stack.getDamageValue() + 1);
                }
                return true;
            }
        }
        return false;
    }

    @Deprecated
    public static boolean consumePaper(Player player) {
        if (player == null) {
            return false;
        }
        Inventory inv = player.getInventory();
        for (ItemStack stack : inv.getNonEquipmentItems()) {
            if (stack != null && stack.is(Items.PAPER)) {
                stack.shrink(1);
                return true;
            }
        }
        return false;
    }

    @Deprecated
    public static ItemStack createNoteFromSupplies(Player player, String key, AspectList required) {
        if (player == null) {
            return null;
        }
        if (consumeInk(player, false) && consumePaper(player)) {
            consumeInk(player, true);
            ItemStack out = createNote(key, required);
            return out.isEmpty() ? null : out;
        }
        return null;
    }
}