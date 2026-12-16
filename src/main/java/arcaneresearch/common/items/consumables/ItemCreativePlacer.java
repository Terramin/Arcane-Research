package arcaneresearch.common.items.consumables;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import arcaneresearch.common.entities.construct.EntityTurretEldritch;
import arcaneresearch.init.ModEntities;

public class ItemCreativePlacer extends Item {
    public ItemCreativePlacer() {
        super(RegistrationId.item(new Item.Properties()).stacksTo(1).rarity(Rarity.EPIC));
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.arcaneresearch.creative_placer.caster");
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        Direction side = context.getClickedFace();
        boolean replaceable = level.getBlockState(clickedPos).canBeReplaced();
        BlockPos placePos = replaceable ? clickedPos : clickedPos.relative(side);
        if (context.getPlayer() != null
                && !context.getPlayer().mayUseItemAt(placePos, side, context.getItemInHand())) {
            return InteractionResult.PASS;
        }
        if (!level.isEmptyBlock(placePos) && !level.getBlockState(placePos).canBeReplaced()) {
            return InteractionResult.PASS;
        }
        double x = placePos.getX();
        double y = placePos.getY();
        double z = placePos.getZ();
        if (!level.getEntities(null, new AABB(x, y, z, x + 1, y + 1, z + 1)).isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        level.removeBlock(placePos, false);
        EntityTurretEldritch turret = new EntityTurretEldritch(
                ModEntities.TURRET_ELDRITCH.get(), level, placePos, side);
        if (level instanceof ServerLevel serverLevel) {
            turret.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(placePos),
                    EntitySpawnReason.SPAWN_ITEM_USE, null);
        }
        turret.setValidSpawn();
        level.addFreshEntity(turret);
        level.playSound(null, turret.getX(), turret.getY(), turret.getZ(),
                SoundEvents.ARMOR_STAND_PLACE, SoundSource.BLOCKS, 0.75f, 0.8f);
        return InteractionResult.SUCCESS;
    }
}
