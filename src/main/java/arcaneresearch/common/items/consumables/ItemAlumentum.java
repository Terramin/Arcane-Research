package arcaneresearch.common.items.consumables;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.common.lib.utils.CreativeHelper;

import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import arcaneresearch.common.entities.projectile.EntityAlumentum;
import arcaneresearch.common.lib.BehaviorDispenseAlumetum;
import org.jetbrains.annotations.NotNull;

public class ItemAlumentum extends Item {
    public ItemAlumentum() {
        super(RegistrationId.item(RegistrationId.item(new Properties()))
                .stacksTo(AlumentumRules.STACK_SIZE)
                .dispensed(BehaviorDispenseAlumetum.BEHAVIOR_KEY)
                .component(DataComponents.COOKING_FUEL, new CookingFuel(
                        new ResolvableInt.Constant(AlumentumRules.BURN_TIME),
                        new ResolvableFloat.Constant(1.0F))));
    }

    @Override
    public @NotNull InteractionResult use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        CreativeHelper.consumeOne(player, stack);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.EGG_THROW, SoundSource.PLAYERS,
                AlumentumRules.SOUND_VOLUME, AlumentumRules.soundPitch(level.getRandom().nextFloat()));
        if (!level.isClientSide()) {
            EntityAlumentum alumentum = new EntityAlumentum(level, player);
            alumentum.shootFromRotation(player, player.getXRot(), player.getYRot(),
                    AlumentumRules.THROW_ANGLE, AlumentumRules.THROW_INACCURACY,
                    AlumentumRules.THROW_POWER);
            level.addFreshEntity(alumentum);
        }
        return InteractionResult.SUCCESS;
    }
}
