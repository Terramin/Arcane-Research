package arcaneresearch.discovered.note;
import arcaneresearch.common.lib.utils.RegistrationId;

import java.util.List;
import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.research.notes.NoteData;
import arcaneresearch.api.research.notes.NoteDisplay;
import arcaneresearch.api.research.notes.Notes;
import arcaneresearch.proxies.Proxies;
import org.jetbrains.annotations.NotNull;

/**
 * The research note and discovery item.
 *
 * <p>Every display decision reads a single {@link NoteData} snapshot and the
 * shared thresholds of {@link NoteDisplay}; the item never re-derives aspects
 * or progress on its own.</p>
 */
public class ItemDiscoveredResearchNote extends Item {
    public ItemDiscoveredResearchNote() {
        super(RegistrationId.item(new Properties()).stacksTo(1)
                .rarity(net.minecraft.world.item.Rarity.UNCOMMON));
    }

    @Override
    public @NotNull InteractionResult use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean client = level.isClientSide();
        NoteData data = NoteData.read(stack);
        Item discoveryItem = DiscoveredNoteSetup.getDiscoveryItem();
        if (data.key() != null && discoveryItem != null && stack.getItem() == discoveryItem) {
            if (!client) {
                DiscoveredNotes.presentDiscovery(player, data.key());
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        net.minecraft.sounds.SoundEvents.BOOK_PAGE_TURN,
                        net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }
        return DiscoveredNotes.tryCompleteFromNote(level, player, stack);
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        NoteData data = NoteData.read(stack);
        if (NoteDisplay.isIdentified(data, isDiscoveryItem(stack))) {
            Component name = Notes.researchName(data.key());
            if (name != null) {
                return name;
            }
        }
        return super.getName(stack);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, Item.@NotNull TooltipContext context,
                                @NotNull net.minecraft.world.item.component.TooltipDisplay display,
                                @NotNull java.util.function.Consumer<Component> tooltipOut,
                                @NotNull TooltipFlag flag) {
        List<Component> tooltip = new java.util.ArrayList<>();
        buildTooltip(stack, tooltip);
        tooltip.forEach(tooltipOut);
    }

    private void buildTooltip(@NotNull ItemStack stack, @NotNull List<Component> tooltip) {
        if (stack.isEmpty()) {
            return;
        }
        NoteData data = NoteData.read(stack);
        if (!NoteData.hasNote(stack) || data.key() == null) {
            return;
        }
        boolean isDiscovery = isDiscoveryItem(stack);
        boolean isNote = DiscoveredNoteSetup.getNoteItem() != null
                && stack.getItem() == DiscoveredNoteSetup.getNoteItem();
        boolean known = NoteDisplay.isIdentified(data, isDiscovery);
        boolean complete = data.isComplete();

        if (known) {
            Component name = Notes.researchName(data.key());
            tooltip.add(name == null ? Component.literal(data.key()) : name);
            Component popup = Notes.researchPopup(data.key());
            if (popup != null) {
                tooltip.add(popup.copy().withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            }
        } else {
            tooltip.add(Component.translatable("arcaneresearch.discoveryunknown").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }

        if (isNote && !complete) {
            int pct = (int) (data.progress() * 100.0F);
            tooltip.add(Component.translatable("tooltip.arcaneresearch.stage1", pct));
            if (data.requiresHex()) {
                int pct2 = data.stage2() ? 100 : 0;
                tooltip.add(Component.translatable("tooltip.arcaneresearch.stage2", pct2));
            }
        }

        if (complete) {
            tooltip.add(Component.translatable("tooltip.arcaneresearch.note.complete").withStyle(ChatFormatting.GREEN));
        } else if (known) {
            tooltip.add(Component.translatable("tooltip.arcaneresearch.note.in_progress").withStyle(ChatFormatting.YELLOW));
        }

        var proxy = Proxies.get();
        boolean shift = proxy != null && proxy.isShiftKeyDown();
        if (shift && known && !complete) {
            if (!data.requirements().isEmpty()) {
                tooltip.add(Component.translatable("tooltip.arcaneresearch.note.aspects_header").withStyle(ChatFormatting.GRAY));
                for (NoteData.AspectRequirement requirement : data.requirements()) {
                    Aspect aspect = requirement.aspect();
                    if (aspect == null || aspect.getTag() == null) {
                        continue;
                    }
                    String tag = aspect.getTag();
                    int want = requirement.need();
                    int got = Math.min(requirement.have(), want);
                    boolean done = requirement.isMet();
                    ChatFormatting color = done ? ChatFormatting.GREEN : ChatFormatting.GRAY;
                    MutableComponent line = Component.literal("  ")
                            .append(Component.literal(done ? "\u2713 " : "\u2717 ").withStyle(color))
                            .append(Component.translatable("arcaneresearch.aspect." + tag).withStyle(ChatFormatting.WHITE))
                            .append(Component.literal(": " + got + "/" + want).withStyle(ChatFormatting.GRAY));
                    byte failed = data.failed(tag);
                    if (failed > 0) {
                        line = line.append(Component.literal("  (\u00d7" + failed + ")").withStyle(ChatFormatting.RED));
                    }
                    tooltip.add(line);
                }
            }
        } else if (known && !complete) {
            int gathered = 0;
            for (NoteData.AspectRequirement requirement : data.requirements()) {
                if (requirement.isMet()) {
                    gathered++;
                }
            }
            int total = data.requirements().size();
            if (total > 0) {
                tooltip.add(Component.translatable("tooltip.arcaneresearch.note.aspects_summary", gathered, total).withStyle(ChatFormatting.GRAY));
            }
            tooltip.add(Component.translatable("tooltip.arcaneresearch.note.shift_hint").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
    }

    private static boolean isDiscoveryItem(ItemStack stack) {
        Item discoveryItem = DiscoveredNoteSetup.getDiscoveryItem();
        return discoveryItem != null && stack.getItem() == discoveryItem;
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return NoteData.read(stack).isComplete();
    }
}
