package arcaneresearch.common.items.misc;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.api.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.api.capabilities.IPlayerKnowledge;
import arcaneresearch.api.research.ResearchCategories;
import arcaneresearch.api.research.ResearchCategory;
import arcaneresearch.api.research.ResearchEntry;
import arcaneresearch.common.config.ModConfig;
import arcaneresearch.common.items.ItemTC;
import arcaneresearch.common.lib.CommandArcaneresearch;
import arcaneresearch.common.lib.research.ResearchManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class ThaumonomiconItem extends ItemTC {

    protected final boolean cheat;
    protected final boolean creative;

    public ThaumonomiconItem() {
        this(false);
    }

    public ThaumonomiconItem(boolean cheat) {
        this(cheat, false);
    }

    public ThaumonomiconItem(boolean cheat, boolean creative) {
        super(RegistrationId.item(new Properties())
                .stacksTo(1)
                .rarity(cheat || creative ? Rarity.EPIC : Rarity.UNCOMMON));
        this.cheat = cheat;
        this.creative = creative;
    }

    public boolean isCheat() {
        return cheat;
    }

    public boolean isCreative() {
        return creative;
    }

    @Override
    public @NotNull InteractionResult use(Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player instanceof ServerPlayer serverPlayer) {
            var categories = ResearchCategories.researchCategories;

            if (categories != null) {
                if (creative) {
                    CommandArcaneresearch.giveAllResearchQuiet(serverPlayer);
                } else if (cheat && ModConfig.allowCheatSheet) {
                    for (ResearchCategory cat : categories.values()) {
                        if (cat == null || cat.research == null) {
                            continue;
                        }

                        for (ResearchEntry ri : cat.research.values()) {
                            if (ri == null) {
                                continue;
                            }

                            String key = ri.getKey();
                            if (key != null) {
                                CommandArcaneresearch.giveRecursiveResearch(serverPlayer, key);
                            }
                        }
                    }
                } else {
                    for (ResearchCategory cat : categories.values()) {
                        if (cat == null || cat.research == null) {
                            continue;
                        }

                        for (ResearchEntry ri : cat.research.values()) {
                            if (ri == null) {
                                continue;
                            }

                            String key = ri.getKey();
                            if (key == null || !ArcaneresearchCapabilities.knowsResearch(player, key)) {
                                continue;
                            }

                            String[] siblings = ri.getSiblings();
                            if (siblings == null) {
                                continue;
                            }

                            for (String sib : siblings) {
                                if (sib != null && !ArcaneresearchCapabilities.knowsResearch(player, sib)) {
                                    ResearchManager.completeResearch(player, sib);
                                }
                            }
                        }
                    }
                }
            }

            IPlayerKnowledge knowledge = ArcaneresearchCapabilities.getKnowledge(player);
            if (knowledge != null) {
                knowledge.sync(serverPlayer);
            }
        }

        return InteractionResult.SUCCESS;
    }


    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull net.minecraft.world.item.Item.TooltipContext context,
                                @NotNull TooltipDisplay display, @NotNull Consumer<Component> tooltip,
                                @NotNull TooltipFlag flag) {
        if (cheat || creative) {
            tooltip.accept(Component.literal("Creative only")
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return Component.translatable(creative
                ? "item.arcaneresearch.thaumonomicon_creative"
                : cheat
                ? "item.arcaneresearch.thaumonomicon.cheat"
                : "item.arcaneresearch.thaumonomicon");
    }
}