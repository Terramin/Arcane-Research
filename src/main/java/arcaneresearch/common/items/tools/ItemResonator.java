package arcaneresearch.common.items.tools;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.IEssentiaTransport;
import arcaneresearch.common.tiles.devices.TileCondenser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;

public class ItemResonator extends Item {
    public ItemResonator() {
        super(RegistrationId.item(RegistrationId.item(new Properties())).stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    public @NotNull Rarity getRarity(@NotNull ItemStack stack) {
        return Rarity.UNCOMMON;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(DataComponents.CUSTOM_DATA);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction side = context.getClickedFace();
        Player player = context.getPlayer();
        InteractionHand hand = context.getHand();
        BlockEntity tile = level.getBlockEntity(pos);
        if (!(tile instanceof IEssentiaTransport et)) {
            return InteractionResult.FAIL;
        }
        if (level.isClientSide()) {
            if (player != null) {
                player.swing(hand, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
            }
            return InteractionResult.SUCCESS;
        }
        if (player == null) {
            return InteractionResult.FAIL;
        }
        if (!(tile instanceof arcaneresearch.common.tiles.essentia.TileTubeBuffer) && et.getEssentiaType(side) != null) {
            player.sendOverlayMessage(Component.translatable("arcaneresearch.resonator1",
                    String.valueOf(et.getEssentiaAmount(side)), et.getEssentiaType(side).getName()));
        } else if (tile instanceof arcaneresearch.common.tiles.essentia.TileTubeBuffer buffer
                && buffer.getAspects().size() > 0) {
            for (Aspect aspect : buffer.getAspects().getAspectsSortedByName()) {
                player.sendOverlayMessage(Component.translatable("arcaneresearch.resonator1",
                        String.valueOf(buffer.getAspects().getAmount(aspect)), aspect.getName()));
            }
        }
        String suctionName = Component.translatable("arcaneresearch.resonator3").getString();
        if (et.getSuctionType(side) != null) {
            suctionName = et.getSuctionType(side).getName();
        }
        player.sendOverlayMessage(Component.translatable("arcaneresearch.resonator2",
                String.valueOf(et.getSuctionAmount(side)), suctionName));
        level.playSound(null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoundSource.BLOCKS, 0.5f, 1.9f + level.getRandom().nextFloat() * 0.1f);
        if (tile instanceof TileCondenser condenser) {
            player.sendOverlayMessage(Component.translatable("arcaneresearch.condenser1",
                    String.valueOf(condenser.cost)));
            int seconds = condenser.interval / 20;
            player.sendOverlayMessage(Component.translatable("arcaneresearch.condenser2",
                    String.valueOf(condenser.interval), String.valueOf(seconds)));
        }
        return InteractionResult.SUCCESS;
    }
}
