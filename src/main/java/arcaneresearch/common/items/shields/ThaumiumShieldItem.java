package arcaneresearch.common.items.shields;
import arcaneresearch.common.lib.utils.RegistrationId;

import arcaneresearch.init.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.component.BlocksAttacks;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

public class ThaumiumShieldItem extends ShieldItem {

    public ThaumiumShieldItem() {
        super(RegistrationId.item(RegistrationId.item(new Properties()))
                .durability(512)
                .stacksTo(1)
                .enchantable(22)
                .repairable(ModItems.THAUMIUM_INGOT.get())
                .equippableUnswappable(EquipmentSlot.OFFHAND)
                .delayedComponent(DataComponents.BLOCKS_ATTACKS, context -> new BlocksAttacks(
                        0.25F,
                        1.0F,
                        List.of(new BlocksAttacks.DamageReduction(90.0F, Optional.empty(), 0.0F, 1.0F)),
                        new BlocksAttacks.ItemDamageFunction(3.0F, 1.0F, 1.0F),
                        Optional.of(context.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)),
                        Optional.of(SoundEvents.SHIELD_BLOCK),
                        Optional.of(SoundEvents.SHIELD_BREAK)))
                .component(DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK));
    }

    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return repair.is(ModItems.THAUMIUM_INGOT.get());
    }

    public int getEnchantmentValue() {
        return 22;
    }
}
