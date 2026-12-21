package arcaneresearch.common.items.consumables;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.common.lib.utils.CreativeHelper;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.discovered.scan.MsgStudyReward;
import arcaneresearch.discovered.scan.MsgWalletRequest;
import arcaneresearch.discovered.scan.ScanNetwork;
import arcaneresearch.discovered.scan.ScanWallet;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;







public class KnowledgeFragmentItem extends Item {

    private static final Aspect[] PRIMALS = {
            Aspect.AIR, Aspect.EARTH, Aspect.FIRE,
            Aspect.WATER, Aspect.ORDER, Aspect.ENTROPY
    };

    public KnowledgeFragmentItem() {
        super(RegistrationId.item(new Item.Properties()));
    }

    @Override
    public @NotNull InteractionResult use(@NotNull Level level, @NotNull Player player,
                                                           @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            AspectList granted = new AspectList();
            for (Aspect aspect : PRIMALS) {
                int amount = 1 + player.getRandom().nextInt(2);
                ScanWallet.add(player, aspect, amount);
                granted.add(aspect, amount);
            }
            CreativeHelper.consumeOne(player, stack);

            if (player instanceof ServerPlayer serverPlayer) {
                MsgWalletRequest.push(serverPlayer);
                ScanNetwork.sendToPlayer(new MsgStudyReward(granted), serverPlayer);
            }
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        return InteractionResult.SUCCESS;
    }

    
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                @NotNull TooltipDisplay display, @NotNull Consumer<Component> tooltip,
                                @NotNull TooltipFlag flag) {
        tooltip.accept(Component.translatable("arcaneresearch.research.add").withStyle(ChatFormatting.GRAY));
    }
}
