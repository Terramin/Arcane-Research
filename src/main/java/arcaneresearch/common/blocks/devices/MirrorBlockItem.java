package arcaneresearch.common.blocks.devices;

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

/**
 * Предмет двух блоков-зеркал. При клике зеркалом по другому зеркалу создаёт
 * связанную копию с координатами цели в NBT; при установке переносит связь в
 * блок. Координаты хранятся в тех же ключах, что и у тайла
 * ({@link TileMirrorBase#TAG_LINK_X} и т.д.).
 */
public class MirrorBlockItem extends BlockItem {
    /**
     * @param block блок зеркала, которому принадлежит предмет
     */
    public MirrorBlockItem(Block block) {
        super(block, new Properties().rarity(Rarity.UNCOMMON).stacksTo(1));
    }

    @Override
    public Rarity getRarity(ItemStack stack) {
        return Rarity.UNCOMMON;
    }

    /** Показывает координаты цели, если предмет уже связан. */
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        if (stack.hasTag() && stack.getTag().contains(TileMirrorBase.TAG_LINK_X)) {
            int lx = stack.getTag().getInt(TileMirrorBase.TAG_LINK_X);
            int ly = stack.getTag().getInt(TileMirrorBase.TAG_LINK_Y);
            int lz = stack.getTag().getInt(TileMirrorBase.TAG_LINK_Z);
            String dim = stack.getTag().contains(TileMirrorBase.TAG_LINK_DIM)
                    ? stack.getTag().getString(TileMirrorBase.TAG_LINK_DIM) : "?";
            tooltip.add(Component.translatable("arcaneresearch.mirror.linked_to",
                            lx + "," + ly + "," + lz + " in " + dim)
                    .withStyle(style -> style.withColor(0x808080)));
        }
    }

    /**
     * Клик зеркалом по зеркалу того же типа создаёт связанную копию предмета.
     * Всегда возвращает {@code PASS}, чтобы не блокировать обычное
     * взаимодействие с блоком.
     */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        InteractionHand hand = context.getHand();
        if (player != null && tryCopyLink(level, pos, player, hand, stack)) {
            if (level.isClientSide) {
                player.swing(hand);
            }
        }
        return InteractionResult.PASS;
    }

    /** Создаёт связанную копию зеркала, если цель ещё не связана. */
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
        if (level.isClientSide) {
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
        // привязываем к позиции кликнутого зеркала, а не к его текущей связи
        TileMirrorBase.writeLinkToStack(copy, pos, level.dimension());
        level.playSound(null, pos, ModSounds.JAR.get(), SoundSource.BLOCKS, 1.0f, 2.0f);
        PlayerItemHelper.give(player, copy);
        CreativeHelper.consumeOne(player, held);
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            serverPlayer.inventoryMenu.broadcastChanges();
        }
        return true;
    }

    /** После установки переносит сохранённую в предмете связь в тайл. */
    @Override
    protected boolean placeBlock(BlockPlaceContext context, BlockState state) {
        if (!super.placeBlock(context, state)) {
            return false;
        }
        Level level = context.getLevel();
        if (level.isClientSide) {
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
