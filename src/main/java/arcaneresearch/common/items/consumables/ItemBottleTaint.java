package arcaneresearch.common.items.consumables;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.common.lib.utils.CreativeHelper;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import arcaneresearch.common.entities.projectile.EntityBottleTaint;
import org.jetbrains.annotations.NotNull;

public class ItemBottleTaint extends Item {
    public ItemBottleTaint() {
        super(RegistrationId.item(new Item.Properties())
                .stacksTo(8));
    }

    @Override
    public @NotNull InteractionResult use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        CreativeHelper.consumeOne(player, stack);
        player.playSound(SoundEvents.EGG_THROW, 0.5f,
                0.4f / (level.getRandom().nextFloat() * 0.4f + 0.8f));
        if (!level.isClientSide()) {
            EntityBottleTaint bottle = new EntityBottleTaint(level, player);
            bottle.shootFromRotation(player, player.getXRot(), player.getYRot(), -5.0f, 0.66f, 1.0f);
            level.addFreshEntity(bottle);
        }
        return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    }
}
