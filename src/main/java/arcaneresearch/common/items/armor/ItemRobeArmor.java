package arcaneresearch.common.items.armor;
import arcaneresearch.common.lib.utils.RegistrationId;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import arcaneresearch.api.items.IRunicArmor;
import arcaneresearch.api.items.IVisDiscountGear;
import arcaneresearch.init.ModItems;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class ItemRobeArmor extends ArcaneArmorItem implements IVisDiscountGear, IRunicArmor {
    @Override
    public int getRunicCharge(ItemStack stack) {
        return 0;
    }

    private static final int DEFAULT_COLOR = 0x6A4C00;

    public ItemRobeArmor(ArmorType type) {
        super(ArcaneArmorMaterials.ROBE, type,
                RegistrationId.item(new net.minecraft.world.item.Item.Properties())
                        .stacksTo(1)
                        .rarity(Rarity.UNCOMMON), ModItems.ENCHANTED_FABRIC.get());
    }

    public static ItemRobeArmor createChest() {
        return new ItemRobeArmor(ArmorType.CHESTPLATE);
    }

    public static ItemRobeArmor createLegs() {
        return new ItemRobeArmor(ArmorType.LEGGINGS);
    }

    public static ItemRobeArmor createBoots() {
        return new ItemRobeArmor(ArmorType.BOOTS);
    }

    @Override
    public int getVisDiscount(ItemStack stack, Player player) {
        return this.getType() == ArmorType.BOOTS ? 2 : 3;
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack toRepair, ItemStack repair) {
        return repair.is(ModItems.ENCHANTED_FABRIC.get()) || super.isValidRepairItem(toRepair, repair);
    }






    @Nullable
    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return type == null ? "arcaneresearch:textures/entity/armor/robes_hd.png"
                : "arcaneresearch:textures/entity/armor/robes_hd_overlay.png";
    }

    public int getColor(ItemStack stack) {
        return DyedItemColor.getOrDefault(stack, DEFAULT_COLOR);
    }

    public boolean hasCustomColor(ItemStack stack) {
        return stack.has(DataComponents.DYED_COLOR);
    }

    public void clearColor(ItemStack stack) {
        stack.remove(DataComponents.DYED_COLOR);
    }

    public void setColor(ItemStack stack, int color) {
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(color));
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (state.is(Blocks.WATER_CAULDRON)) {
            ItemStack stack = context.getItemInHand();
            if (hasCustomColor(stack)) {
                if (!level.isClientSide()) {
                    clearColor(stack);
                    LayeredCauldronBlock.lowerFillLevel(state, level, pos);
                }
                return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
            }
        }
        return super.useOn(context);
    }
}
