package arcaneresearch.common.golems;

import arcaneresearch.api.golems.tasks.Task;
import arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.init.ModItems;
import arcaneresearch.init.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;




public final class GolemInteractions {

    private GolemInteractions() {
    }





    public static InteractionResult interact(EntityArcaneresearchGolem golem, Player player, InteractionHand hand) {
        if (golem.isRemoved()) {
            return InteractionResult.PASS;
        }
        ItemStack heldItem = player.getItemInHand(hand);
        if (heldItem.getItem() == Items.NAME_TAG) {
            return InteractionResult.PASS;
        }
        if (golem.level().isClientSide() || !golem.isOwner(player)) {
            return InteractionResult.PASS;
        }

        if (player.isShiftKeyDown()) {
            dismantle(golem, player, hand);
            return InteractionResult.SUCCESS;
        }
        if (heldItem.getItem() instanceof DyeItem) {
            net.minecraft.world.item.DyeColor dye = heldItem.get(
                    net.minecraft.core.component.DataComponents.DYE);
            if (dye == null) {
                return InteractionResult.PASS;
            }
            golem.setGolemColor((byte) (dye.getId() + 1));
            heldItem.shrink(1);
            golem.playSound(ModSounds.ZAP.get(), 1.0f, 1.0f);
            player.swing(hand, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
            return InteractionResult.SUCCESS;
        }
        if (heldItem.getItem() == ModItems.GOLEM_BELL.get()
                && ArcaneresearchCapabilities.isResearchKnown(player, "GOLEMDIRECT")) {
            toggleOrder(golem, player, hand);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private static void dismantle(EntityArcaneresearchGolem golem, Player player, InteractionHand hand) {
        golem.playSound(ModSounds.ZAP.get(), 1.0f, 1.0f);
        Task task = golem.getTask();
        if (task != null) {
            task.setReserved(false);
        }
        GolemCarrying.dropAll(golem);
        ItemStack placer = new ItemStack(ModItems.GOLEM_PLACER.get());
        net.minecraft.world.item.component.CustomData.update(
                net.minecraft.core.component.DataComponents.CUSTOM_DATA, placer, tag -> {
                    tag.putLong("props", golem.getProperties().toLong());
                    tag.putInt("xp", golem.getRankXp());
                });
        if (golem.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            golem.spawnAtLocation(serverLevel, placer, 0.5f);
        }
        golem.discard();
        player.swing(hand, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
    }

    private static void toggleOrder(EntityArcaneresearchGolem golem, Player player, InteractionHand hand) {
        Task task = golem.getTask();
        if (task != null) {
            task.setReserved(false);
        }
        golem.playSound(ModSounds.SCAN.get(), 1.0f, 1.0f);

        boolean following = !golem.isFollowingOwner();
        golem.setFollowingOwner(following);
        if (following) {
            player.sendOverlayMessage(Component.translatable("golem.follow"));
            GolemEmotes.broadcast(golem, GolemEmotes.FOLLOW);
            golem.clearHome();
        } else {
            player.sendOverlayMessage(Component.translatable("golem.stay"));
            GolemEmotes.broadcast(golem, GolemEmotes.STAY);
            golem.setHomeTo(golem.blockPosition(), GolemStats.homeRadius(golem.getProperties()));
        }
        player.swing(hand, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
    }
}
