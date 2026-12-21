package arcaneresearch.common.items.tools;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.common.menu.HandMirrorMenu;
import arcaneresearch.common.tiles.devices.TileMirror;
import arcaneresearch.common.tiles.devices.TileMirrorBase;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class ItemHandMirror extends Item {
    public ItemHandMirror() {
        super(RegistrationId.item(new Item.Properties())
                .stacksTo(1)
                .rarity(Rarity.UNCOMMON));
    }

    private static CompoundTag getCustomTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static boolean transport(ItemStack mirror, ItemStack items, Player player, Level level) {
        if (!mirror.has(DataComponents.CUSTOM_DATA)) {
            return false;
        }
        CompoundTag tag = getCustomTag(mirror);
        if (!tag.contains("linkX")) {
            return false;
        }
        int lx = tag.getIntOr("linkX", 0);
        int ly = tag.getIntOr("linkY", 0);
        int lz = tag.getIntOr("linkZ", 0);
        String dimKey = tag.getStringOr("linkDim", "");
        ServerLevel targetLevel = null;
        if (level.getServer() != null) {
            for (ServerLevel serverLevel : level.getServer().getAllLevels()) {
                if (serverLevel.dimension().identifier().toString().equals(dimKey)) {
                    targetLevel = serverLevel;
                    break;
                }
            }
        }
        if (targetLevel == null) {
            return false;
        }
        BlockPos targetPos = new BlockPos(lx, ly, lz);
        BlockEntity te = targetLevel.getBlockEntity(targetPos);
        if (!(te instanceof TileMirror tileMirror)) {
            mirror.remove(DataComponents.CUSTOM_DATA);
            player.playSound(ModSounds.ZAP.get(), 1.0f, 0.8f);
            player.sendSystemMessage(Component.translatable("arcaneresearch.handmirrorerror"));
            return false;
        }
        if (tileMirror.transportDirect(items)) {
            items.setCount(0);
            player.playSound(SoundEvents.ENDERMAN_TELEPORT, 0.1f, 1.0f);
            return true;
        }
        return false;
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (player == null || !level.getBlockState(pos).is(ModBlocks.MIRROR_ITEM.get())) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            player.swing(context.getHand(), net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
            return InteractionResult.SUCCESS;
        }
        BlockEntity te = level.getBlockEntity(pos);
        if (te instanceof TileMirror) {
            TileMirrorBase.writeLinkToStack(stack, pos, level.dimension());
            level.playSound(null, pos, ModSounds.JAR.get(), SoundSource.BLOCKS, 1.0f, 2.0f);
            player.sendSystemMessage(Component.translatable("arcaneresearch.handmirrorlinked"));
            player.inventoryMenu.broadcastChanges();
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public @NotNull InteractionResult use(Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && stack.has(DataComponents.CUSTOM_DATA)) {
            CompoundTag tag = getCustomTag(stack);
            if (tag.contains("linkX")) {
                int lx = tag.getIntOr("linkX", 0);
                int ly = tag.getIntOr("linkY", 0);
                int lz = tag.getIntOr("linkZ", 0);
                String dimKey = tag.getStringOr("linkDim", "");
                ServerLevel targetLevel = null;
                if (level.getServer() != null) {
                    for (ServerLevel serverLevel : level.getServer().getAllLevels()) {
                        if (serverLevel.dimension().identifier().toString().equals(dimKey)) {
                            targetLevel = serverLevel;
                            break;
                        }
                    }
                }
                if (targetLevel == null) {
                    return InteractionResult.PASS;
                }
                BlockPos targetPos = new BlockPos(lx, ly, lz);
                BlockEntity te = targetLevel.getBlockEntity(targetPos);
                if (te == null || !targetLevel.getBlockState(targetPos).is(ModBlocks.MIRROR_ITEM.get())) {
                    stack.remove(DataComponents.CUSTOM_DATA);
                    player.playSound(ModSounds.ZAP.get(), 1.0f, 0.8f);
                    player.sendSystemMessage(Component.translatable("arcaneresearch.handmirrorerror"));
                    return InteractionResult.PASS;
                }
                if (player instanceof ServerPlayer serverPlayer) {
                    final InteractionHand usedHand = hand;
                    serverPlayer.openMenu(new arcaneresearch.common.tiles.MenuDataProvider(new MenuProvider() {
                        @Override
                        public @NotNull Component getDisplayName() {
                            return Component.translatable("container.arcaneresearch.hand_mirror");
                        }

                        @Override
                        public AbstractContainerMenu createMenu(int containerId, @NotNull Inventory playerInventory, @NotNull Player menuPlayer) {
                            return new HandMirrorMenu(containerId, playerInventory, usedHand);
                        }
                    }, buf -> buf.writeEnum(usedHand)));
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(DataComponents.CUSTOM_DATA);
    }

    @Override
    public void appendHoverText(ItemStack stack, @NotNull TooltipContext context, @NotNull TooltipDisplay display,
                                @NotNull Consumer<Component> tooltip, @NotNull TooltipFlag flag) {
        if (stack.has(DataComponents.CUSTOM_DATA)) {
            CompoundTag tag = getCustomTag(stack);
            if (tag.contains("linkX")) {
                int lx = tag.getIntOr("linkX", 0);
                int ly = tag.getIntOr("linkY", 0);
                int lz = tag.getIntOr("linkZ", 0);
                String dim = tag.getStringOr("linkDim", "");
                tooltip.accept(Component.literal(
                                Component.translatable("arcaneresearch.handmirrorlinkedto").getString()
                                        + " " + lx + "," + ly + "," + lz + " in " + dim)
                        .withStyle(style -> style.withColor(0x808080)));
            }
        }
        super.appendHoverText(stack, context, display, tooltip, flag);
    }
}
