package arcaneresearch.common.blocks.devices;
import arcaneresearch.common.lib.utils.RegistrationId;
import net.minecraft.nbt.CompoundTag;

import arcaneresearch.common.lib.utils.CreativeHelper;
import arcaneresearch.common.lib.utils.PlayerItemHelper;
import arcaneresearch.common.tiles.devices.TileMirrorBase;
import arcaneresearch.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.List;







public class MirrorBlockItem extends BlockItem {



    public MirrorBlockItem(Block block) {
        super(block, RegistrationId.item(new Properties()).rarity(Rarity.UNCOMMON).stacksTo(1));
    }

     
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        CompoundTag stackTag = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        if (stackTag.contains(TileMirrorBase.TAG_LINK_X)) {
            int lx = stackTag.getIntOr(TileMirrorBase.TAG_LINK_X, 0);
            int ly = stackTag.getIntOr(TileMirrorBase.TAG_LINK_Y, 0);
            int lz = stackTag.getIntOr(TileMirrorBase.TAG_LINK_Z, 0);
            String dim = stackTag.contains(TileMirrorBase.TAG_LINK_DIM)
                    ? stackTag.getStringOr(TileMirrorBase.TAG_LINK_DIM, "") : "?";
            tooltip.accept(Component.translatable("arcaneresearch.mirror.linked_to",
                            lx + "," + ly + "," + lz + " in " + dim)
                    .withStyle(style -> style.withColor(0x808080)));
        }
    }






    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        InteractionHand hand = context.getHand();
        if (player != null && tryCopyLink(level, pos, player, hand, stack)) {
            if (level.isClientSide()) {
                player.swing(hand, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
            }
        }
        return InteractionResult.PASS;
    }

     
    private boolean tryCopyLink(Level level, BlockPos pos, Player player,
                                InteractionHand hand, ItemStack held) {
        if (!(getBlock() instanceof BlockMirror heldBlock) || player == null) {
            return false;
        }
        BlockMirror.MirrorType heldType = heldBlock.getMirrorType();
        BlockState clicked = level.getBlockState(pos);
        if (!(clicked.getBlock() instanceof BlockMirror clickedBlock)
                || clickedBlock.getMirrorType() != heldType) {
            return false;
        }
        if (level.isClientSide()) {
            return true;
        }
        BlockEntity te = level.getBlockEntity(pos);
        if (!(te instanceof TileMirrorBase mirrorTile)) {
            return true;
        }
        if (mirrorTile.isLinkValid()) {
            player.sendSystemMessage(Component.translatable("arcaneresearch.mirror.already_linked"));
            return true;
        }
        ItemStack copy = held.copy();
        copy.setCount(1);

        TileMirrorBase.writeLinkToStack(copy, pos, level.dimension());
        level.playSound(null, pos, ModSounds.JAR.get(), SoundSource.BLOCKS, 1.0f, 2.0f);
        PlayerItemHelper.give(player, copy);
        CreativeHelper.consumeOne(player, held);
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            serverPlayer.inventoryMenu.broadcastChanges();
        }
        return true;
    }

     
    @Override
    protected boolean placeBlock(BlockPlaceContext context, BlockState state) {
        if (!super.placeBlock(context, state)) {
            return false;
        }
        Level level = context.getLevel();
        if (level.isClientSide()) {
            return true;
        }
        BlockPos pos = context.getClickedPos();
        if (level.getBlockEntity(pos) instanceof TileMirrorBase mirror) {
            mirror.applyLinkFromStack(context.getItemInHand());
            mirror.setChanged();
            level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), 3);
        }
        return true;
    }
}
