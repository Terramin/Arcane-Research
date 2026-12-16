package arcaneresearch.common.items.tools;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import arcaneresearch.api.items.IRechargable;
import arcaneresearch.api.items.RechargeHelper;
import arcaneresearch.common.entities.projectile.EntityGrapple;
import arcaneresearch.init.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class ItemGrappleGun extends Item implements IRechargable {
    public ItemGrappleGun() {
        super(RegistrationId.item(new Item.Properties())
                .stacksTo(1)
                .rarity(Rarity.UNCOMMON));
    }

    @Override
    public int getMaxCharge(ItemStack stack, LivingEntity entity) {
        return 100;
    }

    @Override
    public EnumChargeDisplay showInHud(ItemStack stack, LivingEntity entity) {
        return EnumChargeDisplay.NORMAL;
    }

    public boolean isLoaded(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().getByteOr("loaded", (byte) 0) == 1;
    }

    public void setLoaded(ItemStack stack, boolean loaded) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putByte("loaded", (byte) (loaded ? 1 : 0)));
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull net.minecraft.server.level.ServerLevel level,
                              Entity entity, net.minecraft.world.entity.EquipmentSlot slot) {
        if (!EntityGrapple.grapples.containsKey(entity.getId())
                && stack.has(DataComponents.CUSTOM_DATA)) {
            if (stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                    .copyTag().getByteOr("loaded", (byte) 0) == 1) {
                CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putByte("loaded", (byte) 0));
            }
        }
    }

    @Override
    public @NotNull InteractionResult use(Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(player, player.getX(), player.getY(), player.getZ(),
                ModSounds.ICE.get(), SoundSource.PLAYERS, 3.0f, 0.8f + level.getRandom().nextFloat() * 0.1f);
        if (!level.isClientSide() && RechargeHelper.getCharge(stack) > 0) {
            EntityGrapple grapple = new EntityGrapple(level, player, hand);
            grapple.shootFromRotation(player, player.getXRot(), player.getYRot(), -5.0f, 1.5f, 0.0f);
            double handSign = (grapple.getHand() == InteractionHand.MAIN_HAND) ? 1.0 : -1.0;
            double px = -Mth.cos((player.getYRot() - 0.5f) / 180.0f * (float) Math.PI) * 0.2f * handSign;
            double pz = -Mth.sin((player.getYRot() - 0.5f) / 180.0f * (float) Math.PI) * 0.3f * handSign;
            Vec3 look = player.getLookAngle();
            grapple.setPos(grapple.getX() + px + look.x, grapple.getY(), grapple.getZ() + pz + look.z);
            if (level.addFreshEntity(grapple)) {
                RechargeHelper.consumeCharge(stack, player, 1);
                setLoaded(stack, true);
            }
        }
        return InteractionResult.SUCCESS;
    }

    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        if (oldStack.getItem() == this && newStack.getItem() == this
                && !ItemStack.isSameItemSameComponents(oldStack, newStack)) {
            boolean wasLoaded = oldStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                    .copyTag().getByteOr("loaded", (byte) 0) == 0;
            boolean isLoaded = newStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                    .copyTag().getByteOr("loaded", (byte) 0) == 0;
            return wasLoaded != isLoaded;
        }
        return oldStack.getItem() != newStack.getItem();
    }
}
